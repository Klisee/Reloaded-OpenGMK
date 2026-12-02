<p align="center">
  <img src="docs/img/banner.png" alt="Reloaded OpenGMK — cliente no oficial de Pokémon Reloaded" width="100%">
</p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/licencia-GPL--2.0--only-515050?style=flat-square" alt="Licencia GPL-2.0-only"></a>
  <img src="https://img.shields.io/badge/versi%C3%B3n-1.1.0-5865F2?style=flat-square" alt="Versión 1.1.0">
  <img src="https://img.shields.io/badge/Android-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/Linux-FCC624?style=flat-square&logo=linux&logoColor=black" alt="Linux">
  <img src="https://img.shields.io/badge/Windows-0078D4?style=flat-square&logo=windows&logoColor=white" alt="Windows">
  <img src="https://img.shields.io/badge/iOS-en%20preparaci%C3%B3n-999999?style=flat-square&logo=apple&logoColor=white" alt="iOS en preparación">
</p>

<p align="center">
  <a href="https://github.com/Klisee/Reloaded-OpenGMK/releases/latest"><strong>Descargar la última versión</strong></a>
  ·
  <a href="https://discord.gg/c8D3X78zhg">Discord</a>
  ·
  <a href="https://klisee.com/blog/reloaded-opengmk">Blog</a>
</p>

---

<p align="center">
  <img src="docs/img/escritorio.png" alt="Reloaded OpenGMK en Linux" width="78%">
</p>

<p align="center">
  <img src="docs/img/android.png" alt="Reloaded OpenGMK en Android" width="30%">
</p>

<br>

## Qué es Reloaded OpenGMK

Reloaded OpenGMK es un lanzador multiplataforma para **Pokémon Reloaded**. No es un emulador de
Windows ni usa Wine: ejecuta el juego original sobre **OpenGMK**, una reimplementación nativa en Rust
del motor de Game Maker 8.

La app aporta lo que rodea al juego: importar el `.zip`, lanzarlo, controles táctiles, ajustes,
gestión de partidas, shaders y logs. El juego y sus archivos no se modifican.

## Plataformas

| Plataforma | Estado | Distribución |
| --- | --- | --- |
| Android | Beta | APK |
| Linux | Beta | `.deb`, AppImage |
| Windows | Beta | MSI, NSIS |
| iOS | En preparación | Host SwiftUI + UI compartida; motor pendiente |

## Migración desde Pokémon Reloaded Android

La versión Android usa el mismo `applicationId` (`com.klisee.reloaded`) y la misma firma que la app
0.4.x, así que Android la instala como una actualización y conserva `game/`, las partidas, los
controles, la apariencia y los sprites personalizados. En el primer arranque se convierten los
ajustes antiguos de `SharedPreferences` al formato nuevo.

No desinstales la app anterior antes de actualizar: si la firma no coincide, Android no permite la
actualización y se perderían los datos privados.

## Características

- Importación del juego desde un `.zip`, sin depender de permisos de almacenamiento.
- Ejecución nativa mediante OpenGMK.
- Controles táctiles por perfil, con editor de posición, tamaño, visibilidad y sprites.
- Mandos físicos y reasignación de controles.
- Gestión de partidas: importar, exportar, borrar y mover entre ranuras.
- 53 shaders (CRT, Game Boy y Game Boy Color, Escala x4, VHS con sonido de cinta, duotonos, semitono...), hasta 2 a la vez, y paquetes de controles.
- Ajustes de vídeo, frames, tema y apariencia, divididos en submenús (Idioma, Apariencia, Gráficos).
- Interfaz y juego en español, inglés y portugués.
- Logs compartibles desde la propia app.
- Interfaz compartida con Compose Multiplatform y tres estilos: Material You, PixelReloaded y Liquid Glass (morados, fuente Pixelify Sans e iconos de pixel art).
- Avisos y licencias de todos los componentes de terceros, con el texto completo, dentro de la app.

## Qué necesitas

Los archivos originales de **Pokémon Reloaded**, disponibles en el blog de F3R:

[The Last Beta 1.9.3](https://pokemon-reloaded.blogspot.com/2026/12/the-last-beta-193.html)

Desde la 1.9.3 el lanzador oficial de Windows lleva el ejecutable del juego cifrado dentro, así
que se importa el **zip de PC** sin más: la app lo desempaqueta al instalarlo. El paquete "Data"
que se usa en Android no sirve aquí, porque no incluye el ejecutable.

Este repositorio no incluye el juego ni sus assets. Tampoco se distribuyen con los instaladores.

## Compilar

Requisitos generales: JDK 21, Android SDK para Android y el motor OpenGMK compilado para la
plataforma correspondiente.

### Android

```bash
./gradlew :androidApp:assembleDebug
```

El APK queda en `androidApp/build/outputs/apk/debug/androidApp-debug.apk`.

### Linux

```bash
./gradlew :desktopApp:run
./gradlew :desktopApp:packageDeb
./gradlew :desktopApp:packageAppImage
```

### Windows

El workflow `.github/workflows/build-windows.yml` compila el motor en `windows-latest` y genera MSI
y NSIS. En una máquina Windows con el motor ya compilado:

```powershell
.\tools\build-windows.ps1
```

O manualmente, después de copiar `gm8emulator.exe` a `desktopApp/src/main/resources/`:

```powershell
.\gradlew.bat :desktopApp:packageMsi :desktopApp:packageNsis
```

### iOS

La UI compartida ya compila para iOS, pero el motor todavía no está conectado. Las instrucciones del
host SwiftUI están en [`iosApp/README.md`](iosApp/README.md). Hace falta macOS y Xcode.

## Estructura

```text
androidApp/      App Android, recursos y motor nativo
desktopApp/      App de escritorio para Linux y Windows
iosApp/          Host SwiftUI para iOS
shared/          UI, modelos y lógica compartida (commonMain/androidMain/desktopMain/iosMain)
engine-patches/  Parches y ajustes del motor
docs/            Logo y documentación
tools/           Scripts de compilación
```

## Licencia

Copyright (C) 2026 Klisee y colaboradores.

Este proyecto se distribuye bajo la **GNU General Public License v2.0, solo esta versión**
(`GPL-2.0-only`), la misma licencia que OpenGMK, del que toma el motor. El texto completo está en
[`LICENSE`](LICENSE).

Los archivos originales de Pokémon Reloaded no forman parte de este repositorio ni se distribuyen
con la app; son obra de F3R Productions y se rigen por sus propios términos.

### Componentes de terceros

Reloaded OpenGMK usa software libre de terceros. Todos los textos de licencia están en la carpeta
[`licenses/`](licenses) y se pueden leer también dentro de la app, en **Ajustes → Acerca de → Avisos
y licencias**.

| Componente | Para qué sirve | Licencia |
| --- | --- | --- |
| [OpenGMK](https://github.com/OpenGMK/OpenGMK) | El motor de Game Maker 8 | GPL-2.0-only |
| [wgpu](https://github.com/gfx-rs/wgpu) y naga | Gráficos modernos (Vulkan, Metal, DirectX) y traducción de shaders | MIT OR Apache-2.0 |
| [ash](https://github.com/ash-rs/ash) | Enlace de Rust con Vulkan | MIT OR Apache-2.0 |
| [glow](https://github.com/grovesNL/glow) | Acceso a OpenGL y OpenGL ES | MIT OR Apache-2.0 OR Zlib |
| [imgui-rs](https://github.com/imgui-rs/imgui-rs) | Interfaz de depuración | MIT OR Apache-2.0 |
| ramen | Ventanas multiplataforma | Zlib |
| [rustysynth](https://github.com/sinshu/rustysynth) | Sintetizador MIDI con SoundFont | MIT |
| [libsoundio](https://github.com/andrewrk/libsoundio) | Salida de audio en escritorio | MIT |
| [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform), AndroidX, Kotlin y kotlinx | La interfaz y la base del launcher | Apache-2.0 |
| [Coil](https://github.com/coil-kt/coil) | Carga de imágenes | Apache-2.0 |
| [Backdrop](https://github.com/Kyant0/AndroidLiquidGlass) (Kyant0) | El efecto de cristal de Liquid Glass | Apache-2.0 |
| [FileKit](https://github.com/vinceglb/FileKit) | Selector de archivos | MIT |
| [Pixelify Sans](https://github.com/eifetx/Pixelify-Sans) | Fuente de pixel art de PixelReloaded | SIL OFL 1.1 |
| [Google Sans Flex](https://github.com/googlefonts/googlesans-flex) | Fuente de la app | SIL OFL 1.1 |
| [Inter](https://github.com/rsms/inter) | Fuente de los titulares | SIL OFL 1.1 |
| [Pixelarticons](https://github.com/halfmage/pixelarticons) | Iconos de pixel art del tema Pixel | MIT |
| [Xbox One vector gamepad](https://opengameart.org/content/8th-gen-console-vector-gamepad-collection) (TheHoodieGuy02) | El mando dibujado de la pantalla Controles | CC0 1.0 |
| [Material Icons](https://github.com/google/material-design-icons) | Iconos de la interfaz | Apache-2.0 |

El motor lleva además **212 paquetes de Rust** (MIT, Apache-2.0, Zlib, ISC, BSD y similares). Los avisos
de derechos de autor y el texto de licencia de cada uno, tal como los distribuye su autor, están en
[`licenses/rust-dependencies.txt`](licenses/rust-dependencies.txt).

## Créditos

- **Pokémon Reloaded**, obra de **F3R Productions**: [el blog del juego](https://pokemon-reloaded.blogspot.com/)
- **OpenGMK**, la reimplementación del motor: [github.com/OpenGMK/OpenGMK](https://github.com/OpenGMK/OpenGMK)
- **LixarXDX**, por el rediseño de los controles táctiles y los controles clásicos.
- **Google Sans Flex** y **Pixelify Sans**, las tipografías de la app, e **Inter** para los titulares.
- **Pixelarticons**, de Gerrit Halfmann, los iconos de pixel art del tema Pixel.

Pokémon es una marca de Nintendo, Game Freak y Creatures. Este proyecto no está afiliado ni
respaldado por ellos.
