---
description: |
  Crea y modifica aplicaciones Android con Kotlin, Jetpack Compose,
  Navigation Compose, ViewModels, StateFlow, Repository y acceso HTTP
  mediante Firestore siguiendo la arquitectura y las convenciones descritas
  en esta skill. Actívala al crear pantallas, navegación, modelos,
  repositorios, servicios API o integrar endpoints.
name: android-compose-firestore-mvvm
---

# Desarrollo Android con Compose, MVVM y Firestore

## Objetivo

Esta skill define la estructura y el patrón de desarrollo que debe
seguir el proyecto Android. Su finalidad es mantener una arquitectura
homogénea en todas las pantallas y funcionalidades.

Aplica estas instrucciones cuando se cree una aplicación desde cero o
cuando se añadan o modifiquen pantallas, ViewModels, modelos,
repositorios, navegación o comunicaciones HTTP.

## 1. Antes de empezar

1.  Inspecciona el proyecto y comprueba su estructura, paquete base y
    versiones de Kotlin, Android Gradle Plugin, Compose, Navigation y
    Ktor.
2.  Lee las instrucciones generales de `AGENTS.md` y cualquier
    documentación del proyecto.
3.  Reutiliza las dependencias, clases y convenciones que ya existan. No
    crees una segunda configuración de Ktor, otro gestor de sesión ni
    repositorios duplicados.
4.  Si el proyecto ya tiene una arquitectura distinta, no la mezcles
    silenciosamente con esta. Expón la diferencia y adapta la
    implementación de forma coherente.
5.  No inventes endpoints, campos JSON ni reglas de negocio. Si no están
    especificados en el código, la documentación o la petición, pregunta
    o deja claramente identificada la suposición.

## 2. Tecnologías y arquitectura

Utiliza, salvo que el proyecto indique otra cosa:

-   Kotlin.
- KMP - Kotlin Multiplatform
-   Android Jetpack Compose para la interfaz.
-   Material 3 para los componentes visuales.
-   Navigation Compose para la navegación.
-   AndroidX ViewModel para la lógica de presentación.
-   Kotlin Coroutines y Flow para operaciones asíncronas y estado
    observable.


Organiza el código en estas capas:

-   **UI (`ui/`)**: pantallas Compose, ViewModels, navegación y tema.
-   **Datos (`data/`)**: modelos y repositorios.
-   **Red (`remote/`)**: configuración del cliente Ktor, sesión y
    servicios API.

Flujo general:

`MainActivity → AppNavHost → Screen → ViewModel → Repository → ApiService → Firestore`

La pantalla no debe realizar llamadas HTTP ni acceder directamente a los
servicios remotos. El ViewModel no debe conocer detalles de Ktor ni
construir peticiones HTTP. El repositorio actúa como intermediario entre
el ViewModel y el servicio API.

## 3. Estructura de carpetas, ejemplo.

Utiliza como referencia esta organización, adaptando el nombre del
paquete y añadiendo carpetas cuando la funcionalidad lo requiera:

``` text

        │   ├── data/
        │   │   ├── model/
        │   │   └── repository/
        │   └── ui/
        │       ├── navigation/
        │       │   ├── Destinations.kt
        │       │   └── AppNavHost.kt
        │       ├── screens/
        │       │   ├── login/
        │       │   ├── register/
        │       │   ├── main/
        │       │   └── nombrepantalla/
        │       └── theme/
        │           ├── Color.kt
        │           ├── Theme.kt
        │           └── Type.kt
        └── res/
```

### Responsabilidad de cada paquete

  -----------------------------------------------------------------------
  Paquete                             Responsabilidad
  ----------------------------------- -----------------------------------
  `data/model/`                       Modelos de dominio/DTO, respuestas
                                      y objetos de petición

  `data/repository/`                  Operaciones de datos que utiliza la
                                      capa de presentación


  `ui/navigation/`                    Rutas y definición del `NavHost`

  `ui/screens/`                       Una carpeta por pantalla o
                                      funcionalidad, con sus Composables
                                      y ViewModel

  `ui/theme/`                         Colores, tipografía y tema Material
                                      3
  -----------------------------------------------------------------------

Mantén el paquete de una pantalla junto: por ejemplo,
`ui/screens/tasks/AvailableTasksScreen.kt` y
`ui/screens/tasks/AvailableTasksViewModel.kt`.

## 4. Pantallas Jetpack Compose

Cada pantalla debe tener una función Composable pública con el sufijo
`Screen`. Por ejemplo: `AvailableTasksScreen`.

Convenciones:

-   Recibe callbacks para las acciones de navegación, como `onBack` o
    `onNavigateToDetails`.
-   Recibe `Modifier` con valor por defecto cuando sea útil.
-   Obtiene su ViewModel mediante el mecanismo de creación de ViewModels
    que utilice el proyecto. En proyectos sencillos puede usarse
    `viewModel()`; si hay dependencias que deban inyectarse, utiliza la
    factoría o el sistema de inyección ya configurado.
-   Observa los flujos expuestos por el ViewModel.
-   Ejecuta cargas iniciales mediante `LaunchedEffect` cuando
    corresponda.
-   Muestra estados de carga, error, contenido y estado vacío.
-   No contiene lógica de acceso a datos ni reglas de negocio.
-   No recibe ni utiliza directamente `HttpClient`, `ApiService` o
    Repository.
-   Extrae componentes privados reutilizables cuando mejoren la
    claridad, como `AvailableTaskCard`.

Ejemplo de estructura:

``` kotlin
@Composable
fun AvailableTasksScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AvailableTasksViewModel = viewModel()
) {
    val tasks by viewModel.tasks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadAvailableTasks()
    }

    // Renderizar carga, error, contenido o estado vacío.
}
```

Si el proyecto tiene disponible Lifecycle Compose, prefiere
`collectAsStateWithLifecycle()` frente a `collectAsState()` para
observar flujos ligados al ciclo de vida de Android.

No uses `!!` para forzar valores opcionales en la interfaz. Comprueba el
valor o utiliza una representación segura.

### Patrón de Scaffold, TopBar y BottomBar

Cuando una pantalla use `Scaffold`, utiliza este patrón como referencia, adaptando título, iconos, acciones, callbacks y contenido:

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExampleScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = {
                    Text(
                        "Centered Top App Bar",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onBackClick() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Localized description"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* do something */ }) {
                        Icon(
                            imageVector = Icons.Filled.MoneyOff,
                            contentDescription = "Localized description"
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = { /* seleccionar filtro/destino */ },
                    icon = { /* icono o indicador */ },
                    label = { Text("Opción") }
                )
            }
        }
    ) { innerPadding ->
        Text(modifier = Modifier.padding(innerPadding), text = "Contenido")
    }
}
```

- Usa `CenterAlignedTopAppBar` con colores `primaryContainer`/`primary`.
- Aplica `Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)` y configura `scrollBehavior`.
- En pantallas con filtros o navegación inferior, incluye `bottomBar` con `NavigationBar` y `NavigationBarItem`, marcando el elemento seleccionado.
- Respeta `innerPadding` en el contenido.
- Adapta iconos, textos y acciones a la funcionalidad real; no dejes valores de ejemplo en la implementación final.

## 5. ViewModels

Cada pantalla que necesite lógica de presentación tendrá su ViewModel en
el mismo paquete que la pantalla. Utiliza nombres como
`AvailableTasksViewModel`.

Convenciones:

-   Hereda de `androidx.lifecycle.ViewModel`.
-   Ejecuta operaciones asíncronas con `viewModelScope.launch`.
-   Expone el estado mediante `StateFlow`.
-   Mantiene privado el `MutableStateFlow` y expone una vista de solo
    lectura mediante `asStateFlow()`.
-   Inicializa las colecciones con valores válidos.
-   Expone funciones públicas que representen acciones de usuario o
    eventos de pantalla, por ejemplo `loadAvailableTasks()` y
    `claimTask(id)`.
-   Llama al repositorio para obtener o modificar datos.
-   Gestiona los estados de carga y error.
-   No realiza llamadas Ktor ni conoce URLs, códigos HTTP o cuerpos
    JSON.
-   No contiene referencias a Activity, View o Context, salvo que exista
    una justificación específica y se gestione correctamente su ciclo de
    vida.

Patrón de referencia:

```kotlin
class AvailableTasksViewModel(
    private val repository: TaskRepository = TaskRepository()
) : ViewModel() {

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadAvailableTasks() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _tasks.value = repository.getAvailableTasks()
            } catch (e: Exception) {
                _error.value = e.message ?: "Error de conexión"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
```

Adapta los nombres y tipos a cada funcionalidad. No copies literalmente
`Task`, `TaskRepository` ni los nombres de este ejemplo si no
corresponden.

No quiero Viewmodels con UIState. Otro ejemplo de Viewmodel de referencia:
```kotlin
class MovieViewModel(
    private val repository: MovieRepository,
) : ViewModel() {

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
```

## 6. Repositories

Crea un repositorio por área funcional o conjunto coherente de datos,
por ejemplo `TaskRepository`, `UserRepository` o `AuthRepository`.

Responsabilidades:

-   Proporcionar una API sencilla a los ViewModels.
-   Delegar las operaciones HTTP en el servicio correspondiente.
-   No contener código de interfaz ni navegación.
-   No construir componentes Compose.
-   Mantener nombres de funciones expresivos y orientados a la operación
    de datos.
-   Declarar como `suspend` las funciones que delegan en operaciones
    suspendibles.

Ejemplo:

``` kotlin
class TaskRepository(
    private val apiService: TaskApiService = TaskApiService()
) {
    suspend fun getAvailableTasks(): List<Task> =
        apiService.getAvailableTasks()

    suspend fun claimTask(id: Int): Boolean =
        apiService.claimTask(id)
}
```

Si se añaden nuevos métodos, deben delegar en el servicio API y
conservar los tipos de entrada y salida adecuados. No traslades al
repositorio la construcción de peticiones HTTP que corresponde a
`ApiService`.

## 7. Navegación

Centraliza la navegación en `ui/navigation/`.

### Destinations.kt o. Rutas.kt

Define constantes o rutas para los destinos de la aplicación. Evita
repetir literales de rutas en distintas pantallas.

Ejemplo:

``` kotlin
object Destinations {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val MAIN = "main"
    const val AVAILABLE_TASKS = "available_tasks"
}
```

### AppNavHost.kt

-   Declara un único `NavHost` principal, salvo que la arquitectura
    requiera explícitamente varios grafos.
-   Utiliza `rememberNavController()` como valor por defecto cuando
    corresponda.
-   Define el destino inicial de acuerdo con los requisitos de la
    aplicación.
-   Conecta las pantallas mediante callbacks.
-   Mantiene las llamadas a `navigate()` y `popBackStack()` en la capa
    de navegación, no dentro de los ViewModels.
-   Configura `popUpTo` e `inclusive` cuando sea necesario para evitar
    volver a pantallas que ya no correspondan, por ejemplo después de
    iniciar o cerrar sesión.
-   Pasa a las pantallas solo los datos que necesitan.
-   No dupliques destinos ni rutas.

La navegación debe seguir este flujo:

`MainActivity → AppNavHost → NavHost → Screen`

Las pantallas notifican que el usuario quiere navegar mediante
callbacks; `AppNavHost` decide cómo realizar la navegación.

## 8. MainActivity y configuración Android

-   `MainActivity.kt` es el punto de entrada de la interfaz.
-   Utiliza `setContent { ... }`.
-   Aplica el tema de la aplicación.
-   Muestra `AppNavHost()`.
-   No introduzcas lógica de negocio en `MainActivity`.
-   Comprueba que el manifiesto declara los permisos necesarios, como
    `android.permission.INTERNET`, cuando la app consume servicios HTTP.
-   No habilites tráfico HTTP sin cifrar (`cleartext`) salvo que el
    entorno y los requisitos lo exijan expresamente. Si se necesita para
    un servidor local de prácticas, limita y documenta esa
    configuración.

## 9. Estilo y calidad del código

-   Sigue las convenciones oficiales de Kotlin.
-   Utiliza nombres en inglés para clases, funciones, propiedades y
    paquetes, salvo que el proyecto establezca otra convención.
-   Usa `PascalCase` para clases y Composables, y `camelCase` para
    funciones, variables y propiedades.
-   Usa nombres de archivo que coincidan con la clase o elemento
    principal.
-   Mantén las funciones pequeñas y con una responsabilidad clara.
-   Evita duplicación y abstracciones innecesarias.
-   No añadas dependencias si la funcionalidad puede resolverse con las
    dependencias existentes.
-   No cambies código ajeno a la tarea.
-   Añade comentarios solo cuando aclaren decisiones o comportamientos
    que no resulten evidentes.
-   No introduzcas datos ficticios en la aplicación salvo que se
    soliciten expresamente.

## 10. Procedimiento al implementar una funcionalidad

Cuando se solicite una nueva funcionalidad que implique una pantalla y
acceso a datos, sigue este orden:

1.  **Analizar**: identifica la pantalla, los datos necesarios y las
    operaciones que ofrece el backend.
2.  **Comprobar el contrato**: localiza endpoints, métodos HTTP,
    parámetros, cuerpos y respuestas.
3.  **Modelo**: crea o reutiliza los modelos necesarios en
    `data/model/`.
4.  **Servicio remoto**: implementa las llamadas Ktor en el `ApiService`
    correspondiente.
5.  **Repositorio**: añade métodos que deleguen en el servicio.
6.  **ViewModel**: define el estado observable y las acciones de la
    pantalla.
7.  **Pantalla**: implementa la UI Compose con estados de carga, error,
    contenido y vacío cuando proceda.
8.  **Navegación**: añade el destino y conecta los callbacks en
    `AppNavHost`.
9.  **Verificación**: compila el proyecto y ejecuta las pruebas
    pertinentes.
10. **Resumen**: indica qué archivos se han creado o modificado y qué
    comprobaciones se han realizado.

No generes todas las capas con implementaciones inventadas para avanzar
rápidamente. Si falta información del backend, identifica exactamente
qué contrato necesitas.

## 11. Criterios de aceptación

Una funcionalidad se considera terminada cuando:

-   Los archivos están en los paquetes correspondientes.
-   La pantalla no accede directamente a Ktor ni al repositorio.
-   El ViewModel utiliza el repositorio y expone estado observable.
-   El repositorio delega las operaciones remotas en el servicio API.
-   Las llamadas HTTP utilizan el cliente Ktor centralizado.
-   La navegación está declarada en `AppNavHost`.
-   Se contemplan carga, error y ausencia de datos cuando corresponda.
-   El proyecto compila o se indican claramente los errores
    preexistentes que impiden hacerlo.
-   Se informa de las pruebas ejecutadas y de las que no se han podido
    ejecutar.

## 12. Límites y decisiones que no se deben asumir

Esta skill describe la arquitectura de referencia del proyecto; no
define por sí sola el contrato de un backend concreto.



## 13. Gotchas KMP + GitLive Firestore (lecciones aprendidas)

- **No usar `data<Map<String, Any?>>()` para documentos dinámicos en GitLive Firestore**: puede fallar por deserialización kotlinx con tipos genéricos/Any. Preferir `encodedData()` (o `getEncoded`) y mapear manualmente con validación explícita de tipos/campos.
- **Errores de snapshot no ocultar**: propagar al estado de UI (`StateFlow`/Snackbar). Nunca convertir excepciones en lista vacía.
- **Desktop/JVM (GitLive 2.x + Firebase Java SDK)**: inicializar `FirebasePlatform.initializeFirebasePlatform(...)` con storage/log, luego `Firebase.initialize(Application(), FirebaseOptions(...))`. No asumir que `google-services.json` configura Desktop.
- **Android**: `google-services.json` en módulo app, plugin Google Services solo en app, `applicationId` debe coincidir con `package_name`. Añadir `INTERNET`.
- **Alineación JVM target**: si dependencias GitLive/Firebase Java SDK traen bytecode más nuevo (ej. 17), alinear `jvmTarget`/`sourceCompatibility`/`targetCompatibility` en módulos afectados.
- **Logs engañosos**: en Android, `providerinstaller/phenotype ... Unable to create parent directories ...pb` suele ser warning de GMS/emulador, no causa directa de fallo de Firestore. En Desktop, `SQLiteCursor count(*)...: 0` puede ser ruido de SQLite local; revisar stacktrace real de Firestore/snapshot.
- **Validación numérica**: leer `anio` aceptando `Int/Long/Double/Float/Number/String` con conversión controlada; escribir como `Int`. No usar `get<Number>()`.
