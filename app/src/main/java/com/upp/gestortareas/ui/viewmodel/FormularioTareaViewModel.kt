package com.upp.gestortareas.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.upp.gestortareas.data.local.entity.TareaEntity
import com.upp.gestortareas.data.repository.TareaRepository
import com.upp.gestortareas.domain.model.PrioridadTarea
import com.upp.gestortareas.domain.validation.TareaValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormularioTareaUiState(
    val esEdicion: Boolean = false,
    val cargandoInicial: Boolean = false,
    val guardando: Boolean = false,
    val titulo: String = "",
    val materia: String = "",
    val descripcion: String = "",
    val fechaEntrega: String = "",
    val prioridad: PrioridadTarea = PrioridadTarea.MEDIA,
    val ponderacionTexto: String = "",
    val completada: Boolean = false,
    val tituloError: String? = null,
    val materiaError: String? = null,
    val fechaEntregaError: String? = null,
    val ponderacionError: String? = null,
    val descripcionError: String? = null,
    val mensajeError: String? = null,
    val registroNoEncontrado: Boolean = false
)

class FormularioTareaViewModel(
    private val tareaId: Long?,
    private val repository: TareaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        FormularioTareaUiState(
            esEdicion = tareaId != null,
            cargandoInicial = tareaId != null
        )
    )
    val uiState: StateFlow<FormularioTareaUiState> = _uiState.asStateFlow()

    private var fechaCreacionOriginal: Long = System.currentTimeMillis()

    init {
        if (tareaId != null) {
            cargarTareaExistente(tareaId)
        }
    }

    private fun cargarTareaExistente(id: Long) {
        viewModelScope.launch {
            try {
                val tarea = repository.obtenerTareaPorId(id)
                if (tarea != null) {
                    fechaCreacionOriginal = tarea.fechaCreacion
                    _uiState.update {
                        it.copy(
                            esEdicion = true,
                            cargandoInicial = false,
                            titulo = tarea.titulo,
                            materia = tarea.materia,
                            descripcion = tarea.descripcion,
                            fechaEntrega = tarea.fechaEntrega,
                            prioridad = tarea.obtenerPrioridad(),
                            ponderacionTexto = tarea.ponderacion?.toString().orEmpty(),
                            completada = tarea.completada,
                            registroNoEncontrado = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            cargandoInicial = false,
                            registroNoEncontrado = true,
                            mensajeError = "No se encontró el registro solicitado."
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargandoInicial = false,
                        mensajeError = "Error al cargar los datos de la tarea."
                    )
                }
            }
        }
    }

    fun onTituloChange(valor: String) {
        _uiState.update { it.copy(titulo = valor, tituloError = null) }
    }

    fun onMateriaChange(valor: String) {
        _uiState.update { it.copy(materia = valor, materiaError = null) }
    }

    fun onDescripcionChange(valor: String) {
        _uiState.update { it.copy(descripcion = valor, descripcionError = null) }
    }

    fun onFechaEntregaChange(valor: String) {
        _uiState.update { it.copy(fechaEntrega = valor, fechaEntregaError = null) }
    }

    fun onPrioridadChange(prioridad: PrioridadTarea) {
        _uiState.update { it.copy(prioridad = prioridad) }
    }

    fun onPonderacionChange(valor: String) {
        _uiState.update { it.copy(ponderacionTexto = valor, ponderacionError = null) }
    }

    fun onCompletadaChange(completada: Boolean) {
        _uiState.update { it.copy(completada = completada) }
    }

    fun consumirMensajeError() {
        _uiState.update { it.copy(mensajeError = null) }
    }

    fun guardarTarea(onGuardadoExitoso: (String) -> Unit) {
        val estadoActual = _uiState.value
        if (estadoActual.guardando) return

        val validacion = TareaValidator.validar(
            titulo = estadoActual.titulo,
            materia = estadoActual.materia,
            fechaEntrega = estadoActual.fechaEntrega,
            ponderacionTexto = estadoActual.ponderacionTexto,
            descripcion = estadoActual.descripcion
        )

        if (!validacion.esValido) {
            _uiState.update {
                it.copy(
                    tituloError = validacion.tituloError,
                    materiaError = validacion.materiaError,
                    fechaEntregaError = validacion.fechaEntregaError,
                    ponderacionError = validacion.ponderacionError,
                    descripcionError = validacion.descripcionError,
                    mensajeError = "Revisa los campos marcados en rojo antes de guardar."
                )
            }
            return
        }

        _uiState.update { it.copy(guardando = true, mensajeError = null) }

        viewModelScope.launch {
            try {
                val entidad = TareaEntity(
                    id = tareaId ?: 0L,
                    titulo = estadoActual.titulo.trim(),
                    materia = estadoActual.materia.trim(),
                    descripcion = estadoActual.descripcion.trim(),
                    fechaEntrega = estadoActual.fechaEntrega.trim(),
                    prioridad = estadoActual.prioridad.name,
                    ponderacion = estadoActual.ponderacionTexto.trim().toIntOrNull(),
                    completada = estadoActual.completada,
                    fechaCreacion = fechaCreacionOriginal
                )

                if (tareaId == null) {
                    repository.crearTarea(entidad)
                    _uiState.update { it.copy(guardando = false) }
                    onGuardadoExitoso("Tarea creada correctamente.")
                } else {
                    val actualizada = repository.actualizarTarea(entidad)
                    _uiState.update { it.copy(guardando = false) }
                    if (actualizada) {
                        onGuardadoExitoso("Tarea actualizada correctamente.")
                    } else {
                        _uiState.update {
                            it.copy(mensajeError = "No se encontró la tarea para actualizar.")
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        guardando = false,
                        mensajeError = "Ocurrió un error al guardar en la base de datos local."
                    )
                }
            }
        }
    }

    companion object {
        fun factory(tareaId: Long?, repository: TareaRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FormularioTareaViewModel(tareaId, repository) as T
                }
            }
        }
    }
}
