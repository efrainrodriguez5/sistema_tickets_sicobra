package com.erodriguez.sistema_tickets_si_cobra.presentation.screens.tickets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erodriguez.sistema_tickets_si_cobra.R
import com.erodriguez.sistema_tickets_si_cobra.data.remote.TicketDto
import com.erodriguez.sistema_tickets_si_cobra.presentation.common.EtiquetaChip
import com.erodriguez.sistema_tickets_si_cobra.presentation.common.TicketItem
import com.erodriguez.sistema_tickets_si_cobra.presentation.common.TicketVisual
import com.erodriguez.sistema_tickets_si_cobra.presentation.common.obtenerTicketsMuestra
import com.erodriguez.sistema_tickets_si_cobra.presentation.viewmodel.calcularTextoSla
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.AzulOscuro
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.AzulPrincipal
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.AzulSuave
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.BordeSuave
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.CelesteBadge
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.FondoPantalla
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.RojoAlerta
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.RojoError
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.RojoFondo
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.RojoSuave
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.TextoPrincipal
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.TextoSecundario
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.VerdeExito

@Composable
fun MisTicketsScreen(
    rolUsuario: String,
    ticketsDto: List<TicketDto>,
    cargando: Boolean,
    errorMensaje: String?,
    ticketRecienCreado: String?,
    onRefrescar: () -> Unit,
    onConsumirTicketCreado: () -> Unit,
    onAbrirAvisos: () -> Unit,
    onAbrirPerfil: () -> Unit,
    onTicketClick: (String) -> Unit,
    onCalificarTicket: (String) -> Unit,
    onAbrirPorAsignar: () -> Unit
) {
    var busqueda by remember { mutableStateOf("") }
    var filtroSeleccionado by remember { mutableStateOf("Todos") }
    var modoSinConexion by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(ticketRecienCreado) {
        if (ticketRecienCreado != null) {
            val resultado = snackbarHostState.showSnackbar(
                message = "Ticket $ticketRecienCreado creado",
                actionLabel = "Ver",
                duration = SnackbarDuration.Long
            )
            onConsumirTicketCreado()
            if (resultado == SnackbarResult.ActionPerformed) {
                onTicketClick(ticketRecienCreado)
            }
        }
    }

    val tickets = if (ticketsDto.isNotEmpty()) {
        ticketsDto.map { it.aTicketVisual() }
    } else {
        obtenerTicketsMuestra()
    }

    val totalAbiertos = tickets.count { it.estado == "Abierto" || it.estado == "Asignado" }
    val totalEnProceso = tickets.count { it.estado == "En proceso" }
    val totalVencidos = tickets.count { it.esVencido }

    val filtros = listOf(
        Pair("Todos", "Todos (${tickets.size})"),
        Pair("Abiertos", "Abiertos ($totalAbiertos)"),
        Pair("En proceso", "En proceso ($totalEnProceso)"),
        Pair("Vencidos", "Vencidos ($totalVencidos)")
    )

    val ticketsFiltrados = tickets.filter { ticket ->
        val coincideFiltro = when (filtroSeleccionado) {
            "Abiertos" -> ticket.estado == "Abierto" || ticket.estado == "Asignado"
            "En proceso" -> ticket.estado == "En proceso"
            "Vencidos" -> ticket.esVencido
            else -> true
        }
        val coincideTexto = busqueda.isBlank() ||
            ticket.codigo.contains(busqueda, ignoreCase = true) ||
            ticket.asunto.contains(busqueda, ignoreCase = true) ||
            ticket.categoria.contains(busqueda, ignoreCase = true)
        coincideFiltro && coincideTexto
    }

    Scaffold(
        containerColor = FondoPantalla,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 70.dp)
            ) { data ->
                Snackbar(
                    containerColor = Color(0xFF1F2735),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    action = {
                        data.visuals.actionLabel?.let { accion ->
                            TextButton(onClick = { data.performAction() }) {
                                Text(
                                    text = accion,
                                    color = Color(0xFF8BE2BA),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                ) {
                    Text(
                        text = data.visuals.message,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { paddingInterno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
                .background(FondoPantalla)
        ) {
            Surface(
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BordeSuave),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_si_cobra),
                                contentDescription = "Logo Sicobra",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "SICOBRA SOPORTE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextoSecundario,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (modoSinConexion) RojoFondo else CelesteBadge,
                                    modifier = Modifier.clickable { modoSinConexion = !modoSinConexion }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(
                                                    if (modoSinConexion) RojoError else VerdeExito,
                                                    CircleShape
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (modoSinConexion) "Sin conexión" else "En línea",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (modoSinConexion) RojoError else VerdeExito
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Mis tickets",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextoPrincipal
                            )
                        }

                        IconButton(onClick = onRefrescar) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Actualizar",
                                tint = AzulPrincipal,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        IconButton(onClick = onAbrirAvisos) {
                            Box {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Avisos",
                                    tint = TextoPrincipal,
                                    modifier = Modifier.size(24.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(8.dp)
                                        .background(RojoAlerta, CircleShape)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Surface(
                            shape = CircleShape,
                            color = AzulSuave,
                            modifier = Modifier
                                .size(34.dp)
                                .clickable { onAbrirPerfil() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Perfil",
                                    tint = AzulPrincipal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = BordeSuave)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                if (modoSinConexion) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFE9F2FC),
                        border = BorderStroke(1.dp, Color(0xFFCBDCF5)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { modoSinConexion = false }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudOff,
                                contentDescription = null,
                                tint = AzulPrincipal,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Modo sin conexión activo",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AzulOscuro
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Trabajando en red local interna. Tus solicitudes se guardan y se sincronizarán al restablecer la conexión.",
                                    fontSize = 11.sp,
                                    color = TextoSecundario,
                                    lineHeight = 16.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.Outlined.Sync,
                                contentDescription = "Reconectar",
                                tint = AzulPrincipal,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFEAF2FC),
                            modifier = Modifier.clickable { modoSinConexion = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .background(VerdeExito, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Conectado al servidor AWS Sicobra",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AzulPrincipal
                                )
                            }
                        }

                        if (rolUsuario == "Jefe de TI") {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AzulSuave,
                                border = BorderStroke(1.dp, Color(0xFFC4D7FA)),
                                modifier = Modifier.clickable { onAbrirPorAsignar() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Assignment,
                                        contentDescription = "Por asignar",
                                        tint = AzulPrincipal,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Por asignar",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AzulPrincipal
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "SLA VIVO",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AzulPrincipal
                            )
                        }
                    }
                }

                if (errorMensaje != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = RojoSuave,
                        border = BorderStroke(1.dp, Color(0xFFF6C6C3)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onRefrescar() }
                    ) {
                        Text(
                            text = "$errorMensaje · Toca para reintentar",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = RojoError,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Buscar por código o asunto...",
                            fontSize = 14.sp,
                            color = TextoSecundario
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = AzulPrincipal
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Filtros",
                            tint = TextoSecundario
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = AzulPrincipal,
                        unfocusedBorderColor = BordeSuave
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtros) { filtro ->
                        val seleccionado = filtroSeleccionado == filtro.first
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (seleccionado) AzulPrincipal else Color.White,
                            border = if (seleccionado) null else BorderStroke(1.dp, BordeSuave),
                            modifier = Modifier.clickable { filtroSeleccionado = filtro.first }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (seleccionado) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                }
                                Text(
                                    text = filtro.second,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (seleccionado) Color.White else TextoPrincipal
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (modoSinConexion) "HISTORIAL DE OPERACIÓN" else "Bandeja Prioritaria del Piso",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextoSecundario
                    )
                    if (cargando) {
                        CircularProgressIndicator(
                            color = AzulPrincipal,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text(
                            text = if (modoSinConexion) "Actualizado recién" else "Orden: Mayor Urgencia",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AzulPrincipal
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (modoSinConexion) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFB5D3F8)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTicketClick("TKT-2048") }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        EtiquetaChip(
                                            texto = "TKT-2048",
                                            colorFondo = AzulSuave,
                                            colorTexto = AzulPrincipal
                                        )
                                        Text(
                                            text = "Marcador Voip",
                                            fontSize = 11.sp,
                                            color = TextoSecundario
                                        )
                                    }
                                    EtiquetaChip(
                                        texto = "Pendiente de envío (Sin conexión)",
                                        colorFondo = CelesteBadge,
                                        colorTexto = AzulOscuro,
                                        esRedondeado = true
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Falla de marcación predictiva en campaña Bancaria 2",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextoPrincipal
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = FondoPantalla,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Guardado localmente. Se enviará automáticamente cuando recuperes señal con el servidor Sicobra.",
                                        fontSize = 11.sp,
                                        color = TextoSecundario,
                                        lineHeight = 16.sp,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        EtiquetaChip(
                                            texto = "Prioridad Alta",
                                            colorFondo = RojoFondo,
                                            colorTexto = RojoError,
                                            icono = Icons.Outlined.PriorityHigh
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Outlined.Schedule,
                                                contentDescription = null,
                                                tint = TextoSecundario,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "Hace 2m",
                                                fontSize = 11.sp,
                                                color = TextoSecundario
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Agente #418",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AzulPrincipal
                                    )
                                }
                            }
                        }
                    }
                }

                items(ticketsFiltrados) { ticket ->
                    TicketItem(
                        ticket = ticket,
                        onClick = {
                            val destinoId = ticket.idTicket.ifBlank { ticket.codigo }
                            if (ticket.estado == "Cerrado") {
                                onCalificarTicket(destinoId)
                            } else {
                                onTicketClick(destinoId)
                            }
                        }
                    )
                }
            }
        }
    }
}

private fun TicketDto.aTicketVisual(): TicketVisual {
    val (textoSla, vencido) = calcularTextoSla(slaVence, estado, dentroSla)
    val nombreResp = tecnicoNombre?.takeIf { it.isNotBlank() } ?: "Sin asignar"
    val inicialesResp = if (nombreResp == "Sin asignar") {
        "?"
    } else {
        nombreResp.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1).uppercase() }
    }
    val iconoCat = when {
        area.contains("Telefon", ignoreCase = true) || categoria.contains("Marcador", ignoreCase = true) -> Icons.Outlined.HeadsetMic
        area.contains("Red", ignoreCase = true) || categoria.contains("VPN", ignoreCase = true) -> Icons.Outlined.Public
        area.contains("Equipo", ignoreCase = true) || area.contains("Hardware", ignoreCase = true) -> Icons.Outlined.Devices
        else -> Icons.Outlined.Storage
    }
    return TicketVisual(
        idTicket = idTickets,
        codigo = codigo.ifBlank { idTickets.take(8) },
        prioridad = prioridad.ifBlank { "Media" },
        estado = if (vencido) "Vencido (SLA superado)" else estado.ifBlank { "Abierto" },
        asunto = asunto,
        categoria = categoria.ifBlank { area },
        responsable = nombreResp,
        iniciales = inicialesResp,
        tiempoSla = textoSla,
        iconoCategoria = iconoCat,
        sinAsignar = tecnicoNombre.isNullOrBlank(),
        esVencido = vencido,
        calificacion = calificacion
    )
}
