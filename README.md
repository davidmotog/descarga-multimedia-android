# Descarga Multimedia para Android

Versión de prueba 1.2026.12.17 para Android 10 o superior. Las arquitecturas incluidas son arm64-v8a, armeabi-v7a y x86_64. El proyecto de Windows se mantiene separado.

## Obtener el APK de prueba

Puedes compilarlo localmente o crear una bifurcación personal en GitHub con **Fork**. En tu copia, abre **Actions → Comprobar Android → Run workflow** y espera a que termine. Descarga el archivo de la sección **Artifacts** y extrae el APK. El resultado utiliza una clave de depuración temporal. Los APK de distintas compilaciones pueden requerir desinstalar la versión anterior.

Esta publicación ofrece el código fuente. No se distribuye el APK precompilado porque falta identificar las fuentes exactas de todos los binarios nativos incluidos por las dependencias.

## Uso

1. Abre Descarga Multimedia y pega un enlace HTTP o HTTPS. También puedes compartir texto desde el navegador u otra aplicación y elegir Descarga Multimedia.
2. Elige Audio (MP3) o Vídeo (MP4) y pulsa Descargar. Solo se procesa un enlace cada vez. Utiliza contenido propio o que tengas permiso para guardar.
3. Puedes permitir las notificaciones para seguir el progreso en segundo plano. La primera descarga prepara las herramientas y requiere espacio libre para los archivos temporales.
4. Abre el resultado desde la aplicación o desde Descargas / Descarga Multimedia. El programa utiliza MediaStore y no pide acceso general a tus archivos.

La disponibilidad depende de cada sitio. Esta prueba no incluye inicio de sesión, actualización automática, selector de carpeta ni descarga de listas completas.

## Compilación

Instala un JDK 17 o 22, Android SDK Platform 35, Build Tools 35.0.0 y Platform Tools. Configura ANDROID_HOME y JAVA_HOME. Desde Windows PowerShell ejecuta:

    .\gradlew.bat testDebugUnitTest lintDebug assembleDebug

El APK de depuración se genera en app/build/outputs/apk/debug. La primera compilación descarga dependencias y verifica el SHA-256 de yt-dlp 2026.12.12. Se requiere conexión a Internet. Para probar en un móvil, instala el APK de prueba y comprueba la descarga, cancelación, cambio de aplicación y apertura de ambos formatos con contenido autorizado.

## Licencias

El código propio se ofrece bajo MIT (LICENSE). El APK de prueba contiene componentes de terceros, entre ellos [youtubedl-android 0.18.1](https://github.com/yausername/youtubedl-android), [yt-dlp](https://github.com/yt-dlp/yt-dlp), FFmpeg, Python y QuickJS. La biblioteca youtubedl-android usa [GPLv3](COPYING). Consulta su [código 0.18.1](https://github.com/yausername/youtubedl-android/tree/0.18.1), las instrucciones para [FFmpeg](https://github.com/yausername/youtubedl-android/blob/0.18.1/BUILD_FFMPEG.md) y [Python](https://github.com/yausername/youtubedl-android/blob/0.18.1/BUILD_PYTHON.md), y las [fuentes de yt-dlp 2026.12.12](https://github.com/yt-dlp/yt-dlp/tree/2026.12.12). Antes de distribuirlo públicamente hay que preparar la firma de distribución, los avisos y el código fuente correspondiente de las dependencias conforme a sus licencias.
