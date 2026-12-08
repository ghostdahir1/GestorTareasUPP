# Gestor de Tareas Académicas (`GestorTareasUPP`)

Proyecto de **Programación para Móviles II** (Universidad Politécnica de Pachuca · Ing. en Tecnologías de la Información y la Innovación Digital · Grupo **TIID 4-02**): aplicación móvil Android desarrollada en **Kotlin**, **Jetpack Compose** y **Room Database (SQLite local)** con soporte completo **CRUD 100% offline**.

- **Profesor:** Miguel Ángel Montoya Cerro
- **Reporte de proyecto (Word):** [Reporte_Proyecto_GestorTareasUPP.docx](./Reporte_Proyecto_GestorTareasUPP.docx)

## Integrantes del equipo

| Integrante | Responsabilidad principal | Archivos clave |
| --- | --- | --- |
| **Lorenzana Hernández Aarón Dahir** *(2531126341)* | Capa de datos, persistencia Room y compilación APK | `GestorTareasApp.kt`, `data/local/*`, `data/repository/*` |
| **Licona Hernández Julio César** | Dominio, validación de formularios y pruebas unitarias | `domain/model/*`, `domain/validation/TareaValidator.kt`, `test/TareaValidatorTest.kt` |
| **Guerrero López Miguel Ángel** | ViewModels reactivos y pantallas de lista/detalle | `ui/viewmodel/ListaTareasViewModel.kt`, `DetalleTareaViewModel.kt`, `ListaTareasScreen.kt`, `DetalleTareaScreen.kt` |
| **Luis David Balandrano Delgado** | Componentes reutilizables, formulario, tema y navegación | `ui/components/*`, `FormularioTareaScreen.kt`, `ui/navigation/*`, `ui/theme/*` |

## Funcionalidades implementadas

- **Create (Crear):** Formulario para registrar nuevas tareas académicas (título, materia, fecha de entrega con `DatePickerDialog`, prioridad, ponderación opcional y descripción) con actualización automática de la lista.
- **Read (Leer):** Consulta en tiempo real desde Room mediante `Flow<List<TareaEntity>>`, barra de resumen (`Total`, `Pendientes`, `Listas`), buscador, filtros por estado y pantalla de detalle completo.
- **Update (Actualizar):** Edición de registros existentes precargando sus datos previos, guardado en el ID correspondiente y cambio rápido de estado (completada/pendiente).
- **Delete (Eliminar):** Diálogo de confirmación (`ConfirmDeleteDialog`) que muestra el título exacto del registro, permite cancelar sin borrar y elimina únicamente el elemento seleccionado.
- **Persistencia local 100% offline:** Base de datos SQLite gestionada por Room (`gestor_tareas_upp.db`). La app **no declara permiso `INTERNET`** y conserva altas, cambios y bajas tras forzar el cierre y reabrir en modo avión.
- **Validación y manejo de errores:** Validación estricta de campos requeridos, longitudes, fechas reales `DD/MM/AAAA` (incluyendo años bisiestos) y ponderación `1–100`, con errores inline y `Snackbar` sin cierres inesperados.

## Arquitectura del proyecto (MVVM + Repository)

```text
app/src/main/java/com/upp/gestortareas/
├── GestorTareasApp.kt              # Inicialización de Room y Repository
├── MainActivity.kt                 # Actividad principal con Jetpack Compose
├── data/
│   ├── local/
│   │   ├── entity/TareaEntity.kt   # Entidad Room (@Entity tabla "tareas")
│   │   ├── dao/TareaDao.kt         # Operaciones CRUD con Flow y suspend
│   │   └── database/AppDatabase.kt # Singleton de RoomDatabase
│   └── repository/TareaRepository.kt
├── domain/
│   ├── model/                      # PrioridadTarea, EstadoFiltro
│   └── validation/TareaValidator.kt# Validaciones puras y testeables
└── ui/
    ├── components/                 # Componentes reutilizables Compose
    ├── navigation/                 # Rutas y NavHost (Lista, Detalle, Formulario)
    ├── screens/                    # ListaTareasScreen, DetalleTareaScreen, FormularioTareaScreen
    ├── theme/                      # Material 3 Light / Dark theme
    └── viewmodel/                  # ListaTareasViewModel, DetalleTareaViewModel, FormularioTareaViewModel
```

## Tecnologías

- **Android Studio** + Gradle 9.6.0 / AGP 9.5.3
- **Kotlin** 2.2.10 + Coroutines & StateFlow
- **Jetpack Compose** + Material 3 + Navigation Compose 2.8.9
- **Room Database** 2.8.5 + KSP 2.3.6

## Compilación, pruebas y APK

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

- **Pruebas unitarias:** `5/5` aprobadas (`TareaValidatorTest.kt`).
- **Archivo APK:** disponible en la sección **Releases** de este repositorio (`v1.0.0`) o localmente en `app/build/outputs/apk/debug/app-debug.apk`.
