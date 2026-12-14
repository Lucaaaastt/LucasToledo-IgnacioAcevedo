package com.example.prueba2.ui.reportes

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.prueba2.data.catalogo.EspacioReserva
import com.example.prueba2.data.catalogo.TipoEspacio
import com.example.prueba2.data.catalogo.espaciosDelTipo
import com.example.prueba2.data.local.AppDatabase
import com.example.prueba2.data.local.EstadoReporte
import com.example.prueba2.data.local.ReporteConAutor
import com.example.prueba2.data.local.ReporteIncidencia
import com.example.prueba2.data.repository.CatalogoEspaciosRepository
import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val VerdePetroleo = Color(0xFF1F6E78)
private val TextoPrincipal = Color(0xFF1A2527)
private val TextoSecundario = Color(0xFF5C6B6E)

@Composable
private fun coloresCampoReporte() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = VerdePetroleo,
    unfocusedBorderColor = VerdePetroleo.copy(alpha = 0.45f),
    focusedLabelColor = VerdePetroleo,
    unfocusedLabelColor = TextoSecundario,
    cursorColor = VerdePetroleo,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    disabledContainerColor = Color(0xFFF0F5F5),
    disabledBorderColor = Color(0xFFD1DADF),
    disabledTextColor = TextoSecundario,
    disabledLabelColor = TextoSecundario
)

/** Pestaña de Menu para elegir el espacio, adjuntar evidencia y consultar los reportes propios. */
@Composable
fun VistaReportesUsuario(
    usuarioId: Int,
    viewModel: ReporteViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reportes by viewModel.reportesUsuario.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val actualizando by viewModel.actualizando.collectAsState()
    val avisoConexion by viewModel.avisoConexion.collectAsState()
    val mensajeExito by viewModel.mensajeExito.collectAsState()
    val mensajeError by viewModel.mensajeError.collectAsState()

    var ultimoGuardado by remember { mutableStateOf<String?>(null) }
    var tipoSeleccionado by remember { mutableStateOf<TipoEspacio?>(null) }
    var espacioSeleccionado by remember { mutableStateOf<EspacioReserva?>(null) }
    var descripcion by remember { mutableStateOf("") }
    var fotoUri by remember { mutableStateOf<String?>(null) }
    var uriTemporalCamara by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(usuarioId) {
        if (usuarioId > 0) {
            viewModel.cargarReportesUsuario(usuarioId)
        }
    }

    LaunchedEffect(mensajeExito) {
        mensajeExito?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            ultimoGuardado = it
            tipoSeleccionado = null
            espacioSeleccionado = null
            descripcion = ""
            fotoUri = null
            viewModel.limpiarMensajes()
        }
    }

    val camaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { fotoTomada ->
        if (fotoTomada && uriTemporalCamara != null) {
            fotoUri = uriTemporalCamara.toString()
        }
    }

    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            val nuevaUri = crearUriParaCamara(context)
            uriTemporalCamara = nuevaUri
            camaraLauncher.launch(nuevaUri)
        } else {
            Toast.makeText(
                context,
                "Permiso de cámara denegado. Puedes adjuntar desde galería.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val galeriaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uriElegida ->
        if (uriElegida != null) {
            val uriLocal = copiarImagenAAlmacenamientoInterno(context, uriElegida)
            if (uriLocal != null) {
                fotoUri = uriLocal
            } else {
                Toast.makeText(context, "No se pudo cargar la imagen.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun abrirCamaraConPermiso() {
        val estadoPermiso = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        )
        if (estadoPermiso == PackageManager.PERMISSION_GRANTED) {
            val nuevaUri = crearUriParaCamara(context)
            uriTemporalCamara = nuevaUri
            camaraLauncher.launch(nuevaUri)
        } else {
            permisoCamaraLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val catalogo by remember {
        CatalogoEspaciosRepository(AppDatabase.getDatabase(context), context).cargar()
    }.collectAsState(initial = TipoEspacio.entries.associateWith(::espaciosDelTipo))
    val listaEspacios = catalogo[tipoSeleccionado].orEmpty()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Reportar Incidencia",
                style = MaterialTheme.typography.headlineSmall,
                color = VerdePetroleo,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Informa problemas en salas, laboratorios o espacios comunes.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario
            )
            TextButton(
                onClick = { viewModel.cargarReportesUsuario(usuarioId) },
                enabled = !cargando && !actualizando
            ) {
                Text(
                    text = if (actualizando) "Actualizando…"
                    else if (avisoConexion != null || mensajeError != null) "Reintentar conexión y envíos"
                    else "Actualizar reportes",
                    color = VerdePetroleo
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, VerdePetroleo.copy(alpha = 0.3f)),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SelectorDesplegable(
                        habilitado = !cargando,
                        etiqueta = "Tipo de espacio",
                        valorActual = tipoSeleccionado?.etiqueta ?: "Seleccionar tipo...",
                        opciones = TipoEspacio.entries,
                        textoOpcion = { it.etiqueta },
                        alSeleccionar = { nuevoTipo ->
                            tipoSeleccionado = nuevoTipo
                            val disponibles = catalogo[nuevoTipo].orEmpty()
                            espacioSeleccionado = if (disponibles.size == 1) disponibles.first() else null
                        }
                    )

                    if (tipoSeleccionado != null) {
                        SelectorDesplegable(
                            habilitado = !cargando,
                            etiqueta = "Espacio específico",
                            valorActual = espacioSeleccionado?.nombre ?: "Seleccionar espacio...",
                            opciones = listaEspacios,
                            textoOpcion = { it.nombre },
                            alSeleccionar = { espacioSeleccionado = it }
                        )
                    }

                    OutlinedTextField(
                        enabled = !cargando,
                        value = descripcion,
                        onValueChange = { if (it.length <= 500) descripcion = it },
                        label = { Text("Descripción del problema") },
                        placeholder = { Text("Ej: Proyector sin señal o silla dañada...") },
                        minLines = 3,
                        maxLines = 5,
                        colors = coloresCampoReporte(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Evidencia fotográfica (opcional)",
                        style = MaterialTheme.typography.labelLarge,
                        color = VerdePetroleo
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            enabled = !cargando,
                            onClick = { abrirCamaraConPermiso() },
                            border = BorderStroke(1.5.dp, VerdePetroleo),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = VerdePetroleo),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Cámara")
                        }

                        OutlinedButton(
                            enabled = !cargando,
                            onClick = { galeriaLauncher.launch("image/*") },
                            border = BorderStroke(1.5.dp, VerdePetroleo),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = VerdePetroleo),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Galería")
                        }
                    }

                    if (fotoUri != null) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            ImagenEvidencia(
                                uriString = fotoUri!!,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            IconButton(
                                enabled = !cargando,
                                onClick = { fotoUri = null },
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.errorContainer
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Quitar foto",
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(4.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (mensajeError != null) {
                        Text(
                            text = mensajeError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = {
                            ultimoGuardado = null
                            viewModel.enviarReporte(
                                usuarioId = usuarioId,
                                espacioId = espacioSeleccionado?.id.orEmpty(),
                                descripcion = descripcion,
                                fotoUri = fotoUri
                            )
                        },
                        enabled = !cargando && espacioSeleccionado != null && descripcion.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdePetroleo,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Guardando y enviando…")
                        } else {
                            Text(if (mensajeError != null) "Reintentar envío" else "Enviar reporte")
                        }
                    }
                }
            }
        }

        item {
            HorizontalDivider(color = VerdePetroleo.copy(alpha = 0.18f), modifier = Modifier.padding(vertical = 4.dp))
            Text(
                text = "Mis reportes (${reportes.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextoPrincipal
            )
        }

        ultimoGuardado?.let { mensaje ->
            item {
                Text(
                    text = "Último resultado: $mensaje",
                    color = VerdePetroleo,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        avisoConexion?.let { aviso ->
            item { Text(aviso, color = TextoSecundario) }
        }

        if (reportes.isEmpty() && !actualizando) {
            item {
                Text(
                    text = if (avisoConexion == null && mensajeError == null) "Aún no has enviado reportes de incidencia."
                    else "No hay una copia guardada disponible. Reintenta la conexión para consultar tus reportes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
            }
        } else {
            items(reportes, key = { it.id }) { reporte ->
                TarjetaReporteUsuario(
                    reporte = reporte,
                    onDescartar = { viewModel.descartarError(usuarioId, reporte) }
                )
            }
        }
    }
}

/** Pestaña de MenuADM para consultar reportes y enviar una respuesta mediante el ViewModel. */
@Composable
fun VistaReportesAdmin(
    administradorId: Int,
    viewModel: ReporteViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val todosLosReportes by viewModel.todosLosReportes.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val actualizando by viewModel.actualizando.collectAsState()
    val avisoConexion by viewModel.avisoConexion.collectAsState()
    val mensajeExito by viewModel.mensajeExito.collectAsState()
    val mensajeError by viewModel.mensajeError.collectAsState()

    var reporteAResponder by remember { mutableStateOf<ReporteConAutor?>(null) }
    var textoRespuesta by remember { mutableStateOf("") }

    LaunchedEffect(administradorId) {
        if (administradorId > 0) {
            viewModel.cargarTodosLosReportes(administradorId)
        }
    }

    LaunchedEffect(mensajeExito) {
        mensajeExito?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            reporteAResponder = null
            textoRespuesta = ""
            viewModel.limpiarMensajes()
        }
    }

    if (reporteAResponder != null) {
        AlertDialog(
            onDismissRequest = { if (!cargando) reporteAResponder = null },
            title = { Text("Responder incidencia", color = VerdePetroleo) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Espacio: ${reporteAResponder!!.reporte.espacioId}",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextoPrincipal
                    )
                    Text(
                        text = "Reportado por: ${reporteAResponder!!.autorNombre}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoSecundario
                    )
                    OutlinedTextField(
                        enabled = !cargando,
                        value = textoRespuesta,
                        onValueChange = { if (it.length <= 500) textoRespuesta = it },
                        label = { Text("Comentario / Solución") },
                        placeholder = { Text("Ej: Equipo revisado y reparado.") },
                        minLines = 3,
                        colors = coloresCampoReporte(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    mensajeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.responderReporte(
                            administradorId = administradorId,
                            reporteId = reporteAResponder!!.reporte.id,
                            comentario = textoRespuesta
                        )
                    },
                    enabled = !cargando && textoRespuesta.isNotBlank()
                ) {
                    Text(
                        text = if (cargando) "Guardando respuesta…"
                        else if (mensajeError != null) "Reintentar respuesta"
                        else "Guardar respuesta",
                        color = VerdePetroleo
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { reporteAResponder = null }, enabled = !cargando) {
                    Text("Cancelar", color = VerdePetroleo)
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Gestión de Reportes",
                style = MaterialTheme.typography.headlineSmall,
                color = VerdePetroleo,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Revisa las incidencias reportadas y deja una respuesta.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario
            )
            TextButton(
                onClick = { viewModel.cargarTodosLosReportes(administradorId) },
                enabled = !cargando && !actualizando
            ) {
                Text(
                    text = if (actualizando) "Actualizando…"
                    else if (avisoConexion != null || mensajeError != null) "Reintentar conexión"
                    else "Actualizar reportes",
                    color = VerdePetroleo
                )
            }
        }

        if (mensajeError != null) {
            item {
                Text(
                    text = mensajeError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        avisoConexion?.let { aviso ->
            item { Text(aviso, color = TextoSecundario) }
        }

        if (todosLosReportes.isEmpty() && !actualizando) {
            item {
                Text(
                    text = if (avisoConexion == null && mensajeError == null) "No hay reportes de incidencia registrados."
                    else "No hay una copia guardada disponible. Reintenta la conexión para consultar los reportes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        } else {
            items(todosLosReportes, key = { it.reporte.id }) { itemReporte ->
                TarjetaReporteAdmin(
                    item = itemReporte,
                    alResponder = {
                        viewModel.limpiarMensajes()
                        textoRespuesta = itemReporte.reporte.comentarioAdmin.orEmpty()
                        reporteAResponder = itemReporte
                    }
                )
            }
        }
    }
}

@Composable
private fun TarjetaReporteUsuario(reporte: ReporteIncidencia, onDescartar: () -> Unit) {
    val esRevisado = reporte.estado == EstadoReporte.REVISADO
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, VerdePetroleo.copy(alpha = 0.25f)),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = reporte.espacioId,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
                AssistChip(
                    onClick = {},
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (esRevisado) Color(0xFFE0F2F1) else Color(0xFFE6F2F3),
                        labelColor = VerdePetroleo,
                        leadingIconContentColor = VerdePetroleo
                    ),
                    border = BorderStroke(1.dp, VerdePetroleo.copy(alpha = 0.3f)),
                    label = {
                        Text(
                            when {
                                reporte.errorEnvio != null -> "NO ENVIADO"
                                reporte.pendienteEnvio -> "PENDIENTE DE ENVÍO"
                                esRevisado -> "REVISADO"
                                else -> "PENDIENTE"
                            }
                        )
                    },
                    leadingIcon = if (esRevisado) {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else null
                )
            }

            if (reporte.pendienteEnvio) {
                Text(
                    text = "Guardado en el dispositivo. Se enviará al recuperar conexión.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario
                )
            }
            reporte.errorEnvio?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = onDescartar) {
                    Text("Descartar reporte no enviado", color = VerdePetroleo)
                }
            }

            Text(
                text = formatearFecha(reporte.fechaCreacion),
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario
            )

            Text(
                text = reporte.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = TextoPrincipal
            )

            if (!reporte.fotoUri.isNullOrBlank()) {
                ImagenEvidencia(
                    uriString = reporte.fotoUri,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }

            if (!reporte.comentarioAdmin.isNullOrBlank()) {
                Surface(
                    color = Color(0xFFE6F2F3),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Respuesta del Administrador:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = VerdePetroleo
                        )
                        Text(
                            text = reporte.comentarioAdmin,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextoPrincipal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaReporteAdmin(
    item: ReporteConAutor,
    alResponder: () -> Unit
) {
    val reporte = item.reporte
    val esRevisado = reporte.estado == EstadoReporte.REVISADO

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, VerdePetroleo.copy(alpha = 0.25f)),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reporte.espacioId,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )
                    Text(
                        text = "Por: ${item.autorNombre} • ${formatearFecha(reporte.fechaCreacion)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoSecundario
                    )
                }
                AssistChip(
                    onClick = {},
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (esRevisado) Color(0xFFE0F2F1) else Color(0xFFE6F2F3),
                        labelColor = VerdePetroleo
                    ),
                    border = BorderStroke(1.dp, VerdePetroleo.copy(alpha = 0.3f)),
                    label = { Text(if (esRevisado) "REVISADO" else "PENDIENTE") }
                )
            }

            Text(
                text = reporte.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = TextoPrincipal
            )

            if (!reporte.fotoUri.isNullOrBlank()) {
                ImagenEvidencia(
                    uriString = reporte.fotoUri,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }

            if (!reporte.comentarioAdmin.isNullOrBlank()) {
                Surface(
                    color = Color(0xFFE6F2F3),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Tu respuesta:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = VerdePetroleo
                        )
                        Text(
                            text = reporte.comentarioAdmin,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextoPrincipal
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = alResponder,
                enabled = !reporte.pendienteEnvio,
                border = BorderStroke(1.5.dp, VerdePetroleo),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = VerdePetroleo),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(when {
                    reporte.pendienteEnvio -> "Respuesta pendiente de envío"
                    esRevisado -> "Editar respuesta"
                    else -> "Responder y marcar revisado"
                })
            }
            reporte.errorEnvio?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun <T> SelectorDesplegable(
    etiqueta: String,
    valorActual: String,
    opciones: List<T>,
    textoOpcion: (T) -> String,
    alSeleccionar: (T) -> Unit,
    habilitado: Boolean = true
) {
    var expandido by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            enabled = habilitado,
            value = valorActual,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            colors = coloresCampoReporte(),
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(enabled = habilitado) { expandido = true }
        )
        DropdownMenu(
            expanded = expandido && habilitado,
            onDismissRequest = { expandido = false }
        ) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(textoOpcion(opcion)) },
                    onClick = {
                        alSeleccionar(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ImagenEvidencia(
    uriString: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, uriString) {
        value = withContext(Dispatchers.IO) {
            try {
                val opcionesBounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                abrirImagen(context, uriString)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, opcionesBounds)
                }

                var escala = 1
                while (opcionesBounds.outWidth / escala > 900 || opcionesBounds.outHeight / escala > 900) {
                    escala *= 2
                }

                val opcionesDecode = BitmapFactory.Options().apply { inSampleSize = escala }
                abrirImagen(context, uriString)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, opcionesDecode)?.asImageBitmap()
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap!!,
            contentDescription = "Evidencia fotográfica",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

private fun formatearFecha(timestamp: Long): String {
    val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-CL"))
    return formato.format(Date(timestamp))
}

private fun abrirImagen(context: Context, uri: String): InputStream? =
    if (uri.startsWith("data:image/jpeg;base64,")) {
        ByteArrayInputStream(Base64.decode(uri.substringAfter(','), Base64.DEFAULT))
    } else {
        context.contentResolver.openInputStream(Uri.parse(uri))
    }

private fun crearArchivoFoto(context: Context): File {
    val carpeta = File(context.filesDir, "reportes_fotos")
    if (!carpeta.exists()) carpeta.mkdirs()
    return File(carpeta, "incidencia_${System.currentTimeMillis()}.jpg")
}

private fun crearUriParaCamara(context: Context): Uri {
    val archivo = crearArchivoFoto(context)
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        archivo
    )
}

private fun copiarImagenAAlmacenamientoInterno(context: Context, uriOrigen: Uri): String? {
    return try {
        val destino = crearArchivoFoto(context)
        context.contentResolver.openInputStream(uriOrigen)?.use { input ->
            destino.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        Uri.fromFile(destino).toString()
    } catch (_: Exception) {
        null
    }
}
