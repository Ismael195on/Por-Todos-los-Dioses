# Por todos los dioses

Aplicación para **Android** y **Desktop** con la que los dioses del Olimpo gestionan a los humanos: les asignan pruebas y, según cómo las resuelvan, cambia su destino. Al morir, ese destino decide si van a los Campos Elíseos o al Tártaro.

Proyecto del **Desafío Olimpo**, 2º de DAM, CIFP Virgen de Gracia (Puertollano), curso 2026/2027.

## Funcionalidades

**Todos los usuarios**
- Registro e inicio de sesión
- Foto de perfil y cambio de contraseña

**Humanos**
- Aviso de pruebas pendientes al entrar
- Resolución de pruebas puntuales y oráculos de respuesta libre, valoración y elección
- Consulta de su destino y sus características
- Resumen de su vida si han muerto

**Dioses**
- Creación de pruebas y asignación a sus humanos protegidos
- Consulta de sus protegidos y de los humanos fallecidos, ordenados por fecha
- Cambio de sus características y del destino mínimo para ir a los Campos Elíseos
- Hades puede matar humanos, a mano o al azar

## Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Kotlin Multiplatform | 2.5.0 | Código compartido entre Android y Desktop |
| Compose Multiplatform | 1.13.0 | Interfaz |
| Firebase (GitLive) | 2.1.0 | Cloud Firestore |
| Ktor | 3.1.3 | Peticiones HTTP |
| Coil | 3.3.0 | Carga de imágenes |
| Cloudinary | - | Almacenamiento de las fotos |

Las demás versiones están en `gradle/libs.versions.toml`.

## Estructura

| Carpeta | Contenido |
|---|---|
| `shared/` | Pantallas, ViewModels, lógica, modelos y repositorios comunes |
| `androidApp/` | Aplicación Android |
| `desktopApp/` | Aplicación Desktop |
| `IA/` | Registro del uso de la inteligencia artificial |

El proyecto sigue el patrón **MVVM**: cada pantalla observa el estado de su ViewModel, y los ViewModels acceden a Firestore a través de repositorios.

## Configuración

Hace falta Android Studio, un JDK 17 o superior y conexión a Internet. Para Android, un dispositivo con Android 9 (API 28) o superior.

Las claves de Firebase **no están en el repositorio**. Hay que añadir estos ficheros:

| Fichero | Dónde va |
|---|---|
| `google-services.json` | `androidApp/` |
| `firebase.properties` (Android) | `androidApp/src/main/assets/` |
| `firebase.properties` (Desktop) | Raíz del proyecto |

`firebase.properties` tiene este formato:

```properties
applicationId=...
apiKey=...
projectId=...
storageBucket=...
```

## Ejecución

Los comandos son para Windows. En Linux y macOS se usa `./gradlew` en lugar de `.\gradlew.bat`.

**Desktop**

```powershell
.\gradlew.bat :desktopApp:run
```

**Android**: ejecutar la configuración `androidApp` en Android Studio, o generar el APK:

```powershell
.\gradlew.bat :androidApp:assembleDebug
```

## Equipo

- Ismael
- Iván
- Jorge

La planificación está en el [Board del proyecto](https://github.com/users/Ismael195on/projects/1).

## Licencia

Consulta el fichero [LICENSE](LICENSE).
