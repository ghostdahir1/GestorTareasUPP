package com.upp.gestortareas

import android.app.Application
import com.upp.gestortareas.data.local.database.AppDatabase
import com.upp.gestortareas.data.repository.TareaRepository

class GestorTareasApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.obtenerInstancia(this)
    }

    val tareaRepository: TareaRepository by lazy {
        TareaRepository(database.tareaDao())
    }
}
