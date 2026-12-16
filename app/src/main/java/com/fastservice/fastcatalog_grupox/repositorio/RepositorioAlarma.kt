package com.fastservice.fastcatalog_grupox.repositorio

import com.fastservice.fastcatalog_grupox.data.remote.RetrofitClient
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.modelo.FallaSistema

// Repositorio para la Poblacion Zaror - Conectado a la API REST
class RepositorioAlarma {

    // Instancia de Retrofit para comunicarse con el servidor Spring Boot
    private val api = RetrofitClient.apiService

    // Lista de fallas del sistema de alarmas (se mantiene local por ahora)
    private val listaFallas = mutableListOf(
        FallaSistema(1, "Sirena Sector 2", "Falla de batería de respaldo", "PENDIENTE"),
        FallaSistema(2, "Botonera Sede", "Falso contacto en botón principal", "EN REPARACIÓN")
    )

    // Obtiene el historial de alertas desde la base de datos vía API
    suspend fun obtenerAlertas(): List<Alerta> {
        return api.obtenerAlertas()
    }

    // Envía la nueva alerta a la API y devuelve la alerta guardada con su ID
    suspend fun agregarAlerta(alerta: Alerta): Alerta {
        return api.registrarAlerta(alerta)
    }

    suspend fun actualizarEstado(id: Int, nuevoEstado: String): Alerta {
        return api.actualizarEstado(id, nuevoEstado)
    }

    fun obtenerFallas(): List<FallaSistema> = listaFallas.toList()
}