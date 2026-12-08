package com.upp.gestortareas.ui.navigation

object AppRoutes {
    const val LISTA_TAREAS = "lista_tareas"
    const val CREAR_TAREA = "crear_tarea"
    const val ARG_TAREA_ID = "tareaId"
    const val DETALLE_TAREA = "detalle_tarea/{$ARG_TAREA_ID}"
    const val EDITAR_TAREA = "editar_tarea/{$ARG_TAREA_ID}"
    const val RESULTADO_MENSAJE_KEY = "resultado_mensaje"

    fun detalleTarea(tareaId: Long): String = "detalle_tarea/$tareaId"
    fun editarTarea(tareaId: Long): String = "editar_tarea/$tareaId"
}
