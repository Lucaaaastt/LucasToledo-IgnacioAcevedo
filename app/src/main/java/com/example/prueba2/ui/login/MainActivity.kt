package com.example.prueba2.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.prueba2.R
import com.example.prueba2.data.local.AppDatabase
import com.example.prueba2.data.remote.ErrorUsuarios
import com.example.prueba2.data.repository.SesionUsuarios
import com.example.prueba2.ui.menu.Menu
import com.example.prueba2.ui.menu.MenuADM
import com.example.prueba2.ui.registro.CapaRegistro
import com.example.prueba2.ui.registro.CapaRegistroAdm
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoginPantalla()
        }
    }
}

@Composable
fun LoginPantalla() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sesion = remember { SesionUsuarios(AppDatabase.getDatabase(context), context) }

    var isPasswordVisible by remember { mutableStateOf(false) }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var intentoGuardar by remember { mutableStateOf(false) }
    var ingresando by remember { mutableStateOf(false) }
    var errorLoginVisible by remember { mutableStateOf(false) }
    var errorConexion by remember { mutableStateOf<String?>(null) }

    val errorCorreo = intentoGuardar && correo.isBlank()
    val errorPassword = intentoGuardar && password.isBlank()

    val VerdePetroleo = Color(0xFF1F6E78)

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 28.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Logo Marcela Paz",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(250.dp)
                    .padding(bottom = 20.dp)
                    .clickable {
                        val intent = Intent(context, CapaRegistroAdm::class.java)
                        context.startActivity(intent)
                    }
            )

            AnimatedVisibility(
                visible = errorLoginVisible || errorConexion != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = errorConexion ?: "Correo o contraseña erróneos!",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            OutlinedTextField(
                enabled = !ingresando,
                value = correo,
                onValueChange = {
                    correo = it
                    errorLoginVisible = false
                    errorConexion = null
                },
                label = {
                    Text(
                        text = "Correo",
                        color = if (errorCorreo) MaterialTheme.colorScheme.error else VerdePetroleo
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFE6F2F3),
                    unfocusedContainerColor = Color(0xFFF2F8F8),
                    focusedBorderColor = VerdePetroleo,
                    unfocusedBorderColor = VerdePetroleo.copy(alpha = 0.55f),
                    cursorColor = VerdePetroleo
                ),
                singleLine = true,
                isError = errorCorreo,
                supportingText = {
                    if (errorCorreo) {
                        Text("CORREO ES OBLIGATORIO!", color = MaterialTheme.colorScheme.error)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                enabled = !ingresando,
                value = password,
                onValueChange = {
                    password = it
                    errorLoginVisible = false
                    errorConexion = null
                },
                label = {
                    Text(
                        text = "Contraseña",
                        color = if (errorPassword) MaterialTheme.colorScheme.error else VerdePetroleo
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFE6F2F3),
                    unfocusedContainerColor = Color(0xFFF2F8F8),
                    focusedBorderColor = VerdePetroleo,
                    unfocusedBorderColor = VerdePetroleo.copy(alpha = 0.55f),
                    cursorColor = VerdePetroleo
                ),
                singleLine = true,
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                isError = errorPassword,
                supportingText = {
                    if (errorPassword) {
                        Text("CONTRASEÑA ES OBLIGATORIA!", color = MaterialTheme.colorScheme.error)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Checkbox(
                    checked = isPasswordVisible,
                    onCheckedChange = { isPasswordVisible = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = VerdePetroleo,
                        uncheckedColor = VerdePetroleo.copy(alpha = 0.7f),
                        checkmarkColor = Color.White
                    )
                )
                Text(
                    text = "Mostrar Contraseña",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    intentoGuardar = true
                    errorLoginVisible = false
                    errorConexion = null
                    if (!ingresando && correo.isNotBlank() && password.isNotBlank()) {
                        ingresando = true
                        val correoIngresado = correo
                        val passwordIngresada = password
                        scope.launch {
                            try {
                                val usuario = sesion.login(correoIngresado, passwordIngresada)
                                Toast.makeText(context, "BIENVENIDO ${usuario.nombre}", Toast.LENGTH_LONG).show()
                                val destino = if (usuario.rol == "ADMIN") MenuADM::class.java else Menu::class.java
                                context.startActivity(Intent(context, destino).apply {
                                    putExtra("USER_ID", usuario.id)
                                    putExtra("USER_ROL", usuario.rol)
                                    putExtra("USER_NOMBRE", usuario.nombre)
                                })
                            } catch (error: ErrorUsuarios) {
                                if (error.estadoHttp == 401) {
                                    errorLoginVisible = true
                                } else {
                                    errorConexion = error.message ?: "No se pudo iniciar sesión. Inténtalo nuevamente."
                                }
                            } finally {
                                ingresando = false
                            }
                        }
                    }
                },
                enabled = !ingresando,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdePetroleo,
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFFBDBDBD),
                    disabledContentColor = Color(0xFF555555)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = if (ingresando) "Ingresando…" else if (errorConexion != null) "Reintentar ingreso" else "Ingresar",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¿No estás registrado?",
                    style = MaterialTheme.typography.bodyMedium
                )

                TextButton(onClick = {
                    val intent = Intent(context, CapaRegistro::class.java)
                    context.startActivity(intent)
                }) {
                    Text(
                        text = "Ingrese aquí",
                        fontWeight = FontWeight.Bold,
                        color = VerdePetroleo
                    )
                }
            }
        }
    }
}
