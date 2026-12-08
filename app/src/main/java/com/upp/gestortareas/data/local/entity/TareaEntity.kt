package com.upp.gestortareas.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.upp.gestortareas.domain.model.PrioridadTarea

@Entity(tableName = "tareas")
data class TareaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "titulo")
    val titulo: String,
    @ColumnInfo(name = "materia")
    val materia: String,
    @ColumnInfo(name = "descripcion")
    val descripcion: String = "",
    @ColumnInfo(name = "fecha_entrega")
    val fechaEntrega: String,
    @ColumnInfo(name = "prioridad")
    val prioridad: String = PrioridadTarea.MEDIA.name,
    @ColumnInfo(name = "ponderacion")
    val ponderacion: Int? = null,
    @ColumnInfo(name = "completada")
    val completada: Boolean = false,
    @ColumnInfo(name = "fecha_creacion")
    val fechaCreacion: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis()
) {
    fun obtenerPrioridad(): PrioridadTarea = PrioridadTarea.fromNombre(prioridad)
}
