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
    val mensajeUsuario: String? = null
)

class DetalleTareaViewModel(
    private val tareaId: Long,
    private val repository: TareaRepository
) : ViewModel() {

    private val mostrarDialogoFlow = MutableStateFlow(false)
    private val mensajeFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DetalleTareaUiState> = combine(
        repository.observarTareaPorId(tareaId),
        mostrarDialogoFlow,
        mensajeFlow
    ) { tarea, mostrarDialogo, mensaje ->
        DetalleTareaUiState(
            tarea = tarea,
            cargando = false,
            mostrarDialogoEliminar = mostrarDialogo,
            mensajeUsuario = mensaje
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
                repository.cambiarEstadoCompletada(tareaActual, nuevoEstado)
                mensajeFlow.value = if (nuevoEstado) {
                    "Tarea marcada como completada."
                } else {
                    "Tarea marcada como pendiente."
                }
            } catch (e: Exception) {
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

    fun confirmarEliminacion(onEliminada: (String) -> Unit) {
        val tareaActual = uiState.value.tarea ?: return
        viewModelScope.launch {
            try {
                val eliminada = repository.eliminarTarea(tareaActual)
                mostrarDialogoFlow.value = false
                if (eliminada) {
                    onEliminada("Tarea «${tareaActual.titulo}» eliminada correctamente.")
                } else {
                    mensajeFlow.value = "No se pudo eliminar el registro."
                }
            } catch (e: Exception) {
                mostrarDialogoFlow.value = false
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
