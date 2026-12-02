use crate::game::audio::GbAudioSettings;
use crate::render::{CrtSettings, GbSettings};
use std::{
    fs,
    path::{Path, PathBuf},
};

/// Shaders que vienen con el motor. Se escriben en `mods/<id>/mod.ini` si faltan, así que existen
/// igual en escritorio y en Android sin depender del launcher. Nunca se pisa un `mod.ini` que ya
/// está: ahí vive el interruptor de cada shader y los ajustes que el jugador haya tocado.
const BUILTIN: &[(&str, &str)] = &[
    ("bilinear", include_str!("../../../../shaders/mods/bilinear/mod.ini")),
    ("crt", include_str!("../../../../shaders/mods/crt/mod.ini")),
    ("gb", include_str!("../../../../shaders/mods/gb/mod.ini")),
    ("gba", include_str!("../../../../shaders/mods/gba/mod.ini")),
    ("glow", include_str!("../../../../shaders/mods/glow/mod.ini")),
    ("grayscale", include_str!("../../../../shaders/mods/grayscale/mod.ini")),
    ("lcd", include_str!("../../../../shaders/mods/lcd/mod.ini")),
    ("scale2x", include_str!("../../../../shaders/mods/scale2x/mod.ini")),
    ("scanlines", include_str!("../../../../shaders/mods/scanlines/mod.ini")),
    ("sepia", include_str!("../../../../shaders/mods/sepia/mod.ini")),
    ("sharp", include_str!("../../../../shaders/mods/sharp/mod.ini")),
];

/// Claves que se completan en un `mod.ini` ya instalado si le faltan: los textos en inglés llegaron
/// después de los primeros manifiestos, y los de los demás ajustes no se tocan nunca.
const BACKFILL_KEYS: &[&str] = &["name_en", "description_en"];

fn install_builtin(mods_dir: &Path) {
    for (id, text) in BUILTIN {
        let manifest = mods_dir.join(id).join("mod.ini");
        if manifest.is_file() {
            backfill_manifest(&manifest, text);
            continue;
        }
        if let Some(parent) = manifest.parent() {
            let _ = fs::create_dir_all(parent);
        }
        if let Err(err) = fs::write(&manifest, text) {
            eprintln!("[shaders] no se pudo instalar {id}: {err}");
        }
    }
}

/// Añade al manifiesto instalado las claves de [`BACKFILL_KEYS`] que tiene el incluido y a él le
/// faltan. Solo añade: lo que el jugador haya cambiado se queda como está.
fn backfill_manifest(manifest: &Path, builtin: &str) {
    let Ok(current) = fs::read_to_string(manifest) else { return };
    let have: Vec<String> = manifest_pairs(&current).map(|(key, _)| key).collect();
    let mut additions = String::new();
    for key in BACKFILL_KEYS {
        if have.iter().any(|existing| existing == key) {
            continue;
        }
        if let Some((_, value)) = manifest_pairs(builtin).find(|(k, _)| k == key) {
            additions.push_str(&format!("{key}={value}\n"));
        }
    }
    if additions.is_empty() {
        return;
    }
    let mut text = current;
    if !text.ends_with('\n') {
        text.push('\n');
    }
    text.push_str(&additions);
    let _ = fs::write(manifest, text);
}

/// Si el juego está en inglés: el launcher escribe `1` en `data/text/config.ini` para inglés y `0`
/// para español. El menú de shaders sigue el mismo idioma.
pub fn is_english(root: &Path) -> bool {
    fs::read_to_string(root.join("data/text/config.ini")).is_ok_and(|text| text.trim() == "1")
}

/// Una línea de `mods/menu.txt`: el id, un tabulador y el texto que se enseña en el menú.
fn menu_line(id: &str, name: &str, enabled: bool) -> String {
    format!("{}\t{}  [{}]\n", id, name, if enabled { "ON" } else { "OFF" })
}

struct ModEntry {
    id: String,
    name: String,
    enabled: bool,
}

/// The master switch is opt-in: no `enabled.flag` means no mods are loaded. `disabled.flag` is
/// still honoured so an old "disabled" choice keeps winning if both files happen to exist.
fn master_enabled(root: &Path) -> bool {
    let mods = root.join("mods");
    mods.join("enabled.flag").is_file() && !mods.join("disabled.flag").is_file()
}

pub fn prepare(game_directory: &str) {
    if let Err(err) = try_prepare(Path::new(game_directory)) {
        eprintln!("[mods] error: {}", err);
    }
}

fn try_prepare(root: &Path) -> Result<(), Box<dyn std::error::Error>> {
    let mods_dir = root.join("mods");
    install_builtin(&mods_dir);
    let english = is_english(root);

    let master_enabled = master_enabled(root);
    let mut mods = Vec::new();
    for entry in fs::read_dir(&mods_dir)? {
        let entry = entry?;
        let path = entry.path();
        if !path.is_dir() || entry.file_name().to_string_lossy().starts_with('.') {
            continue;
        }
        let manifest = path.join("mod.ini");
        if !manifest.is_file() {
            continue;
        }
        let (name, enabled) = parse_manifest(&manifest, english);
        mods.push(ModEntry {
            id: entry.file_name().to_string_lossy().to_string(),
            name,
            enabled,
        });
    }
    mods.sort_by(|a, b| a.id.cmp(&b.id));

    for entry in &mods {
        if master_enabled && entry.enabled {
            eprintln!("[shaders] {} ({}) activo", entry.name, entry.id);
        } else {
            eprintln!("[shaders] {} ({}) desactivado", entry.name, entry.id);
        }
    }

    // El menú del juego existe mientras los shaders estén activados en el launcher y haya alguno
    // instalado, aunque todos estén apagados: si no, al apagar el último ya no habría forma de
    // volver a encender uno desde el propio juego.
    let menu = mods_dir.join("menu.txt");
    let marker = mods_dir.join("active.flag");
    if master_enabled && !mods.is_empty() {
        let text: String = mods.iter().map(|entry| menu_line(&entry.id, &entry.name, entry.enabled)).collect();
        fs::write(&menu, text)?;
        fs::write(&marker, b"1")?;
        eprintln!("[shaders] menu in-game disponible ({} instalados)", mods.len());
    } else {
        let _ = fs::remove_file(&menu);
        let _ = fs::remove_file(&marker);
    }
    Ok(())
}

/// Junta los ajustes de todos los shaders activos de tipo `effect=crt` o `effect=fx`.
///
/// Los de tipo `crt` parten de la apariencia CRT por defecto; los de tipo `fx` parten de un efecto
/// neutro y solo cambian lo que piden. Si hay varios activos a la vez se combinan: las
/// intensidades se quedan con la mayor, el brillo y la saturación se multiplican y gana el filtro
/// de escalado más avanzado. El efecto en sí vive en el renderer: aquí solo se convierte el texto
/// del manifiesto en el bloque de parámetros que este entiende.
pub fn crt_settings(root: &Path) -> Option<CrtSettings> {
    if !master_enabled(root) {
        return None;
    }
    let mods_dir = root.join("mods");
    let mut ids: Vec<_> = fs::read_dir(&mods_dir)
        .ok()?
        .flatten()
        .filter(|entry| entry.path().join("mod.ini").is_file())
        .collect();
    ids.sort_by_key(|entry| entry.file_name());

    let mut merged: Option<CrtSettings> = None;
    for entry in ids {
        let path = entry.path();
        let Ok(text) = fs::read_to_string(path.join("mod.ini")) else { continue };
        let mut enabled = true;
        let mut effect = String::new();
        for (key, value) in manifest_pairs(&text) {
            match key.as_str() {
                "enabled" => enabled = !matches!(value.to_ascii_lowercase().as_str(), "0" | "false" | "no" | "off"),
                "effect" => effect = value.to_ascii_lowercase(),
                _ => (),
            }
        }
        if !enabled || !matches!(effect.as_str(), "crt" | "fx") {
            continue;
        }
        let mut settings = if effect == "crt" { CrtSettings::default() } else { CrtSettings::neutral() };
        for (key, value) in manifest_pairs(&text) {
            apply_effect_key(&mut settings, &key, &value);
        }
        eprintln!("[shaders] ajustes de {}", path.display());
        merged = Some(match merged {
            None => settings,
            Some(base) => merge_effects(base, settings),
        });
    }
    merged
}

/// Los pares `clave=valor` de un manifiesto, con la clave en minúsculas y sin comentarios.
fn manifest_pairs(text: &str) -> impl Iterator<Item = (String, String)> + '_ {
    text.lines().filter_map(|line| {
        let line = line.trim();
        if line.is_empty() || line.starts_with('#') || line.starts_with(';') {
            return None;
        }
        let (key, value) = line.split_once('=')?;
        Some((key.trim().to_ascii_lowercase(), value.trim().to_string()))
    })
}

fn apply_effect_key(settings: &mut CrtSettings, key: &str, value: &str) {
    let number = |current: f32| parse_f32(value, current);
    match key {
        "curvature" => settings.curvature = number(settings.curvature),
        "scanline" => settings.scanline = number(settings.scanline),
        "scanline_count" => settings.scanline_count = number(settings.scanline_count),
        "mask" => settings.mask = number(settings.mask),
        "aberration" => settings.aberration = number(settings.aberration),
        "vignette" => settings.vignette = number(settings.vignette),
        "blur" => settings.blur = number(settings.blur),
        "noise" => settings.noise = number(settings.noise),
        "brightness" => settings.brightness = number(settings.brightness),
        "saturation" => settings.saturation = number(settings.saturation),
        "glow" => settings.glow = number(settings.glow),
        "corner" => settings.corner = number(settings.corner),
        "grid" => settings.grid = number(settings.grid),
        "gray" => settings.gray = number(settings.gray),
        "sepia" => settings.sepia = number(settings.sepia),
        "gba" => settings.gba = number(settings.gba),
        "filter" => {
            settings.filter = match value.to_ascii_lowercase().as_str() {
                "bilinear" | "bilineal" => 1.0,
                "sharp" | "sharp-bilinear" | "sharp_bilinear" => 2.0,
                "scale2x" | "epx" => 3.0,
                "nearest" | "none" | "" => 0.0,
                other => parse_f32(other, settings.filter),
            }
        },
        _ => (),
    }
}

fn merge_effects(a: CrtSettings, b: CrtSettings) -> CrtSettings {
    CrtSettings {
        curvature: a.curvature.max(b.curvature),
        scanline: a.scanline.max(b.scanline),
        // El número de bandas lo marca el shader que más scanline pide.
        scanline_count: if b.scanline > a.scanline { b.scanline_count } else { a.scanline_count },
        mask: a.mask.max(b.mask),
        aberration: a.aberration.max(b.aberration),
        vignette: a.vignette.max(b.vignette),
        blur: a.blur.max(b.blur),
        noise: a.noise.max(b.noise),
        brightness: a.brightness * b.brightness,
        saturation: a.saturation * b.saturation,
        glow: a.glow.max(b.glow),
        corner: a.corner.max(b.corner),
        filter: a.filter.max(b.filter),
        grid: a.grid.max(b.grid),
        gray: a.gray.max(b.gray),
        sepia: a.sepia.max(b.sepia),
        gba: a.gba.max(b.gba),
    }
}

fn parse_f32(value: &str, fallback: f32) -> f32 {
    value.parse().unwrap_or(fallback)
}


/// Enables or disables a mod from inside the game. Only the manifest and the in-game menu are
/// touched.
pub fn set_enabled(root: &Path, id: &str, enabled: bool) -> bool {
    let manifest = root.join("mods").join(id).join("mod.ini");
    let Ok(text) = fs::read_to_string(&manifest) else { return false };
    let mut out = String::new();
    let mut found = false;
    for line in text.lines() {
        let trimmed = line.trim();
        if !found && trimmed.split_once('=').is_some_and(|(key, _)| key.trim().eq_ignore_ascii_case("enabled")) {
            out.push_str(&format!("enabled={}\n", if enabled { 1 } else { 0 }));
            found = true;
        } else {
            out.push_str(line);
            out.push('\n');
        }
    }
    if !found {
        out.push_str(&format!("enabled={}\n", if enabled { 1 } else { 0 }));
    }
    if fs::write(&manifest, out).is_err() {
        return false;
    }
    refresh_menu(root);
    true
}

/// Rewrites `mods/menu.txt` from the manifests, so the in-game list reflects a live toggle.
pub fn refresh_menu(root: &Path) {
    let mods_dir = root.join("mods");
    let english = is_english(root);
    let Ok(entries) = fs::read_dir(&mods_dir) else { return };
    let mut mods = Vec::new();
    for entry in entries.flatten() {
        let path = entry.path();
        if !path.is_dir() {
            continue;
        }
        let manifest = path.join("mod.ini");
        if !manifest.is_file() {
            continue;
        }
        let (name, enabled) = parse_manifest(&manifest, english);
        mods.push((entry.file_name().to_string_lossy().into_owned(), name, enabled));
    }
    mods.sort();
    let text: String = mods.iter().map(|(id, name, enabled)| menu_line(id, name, *enabled)).collect();
    let _ = fs::write(mods_dir.join("menu.txt"), text);
    // El menú del juego se queda mientras haya shaders instalados: ver `try_prepare`.
    let marker = mods_dir.join("active.flag");
    if mods.is_empty() {
        let _ = fs::remove_file(marker);
    } else {
        let _ = fs::write(marker, b"1");
    }
}

/// Same as [`crt_settings`], but for a mod whose manifest says `effect=gb`.
pub fn gb_settings(root: &Path) -> Option<GbSettings> {
    if !master_enabled(root) {
        return None;
    }
    let mods_dir = root.join("mods");
    let entries = fs::read_dir(&mods_dir).ok()?;
    for entry in entries.flatten() {
        let path = entry.path();
        if !path.is_dir() {
            continue;
        }
        let manifest = path.join("mod.ini");
        if !manifest.is_file() {
            continue;
        }
        let text = fs::read_to_string(&manifest).ok()?;
        let mut settings = GbSettings::default();
        let mut enabled = true;
        let mut is_gb = false;
        for line in text.lines() {
            let line = line.trim();
            if line.is_empty() || line.starts_with('#') || line.starts_with(';') {
                continue;
            }
            let Some((key, value)) = line.split_once('=') else { continue };
            let key = key.trim().to_ascii_lowercase();
            let value = value.trim();
            match key.as_str() {
                "enabled" => {
                    enabled = !matches!(value.to_ascii_lowercase().as_str(), "0" | "false" | "no" | "off")
                },
                "effect" => is_gb = value.eq_ignore_ascii_case("gb"),
                "strength" => settings.strength = parse_f32(value, settings.strength),
                "dither" => settings.dither = parse_f32(value, settings.dither),
                "contrast" => settings.contrast = parse_f32(value, settings.contrast),
                "brightness" => settings.brightness = parse_f32(value, settings.brightness),
                _ => (),
            }
        }
        if enabled && is_gb {
            eprintln!("[gb] configuracion encontrada en {}", path.display());
            return Some(settings);
        }
    }
    None
}

/// Whether a mod is currently enabled in its manifest.
pub fn is_enabled(root: &Path, id: &str) -> bool {
    if !master_enabled(root) {
        return false;
    }
    parse_manifest(&root.join("mods").join(id).join("mod.ini"), false).1
}


/// Reads the optional lo-fi audio settings of an enabled Game Boy mod.
pub fn gb_audio_settings(root: &Path) -> Option<GbAudioSettings> {
    if !master_enabled(root) {
        return None;
    }
    let mods_dir = root.join("mods");
    let entries = fs::read_dir(&mods_dir).ok()?;
    for entry in entries.flatten() {
        let path = entry.path();
        if !path.is_dir() {
            continue;
        }
        let manifest = path.join("mod.ini");
        if !manifest.is_file() {
            continue;
        }
        let text = fs::read_to_string(&manifest).ok()?;
        let mut enabled = true;
        let mut audio = false;
        let mut settings = GbAudioSettings::default();
        for line in text.lines() {
            let line = line.trim();
            if line.is_empty() || line.starts_with('#') || line.starts_with(';') {
                continue;
            }
            let Some((key, value)) = line.split_once('=') else { continue };
            let key = key.trim().to_ascii_lowercase();
            let value = value.trim();
            match key.as_str() {
                "enabled" => {
                    enabled = !matches!(value.to_ascii_lowercase().as_str(), "0" | "false" | "no" | "off")
                },
                "audio" => {
                    audio = matches!(value.to_ascii_lowercase().as_str(), "gb" | "gameboy" | "game boy" | "1" | "on" | "yes")
                },
                "audio_bits" => {
                    if let Ok(bits) = value.parse::<u32>() {
                        settings.bits = bits;
                    }
                },
                "audio_rate" => {
                    if let Ok(rate) = value.parse::<u32>() {
                        settings.sample_rate = rate;
                    }
                },
                "audio_mono" => {
                    settings.mono = !matches!(value.to_ascii_lowercase().as_str(), "0" | "false" | "no" | "off")
                },
                _ => (),
            }
        }
        if enabled && audio {
            eprintln!("[gb-audio] configuracion encontrada en {}", path.display());
            return Some(settings);
        }
    }
    None
}


fn parse_manifest(path: &Path, english: bool) -> (String, bool) {
    let text = fs::read_to_string(path).unwrap_or_default();
    let mut name = None;
    let mut name_en = None;
    let mut enabled = true;
    for line in text.lines() {
        let line = line.trim();
        if line.is_empty() || line.starts_with('#') || line.starts_with(';') {
            continue;
        }
        let Some((key, value)) = line.split_once('=') else { continue };
        match key.trim().to_ascii_lowercase().as_str() {
            "name" => name = Some(value.trim().to_string()),
            "name_en" => name_en = Some(value.trim().to_string()),
            "enabled" => {
                enabled = !matches!(value.trim().to_ascii_lowercase().as_str(), "0" | "false" | "no" | "off")
            },
            _ => (),
        }
    }
    let name = if english { name_en.filter(|n| !n.is_empty()).or(name) } else { name };
    (
        name.unwrap_or_else(|| {
            path.parent()
                .map(|p| p.file_name().unwrap_or_default().to_string_lossy().into_owned())
                .unwrap_or_default()
        }),
        enabled,
    )
}

#[cfg(test)]
mod tests {
    use super::*;

    fn settings_of(text: &str) -> CrtSettings {
        let mut settings = CrtSettings::neutral();
        for (key, value) in manifest_pairs(text) {
            apply_effect_key(&mut settings, &key, &value);
        }
        settings
    }

    #[test]
    fn builtin_manifests_are_valid() {
        let mut ids = std::collections::HashSet::new();
        for (id, text) in BUILTIN {
            assert!(ids.insert(*id), "id repetido: {id}");
            let pairs: Vec<_> = manifest_pairs(text).collect();
            let get = |key: &str| pairs.iter().find(|(k, _)| k == key).map(|(_, v)| v.as_str());
            assert!(get("name").is_some_and(|name| !name.is_empty()), "{id} sin nombre");
            assert!(matches!(get("effect"), Some("crt" | "fx" | "gb")), "{id} con effect no valido");
            assert!(get("description").is_some_and(|text| !text.is_empty()), "{id} sin descripcion");
        }
        assert!(BUILTIN.len() >= 11);
    }

    #[test]
    fn every_fx_shader_changes_something() {
        for (id, text) in BUILTIN {
            if !manifest_pairs(text).any(|(k, v)| k == "effect" && v == "fx") {
                continue;
            }
            assert_ne!(settings_of(text), CrtSettings::neutral(), "{id} no cambia ningun ajuste");
        }
    }

    #[test]
    fn every_builtin_has_english_texts() {
        for (id, text) in BUILTIN {
            let keys: Vec<_> = manifest_pairs(text).map(|(k, v)| (k, v)).collect();
            for key in BACKFILL_KEYS {
                assert!(keys.iter().any(|(k, v)| k == key && !v.is_empty()), "{id} sin {key}");
            }
        }
    }

    #[test]
    fn backfill_adds_only_the_missing_english_keys() {
        let dir = std::env::temp_dir().join(format!("reloaded-backfill-{}", std::process::id()));
        let _ = fs::remove_dir_all(&dir);
        fs::create_dir_all(&dir).unwrap();
        let manifest = dir.join("mod.ini");
        // Un manifiesto viejo: con el interruptor cambiado por el jugador y sin textos en inglés.
        fs::write(&manifest, "name=Sepia\nenabled=1\nsepia=0.5\n").unwrap();
        let builtin = "name=Sepia\nenabled=0\nname_en=Sepia EN\ndescription_en=Tints it\nsepia=0.9\n";
        backfill_manifest(&manifest, builtin);
        let text = fs::read_to_string(&manifest).unwrap();
        assert!(text.contains("enabled=1"), "no debe pisar el interruptor: {text}");
        assert!(text.contains("sepia=0.5"), "no debe pisar los ajustes: {text}");
        assert!(text.contains("name_en=Sepia EN") && text.contains("description_en=Tints it"), "{text}");
        // Una segunda pasada no duplica nada.
        backfill_manifest(&manifest, builtin);
        assert_eq!(fs::read_to_string(&manifest).unwrap(), text);
        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn menu_shows_the_english_name_when_the_game_is_in_english() {
        let dir = std::env::temp_dir().join(format!("reloaded-menu-{}", std::process::id()));
        let _ = fs::remove_dir_all(&dir);
        fs::create_dir_all(dir.join("mods/lcd")).unwrap();
        fs::create_dir_all(dir.join("data/text")).unwrap();
        fs::write(dir.join("mods/lcd/mod.ini"), "name=Rejilla LCD\nname_en=LCD grid\nenabled=0\n").unwrap();
        fs::write(dir.join("data/text/config.ini"), " 1").unwrap();
        assert!(is_english(&dir));
        assert_eq!(parse_manifest(&dir.join("mods/lcd/mod.ini"), true).0, "LCD grid");
        assert_eq!(parse_manifest(&dir.join("mods/lcd/mod.ini"), false).0, "Rejilla LCD");
        fs::write(dir.join("data/text/config.ini"), " 0").unwrap();
        assert!(!is_english(&dir));
        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn filters_are_parsed_by_name() {
        let filter = |name: &str| settings_of(&format!("filter={name}")).filter;
        assert_eq!(filter("nearest"), 0.0);
        assert_eq!(filter("bilinear"), 1.0);
        assert_eq!(filter("sharp"), 2.0);
        assert_eq!(filter("scale2x"), 3.0);
    }

    #[test]
    fn merging_keeps_the_strongest_and_multiplies_brightness() {
        let lcd = settings_of("filter=sharp\ngrid=0.5\nbrightness=1.1");
        let sepia = settings_of("filter=scale2x\nsepia=0.9\nbrightness=1.2");
        let merged = merge_effects(lcd, sepia);
        assert_eq!(merged.filter, 3.0);
        assert_eq!(merged.grid, 0.5);
        assert_eq!(merged.sepia, 0.9);
        assert!((merged.brightness - 1.32).abs() < 1e-5);
    }
}
