package com.upp.gestortareas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upp.gestortareas.ui.components.EmptyStateView
import com.upp.gestortareas.ui.components.PrioritySelector
import com.upp.gestortareas.ui.components.ValidatedTextField
import com.upp.gestortareas.ui.viewmodel.FormularioTareaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioTareaScreen(
    viewModel: FormularioTareaViewModel,
    onCancelar: () -> Unit,
    onGuardadoExitoso: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var mostrarDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.mensajeError) {
        val error = uiState.mensajeError
        if (!error.isNullOrBlank()) {
            snackbarHostState.showSnackbar(error)
            viewModel.consumirMensajeError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (uiState.esEdicion) "Editar tarea" else "Nueva tarea")
                },
                navigationIcon = {
                    IconButton(onClick = onCancelar) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Cancelar"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        when {
            uiState.cargandoInicial -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.registroNoEncontrado -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        titulo = "Registro no disponible",
                        subtitulo = "No se encontró la tarea que intentas editar."
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Los campos marcados con * son obligatorios.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    ValidatedTextField(
                        value = uiState.titulo,
                        onValueChange = viewModel::onTituloChange,
                        label = "Título de la tarea *",
                        placeholder = "Ej. Práctica de Room Database",
                        errorText = uiState.tituloError,
                        helperText = "${uiState.titulo.trim().length}/80 caracteres",
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences
                        ),
                        leadingIcon = {
                            Icon(Icons.Outlined.Title, contentDescription = null)
                        }
                    )

                    ValidatedTextField(
                        value = uiState.materia,
                        onValueChange = viewModel::onMateriaChange,
                        label = "Materia / Asignatura *",
                        placeholder = "Ej. Programación para Móviles II",
                        errorText = uiState.materiaError,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words
                        ),
                        leadingIcon = {
                            Icon(Icons.Outlined.School, contentDescription = null)
                        }
                    )

                    ValidatedTextField(
                        value = uiState.fechaEntrega,
                        onValueChange = viewModel::onFechaEntregaChange,
                        label = "Fecha de entrega (DD/MM/AAAA) *",
                        placeholder = "Ej. 18/12/2026",
                        errorText = uiState.fechaEntregaError,
                        helperText = "Escribe la fecha o usa el botón del calendario.",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        leadingIcon = {
                            Icon(Icons.Outlined.CalendarMonth, contentDescription = null)
                        },
                        trailingIcon = {
                            IconButton(onClick = { mostrarDatePicker = true }) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarMonth,
                                    contentDescription = "Seleccionar fecha en calendario",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Prioridad",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        PrioritySelector(
                            prioridadSeleccionada = uiState.prioridad,
                            onSeleccionar = viewModel::onPrioridadChange
                        )
                    }

                    ValidatedTextField(
                        value = uiState.ponderacionTexto,
                        onValueChange = viewModel::onPonderacionChange,
                        label = "Ponderación % (opcional)",
                        placeholder = "Ej. 25",
                        errorText = uiState.ponderacionError,
                        helperText = "Valor numérico entre 1 y 100.",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        leadingIcon = {
                            Icon(Icons.Outlined.Percent, contentDescription = null)
                        }
                    )

                    ValidatedTextField(
                        value = uiState.descripcion,
                        onValueChange = viewModel::onDescripcionChange,
                        label = "Descripción / Notas (opcional)",
                        placeholder = "Detalles, entregables o enlaces de estudio...",
                        errorText = uiState.descripcionError,
                        helperText = "${uiState.descripcion.trim().length}/300 caracteres",
                        singleLine = false,
                        minLines = 3,
                        maxLines = 5,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences
                        ),
                        leadingIcon = {
                            Icon(Icons.Outlined.Description, contentDescription = null)
                        }
                    )

                    if (uiState.esEdicion) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Estado de entrega",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = if (uiState.completada) "Completada" else "Pendiente",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = uiState.completada,
                                    onCheckedChange = viewModel::onCompletadaChange
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCancelar,
                            modifier = Modifier.weight(1f),
                            enabled = !uiState.guardando
                        ) {
                            Text("Cancelar")
                        }

                        Button(
                            onClick = { viewModel.guardarTarea(onGuardadoExitoso) },
                            modifier = Modifier.weight(1f),
                            enabled = !uiState.guardando
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Save,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (uiState.esEdicion) "Actualizar" else "Guardar"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (mostrarDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millisUtc ->
                            viewModel.onFechaEntregaChange(formatearFechaUtc(millisUtc))
                        }
                        mostrarDatePicker = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun formatearFechaUtc(millisUtc: Long): String {
    val formato = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formato.format(Date(millisUtc))
}
