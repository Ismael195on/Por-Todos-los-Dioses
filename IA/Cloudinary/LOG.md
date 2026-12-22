# LOG.md — App KMP Cloudinary (Android + Desktop)

Guía paso a paso (apuntes DAM) para entender cómo se ha montado el proyecto.

## 1. Objetivo

Crear una app Kotlin Multiplatform (KMP) con Compose Multiplatform que:
- **Android**: seleccione imagen desde **galería** o **cámara**, la muestre y la **suba a Cloudinary**. También puede cargar una **URL de ejemplo** de Cloudinary.
- **Desktop (JVM)**: seleccione una imagen del sistema de archivos, la muestre y la **suba a Cloudinary**. También puede cargar una **URL de ejemplo** de Cloudinary.

No se usa Glide (Glide es solo Android). Se usa **Coil 3** (multiplataforma) para mostrar imágenes.

---

## 2. Estructura del proyecto (MVVM + KMP)

```
Cloudinary_KMP/
├── shared/                  # Código compartido (KMP)
│   └── src/
│       ├── commonMain/      # Código común Android + Desktop
│       │   └── kotlin/com/example/cloudinary_kmp/
│       │       ├── App.kt                 # UI Compose común
│       │       ├── ImageViewModel.kt      # ViewModel compartido (estado + lógica)
│       │       ├── CloudinaryUploader.kt  # Subida HTTP a Cloudinary
│       │       ├── CloudinaryConfig.kt    # Configuración (cloud/preset/url)
│       │       ├── HttpClientFactory.kt   # expect: crea HttpClient por plataforma
│       │       └── Platform.kt
│       ├── androidMain/     # Implementaciones Android (actual)
│       │   └── HttpClientFactory.android.kt  # actual: OkHttp engine
│       └── jvmMain/         # Implementaciones Desktop (actual)
│           └── HttpClientFactory.jvm.kt      # actual: CIO engine
├── androidApp/              # Entry point Android
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── kotlin/.../MainActivity.kt   # Permisos, cámara, galería y llamada a App()
├── desktopApp/              # Entry point Desktop
│   └── src/main/kotlin/.../main.kt      # FileDialog y llamada a App()
└── LOG.md
```

### Idea MVVM
- **Model/Servicio**: `CloudinaryUploader` (habla con la API de Cloudinary).
- **ViewModel**: `ImageViewModel` (estado con `StateFlow`, acciones: seleccionar, cargar URL, subir).
- **View**: `App()` en Compose (observa estado con `collectAsState()`).

El ViewModel es **el mismo** para ambas plataformas (está en `commonMain`). Las diferencias de plataforma se resuelven con `expect/actual` (cliente HTTP) y con el código de cada entry point (cámara/galería/selector de archivos).

---

## 3. Configuración de Cloudinary

Archivo: `shared/src/commonMain/kotlin/com/example/cloudinary_kmp/CloudinaryConfig.kt`

```kotlin
object CloudinaryConfig {
    const val CLOUD_NAME = "dtwtm70cj"             // <-- tu cloud name
    const val UPLOAD_PRESET = "android_compose"      // <-- tu upload preset UNSIGNED
    const val FOLDER = "app/perfiles"                // carpeta destino (vacío = raíz)
    const val SAMPLE_IMAGE_URL = "https://res.cloudinary.com/..."

    val uploadUrl: String
        get() = "https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload"
}
```

### Qué hay que crear en Cloudinary
1. Cuenta en https://cloudinary.com.
2. En el Dashboard copiar el **Cloud name**.
3. En *Settings > Upload > Upload presets* crear un preset **Unsigned** (para poder subir sin firmar desde cliente).
4. Poner esos valores en `CloudinaryConfig.kt`.

> Nota: un preset *unsigned* permite subir desde apps cliente sin exponer API secret. Para producción se recomienda firma en backend.

---

## 4. Dependencias y dónde se cargan

### 4.1 `gradle/libs.versions.toml` (versiones centralizadas)
Se añaden:
- `ktor = "3.1.3"` (cliente HTTP multiplataforma)
- `coil = "3.3.0"` (carga de imágenes multiplataforma para Compose)
- `kotlinx-serialization` plugin (para leer JSON de respuesta de Cloudinary)

Librerías:
- `ktor-client-core`, `ktor-client-content-negotiation`, `ktor-serialization-kotlinx-json`
- `ktor-client-okhttp` (motor Android)
- `ktor-client-cio` (motor Desktop/JVM)
- `coil-compose`, `coil-network-ktor` (Coil 3 + integración con Ktor 3)
- `kotlinx-coroutines-core/android/swing`

### 4.2 `shared/build.gradle.kts` (módulo compartido) — **AQUÍ va lo común**
Plugins: `kotlinMultiplatform`, `androidMultiplatformLibrary`, `composeMultiplatform`, `composeCompiler`, `kotlinSerialization`.

- `commonMain.dependencies`: Compose, lifecycle-viewmodel/runtime, coroutines-core, **Ktor core + content negotiation + json**, **Coil compose + coil-network-ktor**.
- `androidMain.dependencies`: `ktor-client-okhttp`, coroutines-android, tooling compose.
- `jvmMain.dependencies`: `ktor-client-cio`, coroutines-swing, `compose.desktop.currentOs`.

### 4.3 `androidApp/build.gradle.kts` (solo Android)
- Depende de `:shared`.
- Añade `activity-compose`, lifecycle (para `viewModels()`), tooling.

### 4.4 `desktopApp/build.gradle.kts` (solo Desktop)
- Depende de `:shared`.
- Compose desktop + coroutines-swing.

**Regla práctica:** si la librería sirve para las dos plataformas, va en `commonMain`. Si es específica, va en `androidMain`/`jvmMain` o en el módulo de app.

---

## 5. Código común (shared/commonMain)

### 5.1 `CloudinaryUploader.kt` — subida a Cloudinary
Usa Ktor `HttpClient` para hacer un `POST multipart/form-data` al endpoint:
`https://api.cloudinary.com/v1_1/<CLOUD_NAME>/image/upload`

Campos del formulario:
- `upload_preset`: preset unsigned.
- `file`: bytes de la imagen (`filename="upload.jpg"`).

Respuesta JSON: se parsea y se devuelve `secure_url`.

```kotlin
val response = client.submitFormWithBinaryData(
    url = CloudinaryConfig.uploadUrl,
    formData = formData {
        append("upload_preset", CloudinaryConfig.UPLOAD_PRESET)
        append("file", imageBytes, Headers.build {
            append(HttpHeaders.ContentType, "image/jpeg")
            append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
        })
    }
)
```

### 5.2 `HttpClientFactory.kt` (expect/actual)
- `commonMain`: `expect fun createHttpClient(): HttpClient`
- `androidMain`: `HttpClient(OkHttp)`
- `jvmMain`: `HttpClient(CIO)`

Así el código común no depende del motor HTTP concreto.

### 5.3 `ImageViewModel.kt` — estado compartido
Estado expuesto con `StateFlow` (patrón del ejemplo, con `collectAsState()` en la UI):
- `selectedImageBytes`: bytes de imagen local seleccionada.
- `remoteImageUrl`: URL de imagen en Cloudinary.
- `isUploading`: booleano de carga.
- `statusMessage`: mensaje para la UI.

Acciones:
- `onImageSelected(bytes)`: guarda bytes locales.
- `uploadSelectedImage()`: sube a Cloudinary con corrutina (`viewModelScope.launch`).
- `loadSampleCloudinaryUrl()`: carga la URL hardcodeada de ejemplo.

### 5.4 `App.kt` — UI común
Composable `App(...)` que recibe:
- `viewModel`
- `onPickFromGallery: () -> Unit`
- `onPickFromCamera: (() -> Unit)? = null` (solo Android)

Muestra la imagen con `AsyncImage` de Coil 3:
- si hay bytes locales -> `model = selectedImageBytes`
- si hay URL remota -> `model = remoteImageUrl`

Botones: galería/archivo, cámara (si aplica), subir a Cloudinary, cargar URL de ejemplo.

---

## 6. Código específico Android

Archivo: `androidApp/src/main/kotlin/com/example/cloudinary_kmp/MainActivity.kt`

- Crea el VM con `by viewModels()`.
- **Galería**: `ActivityResultContracts.GetContent()` -> lee bytes con `contentResolver.openInputStream`.
- **Cámara**: `ActivityResultContracts.TakePicturePreview()` -> recibe `Bitmap` (miniatura) y lo convierte a JPEG bytes.
- **Permiso cámara**: se comprueba `Manifest.permission.CAMERA`; si no está concedido se pide con `RequestPermission`.
- Pasa los callbacks a `App(...)`.

### Manifest (`androidApp/src/main/AndroidManifest.xml`)
Permisos necesarios:
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-feature android:name="android.hardware.camera" android:required="false" />
```

- `INTERNET`: necesario para subir/descargar de Cloudinary.
- `CAMERA`: para abrir la cámara.
- `uses-feature camera required=false`: la app se puede instalar en dispositivos sin cámara.

> La galería con `GetContent()` (Photo Picker / SAF) no requiere permiso de almacenamiento en Android moderno.

---

## 7. Código específico Desktop

Archivo: `desktopApp/src/main/kotlin/com/example/cloudinary_kmp/main.kt`

- Crea `ImageViewModel` con `remember { ImageViewModel() }`.
- Abre selector de archivos con `java.awt.FileDialog` (filtro jpg/png/webp/gif).
- Lee bytes con `file.readBytes()` y llama a `viewModel.onImageSelected(bytes)`.
- No hay cámara (`onPickFromCamera = null`).

---

## 8. Flujo de subida (resumen)

1. Usuario selecciona imagen (galería/cámara/archivo) -> la UI obtiene `ByteArray`.
2. `viewModel.onImageSelected(bytes)` actualiza el estado.
3. `App` muestra la imagen local con Coil (`AsyncImage(model = bytes)`).
4. Usuario pulsa "Subir a Cloudinary" -> `viewModel.uploadSelectedImage()`.
5. `CloudinaryUploader` hace POST multipart a Cloudinary.
6. Cloudinary responde con `secure_url`.
7. El VM guarda la URL y la UI la muestra con Coil (`AsyncImage(model = url)`).

---

## 9. Comandos útiles

```bash
# Compilar Android
./gradlew :androidApp:assembleDebug

# Ejecutar Desktop
./gradlew :desktopApp:run

# Tests (los de plantilla pueden necesitar ajuste)
./gradlew :shared:jvmTest
```

---

## 10. Problemas habituales / notas

- **401/400 al subir**: `CLOUD_NAME` o `UPLOAD_PRESET` incorrecto, o el preset no es *unsigned*.
- **No carga URL**: revisar permiso `INTERNET` en Manifest y que la URL sea HTTPS válida.
- **Cámara en Android**: `TakePicturePreview()` devuelve miniatura (baja resolución). Para foto a resolución completa habría que usar `TakePicture` + `FileProvider` (más configuración).
- **Desktop**: `FileDialog` es AWT; funciona bien en JVM. Se filtran extensiones de imagen habituales.
- **Coil 3**: usa `coil3.compose.AsyncImage` y necesita `coil-network-ktor` para descargar URLs remotas.
- **MVVM**: la UI no llama a Ktor directamente; solo llama a funciones del ViewModel y observa `StateFlow`.
