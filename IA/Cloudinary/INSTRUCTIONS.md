# Instrucciones del proyecto

## Objetivo
Desarrollar una aplicación **Kotlin Multiplatform (KMP)** con **Compose Multiplatform** que funcione en **Android** y **Desktop (JVM)**, siguiendo una arquitectura **MVVM**.

## Requisitos funcionales

### Android
- Permitir seleccionar una imagen desde la **galería** y desde la **cámara**.
- Mostrar la imagen seleccionada en un componente `Image`/vista de imagen.
- Subir la imagen seleccionada a **Cloudinary** mediante un botón.
- Permitir cargar una **URL de ejemplo** de Cloudinary (hardcodeada en configuración) para mostrarla en la vista de imagen.

### Desktop
- Permitir seleccionar una imagen desde el **sistema de archivos local**.
- Mostrar la imagen seleccionada en la vista de imagen central.
- Subir la imagen seleccionada a **Cloudinary** mediante un botón.
- Permitir cargar una **URL de ejemplo** de Cloudinary (hardcodeada en configuración) para mostrarla en la vista de imagen.

## Requisitos técnicos
1. Aplicar la arquitectura indicada en `SKILLS.md`: separación por capas (MVVM), ViewModel compartido y código específico por plataforma cuando sea necesario.
2. Reutilizar en `commonMain` toda la lógica y UI que sea común; dejar en `androidMain`/`jvmMain` o en los módulos de app únicamente lo específico de plataforma.
3. Utilizar las credenciales/configuración de Cloudinary indicadas en el proyecto (cloud name, upload preset y carpeta de destino), evitando exponer secretos innecesarios.
4. Documentar el proceso en `LOG.md` con un enfoque didáctico (apuntes para alumnado de DAM): pasos, estructura, dependencias por módulo/source set, permisos, código común/específico y flujo de subida/descarga con Cloudinary.
