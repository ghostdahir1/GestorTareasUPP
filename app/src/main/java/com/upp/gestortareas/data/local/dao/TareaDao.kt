package com.upp.gestortareas.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.upp.gestortareas.data.local.entity.TareaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TareaDao {

    @Query("SELECT * FROM tareas ORDER BY completada ASC, fecha_actualizacion DESC")
    fun observarTodas(): Flow<List<TareaEntity>>

    @Query("SELECT * FROM tareas WHERE id = :id LIMIT 1")
    fun observarPorId(id: Long): Flow<TareaEntity?>

    @Query("SELECT * FROM tareas WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Long): TareaEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(tarea: TareaEntity): Long

    @Update
    suspend fun actualizar(tarea: TareaEntity): Int

    @Delete
    suspend fun eliminar(tarea: TareaEntity): Int

    @Query("DELETE FROM tareas WHERE id = :id")
    suspend fun eliminarPorId(id: Long): Int
}
