package com.upp.gestortareas.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.upp.gestortareas.data.local.entity.TareaEntity
import com.upp.gestortareas.data.repository.TareaRepository
import com.upp.gestortareas.domain.model.EstadoFiltro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ListaTareasUiState(
    val tareasVisibles: List<TareaEntity> = emptyList(),
    val totalTareas: Int = 0,
    val pendientes: Int = 0,
    val completadas: Int = 0,
    val busqueda: String = "",
    val filtroSeleccionado: EstadoFiltro = EstadoFiltro.TODAS,
    val tareaPendienteEliminar: TareaEntity? = null,
    val mensajeUsuario: String? = null,
    val cargando: Boolean = true
)

class ListaTareasViewModel(
    private val repository: TareaRepository
) : ViewModel() {

    private val busquedaFlow = MutableStateFlow("")
    private val filtroFlow = MutableStateFlow(EstadoFiltro.TODAS)
    private val tareaAEliminarFlow = MutableStateFlow<TareaEntity?>(null)
    private val mensajeFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ListaTareasUiState> = combine(
        repository.observarTareas(),
        busquedaFlow,
        filtroFlow,
        tareaAEliminarFlow,
        mensajeFlow
    ) { todasLasTareas, textoBusqueda, filtro, tareaEliminar, mensaje ->
        val consulta = textoBusqueda.trim().lowercase()

        val filtradas = todasLasTareas.filter { tarea ->
            val cumpleEstado = when (filtro) {
                EstadoFiltro.TODAS -> true
                EstadoFiltro.PENDIENTES -> !tarea.completada
                EstadoFiltro.COMPLETADAS -> tarea.completada
            }
            val cumpleBusqueda = consulta.isEmpty() ||
                tarea.titulo.lowercase().contains(consulta) ||
                tarea.materia.lowercase().contains(consulta) ||
                tarea.descripcion.lowercase().contains(consulta)
            cumpleEstado && cumpleBusqueda
        }

        val totalCompletadas = todasLasTareas.count { it.completada }
        val totalPendientes = todasLasTareas.size - totalCompletadas

        ListaTareasUiState(
            tareasVisibles = filtradas,
            totalTareas = todasLasTareas.size,
            pendientes = totalPendientes,
            completadas = totalCompletadas,
            busqueda = textoBusqueda,
            filtroSeleccionado = filtro,
            tareaPendienteEliminar = tareaEliminar,
            mensajeUsuario = mensaje,
            cargando = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ListaTareasUiState()
    )

    fun actualizarBusqueda(texto: String) {
        busquedaFlow.value = texto
    }

    fun seleccionarFiltro(filtro: EstadoFiltro) {
        filtroFlow.value = filtro
    }

    fun alternarCompletada(tarea: TareaEntity) {
        viewModelScope.launch {
            try {
                val nuevoEstado = !tarea.completada
                repository.cambiarEstadoCompletada(tarea, nuevoEstado)
                mensajeFlow.value = if (nuevoEstado) {
                    "Tarea marcada como completada."
                } else {
                    "Tarea marcada como pendiente."
                }
            } catch (e: Exception) {
                mensajeFlow.value = "No se pudo actualizar el estado de la tarea."
            }
        }
    }

    fun solicitarEliminacion(tarea: TareaEntity) {
        tareaAEliminarFlow.value = tarea
    }

    fun cancelarEliminacion() {
        tareaAEliminarFlow.value = null
    }

    fun confirmarEliminacion() {
        val tarea = tareaAEliminarFlow.value ?: return
        viewModelScope.launch {
            try {
                val eliminada = repository.eliminarTarea(tarea)
                tareaAEliminarFlow.value = null
                mensajeFlow.value = if (eliminada) {
                    "Tarea «${tarea.titulo}» eliminada correctamente."
                } else {
                    "El registro ya no existe en la base de datos."
                }
            } catch (e: Exception) {
                tareaAEliminarFlow.value = null
                mensajeFlow.value = "Error al eliminar la tarea."
            }
        }
    }

    fun mostrarMensaje(mensaje: String) {
        mensajeFlow.value = mensaje
    }

    fun consumirMensaje() {
        mensajeFlow.value = null
    }

    companion object {
        fun factory(repository: TareaRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ListaTareasViewModel(repository) as T
                }
            }
        }
    }
}
