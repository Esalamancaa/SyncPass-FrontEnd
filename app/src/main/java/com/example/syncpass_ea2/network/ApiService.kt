package com.example.syncpass_ea2.network

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    //Endpoint para traer todos los proyectos
    @GET("api/proyectos")
    suspend fun bajarProyectos(@Query("since") since: Long): List<ProyectoDTO>

    //Endpoint para traer todos los eventos
    @GET("api/eventos")
    suspend fun bajarEventos(@Query("since") since: Long): List<EventoDTO>

    //Endpoint para iniciar sesion
    @POST("api/auth/login")
    suspend fun login(@Body req: LoginRequest): Response<UsuarioDTO>

    //Endpoint para ingresar proyectos
    @POST("api/proyectos")
    suspend fun subirProyectos(@Body lote: List<ProyectoDTO>): respuestaSincronizacion

    //Endpoint para ingresar eventos
    @POST("api/eventos")
    suspend fun subirEventos(@Body lote: List<EventoDTO>): respuestaSincronizacion

    //Endpoint para registrar asistencias en lote
    @POST("api/asistencias/batch")
    suspend fun subirAsistencias(@Body lote: List<RegistroAsistenciaDTO>): respuestaSincronizacion

    //Endpoint para registrar encuestas en lote
    @POST("api/encuestas/batch")
    suspend fun subirEncuestas(@Body lote: List<EncuestaDTO>): respuestaSincronizacion

    //Comunicacion con el servidor Spring boot
    object RetrofitClient {

        private const val URL_BASE = "http://192.168.56.1:8080/"

        val api: ApiService by lazy {
            Retrofit.Builder()
                .baseUrl(URL_BASE)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}