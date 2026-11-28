package com.erodriguez.sistema_tickets_si_cobra.presentation.navigation

import androidx.compose.runtime.Composable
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

@Composable
fun AppNavigation(
    navController: NavHostController,
    rolUsuario: String,
    onRolSeleccionado: (String) -> Unit
) {
    var areaTicket by remember { mutableStateOf("Campaña y Telefonía") }
    var categoriaTicket by remember { mutableStateOf("Marcador Predictivo") }
    var prioridadTicket by remember { mutableStateOf("Alta") }
    var asuntoTicket by remember { mutableStateOf("Falla de audio en llamadas de cobranza") }
    var ticketRecienCreado by remember { mutableStateOf<String?>(null) }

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
                onIngresar = { rol ->
                    onRolSeleccionado(rol)
                    val destino = if (rol == "Jefe de TI") RutasNav.DASHBOARD else RutasNav.MIS_TICKETS
                    navController.navigate(destino) {
                        popUpTo(RutasNav.LOGIN) { inclusive = true }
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
                rolUsuario = rolUsuario,
                ticketRecienCreado = ticketRecienCreado,
                onConsumirTicketCreado = { ticketRecienCreado = null },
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
                onTicketClick = { codigo ->
                    navController.navigate(RutasNav.detalleTicket(codigo))
                },
                onCalificarTicket = { codigo ->
                    navController.navigate(RutasNav.calificacion(codigo))
                },
                onAbrirPorAsignar = {
                    navController.navigate(RutasNav.POR_ASIGNAR)
                }
            )
        }

        composable(RutasNav.DASHBOARD) {
            DashboardScreen(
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
            PerfilScreen(
                rolUsuario = rolUsuario,
                onCerrarSesion = {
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
            NuevoTicketPaso1Screen(
                areaSeleccionada = areaTicket,
                categoriaSeleccionada = categoriaTicket,
                prioridadSeleccionada = prioridadTicket,
                asunto = asuntoTicket,
                onAreaChange = { areaTicket = it },
                onCategoriaChange = { categoriaTicket = it },
                onPrioridadChange = { prioridadTicket = it },
                onAsuntoChange = { asuntoTicket = it },
                onVolver = {
                    navController.popBackStack()
                },
                onContinuar = {
                    navController.navigate(RutasNav.NUEVO_TICKET_PASO_2)
                },
                onAbrirAutoayuda = {
                    navController.navigate(RutasNav.AUTOAYUDA)
                }
            )
        }

        composable(RutasNav.NUEVO_TICKET_PASO_2) {
            NuevoTicketPaso2Screen(
                areaSeleccionada = areaTicket,
                categoriaSeleccionada = categoriaTicket,
                prioridadSeleccionada = prioridadTicket,
                onVolver = {
                    navController.popBackStack()
                },
                onEditarClasificacion = {
                    navController.popBackStack()
                },
                onEnviarTicket = {
                    ticketRecienCreado = "TKT-2048"
                    volverAMisTickets()
                }
            )
        }

        composable(RutasNav.AUTOAYUDA) {
            AutoayudaScreen(
                onVolver = {
                    navController.popBackStack()
                },
                onResuelto = {
                    volverAMisTickets()
                },
                onReportarTicket = {
                    navController.popBackStack()
                }
            )
        }

        composable(RutasNav.DETALLE_TICKET) { backStackEntry ->
            val codigo = backStackEntry.arguments?.getString("codigo") ?: "TKT-1024"
            DetalleTicketScreen(
                codigo = codigo,
                rolUsuario = rolUsuario,
                onVolver = {
                    navController.popBackStack()
                },
                onAbrirComentarios = { cod ->
                    navController.navigate(RutasNav.comentariosTicket(cod))
                },
                onAbrirPorAsignar = {
                    navController.navigate(RutasNav.POR_ASIGNAR)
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
                onVolver = {
                    navController.popBackStack()
                },
                onVerDetalle = { codigo ->
                    navController.navigate(RutasNav.detalleTicket(codigo))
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
            CalificacionScreen(
                codigo = codigo,
                onVolver = {
                    navController.popBackStack()
                },
                onCalificacionEnviada = {
                    volverAMisTickets()
                },
                onTicketReabierto = {
                    volverAMisTickets()
                }
            )
        }
    }
}
