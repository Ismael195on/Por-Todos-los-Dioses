# Skills / Guía técnica del proyecto

## 1. Contexto de referencia
Se parte de un ejemplo Android que cargaba imágenes con Glide y consumía una URL de Cloudinary. En este proyecto se debe **adaptar la idea a Kotlin Multiplatform**, manteniendo la funcionalidad equivalente pero **sin usar Glide**.

## 2. Funcionalidad esperada

### Android
- Cargar y mostrar imágenes desde dos orígenes locales: **galería** y **cámara**.
- Subir la imagen seleccionada a Cloudinary.
- Mostrar una imagen remota de Cloudinary a partir de una URL de ejemplo (hardcodeada, fácilmente sustituible).

### Desktop (JVM)
- Cargar una imagen desde el **sistema de archivos**.
- Subir la imagen seleccionada a Cloudinary.
- Mostrar una imagen remota de Cloudinary a partir de una URL de ejemplo (hardcodeada).

## 3. Arquitectura y estilo
- Patrón **MVVM**.
- El **mismo ViewModel** (lógica/estado) se comparte entre plataformas; la vista observa estado con `collectAsState()` (StateFlow), al estilo del ejemplo de referencia.
- La UI común se implementa con **Compose Multiplatform** en `commonMain`.
- Las diferencias de plataforma se resuelven mediante:
  - `expect/actual` cuando sea necesario (por ejemplo, cliente HTTP por plataforma).
  - Código específico en cada entry point (cámara/galería en Android, selector de archivos en Desktop).

## 4. Decisiones técnicas
- **No usar Glide** (es específico de Android). Para mostrar imágenes usar una librería multiplataforma (p. ej. Coil 3) o el mecanismo adecuado en Compose.
- Subida a Cloudinary mediante HTTP (upload unsigned con `upload_preset`), enviando el archivo como `multipart/form-data`.
- Configuración centralizada (cloud name, upload preset, carpeta y URL de ejemplo) en un objeto de configuración compartido.

## 5. Entregables / documentación
- Código funcional en el proyecto actual (Android + Desktop).
- `LOG.md` con los pasos importantes, a modo de apuntes para alumnado de DAM:
  - estructura del proyecto y qué va en común vs. específico,
  - dependencias y en qué `build.gradle.kts`/source set se declaran,
  - permisos y dónde se configuran,
  - código para subir y recuperar/mostrar imágenes de Cloudinary.

## 6. Referencia (ejemplo base, solo orientativo)
El ejemplo original usaba Android + Glide + `ImageViewModel` con `StateFlow` para cargar una imagen remota. Se aporta como referencia de estilo (MVVM, `collectAsState`, separación UI/estado), no como implementación a copiar literalmente.

```kotlin
// Referencia de estilo (resumen)
val dogImageUrl by imageViewModel.dogImageUrl.collectAsState()
Button(onClick = { imageViewModel.loadDogImage() }) { Text("Generar con Glide") }
```

Dependencias/permisos típicos del ejemplo Android original (orientativos): Compose, Activity Compose, Lifecycle ViewModel Compose y permiso `android.permission.INTERNET` en el `AndroidManifest.xml`. En la versión KMP se añadirán además las dependencias multiplataforma necesarias (HTTP, imagen, serialización) en los source sets correspondientes.
