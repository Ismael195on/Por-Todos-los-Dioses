# Prompt de partida (enunciado)

## Rol
Actúa como desarrollador/a de aplicaciones Kotlin Multiplatform.

## Tarea
Desarrolla una aplicación **KMP** para **Android** (Jetpack Compose) y **Desktop (JVM)** sobre el proyecto actual, reutilizando la estructura existente y reescribiendo el código que sea necesario.

## Documentación de referencia
- `INSTRUCTIONS.md`: requisitos y criterios de entrega.
- `SKILLS.md`: guía técnica, arquitectura MVVM y decisiones de implementación.

## Funcionalidad solicitada

### Android
- Aplicación basada en la referencia de `SKILLS.md`, pero **sin Glide**.
- Debe ser posible seleccionar una imagen desde la **galería** y desde la **cámara**, y mostrarla en el control de imagen.
- Un botón debe subir la imagen seleccionada a **Cloudinary**.
- Debe existir un botón para cargar en el control de imagen una URL de ejemplo de Cloudinary (la URL puede quedar hardcodeada en configuración).

### Desktop
- Funcionamiento equivalente al de Android, adaptado a escritorio.
- Debe mostrarse una imagen en el área central.
- Debe ser posible cargar una imagen del sistema de archivos local y subirla a Cloudinary mediante un botón.
- Debe existir un botón para cargar una URL de ejemplo de Cloudinary (hardcodeada) en el control de imagen.

## Consideraciones
- Mantener un enfoque **MVVM** y compartir la lógica/estado en el ViewModel común cuando sea viable.
- Separar claramente el código común y el específico de cada plataforma.
- Registrar en `LOG.md` todos los pasos importantes, a modo de apuntes para alumnado de 2º DAM (configuración, dependencias, código común/específico, permisos y flujo de subida/visualización en Cloudinary).
