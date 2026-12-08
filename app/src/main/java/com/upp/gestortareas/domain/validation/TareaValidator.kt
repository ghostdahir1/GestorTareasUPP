package com.upp.gestortareas.domain.validation

data class ResultadoValidacionTarea(
    val tituloError: String? = null,
    val materiaError: String? = null,
    val fechaEntregaError: String? = null,
    val ponderacionError: String? = null,
    val descripcionError: String? = null
) {
    val esValido: Boolean
        get() = tituloError == null &&
            materiaError == null &&
            fechaEntregaError == null &&
            ponderacionError == null &&
            descripcionError == null
}

object TareaValidator {

    private val FECHA_REGEX = Regex("""^(\d{2})/(\d{2})/(\d{4})$""")

    fun validar(
        titulo: String,
        materia: String,
        fechaEntrega: String,
        ponderacionTexto: String,
        descripcion: String
    ): ResultadoValidacionTarea {
        return ResultadoValidacionTarea(
            tituloError = validarTitulo(titulo),
            materiaError = validarMateria(materia),
            fechaEntregaError = validarFechaEntrega(fechaEntrega),
            ponderacionError = validarPonderacion(ponderacionTexto),
            descripcionError = validarDescripcion(descripcion)
        )
    }

    fun validarTitulo(titulo: String): String? {
        val limpio = titulo.trim()
        return when {
            limpio.isEmpty() -> "El título de la tarea es obligatorio."
            limpio.length < 3 -> "El título debe tener al menos 3 caracteres."
            limpio.length > 80 -> "El título no puede superar los 80 caracteres."
            else -> null
        }
    }

    fun validarMateria(materia: String): String? {
        val limpia = materia.trim()
        return when {
            limpia.isEmpty() -> "La materia o asignatura es obligatoria."
            limpia.length < 2 -> "La materia debe tener al menos 2 caracteres."
            limpia.length > 60 -> "La materia no puede superar los 60 caracteres."
            else -> null
        }
    }

    fun validarFechaEntrega(fechaEntrega: String): String? {
        val limpia = fechaEntrega.trim()
        if (limpia.isEmpty()) {
            return "La fecha de entrega es obligatoria."
        }
        val match = FECHA_REGEX.matchEntire(limpia)
            ?: return "Usa el formato DD/MM/AAAA (ejemplo: 15/12/2026)."

        val dia = match.groupValues[1].toIntOrNull() ?: return "Día inválido."
        val mes = match.groupValues[2].toIntOrNull() ?: return "Mes inválido."
        val anio = match.groupValues[3].toIntOrNull() ?: return "Año inválido."

        if (anio !in 2020..2100) {
            return "El año debe estar entre 2020 y 2100."
        }
        if (mes !in 1..12) {
            return "El mes debe estar entre 01 y 12."
        }
        val maxDiasMes = diasEnMes(mes, anio)
        if (dia !in 1..maxDiasMes) {
            return "La fecha $limpia no existe en el calendario."
        }
        return null
    }

    fun validarPonderacion(ponderacionTexto: String): String? {
        val limpia = ponderacionTexto.trim()
        if (limpia.isEmpty()) return null
        val numero = limpia.toIntOrNull()
            ?: return "Ingresa solo números enteros (1 a 100)."
        if (numero !in 1..100) {
            return "La ponderación debe estar entre 1% y 100%."
        }
        return null
    }

    fun validarDescripcion(descripcion: String): String? {
        return if (descripcion.trim().length > 300) {
            "La descripción no puede superar los 300 caracteres."
        } else {
            null
        }
    }

    private fun diasEnMes(mes: Int, anio: Int): Int {
        return when (mes) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (esBisiesto(anio)) 29 else 28
            else -> 0
        }
    }

    private fun esBisiesto(anio: Int): Boolean {
        return (anio % 4 == 0 && anio % 100 != 0) || (anio % 400 == 0)
    }
}
