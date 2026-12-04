package com.erodriguez.sistema_tickets_si_cobra.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.erodriguez.sistema_tickets_si_cobra.presentation.screens.asignacion.AsignacionTicketsScreen
import com.erodriguez.sistema_tickets_si_cobra.presentation.screens.autoayuda.AutoayudaScreen
import com.erodriguez.sistema_tickets_si_cobra.presentation.screens.avisos.AvisosScreen
import com.erodriguez.sistema_tickets_si_cobra.presentation.screens.calificacion.CalificacionScreen
import com.erodriguez.sistema_tickets_si_cobra.presentation.screens.dashboard.DashboardScreen
import com.erodriguez.sistema_tickets_si_cobra.presentation.screens.dashboard.ExportarReporteScreen
import com.erodriguez.sistema_tickets_si_cobra.presentation.screens.detalle.ComentariosTicketScreen
import com.erodriguez.sistema_tickets_si_cobra.presentation.screens.detalle.DetalleTicketScreen
import com.erodriguez.sistema_tickets_si_cobra.presentation.screens.login.LoginScreen
import com.erodriguez.sistema_tickets_si_cobra.presentation.screens.nuevo_ticket.NuevoTicketPaso1Screen
import com.erodriguez.sistema_tickets_si_cobra.presentation.screens.nuevo_ticket.NuevoTicketPaso2Screen
import com.erodriguez.sistema_tickets_si_cobra.presentation.screens.perfil.PerfilScreen
import com.erodriguez.sistema_tickets_si_cobra.presentation.screens.recuperar.RecuperarPasswordScreen
import com.erodriguez.sistema_tickets_si_cobra.presentation.screens.tickets.MisTicketsScreen
import com.erodriguez.sistema_tickets_si_cobra.presentation.viewmodel.SicobraUiState
import com.erodriguez.sistema_tickets_si_cobra.presentation.viewmodel.SicobraViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    viewModel: SicobraViewModel,
    uiState: SicobraUiState
) {
    var areaTicket by remember { mutableStateOf("Campaña y Telefonía") }
    var categoriaTicket by remember { mutableStateOf("Marcador Predictivo") }
    var prioridadTicket by remember { mutableStateOf("Alta") }
    var asuntoTicket by remember { mutableStateOf("Falla de audio en llamadas de cobranza") }

    fun volverAMisTickets() {
        if (!navController.popBackStack(RutasNav.MIS_TICKETS, false)) {
            navController.navigate(RutasNav.MIS_TICKETS) {
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = RutasNav.LOGIN,
        modifier = Modifier
    ) {
        composable(RutasNav.LOGIN) {
            LoginScreen(
                cargando = uiState.cargandoLogin,
                errorMensaje = uiState.errorLogin,
                onLimpiarError = { viewModel.limpiarErrorLogin() },
                onIngresar = { correo, password, _ ->
                    viewModel.iniciarSesion(correo, password) { rolReal ->
                        val destino = if (rolReal == "Jefe de TI") RutasNav.DASHBOARD else RutasNav.MIS_TICKETS
                        navController.navigate(destino) {
                            popUpTo(RutasNav.LOGIN) { inclusive = true }
                        }
                    }
                },
                onOlvidePassword = {
                    navController.navigate(RutasNav.RECUPERAR_PASSWORD)
                }
            )
        }

        composable(RutasNav.RECUPERAR_PASSWORD) {
            RecuperarPasswordScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(RutasNav.MIS_TICKETS) {
            MisTicketsScreen(
                rolUsuario = uiState.rolUsuario,
                ticketsDto = uiState.tickets,
                cargando = uiState.cargandoTickets,
                errorMensaje = uiState.errorTickets,
                ticketRecienCreado = uiState.ticketRecienCreado,
                onRefrescar = { viewModel.recargarTickets() },
                onConsumirTicketCreado = { viewModel.consumirTicketCreado() },
                onAbrirAvisos = {
                    navController.navigate(RutasNav.AVISOS) {
                        launchSingleTop = true
                    }
                },
                onAbrirPerfil = {
                    navController.navigate(RutasNav.PERFIL) {
                        launchSingleTop = true
                    }
                },
                onTicketClick = { idOrCodigo ->
                    navController.navigate(RutasNav.detalleTicket(idOrCodigo))
                },
                onCalificarTicket = { idOrCodigo ->
                    navController.navigate(RutasNav.calificacion(idOrCodigo))
                },
                onAbrirPorAsignar = {
                    navController.navigate(RutasNav.POR_ASIGNAR)
                }
            )
        }

        composable(RutasNav.DASHBOARD) {
            DashboardScreen(
                ticketsDto = uiState.tickets,
                onExportarPdf = {
                    navController.navigate(RutasNav.EXPORTAR_REPORTE)
                },
                onAbrirPorAsignar = {
                    navController.navigate(RutasNav.POR_ASIGNAR)
                },
                onAbrirAvisos = {
                    navController.navigate(RutasNav.AVISOS) {
                        launchSingleTop = true
                    }
                },
                onAbrirPerfil = {
                    navController.navigate(RutasNav.PERFIL) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(RutasNav.AVISOS) {
            AvisosScreen(
                onAbrirDetalle = { codigo ->
                    navController.navigate(RutasNav.detalleTicket(codigo))
                },
                onAbrirPorAsignar = {
                    navController.navigate(RutasNav.POR_ASIGNAR)
                },
                onAbrirCalificacion = { codigo ->
                    navController.navigate(RutasNav.calificacion(codigo))
                },
                onAbrirPerfil = {
                    navController.navigate(RutasNav.PERFIL) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(RutasNav.PERFIL) {
            val abiertos = uiState.tickets.count { it.estado != "Cerrado" }
            PerfilScreen(
                usuario = uiState.usuarioActual,
                rolUsuario = uiState.rolUsuario,
                ticketsAbiertos = abiertos,
                onCerrarSesion = {
                    viewModel.cerrarSesion()
                    navController.navigate(RutasNav.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onCambiarPassword = {
                    navController.navigate(RutasNav.RECUPERAR_PASSWORD)
                },
                onAbrirAvisos = {
                    navController.navigate(RutasNav.AVISOS) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(RutasNav.NUEVO_TICKET_PASO_1) {
            LaunchedEffect(uiState.areas) {
                if (uiState.areas.isNotEmpty() && uiState.areas.none { it.nombre == areaTicket }) {
                    val primera = uiState.areas.first()
                    areaTicket = primera.nombre
                    if (primera.categorias.isNotEmpty()) {
                        categoriaTicket = primera.categorias.first()
                    }
                }
            }
            NuevoTicketPaso1Screen(
                areaSeleccionada = areaTicket,
                categoriaSeleccionada = categoriaTicket,
                prioridadSeleccionada = prioridadTicket,
                asunto = asuntoTicket,
                areasCatalogo = uiState.areas,
                articulosSugeridos = uiState.articulosSugeridos,
                onAreaChange = { nuevaArea ->
                    areaTicket = nuevaArea
                    val cats = uiState.areas.firstOrNull { it.nombre == nuevaArea }?.categorias
                    if (!cats.isNullOrEmpty()) {
                        categoriaTicket = cats.first()
                    }
                },
                onCategoriaChange = { categoriaTicket = it },
                onPrioridadChange = { prioridadTicket = it },
                onAsuntoChange = { asuntoTicket = it },
                onBuscarArticulos = { texto -> viewModel.buscarArticulos(texto) },
                onVolver = {
                    navController.popBackStack()
                },
                onContinuar = {
                    navController.navigate(RutasNav.NUEVO_TICKET_PASO_2)
                },
                onAbrirAutoayuda = { idArt ->
                    navController.navigate(RutasNav.autoayuda(idArt))
                }
            )
        }

        composable(RutasNav.NUEVO_TICKET_PASO_2) {
            NuevoTicketPaso2Screen(
                areaSeleccionada = areaTicket,
                categoriaSeleccionada = categoriaTicket,
                prioridadSeleccionada = prioridadTicket,
                enviando = uiState.creandoTicket,
                onVolver = {
                    navController.popBackStack()
                },
                onEditarClasificacion = {
                    navController.popBackStack()
                },
                onEnviarTicket = { descripcion ->
                    viewModel.crearTicket(
                        area = areaTicket,
                        categoria = categoriaTicket,
                        prioridad = prioridadTicket,
                        asunto = asuntoTicket,
                        descripcion = descripcion,
                        onCreado = { volverAMisTickets() },
                        onError = { volverAMisTickets() }
                    )
                }
            )
        }

        composable(RutasNav.AUTOAYUDA) { backStackEntry ->
            val idArt = backStackEntry.arguments?.getString("id") ?: "default"
            LaunchedEffect(idArt) {
                viewModel.cargarArticulo(idArt)
            }
            AutoayudaScreen(
                articulo = uiState.articuloDetalle,
                onVolver = {
                    navController.popBackStack()
                },
                onResuelto = { idArticulo ->
                    viewModel.marcarArticuloUtil(
                        idArticulo = idArticulo,
                        onExito = { volverAMisTickets() },
                        onError = { volverAMisTickets() }
                    )
                },
                onReportarTicket = {
                    navController.popBackStack()
                }
            )
        }

        composable(RutasNav.DETALLE_TICKET) { backStackEntry ->
            val codigo = backStackEntry.arguments?.getString("codigo") ?: "TKT-1024"
            LaunchedEffect(codigo) {
                viewModel.cargarDetalleTicket(codigo)
            }
            val ticketActual = uiState.ticketDetalle?.takeIf {
                it.idTickets == codigo || it.codigo == codigo
            } ?: uiState.tickets.firstOrNull { it.idTickets == codigo || it.codigo == codigo }

            DetalleTicketScreen(
                codigo = codigo,
                ticket = ticketActual,
                historial = uiState.historialDetalle,
                rolUsuario = uiState.rolUsuario,
                onVolver = {
                    navController.popBackStack()
                },
                onAbrirComentarios = { cod ->
                    navController.navigate(RutasNav.comentariosTicket(cod))
                },
                onAbrirPorAsignar = {
                    navController.navigate(RutasNav.POR_ASIGNAR)
                },
                onCambiarEstado = { nuevoEstado, solucion ->
                    val idReal = ticketActual?.idTickets ?: codigo
                    viewModel.actualizarEstadoTicket(
                        idTicket = idReal,
                        nuevoEstado = nuevoEstado,
                        solucion = solucion,
                        onExito = {},
                        onError = {}
                    )
                }
            )
        }

        composable(RutasNav.COMENTARIOS_TICKET) { backStackEntry ->
            val codigo = backStackEntry.arguments?.getString("codigo") ?: "TKT-1024"
            ComentariosTicketScreen(
                codigo = codigo,
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(RutasNav.POR_ASIGNAR) {
            AsignacionTicketsScreen(
                ticketsDto = uiState.tickets,
                tecnicosDto = uiState.tecnicos,
                onAsignarTecnico = { idTicket, idTecnico, nombreTecnico ->
                    viewModel.asignarTecnico(
                        idTicket = idTicket,
                        tecnicoId = idTecnico,
                        tecnicoNombre = nombreTecnico,
                        onExito = {},
                        onError = {}
                    )
                },
                onVolver = {
                    navController.popBackStack()
                },
                onVerDetalle = { idOrCodigo ->
                    navController.navigate(RutasNav.detalleTicket(idOrCodigo))
                }
            )
        }

        composable(RutasNav.EXPORTAR_REPORTE) {
            ExportarReporteScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(RutasNav.CALIFICACION) { backStackEntry ->
            val codigo = backStackEntry.arguments?.getString("codigo") ?: "TKT-2048"
            val ticketActual = uiState.tickets.firstOrNull {
                it.idTickets == codigo || it.codigo == codigo
            }
            CalificacionScreen(
                codigo = codigo,
                ticket = ticketActual,
                guardando = uiState.guardandoOperacion,
                onVolver = {
                    navController.popBackStack()
                },
                onCalificacionEnviada = { estrellas ->
                    val idReal = ticketActual?.idTickets ?: codigo
                    viewModel.calificarTicket(
                        idTicket = idReal,
                        estrellas = estrellas,
                        onExito = { volverAMisTickets() },
                        onError = { volverAMisTickets() }
                    )
                },
                onTicketReabierto = {
                    val idReal = ticketActual?.idTickets ?: codigo
                    viewModel.reabrirTicket(
                        idTicket = idReal,
                        onExito = { volverAMisTickets() },
                        onError = { volverAMisTickets() }
                    )
                }
            )
        }
    }
}
