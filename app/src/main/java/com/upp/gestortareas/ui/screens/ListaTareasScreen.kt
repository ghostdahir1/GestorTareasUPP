package com.upp.gestortareas.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upp.gestortareas.domain.model.EstadoFiltro
import com.upp.gestortareas.ui.components.ConfirmDeleteDialog
import com.upp.gestortareas.ui.components.EmptyStateView
import com.upp.gestortareas.ui.components.SummaryStatsBar
import com.upp.gestortareas.ui.components.TareaCard
import com.upp.gestortareas.ui.viewmodel.ListaTareasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaTareasScreen(
    viewModel: ListaTareasViewModel,
    mensajeExterno: String?,
    onConsumirMensajeExterno: () -> Unit,
    onCrearTarea: () -> Unit,
    onAbrirDetalle: (Long) -> Unit,
    onEditarTarea: (Long) -> Unit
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Gestor de Tareas",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Agenda académica • Almacenamiento local",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCrearTarea,
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Crear tarea"
                    )
                },
                text = { Text("Nueva tarea") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            SummaryStatsBar(
                total = uiState.totalTareas,
                pendientes = uiState.pendientes,
                completadas = uiState.completadas
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = uiState.busqueda,
                onValueChange = viewModel::actualizarBusqueda,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar por título, materia o notas...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    if (uiState.busqueda.isNotEmpty()) {
                        IconButton(onClick = { viewModel.actualizarBusqueda("") }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Limpiar búsqueda"
                            )
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EstadoFiltro.entries.forEach { filtro ->
                    FilterChip(
                        selected = uiState.filtroSeleccionado == filtro,
                        onClick = { viewModel.seleccionarFiltro(filtro) },
                        label = { Text(filtro.etiqueta) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when {
                uiState.cargando -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.tareasVisibles.isEmpty() -> {
                    val sinRegistros = uiState.totalTareas == 0
                    EmptyStateView(
                        titulo = if (sinRegistros) {
                            "Aún no tienes tareas registradas"
                        } else {
                            "Sin coincidencias"
                        },
                        subtitulo = if (sinRegistros) {
                            "Presiona «Nueva tarea» para guardar tu primera actividad académica en la base de datos local."
                        } else {
                            "Prueba cambiando el filtro o limpiando la búsqueda."
                        }
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = uiState.tareasVisibles,
                            key = { it.id }
                        ) { tarea ->
                            TareaCard(
                                tarea = tarea,
                                onAbrirDetalle = { onAbrirDetalle(tarea.id) },
                                onAlternarCompletada = { viewModel.alternarCompletada(tarea) },
                                onEditar = { onEditarTarea(tarea.id) },
                                onEliminar = { viewModel.solicitarEliminacion(tarea) }
                            )
                        }
                    }
                }
            }
        }
    }

    uiState.tareaPendienteEliminar?.let { tareaAEliminar ->
        ConfirmDeleteDialog(
            tituloTarea = tareaAEliminar.titulo,
            onConfirmar = viewModel::confirmarEliminacion,
            onCancelar = viewModel::cancelarEliminacion
        )
    }
}
