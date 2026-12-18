# Descarga Multimedia para Android

**[Descargar el APK](https://github.com/davidmotog/descarga-multimedia-android/releases/latest/download/DescargaMultimedia.apk)** · [SHA-256](https://github.com/davidmotog/descarga-multimedia-android/releases/latest/download/SHA256SUMS.txt) · [Notas de publicación](https://github.com/davidmotog/descarga-multimedia-android/releases/latest)

Versión 1.2026.12.18 para Android 10 o superior. APK universal para arm64-v8a, armeabi-v7a y x86_64. El proyecto de Windows se mantiene separado.

## Instalación

Descarga y abre DescargaMultimedia.apk desde el móvil. Comprueba el origen del archivo y confirma la instalación en Android. Si tienes la compilación de prueba 1.2026.12.17, guarda antes tus datos y desinstálala para instalar esta versión. La firma de publicación es distinta de la de depuración.

## Uso

1. Abre Descarga Multimedia y pega un enlace HTTP o HTTPS. También puedes compartir texto desde el navegador u otra aplicación y elegir Descarga Multimedia.
2. Elige Audio (MP3) o Vídeo (MP4) y pulsa Descargar. Solo se procesa un enlace cada vez. Utiliza contenido propio o que tengas permiso para guardar.
3. Puedes permitir las notificaciones para seguir el progreso en segundo plano. La primera descarga prepara las herramientas y requiere espacio libre para los archivos temporales.
4. Abre el resultado desde la aplicación o desde Descargas / Descarga Multimedia. El programa utiliza MediaStore y no pide acceso general a tus archivos.

La disponibilidad depende de cada sitio. Esta versión no incluye inicio de sesión, actualización automática, selector de carpeta ni descarga de listas completas.

## Compilación

Instala un JDK 17 o 22, Android SDK Platform 35, Build Tools 35.0.0 y Platform Tools. Configura ANDROID_HOME y JAVA_HOME. Desde Windows PowerShell ejecuta:

    .\gradlew.bat testReleaseUnitTest lintRelease assembleRelease

El APK sin firmar se genera en app/build/outputs/apk/release. Para instalar una copia propia puedes firmarla con apksigner y tu propia clave o compilar una variante de prueba con assembleDebug. La primera compilación descarga dependencias y verifica el SHA-256 de yt-dlp 2026.12.12. Se requiere conexión a Internet.

## Licencias

El código propio se ofrece bajo [MIT](LICENSE). El APK combinado se distribuye bajo [GPLv3](COPYING). Consulta las [fuentes, licencias y recetas de compilación](TERCEROS.md).
