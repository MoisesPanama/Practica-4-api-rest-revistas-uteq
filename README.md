# Revistas UTEQ

Aplicación Android nativa en Kotlin que muestra las revistas científicas de la
Universidad Técnica Estatal de Quevedo. Obtiene el catálogo desde
`https://revistas.uteq.edu.ec/ws/journals.php` con Volley, presenta las revistas
en un RecyclerView y carga sus portadas con Glide. Toca una revista para abrirla
en el navegador.

## Requisitos

- Android Studio
- JDK 17
- Android SDK 35

Abre el repositorio en Android Studio y ejecuta la configuración Gradle. Para
generar el APK de depuración desde una terminal, ejecuta:

```shell
./gradlew assembleDebug
```

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.