package com.upp.gestortareas.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.upp.gestortareas.domain.model.PrioridadTarea
import com.upp.gestortareas.ui.theme.PrioridadAltaColor
import com.upp.gestortareas.ui.theme.PrioridadAltaFondo
import com.upp.gestortareas.ui.theme.PrioridadBajaColor
import com.upp.gestortareas.ui.theme.PrioridadBajaFondo
import com.upp.gestortareas.ui.theme.PrioridadMediaColor
import com.upp.gestortareas.ui.theme.PrioridadMediaFondo

@Composable
fun PriorityBadge(
    prioridad: PrioridadTarea,
    modifier: Modifier = Modifier
) {
    val (fondo, textoColor) = coloresPrioridad(prioridad)

    Surface(
        modifier = modifier,
        color = fondo,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = "Prioridad ${prioridad.etiqueta}",
            color = textoColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PrioritySelector(
    prioridadSeleccionada: PrioridadTarea,
    onSeleccionar: (PrioridadTarea) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PrioridadTarea.entries.forEach { prioridad ->
            val seleccionada = prioridad == prioridadSeleccionada
            val (fondo, textoColor) = coloresPrioridad(prioridad)

            FilterChip(
                selected = seleccionada,
                onClick = { onSeleccionar(prioridad) },
                modifier = Modifier.weight(1f),
                label = {
                    Text(
                        text = prioridad.etiqueta,
                        fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = fondo,
                    selectedLabelColor = textoColor
                )
            )
        }
    }
}

private fun coloresPrioridad(prioridad: PrioridadTarea): Pair<Color, Color> {
    return when (prioridad) {
        PrioridadTarea.ALTA -> PrioridadAltaFondo to PrioridadAltaColor
        PrioridadTarea.MEDIA -> PrioridadMediaFondo to PrioridadMediaColor
        PrioridadTarea.BAJA -> PrioridadBajaFondo to PrioridadBajaColor
    }
}
