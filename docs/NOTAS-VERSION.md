# Reloaded OpenGMK 1.1.0

## Launcher

- Compatible con Pokémon Reloaded: The Last Beta 1.9.3, incluido el zip de PC. Antes de abrir el selector se avisa de qué zip hay que elegir.
- Inicio avisa de que hay una versión nueva (1.9.3) mientras tengas una anterior, en un aviso aparte encima de la tarjeta principal. Hasta que la detecte, el botón de importar dice «Importar y Actualizar».
- Controles táctiles: dos formas de jugar, con vista previa de cada una. Los de Reloaded OpenGMK, de siempre, y los oficiales del juego. Se eligen al terminar la instalación y en Ajustes (solo en móvil).
- La fila de botones de arriba recupera el orden de la versión de Android, con el chat incluido. La G ya no sale por defecto, aunque se puede añadir desde el editor.
- Importar controles de Pokémon Reloaded Android: ya se leen sus paquetes de controles (`manifest.json`) y la migración al actualizar desde esa app ya no se interrumpe si un valor viene raro.
- Importar el zip del juego funciona en más dispositivos: se corrigen los nombres con acentos que fallaban en Android 13 y 14.
- Los mods pasan a llamarse Shaders, con 53 incluidos: CRT, Game Boy, Game Boy Color, Escala x4 (pixel art suavizado), Bilineal, Rejilla LCD, Líneas de escaneo, VHS, Cyberpunk, Semitono, Cámara térmica, Cine negro y muchos más. Se pueden tener hasta 2 activos a la vez (al activar un tercero se apaga el más antiguo) y también se activan desde dentro del juego.
- Portugués: la interfaz y el juego (1.9.3) se pueden ver en portugués. El idioma se elige en Ajustes → Idioma, que ahora es un submenú.
- Ajustes: todos los textos de la interfaz están traducidos al español, inglés y portugués. Ajustes se divide en grupos y submenús (Idioma con banderas, Apariencia, Gráficos) y Shaders se rediseña con categorías y filtros.
- Nuevo tema PixelReloaded: morados de la app oficial, fuente Pixelify Sans, formas redondeadas e iconos de pixel art (Pixelarticons).
- Acerca de: nueva pantalla de avisos y licencias con el texto completo de cada licencia dentro de la app (wgpu, OpenGMK, tipografías, iconos y las 212 dependencias de Rust). El README lleva la misma tabla.
- Controles de Reloaded OpenGMK con dos diseños: Clásico (pixel art de siempre) y Transparente (botones planos y translúcidos, con sprite en todos los botones, joystick circular y cruceta). Misma distribución en los dos; se elige en Ajustes → Controles táctiles.
- Controles con mando: la pantalla Controles dibuja el mando y lo mueve a la vez que el real. Se puede tocar un botón del dibujo para asignarlo, y si un botón ya estaba en otra acción se intercambian.
- El launcher se maneja con mando: la cruceta y el stick mueven el foco, A elige y B vuelve atrás, con un anillo que marca el elemento seleccionado.
- Logs rediseñados: abren en lo más reciente, con nivel por colores, resumen, filtros (Todo, Info+, Avisos, Errores) y botón de copiar.
- Mis partidas: la cabecera y las tarjetas de ranura ya no se deforman en pantallas estrechas ni con ubicaciones largas.
- Abrir el juego ya no pausa la música de otras apps.
- Lo nuevo está traducido al inglés.
- Reloaded Online ya no forma parte de Reloaded OpenGMK. En su lugar hay una tarjeta que lleva al Online de Zibelan: https://reloadedonline.duckdns.org/

## Motor

- Vulkan (wgpu) en Android: se corrige que el juego se congelara tras unos fotogramas, el movimiento a más de 30 FPS y la pantalla de Ayuda en negro.
- Los shaders también funcionan con Vulkan.
- Se elimina por completo el código de Reloaded Online.

## Problemas conocidos

- Diseño Transparente de los controles táctiles con Vulkan: los botones no se dibujan (el joystick y los botones responden, pero no se ven). Con OpenGL funciona. Mientras tanto, usa OpenGL en Ajustes → Gráficos o el Diseño Clásico.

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
