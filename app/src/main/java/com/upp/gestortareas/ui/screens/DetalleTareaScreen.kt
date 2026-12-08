package com.upp.gestortareas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upp.gestortareas.ui.components.ConfirmDeleteDialog
import com.upp.gestortareas.ui.components.EmptyStateView
import com.upp.gestortareas.ui.components.PriorityBadge
import com.upp.gestortareas.ui.viewmodel.DetalleTareaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleTareaScreen(
    viewModel: DetalleTareaViewModel,
    mensajeExterno: String?,
    onConsumirMensajeExterno: () -> Unit,
    onRegresar: () -> Unit,
    onEditar: (Long) -> Unit,
    onEliminadaConMensaje: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(mensajeExterno) {
        if (!mensajeExterno.isNullOrBlank()) {
            viewModel.mostrarMensaje(mensajeExterno)
            onConsumirMensajeExterno()
        }
    }

    LaunchedEffect(uiState.mensajeUsuario) {
        val mensaje = uiState.mensajeUsuario
        if (!mensaje.isNullOrBlank()) {
            snackbarHostState.showSnackbar(mensaje)
            viewModel.consumirMensaje()
        }
    }

    LaunchedEffect(uiState.mensajeEliminada) {
        uiState.mensajeEliminada?.let(onEliminadaConMensaje)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de tarea") },
                navigationIcon = {
                    IconButton(onClick = onRegresar) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                },
                actions = {
                    uiState.tarea?.let { tarea ->
                        IconButton(onClick = { onEditar(tarea.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Editar tarea"
                            )
                        }
                        IconButton(onClick = viewModel::solicitarEliminacion) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Eliminar tarea",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        val tarea = uiState.tarea
        when {
            uiState.cargando -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            tarea == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        titulo = "Tarea no encontrada",
                        subtitulo = "Es posible que el registro haya sido eliminado."
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PriorityBadge(prioridad = tarea.obtenerPrioridad())
                                Text(
                                    text = if (tarea.completada) "Completada" else "Pendiente",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (tarea.completada) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.tertiary
                                    }
                                )
                            }

                            Text(
                                text = tarea.titulo,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            HorizontalDivider()

                            DetalleFila(
                                icono = Icons.Outlined.School,
                                etiqueta = "Materia / Asignatura",
                                valor = tarea.materia
                            )

                            DetalleFila(
                                icono = Icons.Outlined.CalendarToday,
                                etiqueta = "Fecha de entrega",
                                valor = tarea.fechaEntrega
                            )

                            DetalleFila(
                                icono = Icons.Outlined.Percent,
                                etiqueta = "Ponderación",
                                valor = tarea.ponderacion?.let { "$it% de la calificación" }
                                    ?: "Sin ponderación asignada"
                            )

                            DetalleFila(
                                icono = Icons.Outlined.Description,
                                etiqueta = "Descripción",
                                valor = tarea.descripcion.ifBlank { "Sin descripción adicional." }
                            )

                            HorizontalDivider()

                            DetalleFila(
                                icono = Icons.Outlined.Schedule,
                                etiqueta = "Última actualización",
                                valor = formatearFechaHora(tarea.fechaActualizacion)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = viewModel::alternarCompletada,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (tarea.completada) {
                                Icons.Outlined.RadioButtonUnchecked
                            } else {
                                Icons.Outlined.CheckCircleOutline
                            },
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (tarea.completada) {
                                "Marcar como pendiente"
                            } else {
                                "Marcar como completada"
                            }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = viewModel::solicitarEliminacion,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Eliminar")
                        }

                        Button(
                            onClick = { onEditar(tarea.id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Editar")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    val tareaActual = uiState.tarea
    if (uiState.mostrarDialogoEliminar && tareaActual != null) {
        ConfirmDeleteDialog(
            tituloTarea = tareaActual.titulo,
            onConfirmar = viewModel::confirmarEliminacion,
            onCancelar = viewModel::cancelarEliminacion
        )
    }
}

@Composable
private fun DetalleFila(
    icono: ImageVector,
    etiqueta: String,
    valor: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = valor,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun formatearFechaHora(timestamp: Long): String {
    val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return formato.format(Date(timestamp))
}
