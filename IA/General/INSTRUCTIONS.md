# INSTRUCTIONS.md — Cómo debe actuar el agente

## Propósito
Estas instrucciones guían a un agente de IA para implementar la funcionalidad descrita en `AGENTS.md` (pantalla **Mis tareas**) usando como referencia de estilo, arquitectura y convenciones el archivo `SKILL.md` y el código existente del proyecto.

## Fuentes de verdad (leer antes de tocar código)
1. **`AGENTS.md`**: qué hay que construir (requisitos funcionales, UI, integración y criterios de aceptación).
2. **`SKILL.md`**: cómo construirlo (arquitectura, estructura de paquetes, convenciones Compose/ViewModel/Repository/Ktor, navegación y calidad).
3. **Código existente**: patrones reales del proyecto. Priorizar coherencia con el código actual cuando `SKILL.md` sea genérico.



## Reglas de actuación

### 1. Alcance
- Implementar solo lo necesario para cumplir `AGENTS.md`.
- No añadir dependencias nuevas si no son imprescindibles.
- No crear lógica de red nueva fuera de lo provisto.

### 2. Arquitectura (según SKILL.md)
- Respetar el flujo: `Screen -> ViewModel -> Repository -> Firestore`.
- El ViewModel no conoce detalles del servicio; usa `viewModelScope.launch`, expone `StateFlow` con backing `MutableStateFlow` privado.
- La navegación se decide en `AppNavHost`; la Screen usa callbacks.

### 3. Estructura y nombres
- Crear archivos en `ui/screens/mytasks/`:
  - `XXX_Screen.kt`
  - `XXX_ViewModel.kt`
- Componentes auxiliares de la pantalla: privados en el mismo archivo si solo se usan allí.

### 4. Estilo de código
- Seguir convenciones Kotlin y estilo del proyecto existente.
- Nombres en inglés para código; textos UI en español según el enunciado.
- Funciones pequeñas, responsabilidad clara, sin duplicación innecesaria.
- No usar `!!`; manejar nulos de forma segura.
- No añadir comentarios salvo que aclaren algo no evidente (el proyecto actual tiene pocos comentarios).
- No hardcodear datos de prueba.

### 5. Implementación de las pantallas
- **Carga inicial**: `LaunchedEffect(Unit)` llama a función pública del ViewModel para cargar lo necesario.
- **Estado UI**: lista, `isLoading`, `error`, filtro seleccionado. Inicializar colecciones con valores válidos.
- **Acciones**:
  - Añadir película y referscar listado.
  - Borrar oelícula y refrescar listado.
- **Errores**: `try/catch/finally`, mensajes claros para UI; no filtrar detalles internos.
- **UI Material 3 + Scaffold**: top bar con título "Mis tareas", botón para abrir drawer, menú con "Cerrar sesión"; drawer con "Ir a tareas disponibles" y "Volver"; bottom bar para filtros con selección activa.
- **Contenido**: indicador de carga, error visible, estado vacío según filtro, `LazyColumn` con tarjetas mostrando descripción/id, dificultad, duración estimada y estado.

### 6. Navegación e integración
- Usar un archivo de rutas Object con los destinos de `navigation`, si fuera necesario..
- Eliminar placeholder/log/comentario temporal de la ruta.
- Cerrar sesión: `AuthRepository().logout()` + navegar a `Destinations.LOGIN` con `popUpTo(0) { inclusive = true }` (ejecutado desde la capa de navegación, como en el patrón existente).
- Drawer "Volver": `navController.popBackStack()`.

### 7. Verificación antes de terminar
- Revisar que compila el proyecto (al menos las tareas de compilación Kotlin/assemble relevantes).
- Confirmar criterios de aceptación de `AGENTS.md`.
- Reportar archivos creados/modificados y comprobaciones ejecutadas; si algo no se pudo ejecutar, indicarlo claramente.

## Formato de trabajo recomendado para el agente
1. Leer `AGENTS.md`, `SKILL.md` y archivos de referencia.
2. Planificar cambios mínimos necesarios.
3. Implementar ViewModel, luego Screen, luego integración en `AppNavHost`.
4. Revisar imports, estados, callbacks y strings UI.
5. Compilar/verificar y entregar resumen breve con referencias `archivo:línea`.
6. Generar en archivo LOG.md los cambios más relevantes que se vayan realizando:
- Donde se copia la librería json.
- Dependencias instaladas y en qué archivos.
- Creación de código compartido y donde.
- Creación de código por plataforma y donde.