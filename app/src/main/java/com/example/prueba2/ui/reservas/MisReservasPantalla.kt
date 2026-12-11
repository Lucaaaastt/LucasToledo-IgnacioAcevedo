package com.example.prueba2.ui.reservas

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.prueba2.data.local.EstadoReserva
import com.example.prueba2.ui.theme.Prueba2Theme
import com.example.prueba2.utils.Notificaciones
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val VerdePetroleo = Color(0xFF1F6E78)
private val FondoClaro = Color(0xFFF6FAFA)
private val TextoPrincipal = Color(0xFF1A2527)
private val TextoSecundario = Color(0xFF5C6B6E)

// Datos exclusivos de demostración: no se guardan en Room ni pertenecen a un usuario.
private val reservasDeEjemplo = listOf(
    ReservaResumen(
        id = "ejemplo-1",
        espacio = "Laboratorio de Computación 2",
        fecha = LocalDate.of(2026, 10, 26),
        horaInicio = LocalTime.of(10, 0),
        horaTermino = LocalTime.of(11, 0),
        motivo = "Clase de tecnología"
    ),
    ReservaResumen(
        id = "ejemplo-2",
        espacio = "Biblioteca",
        fecha = LocalDate.of(2026, 10, 27),
        horaInicio = LocalTime.of(14, 0),
        horaTermino = LocalTime.of(15, 30),
        motivo = "Taller de lectura",
        estado = EstadoReserva.APROBADA
    )
)

private val formatoFecha = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-CL"))
private val formatoHora = DateTimeFormatter.ofPattern("HH:mm")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisReservasPantalla(
    reservas: List<ReservaResumen>,
    onVolver: () -> Unit,
    cargando: Boolean = false,
    errorCarga: String? = null,
    avisoConexion: String? = null,
    actualizando: Boolean = false,
    onReintentar: () -> Unit = {},
    onDescartarError: (ReservaResumen) -> Unit = {},
    titulo: String = "Mis reservas",
    descripcion: String = "Consulta los datos de tus reservas.",
    mensajeVacio: String = "Aún no tienes solicitudes de reserva.",
    mostrarAccionesAdministrativas: Boolean = false,
    decision: EstadoDecisionReserva = EstadoDecisionReserva(),
    onSolicitarDecision: (ReservaResumen, EstadoReserva) -> Unit = { _, _ -> },
    onConfirmarDecision: () -> Unit = {},
    onCancelarDecision: () -> Unit = {},
    onAgregarAlCalendario: (ReservaResumen) -> Unit = {}
) {
    val context = LocalContext.current
    // PARA PEDIR PERMISO POR NOTIFIACIONES
    val launcherPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Se ejecuta al responder el dialogo */ }

    // SE CREAR CANAL Y PEDIR PERMISO AL CARGAR PANTALLA
    LaunchedEffect(Unit) {
        Notificaciones.crearCanalNotificaciones(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcherPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        containerColor = FondoClaro,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = titulo,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = VerdePetroleo,
                    navigationIconContentColor = Color.White,
                    titleContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver al menú"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextoSecundario
                )
            }

            decision.mensaje?.let { mensaje ->
                item {
                    Text(
                        text = mensaje,
                        color = VerdePetroleo,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (cargando) {
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = VerdePetroleo,
                            modifier = Modifier.size(24.dp)
                        )
                        Text("Cargando solicitudes…", color = TextoPrincipal)
                    }
                }
            }

            item {
                TextButton(
                    onClick = onReintentar,
                    enabled = !actualizando && !decision.guardando
                ) {
                    Text(
                        text = if (actualizando) "Actualizando…"
                        else if (avisoConexion != null || errorCarga != null) "Reintentar conexión y envíos"
                        else "Actualizar reservas",
                        color = VerdePetroleo
                    )
                }
            }

            avisoConexion?.let { aviso ->
                item { Text(aviso, color = TextoSecundario) }
            }

            errorCarga?.let { mensaje ->
                item { Text(mensaje, color = MaterialTheme.colorScheme.error) }
            }

            if (!cargando && !actualizando && errorCarga == null && reservas.isEmpty()) {
                item {
                    Text(
                        text = if (avisoConexion == null) mensajeVacio
                        else "No hay una copia guardada disponible. Reintenta la conexión para consultar las reservas.",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextoPrincipal,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            } else {
                items(reservas, key = { it.id }) { reserva ->
                    ReservaTarjeta(
                        reserva = reserva,
                        mostrarAccionesAdministrativas = mostrarAccionesAdministrativas,
                        accionesHabilitadas = !decision.guardando,
                        onSolicitarDecision = onSolicitarDecision,
                        onDescartarError = onDescartarError,
                        onAgregarAlCalendario = onAgregarAlCalendario
                    )
                }
            }
        }
    }

    val seleccionada = decision.reserva
    val destino = decision.estadoDestino
    if (mostrarAccionesAdministrativas && seleccionada != null && destino != null) {
        val aprobar = destino == EstadoReserva.APROBADA
        AlertDialog(
            onDismissRequest = onCancelarDecision,
            title = {
                Text(
                    text = if (aprobar) "Aprobar solicitud" else "Rechazar solicitud",
                    color = VerdePetroleo
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = seleccionada.espacio,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextoPrincipal
                    )
                    Text(seleccionada.fecha.format(formatoFecha), color = TextoPrincipal)
                    Text(
                        text = "${seleccionada.horaInicio.format(formatoHora)} – ${seleccionada.horaTermino.format(formatoHora)}",
                        color = TextoPrincipal
                    )
                    Text(
                        text = if (aprobar) "La reserva quedará aprobada y mantendrá ocupado el horario."
                        else "La solicitud quedará rechazada y dejará de ocupar este horario.",
                        color = TextoSecundario
                    )
                    decision.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                    if (decision.guardando) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = VerdePetroleo,
                                modifier = Modifier.size(24.dp)
                            )
                            Text("Guardando decisión…", color = TextoPrincipal)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmarDecision,
                    enabled = !decision.guardando
                ) {
                    Text(
                        text = if (aprobar) "Aprobar" else "Rechazar",
                        color = if (aprobar) VerdePetroleo else MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onCancelarDecision,
                    enabled = !decision.guardando
                ) {
                    Text("Cancelar", color = VerdePetroleo)
                }
            }
        )
    }
}

@Composable
private fun ReservaTarjeta(
    reserva: ReservaResumen,
    mostrarAccionesAdministrativas: Boolean,
    accionesHabilitadas: Boolean,
    onSolicitarDecision: (ReservaResumen, EstadoReserva) -> Unit,
    onAgregarAlCalendario: (ReservaResumen) -> Unit,
    onDescartarError: (ReservaResumen) -> Unit
) {
    val (badgeFondo, badgeContenido) = when (reserva.estado) {
        EstadoReserva.APROBADA -> Color(0xFFE0F2F1) to VerdePetroleo
        EstadoReserva.RECHAZADA -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        EstadoReserva.PENDIENTE -> Color(0xFFE6F2F3) to Color(0xFF2B5B62)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, VerdePetroleo.copy(alpha = 0.25f)),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = reserva.espacio,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = TextoPrincipal
            )

            reserva.solicitanteNombre?.let { nombre ->
                Text(
                    text = "Solicitante: $nombre",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextoPrincipal
                )
            }

            Surface(
                color = badgeFondo,
                contentColor = badgeContenido,
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when (reserva.estado) {
                            EstadoReserva.APROBADA -> Icons.Default.Check
                            EstadoReserva.RECHAZADA -> Icons.Default.Close
                            EstadoReserva.PENDIENTE -> Icons.Default.Schedule
                        },
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when (reserva.estado) {
                            EstadoReserva.APROBADA -> "Aprobada"
                            EstadoReserva.RECHAZADA -> "Rechazada"
                            EstadoReserva.PENDIENTE -> when {
                                reserva.errorEnvio != null -> "No enviada"
                                reserva.pendienteEnvio -> "Pendiente de envío"
                                else -> "Pendiente de aprobación"
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (reserva.pendienteEnvio) {
                Text(
                    text = "Guardada en el dispositivo. Se enviará al recuperar conexión; todavía no bloquea el horario.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario
                )
            }

            reserva.errorEnvio?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { onDescartarError(reserva) }) {
                    Text("Descartar solicitud no enviada", color = VerdePetroleo)
                }
            }

            ReservaDato(Icons.Default.DateRange, reserva.fecha.format(formatoFecha))
            ReservaDato(
                Icons.Default.Schedule,
                "${reserva.horaInicio.format(formatoHora)} – ${reserva.horaTermino.format(formatoHora)}"
            )

            HorizontalDivider(color = VerdePetroleo.copy(alpha = 0.15f))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Motivo",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextoSecundario
                )
                Text(
                    text = reserva.motivo,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextoPrincipal
                )
            }

            if (!mostrarAccionesAdministrativas && reserva.estado == EstadoReserva.APROBADA) {
                OutlinedButton(
                    onClick = { onAgregarAlCalendario(reserva) },
                    border = BorderStroke(1.5.dp, VerdePetroleo),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = VerdePetroleo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text("Agregar al calendario", modifier = Modifier.padding(start = 8.dp))
                }
            }

            if (mostrarAccionesAdministrativas && reserva.estado == EstadoReserva.PENDIENTE) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onSolicitarDecision(reserva, EstadoReserva.APROBADA) },
                        enabled = accionesHabilitadas,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdePetroleo,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Aprobar")
                    }
                    OutlinedButton(
                        onClick = { onSolicitarDecision(reserva, EstadoReserva.RECHAZADA) },
                        enabled = accionesHabilitadas,
                        border = BorderStroke(1.5.dp, VerdePetroleo),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = VerdePetroleo),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Rechazar")
                    }
                }
            }
        }
    }
}

@Composable
private fun ReservaDato(icono: ImageVector, texto: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = VerdePetroleo,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium,
            color = TextoPrincipal
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun MisReservasPreview() {
    Prueba2Theme {
        MisReservasPantalla(reservasDeEjemplo, onVolver = {})
    }
}

@Preview(showBackground = true, widthDp = 320, heightDp = 640)
@Composable
private fun MisReservasVaciasPreview() {
    Prueba2Theme {
        MisReservasPantalla(emptyList(), onVolver = {})
    }
}

@Preview(showBackground = true, widthDp = 320, heightDp = 800)
@Composable
private fun SolicitudesAdministradorPreview() {
    Prueba2Theme {
        MisReservasPantalla(
            reservas = listOf(reservasDeEjemplo.first().copy(solicitanteNombre = "Marcela")),
            onVolver = {},
            titulo = "Solicitudes pendientes",
            descripcion = "Solicitudes enviadas por los usuarios para revisión.",
            mensajeVacio = "No hay solicitudes pendientes.",
            mostrarAccionesAdministrativas = true
        )
    }
}