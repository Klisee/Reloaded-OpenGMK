# Reloaded OpenGMK 1.1.0

## Launcher

- Compatible con Pokémon Reloaded: The Last Beta 1.9.3, incluido el zip de PC.
- Nuevo tema PixelReloaded: morados, fuente Pixelify Sans e iconos de pixel art, junto a Material You y Liquid Glass.
- Interfaz y juego en español, inglés y portugués.
- Ajustes rediseñados, por grupos y submenús: Idioma, Apariencia, Gráficos y Shaders.
- 53 shaders (CRT, Game Boy, VHS, Escala x4...), hasta 2 a la vez, también desde dentro del juego.
- Controles táctiles con dos diseños, Clásico y Transparente (sprite en todos los botones, joystick y cruceta), además de los controles oficiales del juego.
- Controles con mando: el mando se dibuja y se mueve en vivo, se asignan botones tocándolos y el launcher se maneja con la cruceta, A y B.
- Logs rediseñados, con filtros y empezando por lo más reciente.
- Avisos y licencias dentro de la app: wgpu, OpenGMK, tipografías, iconos y las 212 dependencias de Rust.
- Importar el zip del juego funciona en más dispositivos, y se pueden importar los controles de Pokémon Reloaded Android.
- Reloaded Online sale de Reloaded OpenGMK; en su lugar hay una tarjeta al Online de Zibelan.

## Motor

- Vulkan en Android más estable: se corrigen los congelamientos, el movimiento a más de 30 FPS y la pantalla de Ayuda en negro.
- Los shaders también funcionan con Vulkan.
- Abrir el juego ya no pausa la música de otras apps.
- Se elimina por completo el código de Reloaded Online.

## Problemas conocidos

- El Diseño Transparente no se dibuja con Vulkan (los botones responden, pero no se ven). Usa OpenGL en Ajustes → Gráficos o el Diseño Clásico.

## Descargas

| Plataforma | Arquitectura | Archivo |
| --- | --- | --- |
| Android | arm64-v8a | `reloaded-opengmk-1.1.0-android-arm64.apk` |
| Android | armeabi-v7a | `reloaded-opengmk-1.1.0-android-armeabi-v7a.apk` |
| Android | x86_64 | `reloaded-opengmk-1.1.0-android-x86_64.apk` |
| Android | universal | `reloaded-opengmk-1.1.0-android-universal.apk` |
| Linux | x86_64 | `reloaded-opengmk_1.1.0_amd64.deb` |
| Windows | x64 | `reloaded-opengmk-1.1.0-win-x64.msi` |

En Android, usa el APK de la arquitectura de tu teléfono o el universal si no la conoces.
