package com.upp.gestortareas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.upp.gestortareas.ui.navigation.AppNavGraph
import com.upp.gestortareas.ui.theme.GestorTareasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as GestorTareasApp).tareaRepository

        setContent {
            GestorTareasTheme {
                AppNavGraph(repository = repository)
            }
        }
    }
}
