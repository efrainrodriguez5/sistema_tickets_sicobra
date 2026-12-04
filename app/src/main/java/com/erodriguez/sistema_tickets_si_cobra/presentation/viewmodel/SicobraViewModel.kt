package com.erodriguez.sistema_tickets_si_cobra.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.erodriguez.sistema_tickets_si_cobra.data.remote.ActualizarTicketRequest
import com.erodriguez.sistema_tickets_si_cobra.data.remote.AreaDto
import com.erodriguez.sistema_tickets_si_cobra.data.remote.ArticuloDto
import com.erodriguez.sistema_tickets_si_cobra.data.remote.CrearTicketRequest
import com.erodriguez.sistema_tickets_si_cobra.data.remote.HistorialDto
import com.erodriguez.sistema_tickets_si_cobra.data.remote.TicketDto
import com.erodriguez.sistema_tickets_si_cobra.data.remote.UsuarioDto
import com.erodriguez.sistema_tickets_si_cobra.data.remote.normalizarRolUi
import com.erodriguez.sistema_tickets_si_cobra.data.remote.rolParaApi
import com.erodriguez.sistema_tickets_si_cobra.data.repository.SicobraRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

data class SicobraUiState(
    val usuarioActual: UsuarioDto? = null,
    val rolUsuario: String = "Jefe de TI",
    val cargandoLogin: Boolean = false,
    val errorLogin: String? = null,
    val tickets: List<TicketDto> = emptyList(),
    val cargandoTickets: Boolean = false,
    val errorTickets: String? = null,
    val areas: List<AreaDto> = emptyList(),
    val tecnicos: List<UsuarioDto> = emptyList(),
    val ticketDetalle: TicketDto? = null,
    val historialDetalle: List<HistorialDto> = emptyList(),
    val cargandoDetalle: Boolean = false,
    val articulosSugeridos: List<ArticuloDto> = emptyList(),
    val articuloDetalle: ArticuloDto? = null,
    val cargandoArticulo: Boolean = false,
    val creandoTicket: Boolean = false,
    val guardandoOperacion: Boolean = false,
    val ticketRecienCreado: String? = null
)

class SicobraViewModel : ViewModel() {

    private val repository = SicobraRepository()

    private val _uiState = MutableStateFlow(SicobraUiState())
    val uiState: StateFlow<SicobraUiState> = _uiState.asStateFlow()

    fun limpiarErrorLogin() {
        _uiState.update { it.copy(errorLogin = null) }
    }

    fun consumirTicketCreado() {
        _uiState.update { it.copy(ticketRecienCreado = null) }
    }

    fun iniciarSesion(
        correo: String,
        password: String,
        onExito: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoLogin = true, errorLogin = null) }
            val resultado = repository.login(correo, password)
            resultado.onSuccess { usuario ->
                val rolUi = normalizarRolUi(usuario.rol)
                _uiState.update {
                    it.copy(
                        usuarioActual = usuario,
                        rolUsuario = rolUi,
                        cargandoLogin = false,
                        errorLogin = null
                    )
                }
                cargarDatosIniciales()
                onExito(rolUi)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        cargandoLogin = false,
                        errorLogin = error.message ?: "No se pudo iniciar sesión"
                    )
                }
            }
        }
    }

    fun cargarDatosIniciales() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoTickets = true, errorTickets = null) }
            val ticketsDef = async { repository.listarTickets() }
            val areasDef = async { repository.listarAreas() }
            val tecnicosDef = async { repository.listarTecnicos() }
            val articulosDef = async { repository.listarArticulos() }

            val resTickets = ticketsDef.await()
            val resAreas = areasDef.await()
            val resTecnicos = tecnicosDef.await()
            val resArticulos = articulosDef.await()

            _uiState.update { actual ->
                actual.copy(
                    tickets = resTickets.getOrElse { actual.tickets },
                    cargandoTickets = false,
                    errorTickets = resTickets.exceptionOrNull()?.message,
                    areas = resAreas.getOrElse { actual.areas },
                    tecnicos = resTecnicos.getOrElse { actual.tecnicos },
                    articulosSugeridos = resArticulos.getOrElse { actual.articulosSugeridos }
                )
            }
        }
    }

    fun recargarTickets() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoTickets = true, errorTickets = null) }
            val res = repository.listarTickets()
            _uiState.update { actual ->
                actual.copy(
                    tickets = res.getOrElse { actual.tickets },
                    cargandoTickets = false,
                    errorTickets = res.exceptionOrNull()?.message
                )
            }
        }
    }

    fun cargarDetalleTicket(idOrCodigo: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoDetalle = true) }
            val idReal = _uiState.value.tickets.firstOrNull {
                it.idTickets == idOrCodigo || it.codigo == idOrCodigo
            }?.idTickets ?: idOrCodigo

            val ticketDef = async { repository.obtenerTicket(idReal) }
            val historialDef = async { repository.obtenerHistorial(idReal) }

            val resTicket = ticketDef.await()
            val resHistorial = historialDef.await()

            _uiState.update { actual ->
                actual.copy(
                    ticketDetalle = resTicket.getOrNull() ?: actual.tickets.firstOrNull {
                        it.idTickets == idReal || it.codigo == idOrCodigo
                    },
                    historialDetalle = resHistorial.getOrElse { emptyList() },
                    cargandoDetalle = false
                )
            }
        }
    }

    fun crearTicket(
        area: String,
        categoria: String,
        prioridad: String,
        asunto: String,
        descripcion: String,
        onCreado: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val usuario = _uiState.value.usuarioActual
        val solicitanteId = usuario?.idUsuarios?.ifBlank { "a024c811-556c-504d-9798-392ac1257cc9" }
            ?: "a024c811-556c-504d-9798-392ac1257cc9"
        val solicitanteNombre = usuario?.nombre?.ifBlank { "Efraín Rodríguez" } ?: "Efraín Rodríguez"

        viewModelScope.launch {
            _uiState.update { it.copy(creandoTicket = true) }
            val request = CrearTicketRequest(
                asunto = asunto.trim(),
                descripcion = descripcion.trim(),
                area = area,
                categoria = categoria,
                prioridad = prioridad,
                solicitanteId = solicitanteId,
                solicitanteNombre = solicitanteNombre
            )
            val res = repository.crearTicket(request)
            res.onSuccess { nuevo ->
                val codigoMostrado = nuevo.codigo.ifBlank { nuevo.idTickets }
                _uiState.update { actual ->
                    actual.copy(
                        creandoTicket = false,
                        tickets = listOf(nuevo) + actual.tickets,
                        ticketRecienCreado = codigoMostrado
                    )
                }
                recargarTickets()
                onCreado(codigoMostrado)
            }.onFailure { err ->
                _uiState.update { it.copy(creandoTicket = false) }
                onError(err.message ?: "No se pudo crear el ticket")
            }
        }
    }

    fun actualizarEstadoTicket(
        idTicket: String,
        nuevoEstado: String,
        solucion: String?,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        val usuario = _uiState.value.usuarioActual
        val actorNombre = usuario?.nombre ?: "Efraín Rodríguez"
        val actorRol = rolParaApi(usuario?.rol ?: _uiState.value.rolUsuario)

        viewModelScope.launch {
            _uiState.update { it.copy(guardandoOperacion = true) }
            val request = ActualizarTicketRequest(
                estado = nuevoEstado,
                solucion = solucion?.takeIf { it.isNotBlank() },
                actorNombre = actorNombre,
                actorRol = actorRol
            )
            val res = repository.actualizarTicket(idTicket, request)
            res.onSuccess { actualizado ->
                _uiState.update { actual ->
                    actual.copy(
                        guardandoOperacion = false,
                        ticketDetalle = actualizado,
                        tickets = actual.tickets.map {
                            if (it.idTickets == actualizado.idTickets) actualizado else it
                        }
                    )
                }
                cargarDetalleTicket(actualizado.idTickets)
                onExito()
            }.onFailure { err ->
                _uiState.update { it.copy(guardandoOperacion = false) }
                onError(err.message ?: "Error al actualizar estado")
            }
        }
    }

    fun asignarTecnico(
        idTicket: String,
        tecnicoId: String,
        tecnicoNombre: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        val usuario = _uiState.value.usuarioActual
        val actorNombre = usuario?.nombre ?: "Efraín Rodríguez"
        val actorRol = rolParaApi(usuario?.rol ?: _uiState.value.rolUsuario)

        viewModelScope.launch {
            _uiState.update { it.copy(guardandoOperacion = true) }
            val request = ActualizarTicketRequest(
                tecnicoId = tecnicoId,
                tecnicoNombre = tecnicoNombre,
                actorNombre = actorNombre,
                actorRol = actorRol
            )
            val res = repository.actualizarTicket(idTicket, request)
            res.onSuccess { actualizado ->
                _uiState.update { actual ->
                    actual.copy(
                        guardandoOperacion = false,
                        tickets = actual.tickets.map {
                            if (it.idTickets == actualizado.idTickets) actualizado else it
                        }
                    )
                }
                onExito()
            }.onFailure { err ->
                _uiState.update { it.copy(guardandoOperacion = false) }
                onError(err.message ?: "Error al asignar técnico")
            }
        }
    }

    fun calificarTicket(
        idTicket: String,
        estrellas: Int,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        val usuario = _uiState.value.usuarioActual
        viewModelScope.launch {
            _uiState.update { it.copy(guardandoOperacion = true) }
            val request = ActualizarTicketRequest(
                calificacion = estrellas,
                actorNombre = usuario?.nombre ?: "Efraín Rodríguez",
                actorRol = rolParaApi(usuario?.rol ?: _uiState.value.rolUsuario)
            )
            val res = repository.actualizarTicket(idTicket, request)
            res.onSuccess { actualizado ->
                _uiState.update { actual ->
                    actual.copy(
                        guardandoOperacion = false,
                        tickets = actual.tickets.map {
                            if (it.idTickets == actualizado.idTickets) actualizado else it
                        }
                    )
                }
                onExito()
            }.onFailure { err ->
                _uiState.update { it.copy(guardandoOperacion = false) }
                onError(err.message ?: "No se pudo enviar la calificación")
            }
        }
    }

    fun reabrirTicket(
        idTicket: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        actualizarEstadoTicket(
            idTicket = idTicket,
            nuevoEstado = "Abierto",
            solucion = null,
            onExito = onExito,
            onError = onError
        )
    }

    fun buscarArticulos(texto: String) {
        if (texto.trim().length < 3) return
        viewModelScope.launch {
            val res = repository.listarArticulos(texto.trim())
            res.onSuccess { lista ->
                if (lista.isNotEmpty()) {
                    _uiState.update { it.copy(articulosSugeridos = lista.take(3)) }
                }
            }
        }
    }

    fun cargarArticulo(idArticulo: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoArticulo = true) }
            val res = repository.obtenerArticulo(idArticulo)
            _uiState.update { actual ->
                actual.copy(
                    articuloDetalle = res.getOrNull() ?: actual.articulosSugeridos.firstOrNull {
                        it.idArticulos == idArticulo
                    } ?: actual.articulosSugeridos.firstOrNull(),
                    cargandoArticulo = false
                )
            }
        }
    }

    fun marcarArticuloUtil(
        idArticulo: String,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(guardandoOperacion = true) }
            val res = repository.marcarArticuloUtil(idArticulo)
            res.onSuccess { actualizado ->
                _uiState.update { actual ->
                    actual.copy(
                        guardandoOperacion = false,
                        articuloDetalle = actualizado
                    )
                }
                onExito()
            }.onFailure { err ->
                _uiState.update { it.copy(guardandoOperacion = false) }
                onError(err.message ?: "No se pudo registrar utilidad")
            }
        }
    }

    fun cerrarSesion() {
        _uiState.value = SicobraUiState()
    }
}

fun calcularTextoSla(slaVence: String?, estado: String, dentroSla: Boolean?): Pair<String, Boolean> {
    if (estado == "Cerrado") {
        val texto = if (dentroSla == false) "Cerrado fuera de SLA" else "SLA cumplido"
        return Pair(texto, false)
    }
    if (slaVence.isNullOrBlank()) {
        return Pair("En seguimiento", false)
    }
    val fechaLimite = parsearFechaIso(slaVence) ?: return Pair("SLA activo", false)
    val diffMs = fechaLimite - System.currentTimeMillis()
    val diffMin = diffMs / 60000L
    return if (diffMin < 0) {
        val atraso = -diffMin
        val texto = if (atraso >= 60) "Vencido hace ${atraso / 60}h" else "Vencido hace ${atraso}m"
        Pair(texto, true)
    } else if (diffMin < 60) {
        Pair("Restan ${diffMin} min", false)
    } else {
        val horas = diffMin / 60
        Pair("Restan ${horas} h", false)
    }
}

fun parsearFechaIso(fechaTexto: String): Long? {
    val formatos = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd HH:mm:ss"
    )
    for (patron in formatos) {
        try {
            val sdf = SimpleDateFormat(patron, Locale.US)
            if (patron.endsWith("'Z'")) {
                sdf.timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = sdf.parse(fechaTexto)
            if (parsed != null) return parsed.time
        } catch (_: Exception) {
        }
    }
    return null
}
