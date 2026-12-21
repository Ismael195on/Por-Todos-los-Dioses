# AGENTS.md --- Proyecto KMP de gestión de películas con Firebase Firestore

## 1. Propósito y alcance

Este documento define las instrucciones de trabajo para cualquier agente
de programación que modifique este repositorio. El objetivo es completar
y mantener una aplicación **Kotlin Multiplatform (KMP)** que permita
gestionar películas mediante **Cloud Firestore**, con clientes:

-   Android, usando Jetpack Compose.
-   Desktop, usando Compose Multiplatform para JVM.

La aplicación debe compartir, siempre que sea razonable, el modelo, la
lógica de negocio, el acceso a datos, el estado de presentación y la
interfaz Compose.

La entidad principal es `Movie` (película), con estos campos:

  -----------------------------------------------------------------------
  Campo                   Tipo recomendado        Reglas
  ----------------------- ----------------------- -----------------------
  `id`                    `String`                Identificador único del
                                                  documento de Firestore.

  `titulo`                `String`                Obligatorio; eliminar
                                                  espacios sobrantes y no
                                                  aceptar vacío.

  `anio`                  `Int`                   Año de estreno; validar
                                                  un rango razonable y
                                                  documentar el criterio.

  `director`              `String`                Obligatorio; eliminar
                                                  espacios sobrantes y no
                                                  aceptar vacío.

  `tipoPelicula`          `String` o enum         Categoría/género de la
                                                  película; definir y
                                                  validar los valores
                                                  permitidos.
  -----------------------------------------------------------------------

No inventes una lista cerrada de géneros si el usuario o el proyecto no
la han definido. Si se usa un `enum`, documenta los valores y deja claro
cómo añadir otros. Si se usa texto libre, valida que no esté vacío.

## 2. Reglas generales de trabajo

1.  **Inspecciona antes de modificar.** Revisa los módulos,
    `settings.gradle.kts`, Gradle raíz, `gradle/libs.versions.toml`, los
    `build.gradle.kts`, los source sets y los archivos existentes. No
    presupongas que la estructura coincide con otro proyecto.
2.  **Respeta el proyecto creado.** No regeneres el proyecto ni
    reemplaces archivos completos sin necesidad. Conserva configuración,
    versiones, identificadores de paquete, nombres de módulos y
    convenciones existentes.
3.  **No hagas cambios especulativos.** Cada dependencia, plugin y
    archivo de configuración debe tener una razón concreta.
4.  **Trabaja por fases pequeñas.** Después de cada fase, compila el
    módulo afectado y corrige los errores antes de continuar.
5.  **No declares que algo funciona sin comprobarlo.** Distingue entre
    compilación, ejecución real y prueba de conexión a Firestore.
6.  **No ocultes errores.** No conviertas excepciones en listas vacías
    ni uses valores por defecto que hagan parecer que Firestore funciona
    cuando ha fallado. Expón estados de carga, vacío y error
    diferenciados.
7.  **Evita duplicaciones.** La lógica de validación y negocio debe
    estar en una única capa compartida, no repetida en Android y
    Desktop.
8.  **Mantén la documentación actualizada.** Registra decisiones,
    comandos, resultados reales, errores y soluciones en `LOG.md`.

Antes de terminar, presenta un resumen de archivos modificados,
decisiones técnicas, comandos ejecutados y verificaciones pendientes.

## 3. Arquitectura y estructura

Adapta las rutas a la estructura real del repositorio. En una estructura
habitual:

-   `androidApp`: aplicación Android, configuración específica de
    Android y `google-services.json`.
-   `desktopApp`: punto de entrada y configuración específica de
    Desktop/JVM.
-   `shared`: código común y código específico de plataforma.

Organiza el código compartido por responsabilidades, por ejemplo:

``` text
shared/src/
  commonMain/kotlin/.../
    model/
      Movie.kt
    data/
      MovieRepository.kt
      FirestoreMovieRepository.kt
    viewmodel/
      MovieViewModel.kt
    ui/
      App.kt
      ...
  androidMain/kotlin/.../
    data/
      FirebaseInit.android.kt
  jvmMain/kotlin/.../
    data/
      FirebaseInit.jvm.kt
  commonTest/kotlin/.../
    ...
```

No crees clases `expect/actual` por rutina: úsalas solo cuando exista
una diferencia real entre plataformas. Mantén las implementaciones
específicas de plataforma pequeñas.

### Responsabilidades

-   **Modelo:** representa una película y sus reglas básicas.
-   **Repositorio:** encapsula las operaciones de Firestore. La UI y el
    ViewModel no deben acceder directamente a colecciones o documentos.
-   **ViewModel:** coordina acciones, validación de formulario y estado
    observable (`StateFlow`).
-   **UI:** muestra el formulario, el listado y los estados de carga,
    error y vacío. No contiene lógica de acceso a Firebase.
-   **Inicialización:** se realiza una vez y antes de cualquier
    operación que utilice Firebase.

No introduzcas una segunda arquitectura o librería de estado si el
proyecto ya dispone de una solución coherente. Comprueba primero las
dependencias y versiones existentes.

## 4. Modelo y contrato de Firestore

Define un modelo compartido, preferiblemente serializable si la versión
de GitLive utilizada lo permite. Por ejemplo, el modelo conceptual es:

``` kotlin
@Serializable
data class Movie(
    val id: String = "",
    val titulo: String,
    val anio: Int,
    val director: String,
    val tipoPelicula: String
)
```

Este fragmento es orientativo: adapta anotaciones, valores por defecto y
estrategia de serialización a la API exacta de la versión instalada. No
añadas `@Serializable` ni anotaciones de Firestore incompatibles con la
biblioteca elegida.

### Colección

-   Usa un nombre de colección único y constante, por ejemplo
    `peliculas`.
-   El `id` del modelo debe corresponder al ID del documento.
-   Decide explícitamente si el ID lo genera Firestore o la aplicación.
    Se recomienda que Firestore genere el ID al crear el documento y que
    el repositorio lo devuelva en el modelo.
-   No guardes dos identificadores diferentes para el mismo documento.
-   Define de forma consistente cómo se convierte un documento a `Movie`
    y viceversa.
-   Si el documento no contiene un campo obligatorio o tiene un tipo
    inesperado, informa del error de datos; no lo conviertas
    silenciosamente en `""` o `0`.

### Tipos y serialización

-   `anio` debe almacenarse como número entero, no como texto.
-   No uses `Number` como tipo genérico reificado en llamadas `get<T>()`
    de GitLive. `kotlin.Number` no dispone necesariamente de un
    serializer de `kotlinx.serialization`; puede producir errores como
    `Serializer for class 'Number' is not found`.
-   Lee los campos numéricos usando el tipo serializable concreto que
    corresponda al dato almacenado (`Long`, `Int`, etc.), comprobando la
    API de la versión instalada. Si hay documentos históricos con más de
    una representación, implementa una conversión explícita y
    controlada.
-   No presupongas que un campo numérico siempre vuelve como `Int`:
    verifica cómo lo representa la biblioteca en cada plataforma y cómo
    se serializa.
-   Prueba documentos nuevos y documentos existentes; documenta
    cualquier migración necesaria.

## 5. Firebase y Gradle: reglas críticas

### 5.1 Comprueba versiones antes de añadir dependencias

No copies versiones de otro proyecto sin comprobar compatibilidad.
Inspecciona el catálogo de versiones y los plugins ya declarados. Evita
declarar una misma dependencia en varios lugares o mezclar versiones
incompatibles.

El proyecto anterior encontró dos problemas que deben prevenirse:

1.  **GitLive 2.1.0 y Firebase BoM 35.2.0:** la resolución Android falló
    porque la versión de GitLive utilizada dependía de artefactos
    `*-ktx` que no se resolvían con esa configuración del BoM. En aquel
    proyecto se tuvo que ajustar el BoM a una versión compatible. Esto
    no significa que debas fijar automáticamente `33.2.0`: comprueba las
    versiones actuales y resuelve el grafo real de dependencias.
2.  **Inicialización GitLive en Desktop/JVM:** una llamada a
    `Firebase.initialize(options = options)` sin contexto ni plataforma
    registrada provocó un `NullPointerException` relacionado con
    `android.content.Context`. La implementación JVM de aquella versión
    necesitó inicializar `FirebasePlatform` y proporcionar el contexto
    `Application` esperado por el SDK Java subyacente.

No reproduzcas esos errores ni copies el arreglo anterior a ciegas:
confirma que la versión elegida sigue usando la misma implementación y
API. Si la biblioteca ha cambiado, sigue su documentación y sus ejemplos
correspondientes a esa versión.

### 5.2 Google Services y Firebase Android

-   El plugin `com.google.gms.google-services` se declara con versión en
    el nivel raíz o en el catálogo de versiones, aplicándolo con
    `apply false` en el lugar adecuado para la estructura real.
-   Se aplica **solo en el módulo de aplicación Android** (`androidApp`
    o el nombre real del módulo), no en `shared` ni en Desktop.
-   `google-services.json` debe estar en la ubicación que espera el
    plugin para el módulo Android de aplicación; normalmente
    `androidApp/google-services.json`. 
     >`Ahora mismo 'google-services.json' se encuentra en la carpeta raíz del proyecto.`
    Puedes copiarlo donde sea necesario pero registra ese movimiento en LOG.md.
-   Comprueba que el `package_name` del JSON coincide exactamente con el
    `applicationId` Android.
-   No edites manualmente el JSON para hacer coincidir identificadores.
    Si no coincide, solicita o descarga la configuración correcta desde
    Firebase Console.
-   No copies el archivo JSON a `shared` ni lo empaquetes en Desktop.
-   No añadas Analytics si no forma parte de los requisitos. Firestore
    no necesita Analytics para funcionar.

### 5.3 GitLive y código compartido

Si se utiliza GitLive para acceder a Firestore desde `commonMain`:

-   Declara los artefactos GitLive necesarios en el source set
    compartido correcto, siguiendo la documentación de la versión
    seleccionada.
-   Usa el BOM y los SDK Firebase nativos Android únicamente donde sean
    necesarios. No asumas que añadir `firebase-firestore` nativo Android
    hace que la API esté disponible en `commonMain`.
-   No mezcles llamadas del SDK nativo Android con llamadas GitLive
    dentro del repositorio común.
-   Comprueba que las dependencias de Android, JVM y commonMain se
    resuelven sin conflictos.
-   Comprueba que las versiones de Kotlin, Kotlin Serialization, Compose
    Multiplatform, Gradle, AGP y GitLive son compatibles entre sí.

Si GitLive no ofrece una ruta Desktop/JVM fiable para las versiones del
proyecto, detente y presenta alternativas antes de construir una
solución híbrida improvisada. No afirmes que Desktop usa el SDK oficial
Android: son entornos distintos.

### 5.4 Repositorios Gradle

Verifica que los repositorios requeridos están declarados en la
configuración centralizada del proyecto (por ejemplo,
`settings.gradle.kts`). No dupliques repositorios sin motivo y no añadas
repositorios obsoletos o inseguros.

## 6. Inicialización por plataforma

La inicialización debe estar separada por plataforma cuando los
requisitos sean distintos.

### Android

-   Usa el mecanismo de inicialización admitido por la biblioteca
    seleccionada y el plugin Google Services.
-   Evita inicializaciones repetidas en recomposiciones de Compose.
-   No llames a la inicialización desde una función composable que se
    ejecute repetidamente.
-   Si la biblioteca requiere inicialización explícita, hazla desde el
    punto de entrada apropiado y documenta por qué.

### Desktop/JVM

-   No supongas que `google-services.json` inicializa Firebase
    automáticamente en Desktop: el plugin Google Services está orientado
    al módulo Android.
-   Obtén las opciones de configuración de Firebase para Desktop
    mediante el mecanismo documentado por la biblioteca elegida. No
    dependas de leer un JSON Android en tiempo de ejecución salvo que la
    biblioteca y el diseño lo requieran expresamente.
-   Si la versión GitLive utilizada requiere registrar
    `FirebasePlatform`, almacenamiento, logger o un contexto JVM
    específico, implementa exactamente la API de esa versión y explica
    cada parte.
-   Inicializa Firebase una sola vez, antes de crear el ViewModel o
    ejecutar consultas.
-   No incluyas claves privadas, credenciales de servicio ni secretos
    administrativos en el cliente Desktop. La configuración pública de
    Firebase de una aplicación cliente no sustituye las reglas de
    seguridad de Firestore.

## 7. Repositorio y operaciones

Define una interfaz compartida, por ejemplo:

``` kotlin
interface MovieRepository {
    fun observeMovies(): Flow<List<Movie>>
    suspend fun addMovie(movie: Movie): Result<Movie>
    suspend fun updateMovie(movie: Movie): Result<Unit>
    suspend fun deleteMovie(id: String): Result<Unit>
}
```

Adapta el contrato a las capacidades reales de la biblioteca y a la
estrategia de errores elegida. No uses `Result` de forma inconsistente:
documenta si los errores se devuelven como resultado o se propagan como
excepciones.

Requisitos funcionales:

-   **Observar:** listado reactivo de películas desde Firestore,
    preferiblemente mediante snapshots si la biblioteca lo soporta.
-   **Añadir:** crear documento y devolver el ID definitivo.
-   **Editar:** actualizar únicamente el documento correspondiente.
-   **Eliminar:** eliminar por ID y actualizar el listado reactivo.
-   **Errores:** distinguir errores de red, permisos, configuración,
    serialización y datos inválidos cuando sea posible.

Si el alcance solicitado inicialmente solo requiere registrar y listar,
no añadas editar/eliminar sin autorización. Diseña el repositorio para
que puedan incorporarse después sin rehacer la UI.

No uses datos de ejemplo como si fueran datos reales de Firestore. Si
añades modo demo, debe estar claramente identificado.

## 8. Interfaz Compose

La interfaz común debe ser clara y usable tanto en Android como en
Desktop:

-   formulario para título, año, director y tipo de película;
-   validación visible junto al campo correspondiente;
-   botón para guardar;
-   indicador mientras se guarda;
-   listado de películas;
-   estados de carga, error y lista vacía;
-   confirmación antes de operaciones destructivas, si se implementan.

No bloquees el hilo principal con operaciones de red o trabajo pesado.
Usa componentes Compose comunes siempre que sea posible. Ten en cuenta
que Desktop dispone de más espacio y que Android puede necesitar
desplazamiento vertical.

No conviertas un error de conexión en una pantalla vacía sin
explicación.

## 9. Seguridad de Firestore

La seguridad no se resuelve ocultando botones ni validando únicamente en
Compose.

-   Comprueba las reglas de Firestore del proyecto Firebase.
-   No publiques reglas abiertas como `allow read, write: if true` en
    producción.
-   Si se requiere autenticación, define el flujo de autenticación y las
    reglas correspondientes antes de considerar terminada la conexión.
-   No incluyas credenciales de cuentas de servicio ni claves privadas
    en el repositorio.
-   No registres tokens, credenciales ni datos sensibles.
-   Explica qué reglas y configuración necesita el proyecto para probar
    Android y Desktop.

La configuración de cliente (API key, project ID, etc.) no debe tratarse
como un secreto equivalente a una clave privada; la protección de datos
debe descansar en Authentication, reglas y controles del proyecto
Firebase.

## 10. Pruebas y verificación obligatorias

Realiza las comprobaciones en este orden, adaptando los comandos al
wrapper y a los nombres reales de módulos:

1.  Sincronización y resolución de dependencias.
2.  Compilación de `shared` para los targets configurados.
3.  Compilación de Android.
4.  Compilación de Desktop/JVM.
5.  Ejecución de Android y comprobación de inicialización.
6.  Ejecución de Desktop y comprobación de inicialización.
7.  Alta de una película desde Android y comprobación del documento en
    Firestore.
8.  Alta de otra película desde Desktop y comprobación de que aparece en
    Android.
9.  Comprobación de campos, tipos e ID del documento.
10. Prueba de error: desconectar la red o usar una configuración/regla
    que deniegue el acceso y comprobar que la UI informa del fallo.

No marques una prueba como realizada si solo has escrito el código o
ejecutado una compilación. Registra el comando exacto y el resultado.

### Casos mínimos de validación

-   título vacío;
-   director vacío;
-   año no numérico;
-   año fuera del rango definido;
-   tipo de película vacío o no permitido;
-   doble pulsación del botón Guardar;
-   Firestore sin documentos;
-   fallo de conexión;
-   permiso denegado;
-   documento con un campo ausente o tipo incorrecto.

## 11. Diagnóstico de errores conocidos de proyectos anteriores.

Estos antecedentes deben servir como lista preventiva, no como receta
automática:

  --------------------------------------------------------------------------------------------
  Síntoma anterior                           Causa identificada        Prevención
  ------------------------------------------ ------------------------- -----------------------
  `Could not find ... firebase-common-ktx`   Incompatibilidad entre    Verificar el árbol de
                                             GitLive 2.1.0,            dependencias y
                                             dependencias KTX          compatibilidad de
                                             transitivas y el BoM      versiones; no fijar
                                             usado.                    versiones por
                                                                       intuición.

  `NullPointerException` al inicializar      La implementación JVM de  Revisar la API y el
  Desktop, con cast a                        aquella versión esperaba  ejemplo JVM exactos de
  `android.content.Context`                  inicialización de         la versión GitLive
                                             `FirebasePlatform` y un   instalada; probar
                                             contexto `Application`.   Desktop por separado.

  `Number is not found` / serializer de      Se solicitó               Usar tipos concretos
  `Number`                                   `doc.get<Number>(...)`;   serializables y probar
                                             `Number` no tiene         la conversión de campos
                                             serializer compatible.    numéricos.

  Datos que desaparecen ante una excepción   Un `catch` podía          Mantener estado de
                                             transformar un error en   error diferenciado;
                                             lista vacía.              nunca simular una
                                                                       consulta vacía.

  Plugin Google Services no encuentra        JSON en una ruta          Verificar ubicación y
  configuración                              incorrecta o              coincidencia exacta del
                                             `package_name` distinto   identificador Android.
                                             del `applicationId`.      
  --------------------------------------------------------------------------------------------

## 12. Gestión de errores y depuración

Cuando aparezca un error:

1.  Copia el mensaje completo y el primer stack trace relevante.
2.  Identifica si ocurre durante Gradle, inicialización, consulta,
    escritura o serialización.
3.  Localiza la versión exacta de la dependencia implicada.
4.  Consulta la API/documentación correspondiente a esa versión.
5.  Formula una hipótesis concreta antes de cambiar código.
6.  Realiza el cambio mínimo.
7.  Repite la compilación o prueba que falló.
8.  Comprueba que el arreglo no rompe la otra plataforma.
9.  Anota causa, solución y verificación en `LOG.md`.

No soluciones errores eliminando dependencias al azar, bajando múltiples
versiones a la vez o añadiendo casts inseguros.

## 13. Registro obligatorio en `LOG.md`

Crea o actualiza `LOG.md` en la raíz del proyecto. Debe incluir:

-   objetivo y estructura inicial encontrada;
-   versiones de Kotlin, Gradle, AGP, Compose, GitLive y Firebase;
-   configuración aplicada a cada módulo;
-   ubicación del archivo de configuración Firebase (sin copiar
    secretos);
-   colección y esquema Firestore;
-   decisiones de arquitectura;
-   inicialización Android y Desktop;
-   comandos ejecutados y resultados;
-   errores encontrados, causa raíz y solución;
-   pruebas realizadas por plataforma;
-   limitaciones conocidas y pasos manuales que deba realizar el
    usuario.

Diferencia claramente entre **realizado**, **compilado**, **probado en
ejecución** y **pendiente de verificar**. No escribas en el LOG que una
conexión funciona si no se ha probado contra el proyecto Firestore real.

## 14. Criterios de aceptación

El trabajo solo se considera terminado cuando:

-   Android compila y arranca.
-   Desktop compila y arranca.
-   Ambas plataformas inicializan Firebase sin errores.
-   Ambas plataformas pueden leer y escribir en la misma colección
    Firestore.
-   Los campos `id`, `titulo`, `anio`, `director` y `tipoPelicula` se
    guardan y recuperan correctamente.
-   Los errores de conexión, permisos y datos inválidos se muestran de
    forma comprensible.
-   La UI no accede directamente a Firestore.
-   La arquitectura mantiene separadas UI, ViewModel y repositorio.
-   `LOG.md` refleja lo que realmente se ha hecho y probado.

## 15. Instrucción final al agente

Antes de empezar a programar, inspecciona el repositorio y presenta un
plan breve con los módulos y archivos que pretendes modificar. Si
encuentras una incompatibilidad importante ---especialmente en
GitLive/Firestore para Desktop---, explícalo antes de introducir una
solución frágil.

Implementa de forma incremental, compila Android y Desktop por separado
y actualiza `LOG.md` durante el trabajo. No des por finalizado el
proyecto hasta verificar el intercambio real de datos entre ambas
plataformas.
