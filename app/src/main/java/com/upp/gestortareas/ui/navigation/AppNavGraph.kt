package com.upp.gestortareas.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.upp.gestortareas.data.repository.TareaRepository
import com.upp.gestortareas.ui.screens.DetalleTareaScreen
import com.upp.gestortareas.ui.screens.FormularioTareaScreen
import com.upp.gestortareas.ui.screens.ListaTareasScreen
import com.upp.gestortareas.ui.viewmodel.DetalleTareaViewModel
import com.upp.gestortareas.ui.viewmodel.FormularioTareaViewModel
import com.upp.gestortareas.ui.viewmodel.ListaTareasViewModel

@Composable
fun AppNavGraph(
    repository: TareaRepository
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.LISTA_TAREAS
    ) {
        composable(route = AppRoutes.LISTA_TAREAS) { backStackEntry ->
            val listaViewModel: ListaTareasViewModel = viewModel(
                factory = ListaTareasViewModel.factory(repository)
            )
            val mensajeExterno by backStackEntry.savedStateHandle
                .getStateFlow<String?>(AppRoutes.RESULTADO_MENSAJE_KEY, null)
                .collectAsStateWithLifecycle()

            ListaTareasScreen(
                viewModel = listaViewModel,
                mensajeExterno = mensajeExterno,
                onConsumirMensajeExterno = {
                    backStackEntry.savedStateHandle.remove<String>(AppRoutes.RESULTADO_MENSAJE_KEY)
                },
                onCrearTarea = {
                    navController.navigate(AppRoutes.CREAR_TAREA)
                },
                onAbrirDetalle = { tareaId ->
                    navController.navigate(AppRoutes.detalleTarea(tareaId))
                },
                onEditarTarea = { tareaId ->
                    navController.navigate(AppRoutes.editarTarea(tareaId))
                }
            )
        }

        composable(route = AppRoutes.CREAR_TAREA) {
            val formularioViewModel: FormularioTareaViewModel = viewModel(
                factory = FormularioTareaViewModel.factory(
                    tareaId = null,
                    repository = repository
                )
            )

            FormularioTareaScreen(
                viewModel = formularioViewModel,
                onCancelar = { navController.popBackStack() },
                onGuardadoExitoso = { mensaje ->
                    navController.previousBackStackEntry?.savedStateHandle
                        ?.set(AppRoutes.RESULTADO_MENSAJE_KEY, mensaje)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = AppRoutes.EDITAR_TAREA,
            arguments = listOf(
                navArgument(AppRoutes.ARG_TAREA_ID) { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val tareaId = backStackEntry.arguments?.getLong(AppRoutes.ARG_TAREA_ID) ?: -1L
            val formularioViewModel: FormularioTareaViewModel = viewModel(
                factory = FormularioTareaViewModel.factory(
                    tareaId = tareaId,
                    repository = repository
                )
            )

            FormularioTareaScreen(
                viewModel = formularioViewModel,
                onCancelar = { navController.popBackStack() },
                onGuardadoExitoso = { mensaje ->
                    navController.previousBackStackEntry?.savedStateHandle
                        ?.set(AppRoutes.RESULTADO_MENSAJE_KEY, mensaje)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = AppRoutes.DETALLE_TAREA,
            arguments = listOf(
                navArgument(AppRoutes.ARG_TAREA_ID) { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val tareaId = backStackEntry.arguments?.getLong(AppRoutes.ARG_TAREA_ID) ?: -1L
            val detalleViewModel: DetalleTareaViewModel = viewModel(
                factory = DetalleTareaViewModel.factory(
                    tareaId = tareaId,
                    repository = repository
                )
            )
            val mensajeExterno by backStackEntry.savedStateHandle
                .getStateFlow<String?>(AppRoutes.RESULTADO_MENSAJE_KEY, null)
                .collectAsStateWithLifecycle()

            DetalleTareaScreen(
                viewModel = detalleViewModel,
                mensajeExterno = mensajeExterno,
                onConsumirMensajeExterno = {
                    backStackEntry.savedStateHandle.remove<String>(AppRoutes.RESULTADO_MENSAJE_KEY)
                },
                onRegresar = { navController.popBackStack() },
                onEditar = { id ->
                    navController.navigate(AppRoutes.editarTarea(id))
                },
                onEliminadaConMensaje = { mensaje ->
                    navController.previousBackStackEntry?.savedStateHandle
                        ?.set(AppRoutes.RESULTADO_MENSAJE_KEY, mensaje)
                    navController.popBackStack()
                }
            )
        }
    }
}
