package com.upp.gestortareas.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.upp.gestortareas.data.local.dao.TareaDao
import com.upp.gestortareas.data.local.entity.TareaEntity

@Database(
    entities = [TareaEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun tareaDao(): TareaDao

    companion object {
        private const val NOMBRE_BD = "gestor_tareas_upp.db"

        @Volatile
        private var instancia: AppDatabase? = null

        fun obtenerInstancia(context: Context): AppDatabase {
            return instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    NOMBRE_BD
                ).build().also { db ->
                    instancia = db
                }
            }
        }
    }
}
