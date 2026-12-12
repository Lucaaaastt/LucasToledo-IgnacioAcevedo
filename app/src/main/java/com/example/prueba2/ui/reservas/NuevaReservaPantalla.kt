package com.example.prueba2.ui.reservas

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.error as semanticError
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.prueba2.data.catalogo.TipoEspacio
import com.example.prueba2.ui.theme.ColoresApp
import com.example.prueba2.ui.theme.LocalColoresApp
import com.example.prueba2.ui.theme.Prueba2Theme
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val formatoFechaReserva = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val formatoHoraReserva = DateTimeFormatter.ofPattern("HH:mm")

@Composable
private fun coloresCampoReserva(colores: ColoresApp) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = colores.acento,
    unfocusedBorderColor = colores.borde,
    focusedLabelColor = colores.acento,
    unfocusedLabelColor = colores.textoSecundario,
    focusedTextColor = colores.textoPrincipal,
    unfocusedTextColor = colores.textoPrincipal,
    cursorColor = colores.acento,
    focusedLeadingIconColor = colores.acento,
    unfocusedLeadingIconColor = colores.acento.copy(alpha = 0.75f),
    focusedTrailingIconColor = colores.acento,
    unfocusedTrailingIconColor = colores.acento.copy(alpha = 0.75f),
    focusedContainerColor = colores.superficie,
    unfocusedContainerColor = colores.superficie,
    disabledContainerColor = colores.bloqueSecundario,
    disabledBorderColor = colores.borde.copy(alpha = 0.5f),
    disabledTextColor = colores.textoSecundario,
    disabledLabelColor = colores.textoSecundario,
    disabledLeadingIconColor = colores.textoSecundario,
    disabledTrailingIconColor = colores.textoSecundario
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaReservaPantalla(
    estado: EstadoNuevaReserva,
    onTipo: (TipoEspacio) -> Unit,
    onEspacio: (String) -> Unit,
    onFecha: (LocalDate) -> Unit,
    onInicio: (String) -> Unit,
    onTermino: (String) -> Unit,
    onMotivo: (String) -> Unit,
    onRevisar: () -> Unit,
    onCerrarResumen: () -> Unit,
    onEnviar: () -> Unit,
    onCerrarExito: () -> Unit,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val colores = LocalColoresApp.current
    val errores = if (estado.intentoRevisar) validarNuevaReserva(estado) else ErroresNuevaReserva()
    val espacios = estado.espaciosDisponibles
    val coloresCampo = coloresCampoReserva(colores)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onVolver, enabled = !estado.guardando) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver al menú",
                    tint = colores.acento
                )
            }
            Text(
                text = "Nueva reserva",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colores.acento
            )
        }

        Text(
            text = "Selecciona cuándo y dónde necesitas reservar.",
            style = MaterialTheme.typography.bodyLarge,
            color = colores.textoSecundario
        )

        SelectorReserva(
            etiqueta = "Tipo de espacio *",
            valor = estado.tipo?.etiqueta.orEmpty(),
            opciones = TipoEspacio.entries.filter { it in estado.catalogo }.map { it.name to it.etiqueta },
            colores = colores,
            error = errores.tipo,
            onSeleccionar = { onTipo(TipoEspacio.valueOf(it)) }
        )

        CampoSelectorReserva(
            etiqueta = "Fecha *",
            valor = estado.fecha?.format(formatoFechaReserva) ?: "Seleccionar fecha",
            icono = Icons.Default.DateRange,
            colores = colores,
            error = errores.fecha,
            onClick = {
                val hoy = LocalDate.now()
                val inicial = estado.fecha?.takeUnless { it.isBefore(hoy) } ?: hoy
                DatePickerDialog(
                    context,
                    { _, anio, mes, dia -> onFecha(LocalDate.of(anio, mes + 1, dia)) },
                    inicial.year, inicial.monthValue - 1, inicial.dayOfMonth
                ).apply {
                    datePicker.minDate = hoy.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                }.show()
            }
        )

        CampoHoraReserva(
            etiqueta = "Hora de inicio *",
            valor = estado.horaInicioTexto,
            colores = colores,
            error = errores.inicio,
            onValueChange = onInicio
        )

        CampoHoraReserva(
            etiqueta = "Hora de término *",
            valor = estado.horaTerminoTexto,
            colores = colores,
            error = errores.termino,
            onValueChange = onTermino
        )

        if (espacios.size == 1) {
            Surface(
                color = colores.acentoSuave,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = colores.acento
                    )
                    Column {
                        Text(
                            text = "Espacio seleccionado",
                            style = MaterialTheme.typography.labelMedium,
                            color = colores.acento
                        )
                        Text(
                            text = espacios.single().nombre,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colores.textoPrincipal
                        )
                    }
                }
            }
        } else {
            SelectorReserva(
                etiqueta = if (estado.tipo == TipoEspacio.LABORATORIO) "Laboratorio *" else "Espacio *",
                valor = estado.espacioSeleccionado?.nombre.orEmpty(),
                opciones = espacios.map { it.id to it.nombre },
                colores = colores,
                error = errores.espacio,
                habilitado = estado.tipo != null,
                onSeleccionar = onEspacio
            )
        }

        OutlinedTextField(
            value = estado.motivo,
            onValueChange = onMotivo,
            label = { Text("Motivo de la reserva *") },
            placeholder = { Text("Ej.: Clase de tecnología", color = colores.textoSecundario) },
            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
            minLines = 3,
            maxLines = 6,
            colors = coloresCampo,
            isError = errores.motivo != null,
            supportingText = {
                Column {
                    errores.motivo?.let { Text(it) }
                    Text(
                        text = "${estado.motivo.length}/300 caracteres",
                        color = colores.textoSecundario
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        estado.errorGuardado?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { semanticError(it) }
            )
        }

        Button(
            onClick = onRevisar,
            enabled = !estado.guardando,
            colors = ButtonDefaults.buttonColors(
                containerColor = colores.acento,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                text = "Revisar solicitud",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Text(
            text = "* Campos obligatorios. La solicitud requiere aprobación del administrador. El horario se bloquea cuando el servidor recibe y acepta la solicitud.",
            style = MaterialTheme.typography.bodySmall,
            color = colores.textoSecundario
        )
    }

    if (estado.mostrarResumen) {
        AlertDialog(
            onDismissRequest = onCerrarResumen,
            containerColor = colores.superficie,
            title = { Text("Revisa los datos", color = colores.acento) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = estado.espacioSeleccionado?.nombre.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        color = colores.textoPrincipal
                    )
                    Text("Fecha: ${estado.fecha?.format(formatoFechaReserva)}", color = colores.textoPrincipal)
                    Text(
                        text = "Horario: ${estado.horaInicio?.format(formatoHoraReserva)} – ${estado.horaTermino?.format(formatoHoraReserva)}",
                        color = colores.textoPrincipal
                    )
                    Text("Motivo: ${estado.motivo.trim()}", color = colores.textoPrincipal)
                    Text(
                        text = "Se intentará enviar al servidor. Sin conexión quedará guardada para enviarla después; el horario solo se bloqueará cuando el servidor la acepte.",
                        color = colores.textoSecundario
                    )
                    estado.errorGuardado?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { semanticError(it) })
                    }
                    if (estado.guardando) {
                        CircularProgressIndicator(
                            color = colores.acento,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onEnviar, enabled = !estado.guardando) {
                    Text(
                        text = if (estado.guardando) "Guardando y enviando…" else if (estado.errorGuardado != null) "Reintentar envío" else "Enviar solicitud",
                        color = colores.acento
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onCerrarResumen, enabled = !estado.guardando) {
                    Text("Editar datos", color = colores.acento)
                }
            }
        )
    }

    if (estado.reservaGuardadaId != null) {
        AlertDialog(
            onDismissRequest = onCerrarExito,
            containerColor = colores.superficie,
            title = {
                Text(
                    text = if (estado.reservaGuardadaId!! > 0) "Solicitud guardada en el dispositivo" else "Solicitud enviada",
                    color = colores.acento
                )
            },
            text = {
                Text(
                    text = when {
                        estado.pendienteEnvio -> "Se enviará al recuperar conexión con la app abierta. El servidor comprobará el horario antes de aceptarla; aún no está reservado."
                        estado.reservaGuardadaId > 0 -> "Esta cuenta guarda sus solicitudes en este dispositivo. La solicitud está pendiente de aprobación local."
                        else -> "Tu solicitud fue recibida por el servidor y está pendiente de aprobación del administrador. El horario quedó ocupado."
                    },
                    color = colores.textoPrincipal
                )
            },
            confirmButton = {
                TextButton(onClick = onCerrarExito) {
                    Text("Ver mis reservas", color = colores.acento)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorReserva(
    etiqueta: String,
    valor: String,
    opciones: List<Pair<String, String>>,
    colores: ColoresApp,
    onSeleccionar: (String) -> Unit,
    error: String? = null,
    habilitado: Boolean = true
) {
    var expandido by rememberSaveable { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expandido && habilitado,
        onExpandedChange = { if (habilitado) expandido = it }
    ) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            readOnly = true,
            enabled = habilitado,
            label = { Text(etiqueta) },
            placeholder = { Text("Seleccionar", color = colores.textoSecundario) },
            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido && habilitado) },
            colors = coloresCampoReserva(colores),
            isError = error != null,
            supportingText = error?.let { mensaje -> { Text(mensaje) } },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = habilitado)
        )
        ExposedDropdownMenu(
            expanded = expandido && habilitado,
            onDismissRequest = { expandido = false },
            containerColor = colores.superficie
        ) {
            opciones.forEach { (id, nombre) ->
                DropdownMenuItem(
                    text = { Text(nombre, color = colores.textoPrincipal) },
                    onClick = {
                        onSeleccionar(id)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
private fun CampoHoraReserva(
    etiqueta: String,
    valor: String,
    colores: ColoresApp,
    error: String?,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValueChange,
        label = { Text(etiqueta) },
        placeholder = { Text("09:00", color = colores.textoSecundario) },
        leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
        colors = coloresCampoReserva(colores),
        isError = error != null,
        supportingText = { Text(error ?: "Formato de 24 horas: HH:mm") },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CampoSelectorReserva(
    etiqueta: String,
    valor: String,
    icono: ImageVector,
    colores: ColoresApp,
    error: String?,
    onClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelLarge,
            color = if (error != null) MaterialTheme.colorScheme.error else colores.acento
        )
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, if (error != null) MaterialTheme.colorScheme.error else colores.borde),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = colores.superficie,
                contentColor = colores.textoPrincipal
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .semantics { error?.let { semanticError(it) } }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = colores.acento
                )
                Text(valor, style = MaterialTheme.typography.bodyLarge, color = colores.textoPrincipal)
            }
        }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun NuevaReservaPreview() {
    Prueba2Theme {
        NuevaReservaPantalla(
            estado = EstadoNuevaReserva(tipo = TipoEspacio.LABORATORIO, espacioId = "LAB-2"),
            onTipo = {}, onEspacio = {}, onFecha = {}, onInicio = {}, onTermino = {},
            onMotivo = {}, onRevisar = {}, onCerrarResumen = {}, onEnviar = {},
            onCerrarExito = {}, onVolver = {}
        )
    }
}