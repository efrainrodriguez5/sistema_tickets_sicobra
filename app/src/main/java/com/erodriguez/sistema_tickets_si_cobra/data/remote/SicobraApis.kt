package com.erodriguez.sistema_tickets_si_cobra.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TicketsApi {
    @GET("tickets")
    suspend fun listarTickets(
        @Query("estado") estado: String? = null,
        @Query("tecnicoId") tecnicoId: String? = null
    ): Response<ApiResponse<ListaItems<TicketDto>>>

    @GET("tickets/{id}")
    suspend fun obtenerTicket(
        @Path("id") idTicket: String
    ): Response<ApiResponse<TicketDto>>

    @POST("tickets")
    suspend fun crearTicket(
        @Body body: CrearTicketRequest
    ): Response<ApiResponse<TicketDto>>

    @PUT("tickets/{id}")
    suspend fun actualizarTicket(
        @Path("id") idTicket: String,
        @Body body: ActualizarTicketRequest
    ): Response<ApiResponse<TicketDto>>

    @DELETE("tickets/{id}")
    suspend fun eliminarTicket(
        @Path("id") idTicket: String
    ): Response<Unit>
}

interface UsuariosApi {
    @POST("login")
    suspend fun login(
        @Body body: LoginRequest
    ): Response<ApiResponse<UsuarioDto>>

    @GET("usuarios")
    suspend fun listarUsuarios(
        @Query("rol") rol: String? = null
    ): Response<ApiResponse<ListaItems<UsuarioDto>>>
}

interface AreasApi {
    @GET("areas")
    suspend fun listarAreas(): Response<ApiResponse<ListaItems<AreaDto>>>
}

interface HistorialApi {
    @GET("historial/{id}")
    suspend fun obtenerHistorial(
        @Path("id") idTicket: String
    ): Response<ApiResponse<ListaItems<HistorialDto>>>
}

interface ArticulosApi {
    @GET("articulos")
    suspend fun listarArticulos(
        @Query("texto") texto: String? = null
    ): Response<ApiResponse<ListaItems<ArticuloDto>>>

    @GET("articulos/{id}")
    suspend fun obtenerArticulo(
        @Path("id") idArticulo: String
    ): Response<ApiResponse<ArticuloDto>>

    @PUT("articulos/{id}")
    suspend fun marcarArticuloUtil(
        @Path("id") idArticulo: String
    ): Response<ApiResponse<ArticuloDto>>
}
