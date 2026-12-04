package com.erodriguez.sistema_tickets_si_cobra.presentation.screens.autoayuda

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.erodriguez.sistema_tickets_si_cobra.R
import com.erodriguez.sistema_tickets_si_cobra.data.remote.ArticuloDto
import com.erodriguez.sistema_tickets_si_cobra.presentation.common.EtiquetaChip
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.AzulOscuro
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.AzulPrincipal
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.AzulSuave
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.BordeSuave
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.FondoPantalla
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.RojoError
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.RojoSuave
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.TextoPrincipal
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.TextoSecundario
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.VerdeExito
import com.erodriguez.sistema_tickets_si_cobra.ui.theme.VerdeFondo
import kotlinx.coroutines.launch

@Composable
fun AutoayudaScreen(
    articulo: ArticuloDto? = null,
    onVolver: () -> Unit,
    onResuelto: (String) -> Unit,
    onReportarTicket: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val idArticuloActual = articulo?.idArticulos?.ifBlank { "909514e6-7ff8-5880-8d4f-76c99abbb83b" }
        ?: "909514e6-7ff8-5880-8d4f-76c99abbb83b"

    Scaffold(
        containerColor = FondoPantalla,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 6.dp) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(color = BordeSuave)
                    Button(
                        onClick = { onResuelto(idArticuloActual) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulPrincipal,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Esto resolvió mi problema",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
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
            Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onVolver) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = TextoPrincipal
                            )
                        }
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, BordeSuave),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_si_cobra),
                                contentDescription = "Logo Sicobra",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Autoayuda",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoPrincipal,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = CircleShape,
                            color = AzulSuave,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Perfil",
                                    tint = AzulPrincipal,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    HorizontalDivider(color = BordeSuave)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFE9EFFA),
                        modifier = Modifier.clickable { onVolver() }
                    ) {
                        Text(
                            text = "< Base de Conocimiento",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AzulPrincipal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.dp, BordeSuave),
                            modifier = Modifier
                                .size(34.dp)
                                .clickable {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Guía guardada en favoritos")
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Guardar",
                                    tint = TextoPrincipal,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.dp, BordeSuave),
                            modifier = Modifier
                                .size(34.dp)
                                .clickable {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Enlace de guía copiado")
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = "Compartir",
                                    tint = TextoPrincipal,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EtiquetaChip(
                        texto = "Telefonía",
                        colorFondo = AzulSuave,
                        colorTexto = AzulPrincipal,
                        icono = Icons.Outlined.HeadsetMic,
                        esRedondeado = true
                    )
                    EtiquetaChip(
                        texto = "Solución Rápida",
                        colorFondo = VerdeFondo,
                        colorTexto = VerdeExito,
                        icono = Icons.Default.Bolt,
                        esRedondeado = true
                    )
                    EtiquetaChip(
                        texto = "94% Eficacia",
                        colorFondo = Color(0xFFE7EFFA),
                        colorTexto = AzulOscuro,
                        icono = Icons.Outlined.Verified,
                        esRedondeado = true
                    )
                }

                Text(
                    text = articulo?.titulo?.ifBlank {
                        "Cómo reiniciar el softphone Vicidial en 3 pasos y recuperar audio en llamadas"
                    } ?: "Cómo reiniciar el softphone Vicidial en 3 pasos y recuperar audio en llamadas",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal,
                    lineHeight = 25.sp
                )

                if (!articulo?.resumen.isNullOrBlank()) {
                    Text(
                        text = articulo!!.resumen,
                        fontSize = 13.sp,
                        color = TextoSecundario,
                        lineHeight = 18.sp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = TextoSecundario,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (articulo != null && articulo.vecesUtil > 0) {
                                "Tiempo estimado: 2 min · Útil para ${articulo.vecesUtil} colaboradores"
                            } else {
                                "Tiempo estimado: 2 min · Actualizado hace 3 días"
                            },
                            fontSize = 12.sp,
                            color = TextoSecundario
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.ThumbUp,
                            contentDescription = null,
                            tint = TextoSecundario,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Validado para campañas activas Sicobra BPO",
                            fontSize = 12.sp,
                            color = TextoSecundario
                        )
                    }
                }

                PasoGuiaCard(
                    numero = "1",
                    titulo = "Cerrar sesión en la consola del agente",
                    descripcion = "Antes de desconectar el cliente VoIP, finaliza la llamada en curso y presiona el botón \"LOGOUT\" en la barra superior de Vicidial. Esto evita llamadas perdidas en cola y fallos en tu métrica de disponibilidad (AHT)."
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFE9F1FC),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = AzulPrincipal,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Atención: No cierres la pestaña del navegador bruscamente sin desloguearte o el discador seguirá asignándote registros mudos.",
                                fontSize = 11.sp,
                                color = AzulOscuro,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF42546B),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DesktopWindows,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Paso 1: Salida limpia de campaña",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }

                PasoGuiaCard(
                    numero = "2",
                    titulo = "Reiniciar servicio Zoiper / MicroSIP",
                    descripcion = "Ve a la esquina inferior derecha de Windows (bandeja de sistema). Haz clic derecho en el icono del auricular telefónico, selecciona \"Salir\" y vuelve a abrirlo desde el acceso directo del escritorio."
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = FondoPantalla,
                        border = BorderStroke(1.dp, BordeSuave),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = AzulOscuro,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.PowerSettingsNew,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Acceso rápido: MicroSIP 3.20",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextoPrincipal
                                )
                                Text(
                                    text = "Ruta: C:\\Archivos de Programa\\MicroSIP",
                                    fontSize = 11.sp,
                                    color = TextoSecundario
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF42546B),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PowerSettingsNew,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Paso 2: Cierre total del proceso en memoria",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }

                PasoGuiaCard(
                    numero = "3",
                    titulo = "Verificar registro SIP con gateway",
                    descripcion = "Comprueba la conexión con el conmutador local. El estado en la esquina inferior del softphone debe pasar de \"Conectando...\" a la etiqueta verde de confirmación."
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = FondoPantalla,
                        border = BorderStroke(1.dp, BordeSuave),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Router,
                                    contentDescription = null,
                                    tint = TextoSecundario,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Gateway 192.168.10.25",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextoPrincipal
                                )
                            }
                            EtiquetaChip(
                                texto = "Registrado (OK)",
                                colorFondo = VerdeExito,
                                colorTexto = Color.White,
                                esRedondeado = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF42546B),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Router,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Paso 3: Handshake exitoso con la central",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RojoSuave,
                    border = BorderStroke(1.dp, Color(0xFFF6C6C3)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onReportarTicket() }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = RojoError,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "¿El audio continúa mudo o entrecortado?",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = RojoError
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Si el problema persiste después de estos 3 pasos, procede a reportar la incidencia con tu supervisor o genera un ticket prioritario a Mesa de Ayuda TI.",
                                fontSize = 12.sp,
                                color = Color(0xFF7D241E),
                                lineHeight = 17.sp
                            )
                        }
                    }
                }

                Text(
                    text = "Artículos relacionados de Telefonía",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ArticuloRelacionadoFila(
                        titulo = "Configurar diadema USB Plantronics en Win...",
                        icono = Icons.AutoMirrored.Outlined.VolumeOff,
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar("Abriendo guía de diadema USB")
                            }
                        }
                    )
                    ArticuloRelacionadoFila(
                        titulo = "Error de token SIP 403: Reasociación de anexo",
                        icono = Icons.Outlined.VpnKey,
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar("Abriendo guía de error SIP 403")
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun PasoGuiaCard(
    numero: String,
    titulo: String,
    descripcion: String,
    contenidoExtra: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BordeSuave),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(AzulOscuro, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = numero,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = titulo,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = descripcion,
                fontSize = 13.sp,
                color = TextoSecundario,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            contenidoExtra()
        }
    }
}

@Composable
private fun ArticuloRelacionadoFila(
    titulo: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BordeSuave),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = AzulPrincipal,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = titulo,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextoPrincipal,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextoSecundario,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
