1 - ISMAEL

## Objetivo
Implementar la funcionalidad descrita en `AGENTS.md`: app Kotlin Multiplatform (Android + Desktop/JVM) para gestionar películas en Cloud Firestore, compartiendo modelo, repositorio, ViewModel y UI Compose.

## Estructura inicial encontrada
- Proyecto KMP existente (`TodosLosDioses`) con módulos `androidApp`, `desktopApp`, `shared`.
- Plantilla por defecto: `App.kt` con contador "Click me", `Greeting/Platform` de ejemplo.
- `google-services.json` presente en la raíz del proyecto (no en `androidApp/`).
- No existía implementación de Firestore ni modelo `Movie`.

## Versiones y configuración
- Kotlin: `2.5.0` (definido en `gradle/libs.versions.toml`).
- Gradle: `9.9.3` (wrapper).
- AGP: `9.3.1`.
- Compose Multiplatform: `1.13.0` / Material3 `1.13.0`.
- Android compileSdk: `37` (minor 1), minSdk `28`, targetSdk `37`.
- GitLive Firebase SDK: `2.1.0` (`firebase-app`, `firebase-firestore`).
- Firebase Android BoM: `33.2.0`.
- Google Services plugin: `4.4.2`.
- Kotlinx Serialization JSON: `1.7.3`.

### Decisión de versiones (GitLive/BOM)
- Se eligió GitLive `2.1.0` por ser la versión alineada con los gotchas del proyecto/skill.
- Se usó Firebase BoM `33.2.0` (no `35.2.0`) por la incompatibilidad conocida documentada en `AGENTS.md`/`SKILL.md` entre GitLive 2.1.0 y BoM 35.2.0 (artefactos KTX no resolubles con esa combinación).
- Se mantuvieron las versiones existentes del proyecto (Kotlin/AGP/Compose/Gradle) para evitar cambios especulativos.

## Dependencias y archivos de build modificados
- `gradle/libs.versions.toml`: añadidas versiones/librerías/plugins para GitLive (`firebase-app`, `firebase-firestore`), Firebase BoM, `google-services`, `kotlinx-serialization-json` y plugin `kotlinSerialization`.
- `build.gradle.kts` (raíz): añadidos `googleServices` y `kotlinSerialization` con `apply false`.
- `shared/build.gradle.kts`: añadido plugin `kotlinSerialization`; añadidas dependencias comunes `kotlinx-serialization-json`, `gitlive-firebase-app`, `gitlive-firebase-firestore`; añadido `platform(firebase-bom)` en `androidMain`; JVM target del target `jvm()` configurado a 17.
- `androidApp/build.gradle.kts`: aplicado plugin `com.google.gms.google-services`; JVM target/Java compatibility subidos a 17.
- `desktopApp/build.gradle.kts`: configurado `jvmTarget` 17 y `java` source/target compatibility 17.

### Motivo del cambio a JVM 17
- La compilación Android falló inicialmente por bytecode de dependencias GitLive/Firebase compilado con target 17 (`Cannot inline bytecode built with JVM target 17...`).
- Se alineó Android/Desktop/shared-jvm a Java/Kotlin 17 (gotcha documentado en `SKILL.md`).

## Firebase / configuración de plataforma
- `google-services.json` copiado desde la raíz a `androidApp/google-services.json` (el plugin Google Services se aplica en el módulo app Android). Se mantuvo también el original en raíz.
- Verificación del JSON: `project_id=aaaahh-7a45d`, `package_name=com.example.todoslosdioses`, coincide con `applicationId` de `androidApp`.
- `androidApp/src/main/AndroidManifest.xml`: añadido permiso `android.permission.INTERNET`.

## Código compartido creado (commonMain)
- `shared/src/commonMain/kotlin/com/example/todoslosdioses/model/Movie.kt`
  - Modelo `@Serializable Movie(id, titulo, anio, director, tipoPelicula)`.
- `shared/src/commonMain/kotlin/com/example/todoslosdioses/data/MovieRepository.kt`
  - Contrato: `observeMovies(): Flow<List<Movie>>` y `addMovie(movie): Result<Movie>`.
- `shared/src/commonMain/kotlin/com/example/todoslosdioses/data/FirestoreMovieRepository.kt`
  - Implementación Firestore (GitLive) sobre colección `peliculas`.
  - Alta: crea documento con `MovieDocument` serializable (sin duplicar `id` dentro del documento), devuelve `Movie` con `id` generado por Firestore.
  - Lectura: mapea snapshots a `Movie` con lectura explícita por campo.
  - Validación defensiva de datos: lanza error claro si falta campo o tipo inválido (no convierte silenciosamente a `""`/`0`).
  - Lectura numérica de `anio` tolerante a formatos serializables concretos (`Long/Int/Double/String numérica`) sin usar `get<Number>()`; escritura como `Int`.
  - Errores de snapshot/operación no se ocultan (no se transforman en lista vacía); `CancellationException` se relanza.
- `shared/src/commonMain/kotlin/com/example/todoslosdioses/viewmodel/MovieViewModel.kt`
  - `StateFlow` separados (sin UIState): lista, loading, error, campos de formulario, errores por campo, guardado y mensaje.
  - Validación compartida: título/director/tipo no vacíos; año entero en rango razonable `1888..2100` (criterio documentado: desde primeros filmes hasta margen futuro amplio).
  - Prevención de doble guardado (`isSaving` guard).
  - Mapeo de errores a mensajes comprensibles (permiso/red/configuración/datos).
  - `retry()` para reintentar observación tras error.
- `shared/src/commonMain/kotlin/com/example/todoslosdioses/ui/MoviesScreen.kt`
  - UI Compose Material 3 común (Android/Desktop): formulario, validación visible por campo, botón guardar, indicador de guardado, listado, estados de carga/vacío/error con reintento.
- `shared/src/commonMain/kotlin/com/example/todoslosdioses/data/FirebaseInit.kt`
  - `expect fun initFirebase()`.
- `shared/src/commonMain/kotlin/com/example/todoslosdioses/App.kt`
  - Reemplazada plantilla por `MaterialTheme { MoviesScreen() }`.

## Código específico por plataforma
- `shared/src/androidMain/kotlin/com/example/todoslosdioses/data/FirebaseInit.android.kt`
  - `actual fun initFirebase()` usando `Firebase.initialize(context)` (GitLive) con `AndroidContextHolder`.
- `shared/src/jvmMain/kotlin/com/example/todoslosdioses/data/FirebaseInit.jvm.kt`
  - `actual fun initFirebase()` para Desktop/JVM (GitLive 2.x + Firebase Java SDK):
    - inicializa `FirebasePlatform.initializeFirebasePlatform(...)` (storage/log en memoria),
    - inicializa `Firebase.initialize(Application(), FirebaseOptions(...))` con opciones del proyecto.
  - No se usa `google-services.json` en runtime de Desktop.
- `androidApp/src/main/kotlin/com/example/todoslosdioses/MainActivity.kt`
  - Asigna `AndroidContextHolder.appContext` e inicializa Firebase antes de `setContent`.
- `desktopApp/src/main/kotlin/com/example/todoslosdioses/main.kt`
  - Inicializa Firebase antes de crear la ventana/Compose.

## Decisiones de arquitectura
- Se mantuvo la estructura existente del proyecto y se añadió separación por capas en `shared/commonMain`: `model`, `data`, `viewmodel`, `ui`.
- La UI no accede a Firestore directamente; usa `MovieViewModel` -> `MovieRepository` -> `FirestoreMovieRepository`.
- Se usó `expect/actual` solo para inicialización Firebase (diferencia real de plataforma).
- `MovieViewModel` expone estados con `StateFlow` (sin `UiState` data class), siguiendo el patrón indicado.
- Colección Firestore única: `peliculas`.

## Comandos ejecutados y resultado
- `.\gradlew.bat :shared:compileKotlinJvm` (primera ejecución): **FALLÓ** por BOM en `gradle/libs.versions.toml` tras escritura con PowerShell UTF8.
- Corrección aplicada: eliminación de BOM UTF-8 en `.toml/.kt/.kts/.xml`.
- `.\gradlew.bat :shared:compileKotlinJvm` (reintento): **FALLÓ** por referencia no resuelta `retry` en `MoviesScreen.kt` (parche de ViewModel no aplicado por CRLF).
- Corrección aplicada: reescritura de `MovieViewModel.kt` con `retry()`, cancelación de job de observación y protección ante `CancellationException`.
- `.\gradlew.bat :shared:compileKotlinJvm`: **OK** (`BUILD SUCCESSFUL`).
- `.\gradlew.bat :androidApp:assembleDebug`: **FALLÓ** por incompatibilidad JVM target 11 vs bytecode 17 de dependencias GitLive/Firebase.
- Corrección aplicada: subir a JVM 17 en `shared` android target y `androidApp` (Kotlin + Java compileOptions).
- `.\gradlew.bat :androidApp:assembleDebug`: **OK** (`BUILD SUCCESSFUL`).
- `.\gradlew.bat :desktopApp:build`: **FALLÓ** por inconsistencia Java 21 / Kotlin 17 en `desktopApp`.
- Corrección aplicada: `sourceCompatibility/targetCompatibility` Java 17 en `desktopApp`.
- `.\gradlew.bat :desktopApp:build`: **OK** (`BUILD SUCCESSFUL`).

## Pruebas realizadas / estado de verificación
- **Compilado**: `shared` JVM, `androidApp` (assembleDebug) y `desktopApp` (build).
- **No ejecutado en emulador/dispositivo**: no se lanzó Android en runtime en esta sesión.
- **No ejecutado en runtime Desktop**: no se abrió la app Desktop en esta sesión.
- **No probado contra Firestore real**: no se realizó alta/lectura real contra el proyecto Firebase desde ejecución de apps.
- **Pendiente de verificación manual** (requerida por AGENTS para dar por terminada la conexión):
  - Arranque real Android y Desktop.
  - Inicialización Firebase real en ambas plataformas.
  - Alta de película desde Android y visualización en Firestore.
  - Alta de película desde Desktop y visualización en Android.
  - Comprobación de tipos/campos/ID en documentos.
  - Prueba de error por red/permisos y visualización del mensaje en UI.

## Limitaciones / riesgos conocidos
- La inicialización Desktop usa el patrón GitLive 2.1.0 + Firebase Java SDK (`FirebasePlatform` + `android.app.Application` stub). Es coherente con el gotcha del proyecto, pero depende de la compatibilidad de esa API en la versión 2.1.0 usada.
- No se añadió edición/eliminación (fuera del alcance mínimo solicitado: registrar y listar). El repositorio queda simple para extender.
- Las reglas de Firestore del proyecto no se validaron desde aquí; si están restringidas, la UI mostrará error de permisos/conexión según el caso.
- No se ejecutaron pruebas automatizadas nuevas; solo compilaciones de módulos.

## Archivos tocados (resumen)
- Modificados: `gradle/libs.versions.toml`, `build.gradle.kts`, `shared/build.gradle.kts`, `androidApp/build.gradle.kts`, `desktopApp/build.gradle.kts`, `androidApp/src/main/AndroidManifest.xml`, `androidApp/src/main/kotlin/com/example/todoslosdioses/MainActivity.kt`, `desktopApp/src/main/kotlin/com/example/todoslosdioses/main.kt`, `shared/src/commonMain/kotlin/com/example/todoslosdioses/App.kt`.
- Creados: `androidApp/google-services.json` (copia), `shared/src/commonMain/kotlin/com/example/todoslosdioses/model/Movie.kt`, `shared/src/commonMain/kotlin/com/example/todoslosdioses/data/MovieRepository.kt`, `shared/src/commonMain/kotlin/com/example/todoslosdioses/data/FirestoreMovieRepository.kt`, `shared/src/commonMain/kotlin/com/example/todoslosdioses/data/FirebaseInit.kt`, `shared/src/commonMain/kotlin/com/example/todoslosdioses/viewmodel/MovieViewModel.kt`, `shared/src/commonMain/kotlin/com/example/todoslosdioses/ui/MoviesScreen.kt`, `shared/src/androidMain/kotlin/com/example/todoslosdioses/data/FirebaseInit.android.kt`, `shared/src/jvmMain/kotlin/com/example/todoslosdioses/data/FirebaseInit.jvm.kt`, `LOG.md`.
