package com.upp.gestortareas.data.repository

import com.upp.gestortareas.data.local.dao.TareaDao
import com.upp.gestortareas.data.local.entity.TareaEntity
import kotlinx.coroutines.flow.Flow

class TareaRepository(
    private val tareaDao: TareaDao
) {
    fun observarTareas(): Flow<List<TareaEntity>> = tareaDao.observarTodas()

    fun observarTareaPorId(id: Long): Flow<TareaEntity?> = tareaDao.observarPorId(id)

    suspend fun obtenerTareaPorId(id: Long): TareaEntity? = tareaDao.obtenerPorId(id)

    suspend fun crearTarea(tarea: TareaEntity): Long {
        val ahora = System.currentTimeMillis()
        return tareaDao.insertar(
            tarea.copy(
                id = 0L,
                fechaCreacion = ahora,
                fechaActualizacion = ahora
            )
        )
    }

    suspend fun actualizarTarea(tarea: TareaEntity): Boolean {
        val filasAfectadas = tareaDao.actualizar(
            tarea.copy(fechaActualizacion = System.currentTimeMillis())
        )
        return filasAfectadas > 0
    }

    suspend fun cambiarEstadoCompletada(tarea: TareaEntity, completada: Boolean): Boolean {
        return actualizarTarea(tarea.copy(completada = completada))
    }

    suspend fun eliminarTarea(tarea: TareaEntity): Boolean {
        return tareaDao.eliminar(tarea) > 0
    }

    suspend fun eliminarTareaPorId(id: Long): Boolean {
        return tareaDao.eliminarPorId(id) > 0
    }
}
