package com.fastservice.fastcatalog_grupox.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fastservice.fastcatalog_grupox.modelo.Alerta
import com.fastservice.fastcatalog_grupox.modelo.FallaSistema
import com.fastservice.fastcatalog_grupox.ui.componse.TarjetaAlerta
import com.fastservice.fastcatalog_grupox.viewmodel.AlertaViewModel

@Composable
fun SeccionEncargado(viewModel: AlertaViewModel, fallas: List<FallaSistema>, alertas: List<Alerta>) {
    val hayEmergenciasActivas = alertas.any { it.estado == "ACTIVA" }
    var atendiendoEmergencia by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val estadoAccion = viewModel.estadoUltimaAccion

    LaunchedEffect(estadoAccion) {
        if (estadoAccion != null) {
            snackbarHostState.showSnackbar(message = estadoAccion)
            viewModel.limpiarEstadoAccion()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ElevatedCard(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.cambiarRol("Directiva") }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Panel del Encargado (Mantención)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = if (atendiendoEmergencia) "🚨 Estado: En camino a asistir incidencia" else "🟢 Estado: Disponible en central",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (atendiendoEmergencia) MaterialTheme.colorScheme.error else Color(0xFF2E7D32)
                                )
                            }
                            Switch(
                                checked = atendiendoEmergencia || hayEmergenciasActivas,
                                onCheckedChange = { atendiendoEmergencia = it }
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (hayEmergenciasActivas) "🚨 ¡ATENCIÓN: Botón activado! Hay emergencias en curso." else "✅ Sistema de alarmas operativo.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hayEmergenciasActivas) MaterialTheme.colorScheme.error else Color(0xFF2E7D32)
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Historial de Incidencias en Curso:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            if (alertas.isEmpty()) {
                item {
                    Text(text = "No hay incidencias reportadas (Iniciado desde 0).", fontSize = 13.sp, color = Color.Gray)
                }
            } else {
                items(alertas) { alerta ->
                    TarjetaAlerta(alerta = alerta, onCambiarEstado = { id, nuevoEstado ->
                        viewModel.cambiarEstadoAlerta(id, nuevoEstado)
                    })
                }
            }

            item {
                Text(
                    text = "Estado de Componentes y Sirenas:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(fallas) { falla ->
                ElevatedCard(
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.cambiarRol("Directiva") }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "Componente: ${falla.componente}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                        Text(text = "Falla: ${falla.descripcion}", fontSize = 13.sp, color = Color.DarkGray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Estado: ${falla.estado}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
@Preview()
fun PreviewSeccionEncargado() {
    SeccionEncargado(
        viewModel = viewModel(),
        fallas = emptyList(),
        alertas = emptyList()
    )
}