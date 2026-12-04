# Práctica 4 – Consumo de API RESTful de Revistas Científicas UTEQ en Android con Kotlin

**Estudiante:** Moisés Panamá · mpanamam@uteq.edu.ec  
**Asignatura:** Aplicaciones Móviles – UTEQ 2026  
**Repositorio:** [Practica-4-api-rest-revistas-uteq](https://github.com/MoisesPanama/Practica-4-api-rest-revistas-uteq)

Aplicación Android nativa desarrollada en Kotlin para la **Práctica API REST UTEQ**. El sistema consume los servicios web RESTful públicos de las revistas científicas de la Universidad Técnica Estatal de Quevedo (`https://revistas.uteq.edu.ec/ws/`) mediante **Volley**, renderiza tarjetas dinámicas con **RecyclerView** y **Material 3**, carga portadas con **Glide**, visualiza galeradas HTML de forma restringida en un **WebView** y gestiona la descarga segura de artículos en PDF con **DownloadManager**.

## Objetivo de la práctica

Aplicar los patrones de consumo de servicios web RESTful, modelado de datos JSON y navegación dinámica entre pantallas en Android nativo:

* Centralizar las peticiones HTTP GET asíncronas, limpieza de BOM, políticas de reintento y clasificación de errores de red mediante un cliente singleton (`object Api`).
* Reutilizar una misma vista base (`activity_lista.xml`) y un configurador común (`Pantalla.kt`) con soporte de `WindowInsets` y navegación de retorno.
* Deserializar arreglos y objetos JSON complejos (`authors`, `galeys`) en modelos Kotlin (`Revista`, `Issue`, `Publicacion`).
* Renderizar listas dinámicas mediante adaptadores independientes (`RecyclerView.Adapter`) y tarjetas `MaterialCardView` con identidad institucional UTEQ.
* Validar esquemas `https` y dominio institucional (`revistas.uteq.edu.ec`) antes de abrir contenido en `WebView` o iniciar descargas con `DownloadManager`.

## ¿Qué hace?

1. **Catálogo de Revistas (`RevistasActivity`):** Consulta `journals.php`, muestra las revistas científicas disponibles con su sigla, título, descripción limpia de etiquetas HTML y portada cargada con Glide. Al tocar una tarjeta envía `journal_id` y el nombre de la revista hacia `IssuesActivity`.
2. **Ediciones Publicadas (`IssuesActivity`):** Recibe `journal_id`, consulta `issues.php?j_id={journal_id}` y lista los volúmenes y números publicados con fecha, DOI y portada. Al seleccionar una edición envía `issue_id` y su título hacia `PubsActivity`.
3. **Artículos Científicos (`PubsActivity`):** Recibe `issue_id`, consulta `pubs.php?i_id={issue_id}` y despliega cada artículo con su sección, título, autores concatenados, fecha y DOI. Permite:
   * Tocar la tarjeta para leer el **resumen (`abstract`)** en un `AlertDialog`.
   * Pulsar **PDF** para transformar `/article/view/` en `/article/download/` y descargar el documento mediante `DownloadManager`.
   * Pulsar **HTML** para abrir la galerada web en `HtmlActivity` con JavaScript y acceso a archivos deshabilitados.

## Flujo de navegación y endpoints

```text
RevistasActivity ──► GET /ws/journals.php
        │
        │  Intent: putExtra("journal_id", revista.id)
        ▼
IssuesActivity   ──► GET /ws/issues.php?j_id={journal_id}
        │
        │  Intent: putExtra("issue_id", issue.id)
        ▼
PubsActivity     ──► GET /ws/pubs.php?i_id={issue_id}
        │
        ├── Botón PDF  ──► Enlaces.descargar() ──► DownloadManager (DIRECTORY_DOWNLOADS)
        ├── Botón HTML ──► HtmlActivity        ──► WebView seguro (sin JS / solo UTEQ)
        └── Tap Card   ──► AlertDialog         ──► Resumen del artículo (HtmlCompat)
```

## Funcionalidades

* [x] Cliente RESTful centralizado (`Api.kt`) con `RequestQueue` única, eliminación de BOM UTF-8, `DefaultRetryPolicy` y mensajes de error tipificados.
* [x] Interfaz compartida (`activity_lista.xml` + `Pantalla.kt`) con barra institucional UTEQ (`#17623B`), botón de retorno dinámico, indicador de estado interactivo para recargar y soporte `WindowInsets`.
* [x] Parseo JSON seguro en modelos Kotlin (`Revista.kt`, `Issue.kt`, `Publicacion.kt`) con extracción dinámica de autores y galeradas (`PDF` / `HTML`).
* [x] Carga asíncrona de portadas con **Glide** con imágenes de respaldo (`placeholder` y `error`).
* [x] Visor web aislado (`HtmlActivity.kt`) con `javaScriptEnabled = false`, `allowFileAccess = false` y bloqueo de navegación fuera de `revistas.uteq.edu.ec`.
* [x] Descarga controlada de documentos PDF (`Enlaces.kt`) mediante `DownloadManager` con notificación del sistema al completar.

## Tecnologías

| Tecnología | Uso en el proyecto |
| --- | --- |
| Kotlin | Lenguaje principal de la aplicación y funciones de extensión. |
| Android Studio | Entorno de desarrollo integrado. |
| Volley (`1.2.1`) | Peticiones HTTP GET asíncronas y manejo de cola única. |
| Glide (`4.16.0`) | Carga y caché en memoria de portadas de revistas y ediciones. |
| RecyclerView (`1.4.0`) | Listas dinámicas eficientes con adaptadores independientes. |
| Material Components (`1.14.0`) | Tema `Theme.Material3.Light.NoActionBar`, `MaterialCardView` y `OutlinedButton`. |
| WebView & DownloadManager | Lectura segura de galeradas HTML y descarga de archivos PDF. |
| Android SDK 37 / minSdk 34 | Compilación y compatibilidad nativa Android. |

## Requisitos

* Android Studio instalado.
* JDK 11 configurado en Gradle.
* Emulador o dispositivo físico con conexión a Internet para consultar `https://revistas.uteq.edu.ec/ws/`.

## Estructura del proyecto

```text
AppRevistaUTEQ/
├── app/src/main/
│   ├── java/com/uteq/apprevistauteq/
│   │   ├── Api.kt                   # Cliente singleton Volley y manejo de errores
│   │   ├── Enlaces.kt               # Validación HTTPS/host y descarga con DownloadManager
│   │   ├── HtmlActivity.kt          # Visor WebView seguro sin JavaScript
│   │   ├── Issue.kt                 # Modelo de edición (volumen/número)
│   │   ├── IssueAdapter.kt          # Adaptador RecyclerView para ediciones
│   │   ├── IssuesActivity.kt        # Pantalla de ediciones por revista
│   │   ├── Pantalla.kt              # Configurador común de listas, retorno e insets
│   │   ├── Publicacion.kt           # Modelo de artículo científico y galeradas
│   │   ├── PublicacionAdapter.kt    # Adaptador RecyclerView para artículos (PDF/HTML/Resumen)
│   │   ├── PubsActivity.kt          # Pantalla de artículos por edición
│   │   ├── Revista.kt               # Modelo de revista científica
│   │   ├── RevistaAdapter.kt        # Adaptador RecyclerView para revistas
│   │   └── RevistasActivity.kt      # Pantalla principal (LAUNCHER)
│   ├── res/
│   │   ├── layout/
│   │   │   ├── activity_lista.xml   # Layout compartido para las 3 pantallas de lista
│   │   │   ├── item_revista.xml     # Tarjeta MaterialCardView de revista
│   │   │   ├── item_issue.xml       # Tarjeta MaterialCardView de edición
│   │   │   └── item_pub.xml         # Tarjeta MaterialCardView de artículo científico
│   │   └── values/
│   │       ├── colors.xml
│   │       ├── strings.xml
│   │       └── themes.xml           # Tema institucional Theme.RevistasUTEQ
│   └── AndroidManifest.xml          # Permiso INTERNET y declaración de 4 Activities
├── evidencias/                      # Capturas de ejecución de la aplicación
├── gradle/libs.versions.toml        # Catálogo centralizado de dependencias
├── README.md
└── build.gradle.kts
```

## Cómo ejecutar

1. Clona el repositorio:

   ```bash
   git clone https://github.com/MoisesPanama/Practica-4-api-rest-revistas-uteq.git
   ```

2. Abre la carpeta del proyecto en Android Studio.
3. Espera a que Gradle sincronice las dependencias (`Volley`, `Glide`, `RecyclerView`, `Material 3`).
4. Ejecuta la aplicación en un emulador o dispositivo físico con **Run ▶**.

También puedes compilar el APK de depuración desde la terminal:

```bash
# Windows
.\gradlew.bat assembleDebug

# Linux / macOS
./gradlew assembleDebug
```

## Evidencias

Capturas de ejecución de la aplicación consumiendo en tiempo real los servicios web de las revistas científicas de la UTEQ.

### 1. Catálogo de Revistas Científicas (`RevistasActivity`)

![Catálogo de Revistas Científicas UTEQ](evidencias/01_revistas.png)

### 2. Ediciones Publicadas por Revista (`IssuesActivity`)

![Ediciones Publicadas de la Revista](evidencias/02_ediciones.png)

### 3. Listado de Artículos Científicos (`PubsActivity`)

![Artículos Científicos de la Edición](evidencias/03_articulos.png)

### 4. Visualización del Resumen del Artículo (`AlertDialog`)

![Resumen del Artículo Científico](evidencias/04_resumen_articulo.png)

## Alcance de la práctica

* La aplicación realiza consultas de solo lectura (`GET`) a los endpoints públicos de la UTEQ (`journals.php`, `issues.php`, `pubs.php`).
* Todas las URLs externas de galeradas y descargas pasan por la validación de dominio (`https://revistas.uteq.edu.ec`).

## Verificación

* Compilación limpia verificada con `.\gradlew.bat assembleDebug`.
* Flujo completo de navegación (`Revistas` → `Ediciones` → `Artículos` → `Resumen / HTML / PDF`) probado en ejecución.
