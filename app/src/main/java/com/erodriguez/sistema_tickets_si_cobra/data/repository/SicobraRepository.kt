package com.erodriguez.sistema_tickets_si_cobra.data.repository

import com.erodriguez.sistema_tickets_si_cobra.data.remote.ActualizarTicketRequest
import com.erodriguez.sistema_tickets_si_cobra.data.remote.AreaDto
import com.erodriguez.sistema_tickets_si_cobra.data.remote.ArticuloDto
import com.erodriguez.sistema_tickets_si_cobra.data.remote.CrearTicketRequest
import com.erodriguez.sistema_tickets_si_cobra.data.remote.HistorialDto
import com.erodriguez.sistema_tickets_si_cobra.data.remote.LoginRequest
import com.erodriguez.sistema_tickets_si_cobra.data.remote.RetrofitClient
import com.erodriguez.sistema_tickets_si_cobra.data.remote.TicketDto
import com.erodriguez.sistema_tickets_si_cobra.data.remote.UsuarioDto

class SicobraRepository {

    suspend fun login(correo: String, password: String): Result<UsuarioDto> {
        return try {
            val respuesta = RetrofitClient.usuariosApi.login(LoginRequest(correo.trim(), password))
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo?.success == true && cuerpo.data != null) {
                Result.success(cuerpo.data)
            } else {
                val mensaje = when (respuesta.code()) {
                    401 -> "Correo o contraseña incorrectos"
                    403 -> "Cuenta inactiva. Comunícate con Mesa de Ayuda TI"
                    else -> cuerpo?.error ?: cuerpo?.message ?: "No se pudo iniciar sesión (${respuesta.code()})"
                }
                Result.failure(Exception(mensaje))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sin conexión con el servidor de Sicobra"))
        }
    }

    suspend fun listarTickets(estado: String? = null, tecnicoId: String? = null): Result<List<TicketDto>> {
        return try {
            val respuesta = RetrofitClient.ticketsApi.listarTickets(estado, tecnicoId)
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo?.success == true && cuerpo.data != null) {
                Result.success(cuerpo.data.items)
            } else {
                Result.failure(Exception(cuerpo?.error ?: "Error al obtener tickets (${respuesta.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("No se pudo conectar con el servicio de tickets"))
        }
    }

    suspend fun obtenerTicket(idTicket: String): Result<TicketDto> {
        return try {
            val respuesta = RetrofitClient.ticketsApi.obtenerTicket(idTicket)
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo?.success == true && cuerpo.data != null) {
                Result.success(cuerpo.data)
            } else {
                Result.failure(Exception(cuerpo?.error ?: "No se encontró el ticket"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error al consultar detalle del ticket"))
        }
    }

    suspend fun crearTicket(request: CrearTicketRequest): Result<TicketDto> {
        return try {
            val respuesta = RetrofitClient.ticketsApi.crearTicket(request)
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo?.success == true && cuerpo.data != null) {
                Result.success(cuerpo.data)
            } else {
                Result.failure(Exception(cuerpo?.error ?: cuerpo?.message ?: "No se pudo registrar el ticket"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de red al enviar el ticket"))
        }
    }

    suspend fun actualizarTicket(idTicket: String, request: ActualizarTicketRequest): Result<TicketDto> {
        return try {
            val respuesta = RetrofitClient.ticketsApi.actualizarTicket(idTicket, request)
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo?.success == true && cuerpo.data != null) {
                Result.success(cuerpo.data)
            } else {
                Result.failure(Exception(cuerpo?.error ?: cuerpo?.message ?: "No se pudo actualizar el ticket"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de red al actualizar el ticket"))
        }
    }

    suspend fun listarAreas(): Result<List<AreaDto>> {
        return try {
            val respuesta = RetrofitClient.areasApi.listarAreas()
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo?.success == true && cuerpo.data != null) {
                Result.success(cuerpo.data.items)
            } else {
                Result.failure(Exception("Error al cargar áreas"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error al cargar áreas"))
        }
    }

    suspend fun listarTecnicos(): Result<List<UsuarioDto>> {
        return try {
            val respuesta = RetrofitClient.usuariosApi.listarUsuarios(rol = "tecnico")
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo?.success == true && cuerpo.data != null) {
                Result.success(cuerpo.data.items)
            } else {
                Result.failure(Exception("Error al cargar técnicos"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error al cargar técnicos"))
        }
    }

    suspend fun obtenerHistorial(idTicket: String): Result<List<HistorialDto>> {
        return try {
            val respuesta = RetrofitClient.historialApi.obtenerHistorial(idTicket)
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo?.success == true && cuerpo.data != null) {
                Result.success(cuerpo.data.items)
            } else {
                Result.failure(Exception("Error al cargar historial"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error al cargar historial"))
        }
    }

    suspend fun listarArticulos(texto: String? = null): Result<List<ArticuloDto>> {
        return try {
            val respuesta = RetrofitClient.articulosApi.listarArticulos(texto)
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo?.success == true && cuerpo.data != null) {
                Result.success(cuerpo.data.items)
            } else {
                Result.failure(Exception("Error al cargar artículos"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error al cargar artículos"))
        }
    }

    suspend fun obtenerArticulo(idArticulo: String): Result<ArticuloDto> {
        return try {
            val respuesta = RetrofitClient.articulosApi.obtenerArticulo(idArticulo)
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo?.success == true && cuerpo.data != null) {
                Result.success(cuerpo.data)
            } else {
                Result.failure(Exception("No se encontró el artículo"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error al cargar artículo"))
        }
    }

    suspend fun marcarArticuloUtil(idArticulo: String): Result<ArticuloDto> {
        return try {
            val respuesta = RetrofitClient.articulosApi.marcarArticuloUtil(idArticulo)
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo?.success == true && cuerpo.data != null) {
                Result.success(cuerpo.data)
            } else {
                Result.failure(Exception("No se pudo registrar valoración"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de red al marcar artículo"))
        }
    }
}
