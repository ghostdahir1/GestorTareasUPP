package com.upp.gestortareas.domain.validation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TareaValidatorTest {

    @Test
    fun `formulario valido pasa todas las validaciones`() {
        val resultado = TareaValidator.validar(
            titulo = "Proyecto CRUD con Room",
            materia = "Programación para Móviles II",
            fechaEntrega = "18/12/2026",
            ponderacionTexto = "40",
            descripcion = "Entregar código en GitHub y archivo APK."
        )

        assertTrue(resultado.esValido)
        assertNull(resultado.tituloError)
        assertNull(resultado.materiaError)
        assertNull(resultado.fechaEntregaError)
        assertNull(resultado.ponderacionError)
        assertNull(resultado.descripcionError)
    }

    @Test
    fun `campos obligatorios vacios devuelven errores claros`() {
        val resultado = TareaValidator.validar(
            titulo = "   ",
            materia = "",
            fechaEntrega = "",
            ponderacionTexto = "",
            descripcion = ""
        )

        assertFalse(resultado.esValido)
        assertNotNull(resultado.tituloError)
        assertNotNull(resultado.materiaError)
        assertNotNull(resultado.fechaEntregaError)
        assertNull(resultado.ponderacionError)
        assertNull(resultado.descripcionError)
    }

    @Test
    fun `fecha con formato invalido o inexistente es rechazada`() {
        assertNotNull(TareaValidator.validarFechaEntrega("2026-12-18"))
        assertNotNull(TareaValidator.validarFechaEntrega("31/02/2026"))
        assertNotNull(TareaValidator.validarFechaEntrega("29/02/2026"))
        assertNotNull(TareaValidator.validarFechaEntrega("15/13/2026"))
        assertNull(TareaValidator.validarFechaEntrega("29/02/2028"))
    }

    @Test
    fun `ponderacion fuera de rango o no numerica es rechazada`() {
        assertNotNull(TareaValidator.validarPonderacion("0"))
        assertNotNull(TareaValidator.validarPonderacion("101"))
        assertNotNull(TareaValidator.validarPonderacion("abc"))
        assertNull(TareaValidator.validarPonderacion("100"))
        assertNull(TareaValidator.validarPonderacion(""))
    }

    @Test
    fun `titulo demasiado corto o descripcion muy larga fallan`() {
        assertNotNull(TareaValidator.validarTitulo("AB"))
        assertNotNull(TareaValidator.validarDescripcion("x".repeat(301)))
    }
}
