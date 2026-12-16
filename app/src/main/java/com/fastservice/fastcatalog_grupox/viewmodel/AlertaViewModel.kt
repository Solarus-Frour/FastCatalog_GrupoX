package com.fastservice.fastcatalog_grupox.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.modelo.FallaSistema
import com.fastservice.fastcatalog_grupox.repositorio.RepositorioAlarma
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlertaViewModel : ViewModel() {

    private val repositorio = RepositorioAlarma()

    // LiveData para la lista de alertas
    private val _alertas = MutableLiveData<List<Alerta>>(emptyList())
    val alertas: LiveData<List<Alerta>> get() = _alertas

    // LiveData para las fallas reportadas
    private val _fallas = MutableLiveData<List<FallaSistema>>()
    val fallas: LiveData<List<FallaSistema>> get() = _fallas

    // Rol seleccionado (Vecino/a, Directiva, Encargado)
    private val _rolSeleccionado = MutableLiveData("Vecino/a")
    val rolSeleccionado: LiveData<String> get() = _rolSeleccionado

    // Estados de Validacion de Formulario desacoplados de la UI
    var errorUbicacion by mutableStateOf<String?>(null)
        private set

    var errorDescripcion by mutableStateOf<String?>(null)
        private set

    var estadoUltimaAccion by mutableStateOf<String?>(null)
        private set

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        _fallas.value = repositorio.obtenerFallas()
        cargarAlertasDesdeApi()
    }

    // Puedes llamar a esta función desde un botón "Actualizar" en tu UI
    fun cargarAlertasDesdeApi() {
        viewModelScope.launch {
            try {
                val historial = repositorio.obtenerAlertas()
                _alertas.value = historial
            } catch (e: Exception) {
                estadoUltimaAccion = "No se pudo conectar con el servidor: ${e.localizedMessage}"
            }
        }
    }

    fun cambiarRol(nuevoRol: String) {
        _rolSeleccionado.value = nuevoRol
    }

    // Cambiar estado de una alerta (ej: ACTIVA -> EN ATENCIÓN -> RESUELTA)
    fun cambiarEstadoAlerta(id: Int, nuevoEstado: String) {
        viewModelScope.launch {
            try {
                estadoUltimaAccion = null
                // 1. Guarda el cambio en Spring Boot / H2
                repositorio.actualizarEstado(id, nuevoEstado)

                // 2. Actualiza la lista en pantalla al instante
                val listaActual = _alertas.value ?: emptyList()
                val listaModificada = listaActual.map { alerta ->
                    if (alerta.id == id) alerta.copy(estado = nuevoEstado) else alerta
                }
                _alertas.value = listaModificada
            } catch (e: Exception) {
                Log.e("AlertaViewModel", "Error al actualizar estado en el servidor: ${e.message}")
                estadoUltimaAccion = "No se pudo actualizar el estado a $nuevoEstado: ${e.localizedMessage}"
            }
        }
    }

    // Validacion desacoplada de la UI
    fun validarFormulario(ubicacion: String, descripcion: String): Boolean {
        var esValido = true

        val ubicacionLimpia = ubicacion.trim()
        if (ubicacionLimpia.length < 4) {
            errorUbicacion = "Ingresa una dirección válida (mínimo 4 caracteres)"
            esValido = false
        } else {
            errorUbicacion = null
        }

        val detalleLimpio = descripcion.trim()
        val soloNumeros = detalleLimpio.isNotEmpty() && detalleLimpio.none { it.isLetter() }

        errorDescripcion = when {
            detalleLimpio.isEmpty() -> {
                esValido = false
                "Ingresa el detalle de la emergencia"
            }
            soloNumeros -> {
                esValido = false
                "El detalle no puede contener solo números; escribe una descripción"
            }
            detalleLimpio.length < 5 -> {
                esValido = false
                "El detalle debe tener al menos 5 caracteres"
            }
            else -> null
        }

        return esValido
    }

    fun activarAlerta(
        tipo: String,
        ubicacion: String,
        descripcion: String,
        fotoBitmap: Bitmap? = null,
        latitud: Double? = null,
        longitud: Double? = null
    ): Boolean {
        if (!validarFormulario(ubicacion, descripcion)) {
            return false
        }

        val formatoHora = SimpleDateFormat("HH:mm - dd/MM", Locale.getDefault())
        val horaActual = formatoHora.format(Date())

        val nuevaAlerta = Alerta(
            id = 0, // La base de datos de Spring Boot asignará el ID real
            tipo = tipo,
            fechaHora = horaActual,
            ubicacion = ubicacion.trim(),
            descripcion = descripcion.trim(),
            estado = "ACTIVA",
            fotoBitmap = fotoBitmap,
            latitud = latitud,
            longitud = longitud
        )

        viewModelScope.launch {
            try {
                // 1. Envía la alerta a Spring Boot y recibe la alerta guardada con su ID real
                val alertaGuardada = repositorio.agregarAlerta(nuevaAlerta).copy(fotoBitmap = fotoBitmap)

                // 2. Actualiza la lista en pantalla poniendo la nueva alerta al inicio
                val listaActual = _alertas.value.orEmpty()
                _alertas.value = listOf(alertaGuardada) + listaActual
                estadoUltimaAccion = "Alerta $tipo registrada en el servidor"
            } catch (e: Exception) {
                estadoUltimaAccion = "Error al enviar alerta al servidor: ${e.localizedMessage}"
            }
        }

        return true
    }

    fun limpiarErrores() {
        errorUbicacion = null
        errorDescripcion = null
    }

    fun limpiarEstadoAccion() {
        estadoUltimaAccion = null
    }

    fun limpiarErrorDescripcion() {
        errorDescripcion = null
    }
}