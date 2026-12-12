package com.example.prueba2.ui.reservas

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.flowWithLifecycle
import com.example.prueba2.data.local.AppDatabase
import com.example.prueba2.data.local.EstadoReserva
import com.example.prueba2.data.repository.ReservasCompartidas
import com.example.prueba2.data.repository.sincronizarPendientes
import com.example.prueba2.ui.login.MainActivity
import com.example.prueba2.ui.theme.LocalColoresApp
import com.example.prueba2.ui.theme.PreferenciasTema
import com.example.prueba2.ui.theme.Prueba2Theme
import com.example.prueba2.utils.CalendarioReservas
import com.example.prueba2.utils.Notificaciones

class MisReservas : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            )
        )
        PreferenciasTema.inicializar(applicationContext)

        val usuarioId = intent.getIntExtra("USER_ID", -1)
        sincronizarPendientes(usuarioId)
        val esAdministrador = intent.getStringExtra("USER_ROL") == "ADMIN"
        if (usuarioId <= 0) {
            Toast.makeText(this, "Vuelve a iniciar sesión para consultar tus reservas.", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        val repository = ReservasCompartidas(AppDatabase.getDatabase(applicationContext), applicationContext)
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(MisReservasViewModel::class.java))
                return if (esAdministrador) {
                    MisReservasViewModel.paraAdministrador(
                        repository.obtenerPendientes(usuarioId),
                        avisoConexion = repository.avisoConexion,
                        decisionGuardada = { reserva, estado ->
                            val contexto = applicationContext
                            if (androidx.core.content.ContextCompat.checkSelfPermission(
                                    contexto, android.Manifest.permission.POST_NOTIFICATIONS
                                ) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                Notificaciones.enviarNotificacionReserva(contexto, reserva.espacio, estado)
                            }
                        }
                    ) { reservaId, decision ->
                        repository.resolverSolicitud(usuarioId, reservaId, decision)
                    }
                } else {
                    MisReservasViewModel(repository.obtenerPorUsuario(usuarioId), repository.avisoConexion) { id ->
                        repository.descartarError(usuarioId, id)
                    }
                } as T
            }
        }
        val viewModel = ViewModelProvider(this, factory)[MisReservasViewModel::class.java]

        setContent {
            Prueba2Theme {
                val context = LocalContext.current
                val colores = LocalColoresApp.current
                val modoNocturno by PreferenciasTema.modoNocturno.collectAsState()

                var mostrarMenuUsuario by remember { mutableStateOf(false) }
                var mostrarAviso by remember { mutableStateOf(false) }
                var itemSeleccionado by remember { mutableIntStateOf(0) }

                if (mostrarAviso) {
                    AlertDialog(
                        onDismissRequest = { mostrarAviso = false },
                        containerColor = colores.superficie,
                        title = { Text("Cerrar sesión", color = colores.acento) },
                        text = { Text("¿Estás seguro de que deseas salir?", color = colores.textoPrincipal) },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    mostrarAviso = false
                                    Toast.makeText(context, "VOLVIENDO...", Toast.LENGTH_SHORT).show()
                                    val intent = Intent(this@MisReservas, MainActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    }
                                    startActivity(intent)
                                    finish()
                                }
                            ) {
                                Text("Aceptar", color = colores.acento)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { mostrarAviso = false }) {
                                Text("Cancelar", color = colores.acento)
                            }
                        }
                    )
                }

                Scaffold(
                    containerColor = colores.fondo,
                    topBar = {
                        TopAppBar(
                            title = {},
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = colores.acento,
                                actionIconContentColor = Color.White
                            ),
                            actions = {
                                Box {
                                    IconButton(onClick = { mostrarMenuUsuario = true }) {
                                        Icon(
                                            imageVector = Icons.Default.AccountCircle,
                                            contentDescription = "Menú de usuario"
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = mostrarMenuUsuario,
                                        onDismissRequest = { mostrarMenuUsuario = false },
                                        containerColor = colores.superficie
                                    ) {
                                        DropdownMenuItem(
                                            text = {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = "Modo nocturno",
                                                        color = colores.textoPrincipal
                                                    )
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Switch(
                                                        checked = modoNocturno,
                                                        onCheckedChange = { activado ->
                                                            PreferenciasTema.establecerModoNocturno(context, activado)
                                                        },
                                                        colors = SwitchDefaults.colors(
                                                            checkedThumbColor = Color.White,
                                                            checkedTrackColor = colores.acento,
                                                            uncheckedThumbColor = colores.textoSecundario,
                                                            uncheckedTrackColor = colores.bloqueSecundario,
                                                            uncheckedBorderColor = colores.borde
                                                        )
                                                    )
                                                }
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = if (modoNocturno) Icons.Default.DarkMode else Icons.Default.LightMode,
                                                    contentDescription = null,
                                                    tint = colores.acento
                                                )
                                            },
                                            onClick = {
                                                PreferenciasTema.establecerModoNocturno(context, !modoNocturno)
                                            }
                                        )

                                        HorizontalDivider(color = colores.borde)

                                        DropdownMenuItem(
                                            text = { Text("Cerrar sesión", color = colores.textoPrincipal) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                                    contentDescription = null,
                                                    tint = colores.acento
                                                )
                                            },
                                            onClick = {
                                                mostrarMenuUsuario = false
                                                mostrarAviso = true
                                            }
                                        )
                                    }
                                }
                            }
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = colores.barraInferior
                        ) {
                            NavigationBarItem(
                                selected = itemSeleccionado == 0,
                                onClick = {
                                    itemSeleccionado = 0
                                    finish() // Regresa al Menú principal
                                },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                                label = { Text("Inicio") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = colores.acento,
                                    selectedTextColor = colores.acento,
                                    indicatorColor = colores.acento.copy(alpha = 0.16f),
                                    unselectedIconColor = colores.iconoInactivo,
                                    unselectedTextColor = colores.iconoInactivo
                                )
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        val flujo = remember(viewModel) {
                            viewModel.estado.flowWithLifecycle(
                                this@MisReservas.lifecycle,
                                Lifecycle.State.STARTED
                            )
                        }
                        val estado by flujo.collectAsState(initial = EstadoMisReservas())
                        val actualizando by repository.actualizando.collectAsState()

                        MisReservasPantalla(
                            reservas = estado.reservas,
                            cargando = estado.cargando,
                            errorCarga = estado.error,
                            avisoConexion = estado.avisoConexion,
                            actualizando = actualizando,
                            onReintentar = viewModel::reintentarCarga,
                            onDescartarError = viewModel::descartarError,
                            onVolver = { finish() },
                            titulo = if (esAdministrador) "Solicitudes pendientes" else "Mis reservas",
                            descripcion = if (esAdministrador) "Solicitudes enviadas por los usuarios para revisión." else "Consulta los datos de tus reservas.",
                            mensajeVacio = if (esAdministrador) "No hay solicitudes pendientes." else "Aún no tienes solicitudes de reserva.",
                            mostrarAccionesAdministrativas = esAdministrador,
                            decision = estado.decision,
                            onSolicitarDecision = viewModel::solicitarDecision,
                            onConfirmarDecision = viewModel::confirmarDecision,
                            onCancelarDecision = viewModel::cancelarDecision,
                            onAgregarAlCalendario = { reserva ->
                                if (!esAdministrador && reserva.estado == EstadoReserva.APROBADA) {
                                    CalendarioReservas.abrir(
                                        activity = this@MisReservas,
                                        espacio = reserva.espacio,
                                        fecha = reserva.fecha,
                                        horaInicio = reserva.horaInicio,
                                        horaTermino = reserva.horaTermino,
                                        motivo = reserva.motivo
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}