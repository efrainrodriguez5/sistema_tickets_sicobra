package com.erodriguez.sistema_tickets_si_cobra.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val URL_TICKETS = "https://b19wdg2lg1.execute-api.us-east-1.amazonaws.com/"
    private const val URL_USUARIOS = "https://3a1h2tipwe.execute-api.us-east-1.amazonaws.com/"
    private const val URL_AREAS = "https://ck0x4kedne.execute-api.us-east-1.amazonaws.com/"
    private const val URL_HISTORIAL = "https://2vj3u1efme.execute-api.us-east-1.amazonaws.com/"
    private const val URL_ARTICULOS = "https://gh8q1h4y89.execute-api.us-east-1.amazonaws.com/"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val cliente = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private fun crearRetrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val ticketsApi: TicketsApi by lazy {
        crearRetrofit(URL_TICKETS).create(TicketsApi::class.java)
    }

    val usuariosApi: UsuariosApi by lazy {
        crearRetrofit(URL_USUARIOS).create(UsuariosApi::class.java)
    }

    val areasApi: AreasApi by lazy {
        crearRetrofit(URL_AREAS).create(AreasApi::class.java)
    }

    val historialApi: HistorialApi by lazy {
        crearRetrofit(URL_HISTORIAL).create(HistorialApi::class.java)
    }

    val articulosApi: ArticulosApi by lazy {
        crearRetrofit(URL_ARTICULOS).create(ArticulosApi::class.java)
    }
}
