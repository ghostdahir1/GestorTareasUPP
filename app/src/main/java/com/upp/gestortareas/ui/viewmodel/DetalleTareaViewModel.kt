package com.upp.gestortareas.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.upp.gestortareas.data.local.entity.TareaEntity
import com.upp.gestortareas.data.repository.TareaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetalleTareaUiState(
    val tarea: TareaEntity? = null,
    val cargando: Boolean = true,
    val mostrarDialogoEliminar: Boolean = false,
    val mensajeUsuario: String? = null,
    val mensajeEliminada: String? = null
)

class DetalleTareaViewModel(
    tareaId: Long,
    private val repository: TareaRepository
) : ViewModel() {

    private val mostrarDialogoFlow = MutableStateFlow(false)
    private val mensajeFlow = MutableStateFlow<String?>(null)
    private val eliminadaFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DetalleTareaUiState> = combine(
        repository.observarTareaPorId(tareaId),
        mostrarDialogoFlow,
        mensajeFlow,
        eliminadaFlow
    ) { tarea, mostrarDialogo, mensaje, eliminada ->
        DetalleTareaUiState(
            tarea = tarea,
            cargando = false,
            mostrarDialogoEliminar = mostrarDialogo,
            mensajeUsuario = mensaje,
            mensajeEliminada = eliminada
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetalleTareaUiState()
    )

    fun alternarCompletada() {
        val tareaActual = uiState.value.tarea ?: return
        viewModelScope.launch {
            try {
                val nuevoEstado = !tareaActual.completada
                val actualizada = repository.cambiarEstadoCompletada(tareaActual, nuevoEstado)
                mensajeFlow.value = when {
                    !actualizada -> "El registro ya no existe en la base de datos."
                    nuevoEstado -> "Tarea marcada como completada."
                    else -> "Tarea marcada como pendiente."
                }
            } catch (_: Exception) {
                mensajeFlow.value = "No se pudo actualizar el estado."
            }
        }
    }

    fun solicitarEliminacion() {
        mostrarDialogoFlow.value = true
    }

    fun cancelarEliminacion() {
        mostrarDialogoFlow.value = false
    }

    fun confirmarEliminacion() {
        val tareaActual = uiState.value.tarea ?: return
        // Cerrar el diálogo antes de lanzar evita una segunda eliminación por doble toque.
        mostrarDialogoFlow.value = false
        viewModelScope.launch {
            try {
                if (repository.eliminarTarea(tareaActual)) {
                    eliminadaFlow.value = "Tarea «${tareaActual.titulo}» eliminada correctamente."
                } else {
                    mensajeFlow.value = "No se pudo eliminar el registro."
                }
            } catch (_: Exception) {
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
        fun factory(tareaId: Long, repository: TareaRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DetalleTareaViewModel(tareaId, repository) as T
                }
            }
        }
    }
}
