# Fuentes y licencias · Descarga Multimedia Android 1.2026.12.18

El código propio de davidmotog se ofrece con licencia MIT. El APK combinado se distribuye bajo GPLv3, sin garantía. Cada dependencia conserva sus derechos y avisos. Estos textos se incluyen en assets/licencias dentro del APK.

## Código y compilación

- [Código de esta versión](https://github.com/davidmotog/descarga-multimedia-android/tree/v1.2026.12.18) y [paquete de fuentes de terceros](https://github.com/davidmotog/descarga-multimedia-android/releases/download/v1.2026.12.18/Fuentes-terceros.zip). El paquete contiene las fuentes de los tres módulos Android, código de los motores y recetas y parches de Termux. Se extrae cada archivo por separado.
- [youtubedl-android 0.18.1](https://github.com/yausername/youtubedl-android/tree/0.18.1), GPLv3. Gradle resuelve los AAR originales de library, common y ffmpeg desde Maven Central. Sus fuentes están en los archivos *-sources.jar. El proyecto sustituye el recurso raw/ytdlp del AAR al compilar. No modifica sus bibliotecas nativas.
- [yt-dlp 2026.12.12](https://github.com/yt-dlp/yt-dlp/tree/2026.12.12). El recurso procede del ejecutable multiplataforma publicado por el proyecto. El archivo app/build.gradle fija su URL y SHA-256.
- [FFmpeg 7.1.1](https://ffmpeg.org/releases/ffmpeg-7.1.1.tar.xz) y [preparación para Android](https://github.com/yausername/youtubedl-android/blob/0.18.1/BUILD_FFMPEG.md). [Cambio del proveedor](https://github.com/yausername/youtubedl-android/commit/f2280ae7d8bc8d59590c8727a89f047983867c10).
- [Python 3.12.11](https://www.python.org/ftp/python/3.12.11/Python-3.12.11.tar.xz) y [preparación para Android](https://github.com/yausername/youtubedl-android/blob/0.18.1/BUILD_PYTHON.md). [Cambio del proveedor](https://github.com/yausername/youtubedl-android/commit/ed17169174832cbdd3839f7f5d5b35c9cc72e85f).
- [QuickJS 2025-04-26](https://bellard.org/quickjs/quickjs-2025-04-26.tar.xz), MIT. [Integración del proveedor](https://github.com/yausername/youtubedl-android/commit/4e2bb8b4dbe15d13f57cf37c72e155b9f359d3fb).
- [Termux Packages](https://github.com/termux/termux-packages/tree/8ddd9a7fc8e06330545487d81bb7591cb40f1aa6/packages). Se incluye una instantánea del 27 de septiembre de 2025 con las tres versiones anteriores. Para cada biblioteca adicional, consulta packages/<nombre>/build.sh, donde se indican las fuentes, sumas, licencias y dependencias, junto con los parches de ese directorio. La instantánea es una referencia de compilación. El proveedor no indica la revisión exacta usada para todos sus binarios.
- AndroidX, Kotlin, Jackson y Apache Commons IO son dependencias transitivas. Para ver las versiones resueltas ejecuta `./gradlew :app:dependencies --configuration releaseRuntimeClasspath`.

Para generar tu propia variante usa las instrucciones del README y firma con tu propia clave. La clave de publicación de davidmotog no forma parte del código fuente.
