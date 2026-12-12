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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.prueba2.data.local.AppDatabase
import com.example.prueba2.data.repository.CatalogoEspaciosRepository
import com.example.prueba2.data.repository.ReservasCompartidas
import com.example.prueba2.data.repository.sincronizarPendientes
import com.example.prueba2.ui.login.MainActivity
import com.example.prueba2.ui.theme.LocalColoresApp
import com.example.prueba2.ui.theme.PreferenciasTema
import com.example.prueba2.ui.theme.Prueba2Theme

class NuevaReserva : ComponentActivity() {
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
        if (usuarioId <= 0) {
            Toast.makeText(this, "Vuelve a iniciar sesión para enviar una solicitud.", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = ReservasCompartidas(database, applicationContext)
        val catalogo = CatalogoEspaciosRepository(database, applicationContext)
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(NuevaReservaViewModel::class.java))
                return NuevaReservaViewModel(usuarioId, repository::enviarSolicitud, catalogo = catalogo.cargar()) as T
            }
        }
        val viewModel = ViewModelProvider(this, factory)[NuevaReservaViewModel::class.java]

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
                                    val intent = Intent(this@NuevaReserva, MainActivity::class.java).apply {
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
                                    finish()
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
                        NuevaReservaPantalla(
                            estado = viewModel.estado,
                            onTipo = viewModel::seleccionarTipo,
                            onEspacio = viewModel::seleccionarEspacio,
                            onFecha = viewModel::seleccionarFecha,
                            onInicio = viewModel::cambiarInicio,
                            onTermino = viewModel::cambiarTermino,
                            onMotivo = viewModel::cambiarMotivo,
                            onRevisar = viewModel::revisar,
                            onCerrarResumen = viewModel::cerrarResumen,
                            onEnviar = viewModel::enviar,
                            onCerrarExito = {
                                startActivity(Intent(this@NuevaReserva, MisReservas::class.java).apply {
                                    putExtra("USER_ID", usuarioId)
                                })
                                finish()
                            },
                            onVolver = { finish() }
                        )
                    }
                }
            }
        }
    }
}