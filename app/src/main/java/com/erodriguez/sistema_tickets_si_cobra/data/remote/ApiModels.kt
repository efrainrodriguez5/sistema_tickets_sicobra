package com.erodriguez.sistema_tickets_si_cobra.data.remote

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean = false,
    val data: T? = null,
    val message: String? = null,
    val error: String? = null,
    val timestamp: String? = null
)

data class ListaItems<T>(
    val items: List<T> = emptyList(),
    val total: Int? = null
)

data class UsuarioDto(
    @SerializedName("id_usuarios")
    val idUsuarios: String = "",
    val nombre: String = "",
    val correo: String = "",
    val rol: String = "",
    val activo: Boolean = true
)

data class TicketDto(
    @SerializedName("id_tickets")
    val idTickets: String = "",
    val codigo: String = "",
    val asunto: String = "",
    val descripcion: String = "",
    val area: String = "",
    val categoria: String = "",
    val prioridad: String = "Media",
    val estado: String = "Abierto",
    val solicitanteId: String? = null,
    val solicitanteNombre: String? = null,
    val tecnicoId: String? = null,
    val tecnicoNombre: String? = null,
    val slaVence: String? = null,
    val fechaCreacion: String? = null,
    val fechaPrimeraRespuesta: String? = null,
    val solucion: String? = null,
    val dentroSla: Boolean? = null,
    val calificacion: Int? = null
)

data class AreaDto(
    @SerializedName("id_areas")
    val idAreas: String = "",
    val nombre: String = "",
    val categorias: List<String> = emptyList()
)

data class HistorialDto(
    @SerializedName("id_historial")
    val idHistorial: String = "",
    val ticketId: String = "",
    val fecha: String = "",
    val accion: String = "",
    val responsable: String = "",
    val estadoAnterior: String? = null,
    val estadoNuevo: String? = null
)

data class ArticuloDto(
    @SerializedName("id_articulos")
    val idArticulos: String = "",
    val titulo: String = "",
    val resumen: String = "",
    val pasos: List<String> = emptyList(),
    val palabrasClave: List<String> = emptyList(),
    val vecesUtil: Int = 0
)

data class LoginRequest(
    val correo: String,
    val password: String
)

data class CrearTicketRequest(
    val asunto: String,
    val descripcion: String,
    val area: String,
    val categoria: String,
    val prioridad: String,
    val solicitanteId: String,
    val solicitanteNombre: String
)

data class ActualizarTicketRequest(
    val estado: String? = null,
    val solucion: String? = null,
    val tecnicoId: String? = null,
    val tecnicoNombre: String? = null,
    val calificacion: Int? = null,
    val actorNombre: String? = null,
    val actorRol: String? = null
)

fun normalizarRolUi(rolApi: String): String {
    return when (rolApi.trim().lowercase()) {
        "jefe_ti", "jefe de ti" -> "Jefe de TI"
        "tecnico", "técnico" -> "Técnico"
        else -> "Colaborador"
    }
}

fun rolParaApi(rolUi: String): String {
    return when (rolUi.trim().lowercase()) {
        "jefe de ti", "jefe_ti" -> "jefe_ti"
        "técnico", "tecnico" -> "tecnico"
        else -> "colaborador"
    }
}
