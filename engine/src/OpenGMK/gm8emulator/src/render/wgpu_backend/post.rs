//! Post-proceso CRT y Game Boy para el backend wgpu.
//!
//! Reproduce en WGSL el shader glsl/crt_fragment.glsl del backend OpenGL, que hasta ahora era el
//! unico que aplicaba estos efectos: aqui los ajustes se guardaban pero no se dibujaban, porque no
//! existia el pase. El motor sigue sin saber nada de shaders; mods.rs solo lee los valores del
//! manifiesto y set_crt/set_gb los dejan en el estado del renderer.
//!
//! El efecto se aplica al volcar el lienzo a la ventana, en el mismo draw de 6 vertices que ya hace
//! el blit normal, asi que no cuesta un pase extra ni una textura intermedia.

use crate::render::{CrtSettings, GbSettings};

/// Ajustes del post-proceso tal como los consume el shader.
///
/// Todo va en vec4<f32> para no depender del relleno de std140: siete vectores son 112 bytes
/// exactos en todas las plataformas.
#[repr(C)]
#[derive(Clone, Copy, bytemuck::Pod, bytemuck::Zeroable)]
pub struct PostUniform {
    /// curvatura, scanline, numero de scanlines, mascara de apertura
    pub crt_a: [f32; 4],
    /// aberracion, vinyeta, desenfoque, ruido
    pub crt_b: [f32; 4],
    /// brillo, saturacion, resplandor, esquina redondeada
    pub crt_c: [f32; 4],
    /// fuerza, tramado, contraste, brillo de Game Boy
    pub gb_a: [f32; 4],
    /// inversion de Game Boy, ancho y alto del destino, reservado
    pub misc: [f32; 4],
    /// filtro de escalado, rejilla, grises, sepia
    pub fx: [f32; 4],
    /// color GBA, reservado
    pub fx2: [f32; 4],
}

impl PostUniform {
    /// Valores que dejan la imagen intacta: es lo que se usa cuando no hay ningun efecto activo.
    pub const NEUTRAL: Self = Self {
        crt_a: [0.0; 4],
        crt_b: [0.0; 4],
        // El brillo y la saturacion neutros son 1, no 0: multiplican.
        crt_c: [1.0, 1.0, 0.0, 0.0],
        gb_a: [0.0, 0.25, 0.90, 1.02],
        misc: [0.0; 4],
        fx: [0.0; 4],
        fx2: [0.0; 4],
    };

    /// Construye los ajustes a partir de lo que dejo el mod activo.
    pub fn new(crt: Option<CrtSettings>, gb: Option<GbSettings>, invert: bool, width: f32, height: f32) -> Self {
        // Sin mod CRT los valores del efecto son los neutros, pero el de Game Boy sigue siendo
        // valido por si solo: un mod puede pedir effect=gb sin pedir el CRT.
        let crt = crt.unwrap_or_else(CrtSettings::neutral);
        let gb = gb.unwrap_or(GbSettings { strength: 0.0, ..GbSettings::default() });
        Self {
            crt_a: [crt.curvature, crt.scanline, crt.scanline_count, crt.mask],
            crt_b: [crt.aberration, crt.vignette, crt.blur, crt.noise],
            crt_c: [crt.brightness, crt.saturation, crt.glow, crt.corner],
            gb_a: [gb.strength, gb.dither, gb.contrast, gb.brightness],
            misc: [if invert { 1.0 } else { 0.0 }, width, height, 0.0],
            fx: [crt.filter, crt.grid, crt.gray, crt.sepia],
            fx2: [crt.gba, 0.0, 0.0, 0.0],
        }
    }

    /// Si el efecto deja la imagen tal cual, para saltarse el pase.
    pub fn is_neutral(&self) -> bool {
        self.crt_a == [0.0; 4]
            && self.crt_b == [0.0; 4]
            && self.crt_c == [1.0, 1.0, 0.0, 0.0]
            && self.gb_a[0] == 0.0
            && self.fx == [0.0; 4]
            && self.fx2 == [0.0; 4]
    }
}

/// Shader del pase de post-proceso.
const SHADER: &str = r#"
struct Blit {
    // (izquierda, abajo, ancho, alto) en NDC.
    rect: vec4<f32>,
};

struct Post {
    crt_a: vec4<f32>,
    crt_b: vec4<f32>,
    crt_c: vec4<f32>,
    gb_a: vec4<f32>,
    misc: vec4<f32>,
    fx: vec4<f32>,
    fx2: vec4<f32>,
};

@group(0) @binding(0) var<uniform> blit: Blit;
@group(0) @binding(1) var<uniform> post: Post;
@group(1) @binding(0) var source: texture_2d<f32>;
@group(1) @binding(1) var source_sampler: sampler;

struct VsOut {
    @builtin(position) pos: vec4<f32>,
    @location(0) uv: vec2<f32>,
};

@vertex
fn vs(@builtin(vertex_index) index: u32) -> VsOut {
    // Dos triangulos que cubren el rectangulo destino, igual que el blit normal.
    var corners = array<vec2<f32>, 6>(
        vec2(0.0, 0.0), vec2(1.0, 0.0), vec2(1.0, 1.0),
        vec2(0.0, 0.0), vec2(1.0, 1.0), vec2(0.0, 1.0),
    );
    let corner = corners[index];
    var out: VsOut;
    out.pos = vec4<f32>(
        blit.rect.x + corner.x * blit.rect.z,
        blit.rect.y + corner.y * blit.rect.w,
        0.0,
        1.0,
    );
    // La textura del lienzo esta con el origen arriba: la V 0 es su fila superior.
    out.uv = vec2<f32>(corner.x, 1.0 - corner.y);
    return out;
}

fn noise_at(p: vec2<f32>) -> f32 {
    return fract(sin(dot(p, vec2<f32>(12.9898, 78.233))) * 43758.5453);
}

fn bayer4(p: vec2<f32>) -> f32 {
    let q = vec2<i32>(floor(p) % vec2<f32>(4.0, 4.0));
    let x = q.x;
    let y = q.y;
    // Matriz de Bayer 4x4, la misma del shader de OpenGL.
    var value: f32;
    if (y == 0) {
        if (x == 0) { value = 0.0; } else if (x == 1) { value = 8.0; }
        else if (x == 2) { value = 2.0; } else { value = 10.0; }
    } else if (y == 1) {
        if (x == 0) { value = 12.0; } else if (x == 1) { value = 4.0; }
        else if (x == 2) { value = 14.0; } else { value = 6.0; }
    } else if (y == 2) {
        if (x == 0) { value = 3.0; } else if (x == 1) { value = 11.0; }
        else if (x == 2) { value = 1.0; } else { value = 9.0; }
    } else {
        if (x == 0) { value = 15.0; } else if (x == 1) { value = 7.0; }
        else if (x == 2) { value = 13.0; } else { value = 5.0; }
    }
    return value / 16.0;
}

fn gb_palette(level: f32) -> vec3<f32> {
    if (level < 0.25) { return vec3<f32>(0.10, 0.11, 0.08); }
    if (level < 0.50) { return vec3<f32>(0.32, 0.33, 0.24); }
    if (level < 0.75) { return vec3<f32>(0.65, 0.64, 0.50); }
    return vec3<f32>(0.90, 0.88, 0.74);
}

fn fetch_px(p: vec2<i32>, size: vec2<i32>) -> vec3<f32> {
    return textureLoad(source, clamp(p, vec2<i32>(0, 0), size - vec2<i32>(1, 1)), 0).rgb;
}

fn bilinear_at(texel_pos: vec2<f32>, size: vec2<i32>) -> vec3<f32> {
    let t = texel_pos - vec2<f32>(0.5, 0.5);
    let i = vec2<i32>(floor(t));
    let f = fract(t);
    let a = mix(fetch_px(i, size), fetch_px(i + vec2<i32>(1, 0), size), f.x);
    let b = mix(fetch_px(i + vec2<i32>(0, 1), size), fetch_px(i + vec2<i32>(1, 1), size), f.x);
    return mix(a, b, f.y);
}

// Lee la escena aplicando el filtro de escalado. px son los pixeles del juego que caben en un
// pixel de la ventana (el derivado de la posicion en texels): de ahi sale cuanto se amplia.
fn sample_src(uv: vec2<f32>, px: vec2<f32>) -> vec3<f32> {
    let mode = i32(post.fx.x + 0.5);
    if (mode == 0) {
        return textureSampleLevel(source, source_sampler, uv, 0.0).rgb;
    }
    let size = vec2<i32>(textureDimensions(source));
    let texel_pos = uv * vec2<f32>(size);
    if (mode == 1) {
        return bilinear_at(texel_pos, size);
    }
    if (mode == 2) {
        // Bilineal nitido: el centro de cada pixel se queda plano y solo el borde se mezcla.
        let up = max(vec2<f32>(1.0, 1.0) / max(px, vec2<f32>(0.0001, 0.0001)), vec2<f32>(1.0, 1.0));
        let region = vec2<f32>(0.5, 0.5) - vec2<f32>(0.5, 0.5) / up;
        let centre = fract(texel_pos) - vec2<f32>(0.5, 0.5);
        let snapped = (centre - clamp(centre, -region, region)) * up + vec2<f32>(0.5, 0.5);
        return bilinear_at(floor(texel_pos) + snapped, size);
    }
    // Scale2x (EPX): cada pixel se parte en cuatro y un cuarto toma el color del vecino vertical
    // si este coincide con el vecino horizontal de su lado y ninguno coincide con el opuesto.
    let p = vec2<i32>(floor(texel_pos));
    let sub = fract(texel_pos);
    var dir = vec2<i32>(1, 1);
    if (sub.x < 0.5) { dir.x = -1; }
    if (sub.y < 0.5) { dir.y = -1; }
    let centre_px = fetch_px(p, size);
    let h = fetch_px(p + vec2<i32>(dir.x, 0), size);
    let v = fetch_px(p + vec2<i32>(0, dir.y), size);
    let h_opposite = fetch_px(p - vec2<i32>(dir.x, 0), size);
    let v_opposite = fetch_px(p - vec2<i32>(0, dir.y), size);
    if (all(h == v) && !all(h == v_opposite) && !all(v == h_opposite)) {
        return v;
    }
    return centre_px;
}

fn sample_rgb(uv: vec2<f32>, offset: vec2<f32>, px: vec2<f32>, aberration: f32) -> vec3<f32> {
    if (aberration == 0.0) {
        return sample_src(uv, px);
    }
    return vec3<f32>(
        sample_src(uv + offset, px).r,
        sample_src(uv, px).g,
        sample_src(uv - offset, px).b
    );
}

@fragment
fn fs(input: VsOut) -> @location(0) vec4<f32> {
    let curvature = post.crt_a.x;
    let scanline = post.crt_a.y;
    let scanline_count = post.crt_a.z;
    let mask = post.crt_a.w;
    let aberration = post.crt_b.x;
    let vignette = post.crt_b.y;
    let blur = post.crt_b.z;
    let noise = post.crt_b.w;
    let brightness = post.crt_c.x;
    let saturation = post.crt_c.y;
    let glow = post.crt_c.z;
    let corner = post.crt_c.w;
    let gb_strength = post.gb_a.x;
    let gb_dither = post.gb_a.y;
    let gb_contrast = post.gb_a.z;
    let gb_brightness = post.gb_a.w;

    let uv = input.uv;
    // Se calcula antes de cualquier salida anticipada: las derivadas piden flujo uniforme.
    let px = fwidth(uv * vec2<f32>(textureDimensions(source)));
    let centred = uv * 2.0 - 1.0;
    let curved = centred * (1.0 + curvature * dot(centred, centred)) * 0.5 + 0.5;

    let box = (curved - vec2<f32>(0.5, 0.5)) * 2.0;
    let inner = abs(box) - (1.0 - corner);
    let edge = length(max(inner, vec2<f32>(0.0, 0.0))) + min(max(inner.x, inner.y), 0.0) - corner;
    if (curved.x < 0.0 || curved.x > 1.0 || curved.y < 0.0 || curved.y > 1.0 || edge > 0.0) {
        return vec4<f32>(0.0, 0.0, 0.0, 1.0);
    }

    let scene_size = vec2<f32>(textureDimensions(source));
    let texel = 1.0 / scene_size;
    let shift = (curved - vec2<f32>(0.5, 0.5)) * aberration;
    var colour = sample_rgb(curved, shift, px, aberration);

    if (blur > 0.0) {
        let step_size = texel * blur;
        var soft = sample_src(curved + vec2<f32>(step_size.x, 0.0), px);
        soft += sample_src(curved - vec2<f32>(step_size.x, 0.0), px);
        soft += sample_src(curved + vec2<f32>(0.0, step_size.y), px);
        soft += sample_src(curved - vec2<f32>(0.0, step_size.y), px);
        colour = mix(colour, soft * 0.25, clamp(blur, 0.0, 1.0) * 0.35);
    }

    let scan = 0.5 + 0.5 * sin(uv.y * scanline_count * 3.14159265);
    colour *= 1.0 - scanline * scan;

    let grille = input.pos.x % 3.0;
    var aperture = vec3<f32>(1.0, 1.0, 1.0);
    if (grille < 1.0) {
        aperture = vec3<f32>(1.0, 0.38, 0.38);
    } else if (grille < 2.0) {
        aperture = vec3<f32>(0.38, 1.0, 0.38);
    } else {
        aperture = vec3<f32>(0.38, 0.38, 1.0);
    }
    colour *= mix(vec3<f32>(1.0, 1.0, 1.0), aperture, clamp(mask, 0.0, 1.0));

    // smoothstep con los bordes invertidos no esta definido en WGSL; el equivalente es este.
    let vig = 1.0 - smoothstep(0.25, 0.95, length(centred));
    colour *= mix(1.0, vig, clamp(vignette, 0.0, 1.0));

    let luminance = dot(colour, vec3<f32>(0.299, 0.587, 0.114));
    colour = mix(vec3<f32>(luminance, luminance, luminance), colour, saturation);
    colour *= brightness;

    if (glow > 0.0) {
        let bloom_step = texel * 1.5;
        var bloom = sample_src(curved + vec2<f32>(bloom_step.x, 0.0), px);
        bloom += sample_src(curved - vec2<f32>(bloom_step.x, 0.0), px);
        bloom += sample_src(curved + vec2<f32>(0.0, bloom_step.y), px);
        bloom += sample_src(curved - vec2<f32>(0.0, bloom_step.y), px);
        bloom *= 0.25;
        bloom = max(bloom - vec3<f32>(0.45, 0.45, 0.45), vec3<f32>(0.0, 0.0, 0.0)) * 1.7;
        colour += bloom * glow;
    }

    // Rejilla LCD: oscurece el borde de cada pixel del juego.
    if (post.fx.y > 0.0) {
        let f = fract(curved * scene_size);
        let d = min(f, vec2<f32>(1.0, 1.0) - f);
        let line = 1.0 - smoothstep(0.0, 0.22, min(d.x, d.y));
        colour *= 1.0 - clamp(post.fx.y, 0.0, 1.0) * line;
    }

    let grey = dot(colour, vec3<f32>(0.299, 0.587, 0.114));
    colour = mix(colour, vec3<f32>(grey, grey, grey), clamp(post.fx.z, 0.0, 1.0));
    if (post.fx.w > 0.0) {
        let tinted = vec3<f32>(
            dot(colour, vec3<f32>(0.393, 0.769, 0.189)),
            dot(colour, vec3<f32>(0.349, 0.686, 0.168)),
            dot(colour, vec3<f32>(0.272, 0.534, 0.131))
        );
        colour = mix(colour, min(tinted, vec3<f32>(1.0, 1.0, 1.0)), clamp(post.fx.w, 0.0, 1.0));
    }
    if (post.fx2.x > 0.0) {
        // Pantalla de la GBA: gamma alto, canales algo mezclados y menos brillo.
        let lcd = pow(max(colour, vec3<f32>(0.0, 0.0, 0.0)), vec3<f32>(3.2, 3.2, 3.2));
        var corrected = vec3<f32>(
            0.84 * lcd.r + 0.14 * lcd.g + 0.02 * lcd.b,
            0.10 * lcd.r + 0.76 * lcd.g + 0.14 * lcd.b,
            0.04 * lcd.r + 0.16 * lcd.g + 0.80 * lcd.b
        );
        corrected = pow(max(corrected, vec3<f32>(0.0, 0.0, 0.0)), vec3<f32>(1.0 / 2.2, 1.0 / 2.2, 1.0 / 2.2)) * 1.18;
        colour = mix(colour, corrected, clamp(post.fx2.x, 0.0, 1.0));
    }

    let grain = noise_at(input.pos.xy + vec2<f32>(post.misc.y, post.misc.z));
    colour += (grain - 0.5) * noise;

    if (gb_strength > 0.0) {
        var level = dot(colour, vec3<f32>(0.299, 0.587, 0.114));
        level = clamp((level - 0.5) * gb_contrast + 0.5, 0.0, 1.0);
        level = clamp(level * gb_brightness, 0.0, 1.0);
        let source_pixel = floor(curved * scene_size);
        let dither_band = 4.0 * level * (1.0 - level);
        level += (bayer4(source_pixel) - 0.5) * gb_dither * dither_band * 0.30;
        level = clamp(level, 0.0, 0.999);
        if (post.misc.x > 0.5) { level = 1.0 - level; }
        let mapped = gb_palette(level);
        colour = mix(colour, mapped, clamp(gb_strength, 0.0, 1.0));
    }

    return vec4<f32>(clamp(colour, vec3<f32>(0.0, 0.0, 0.0), vec3<f32>(1.0, 1.0, 1.0)), 1.0);
}
"#;

/// Crea el pipeline del pase de post-proceso.
///
/// Comparte el layout de textura con el blit y usa uno propio de uniforms, porque necesita un
/// segundo uniform (Post) que el blit normal no tiene.
pub fn create_pipeline(
    device: &wgpu::Device,
    format: wgpu::TextureFormat,
    layout: &wgpu::PipelineLayout,
) -> wgpu::RenderPipeline {
    let shader = device.create_shader_module(wgpu::ShaderModuleDescriptor {
        label: Some("gm8emulator post shader"),
        source: wgpu::ShaderSource::Wgsl(SHADER.into()),
    });
    device.create_render_pipeline(&wgpu::RenderPipelineDescriptor {
        label: Some("gm8emulator post pipeline"),
        layout: Some(layout),
        vertex: wgpu::VertexState {
            module: &shader,
            entry_point: Some("vs"),
            buffers: &[],
            compilation_options: Default::default(),
        },
        fragment: Some(wgpu::FragmentState {
            module: &shader,
            entry_point: Some("fs"),
            targets: &[Some(wgpu::ColorTargetState {
                format,
                // La imagen ya esta compuesta: el pase reemplaza el destino.
                blend: None,
                write_mask: wgpu::ColorWrites::ALL,
            })],
            compilation_options: Default::default(),
        }),
        primitive: wgpu::PrimitiveState::default(),
        depth_stencil: None,
        multisample: wgpu::MultisampleState::default(),
        multiview_mask: None,
        cache: None,
    })
}

#[cfg(test)]
mod tests {
    #[test]
    fn shader_is_valid_wgsl() {
        let module = naga::front::wgsl::parse_str(super::SHADER).expect("WGSL no valido");
        naga::valid::Validator::new(naga::valid::ValidationFlags::all(), naga::valid::Capabilities::all())
            .validate(&module)
            .expect("el shader no pasa la validacion");
    }
}
