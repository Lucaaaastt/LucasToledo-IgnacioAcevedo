package com.example.prueba2.ui.menu

import com.example.prueba2.data.repository.sincronizarPendientes
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.example.prueba2.data.local.AppDatabase
import com.example.prueba2.data.repository.ReporteRepository
import com.example.prueba2.ui.login.MainActivity
import com.example.prueba2.ui.reportes.ReporteViewModel
import com.example.prueba2.ui.reportes.ReporteViewModelFactory
import com.example.prueba2.ui.reportes.VistaReportesUsuario
import com.example.prueba2.ui.reservas.MisReservas
import com.example.prueba2.ui.reservas.NuevaReserva

class Menu : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            )
        )

        val usuarioId = intent.getIntExtra("USER_ID", -1)
        sincronizarPendientes(usuarioId)

        val nombreUsuario = intent.getStringExtra("USER_NOMBRE")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: "Solicitante"

        val database = AppDatabase.getDatabase(applicationContext)
        val reporteViewModel = ViewModelProvider(
            this,
            ReporteViewModelFactory(ReporteRepository(database, applicationContext))
        )[ReporteViewModel::class.java]

        setContent {
            val VerdePetroleo = Color(0xFF1F6E78)
            val context = LocalContext.current
            var mostrarAviso by remember { mutableStateOf(false) }
            var mostrarMenuUsuario by remember { mutableStateOf(false) }
            var itemSeleccionado by remember { mutableIntStateOf(0) }

            if (mostrarAviso) {
                AlertDialog(
                    onDismissRequest = { mostrarAviso = false },
                    title = { Text("Cerrar sesión", color = VerdePetroleo) },
                    text = { Text("¿Estás seguro de que deseas salir?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                mostrarAviso = false
                                Toast.makeText(context, "VOLVIENDO...", Toast.LENGTH_SHORT).show()
                                val intent = Intent(this@Menu, MainActivity::class.java)
                                startActivity(intent)
                                finish()
                            }
                        ) {
                            Text("Aceptar", color = VerdePetroleo)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { mostrarAviso = false }) {
                            Text("Cancelar", color = VerdePetroleo)
                        }
                    }
                )
            }

            Scaffold(
                containerColor = Color(0xFFF6FAFA),
                topBar = {
                    TopAppBar(
                        title = {},
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = VerdePetroleo,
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
                                    onDismissRequest = { mostrarMenuUsuario = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Cerrar sesión") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                                contentDescription = null,
                                                tint = VerdePetroleo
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
                        containerColor = Color.White
                    ) {
                        NavigationBarItem(
                            selected = itemSeleccionado == 0,
                            onClick = { itemSeleccionado = 0 },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                            label = { Text("Inicio") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = VerdePetroleo,
                                selectedTextColor = VerdePetroleo,
                                indicatorColor = VerdePetroleo.copy(alpha = 0.16f),
                                unselectedIconColor = Color(0xFF6B7280),
                                unselectedTextColor = Color(0xFF6B7280)
                            )
                        )
                        NavigationBarItem(
                            selected = itemSeleccionado == 1,
                            onClick = { itemSeleccionado = 1 },
                            icon = { Icon(Icons.Default.Folder, contentDescription = "Reportes") },
                            label = { Text("Reportes") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = VerdePetroleo,
                                selectedTextColor = VerdePetroleo,
                                indicatorColor = VerdePetroleo.copy(alpha = 0.16f),
                                unselectedIconColor = Color(0xFF6B7280),
                                unselectedTextColor = Color(0xFF6B7280)
                            )
                        )
                    }
                }
            ) { innerPadding ->
                if (itemSeleccionado == 0) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(horizontal = 28.dp, vertical = 20.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, VerdePetroleo.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = "Marcela Paz",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VerdePetroleo,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    text = "¡Hola, $nombreUsuario!",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A2527),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 4.dp)
                                )

                                Text(
                                    text = "Resumen rápido de tu actividad",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF5C6B6E),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(0xFFE6F2F3))
                                            .clickable {
                                                startActivity(Intent(this@Menu, MisReservas::class.java).apply {
                                                    putExtra("USER_ID", usuarioId)
                                                })
                                            }
                                            .padding(vertical = 14.dp, horizontal = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EventAvailable,
                                            contentDescription = "Ir a mis reservas",
                                            tint = VerdePetroleo,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Text(
                                            text = "Reservas",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = VerdePetroleo,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                        Text(
                                            text = "Activas y recientes",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF3E5256),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(0xFFF2F8F8))
                                            .clickable {
                                                itemSeleccionado = 1
                                            }
                                            .padding(vertical = 14.dp, horizontal = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Assessment,
                                            contentDescription = "Ir a reportes",
                                            tint = VerdePetroleo,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Text(
                                            text = "Reportes",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = VerdePetroleo,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                        Text(
                                            text = "Historial disponible",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF3E5256),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                startActivity(Intent(this@Menu, NuevaReserva::class.java).apply {
                                    putExtra("USER_ID", usuarioId)
                                })
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VerdePetroleo,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = "Nueva reserva",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                } else {
                    VistaReportesUsuario(
                        usuarioId = usuarioId,
                        viewModel = reporteViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}