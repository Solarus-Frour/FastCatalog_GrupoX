package com.fastservice.fastcatalog_grupox.data.remote

import com.fastservice.fastcatalog_grupox.modelo.Alerta
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoints de la API REST (Unidad 3 - Guía 14)
interface ApiService {

    @GET("api/alertas")
    suspend fun obtenerAlertas(): List<Alerta>

    @POST("api/alertas")
    suspend fun registrarAlerta(@Body alerta: Alerta): Alerta

    @PUT("api/alertas/{id}/estado")
    suspend fun actualizarEstado(
        @Path("id") id: Int,
        @Query("estado") estado: String
    ): Alerta
}
