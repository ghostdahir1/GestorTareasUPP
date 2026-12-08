package com.upp.gestortareas.domain.model

enum class PrioridadTarea(val etiqueta: String, val orden: Int) {
    ALTA("Alta", 1),
    MEDIA("Media", 2),
    BAJA("Baja", 3);

    companion object {
        fun fromNombre(valor: String): PrioridadTarea {
            return entries.firstOrNull { it.name.equals(valor, ignoreCase = true) } ?: MEDIA
        }
    }
}
