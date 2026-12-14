package com.example.prueba2.ui.registro

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.prueba2.data.remote.ErrorUsuarios
import com.example.prueba2.data.remote.UsuariosApi
import com.example.prueba2.data.local.AppDatabase
import com.example.prueba2.data.repository.RegistroPendiente
import com.example.prueba2.ui.login.MainActivity
import kotlinx.coroutines.launch

class CapaRegistroAdm: ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val registro = remember { RegistroPendiente(AppDatabase.getDatabase(context), UsuariosApi(context = context.applicationContext)) }
            var isPasswordVisible by remember { mutableStateOf(false) }

            var nombre by remember { mutableStateOf("") }
            var correo by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            var codigoSeguridad by remember { mutableStateOf("") }

            val nombreEsValido = nombre.trim().isNotEmpty()
            val correoEsValido = correoValido(correo)
            val passwordEsValida = passwordValida(password)
            val codigoEsValido = codigoSeguridad.isNotBlank()
            var codigoRechazado by remember { mutableStateOf(false) }

            var guardando by remember { mutableStateOf(false) }
            var errorRegistro by remember { mutableStateOf<String?>(null) }
            var intentoGuardar by remember { mutableStateOf(false) }

            val errorNombre = intentoGuardar && !nombreEsValido
            val errorCorreo = intentoGuardar && !correoEsValido
            val errorPassword = intentoGuardar && !passwordEsValida
            val errorCodigo = (intentoGuardar && !codigoEsValido) || codigoRechazado

            val VerdePetroleo = Color(0xFF1F6E78)

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {},
                        navigationIcon = {
                            IconButton(onClick = { finish() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver atrás",
                                    tint = VerdePetroleo
                                )
                            }
                        }
                    )
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .padding(horizontal = 32.dp, vertical = 16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "REGISTRO ADMINISTRACIÓN",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = VerdePetroleo,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    TextField(
                        enabled = !guardando,
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = {
                            Text(
                                text = "Ingrese Nombre",
                                color = if (errorNombre) MaterialTheme.colorScheme.error else VerdePetroleo
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFE6F2F3),
                            unfocusedContainerColor = Color(0xFFF2F8F8),
                            focusedIndicatorColor = VerdePetroleo,
                            unfocusedIndicatorColor = VerdePetroleo.copy(alpha = 0.55f),
                            cursorColor = VerdePetroleo
                        ),
                        singleLine = true,
                        isError = errorNombre,
                        supportingText = {
                            if (errorNombre) {
                                Text(
                                    text = "NOMBRE OBLIGATORIO!",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    TextField(
                        enabled = !guardando,
                        value = correo,
                        onValueChange = { correo = it },
                        label = {
                            Text(
                                text = "Ingrese Correo",
                                color = if (errorCorreo) MaterialTheme.colorScheme.error else VerdePetroleo
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFE6F2F3),
                            unfocusedContainerColor = Color(0xFFF2F8F8),
                            focusedIndicatorColor = VerdePetroleo,
                            unfocusedIndicatorColor = VerdePetroleo.copy(alpha = 0.55f),
                            cursorColor = VerdePetroleo
                        ),
                        singleLine = true,
                        isError = errorCorreo,
                        supportingText = {
                            if (errorCorreo) {
                                val mensajeCorreo = when {
                                    correo.isBlank() -> "CORREO OBLIGATORIO!"
                                    !correo.trim().endsWith("@gmail.com") -> "DEBE SER @gmail.com"
                                    else -> "CORREO DEMASIADO CORTO"
                                }
                                Text(text = mensajeCorreo, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    TextField(
                        enabled = !guardando,
                        value = password,
                        onValueChange = { password = it },
                        label = {
                            Text(
                                text = "Contraseña",
                                color = if (errorPassword) MaterialTheme.colorScheme.error else VerdePetroleo
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFE6F2F3),
                            unfocusedContainerColor = Color(0xFFF2F8F8),
                            focusedIndicatorColor = VerdePetroleo,
                            unfocusedIndicatorColor = VerdePetroleo.copy(alpha = 0.55f),
                            cursorColor = VerdePetroleo
                        ),
                        singleLine = true,
                        visualTransformation = if (isPasswordVisible){
                            VisualTransformation.None
                        }else{
                            PasswordVisualTransformation()
                        },
                        isError = errorPassword,
                        supportingText = {
                            if (errorPassword) {
                                val mensajePassword = when {
                                    password.isEmpty() -> "CONTRASEÑA OBLIGATORIA!"
                                    password.isBlank() -> "LA CONTRASEÑA NO PUEDE CONTENER SOLO ESPACIOS"
                                    else -> "DEBE POSEER AL MENOS 8 CARACTERES"
                                }
                                Text(
                                    text = mensajePassword,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)){
                        Checkbox(
                            checked = isPasswordVisible,
                            onCheckedChange = { isPasswordVisible = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = VerdePetroleo,
                                uncheckedColor = VerdePetroleo.copy(alpha = 0.7f),
                                checkmarkColor = Color.White
                            )
                        )
                        Text(text = "Mostrar Contraseña")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TextField(
                        enabled = !guardando,
                        value = codigoSeguridad,
                        onValueChange = {
                            codigoSeguridad = it
                            codigoRechazado = false
                        },
                        label = {
                            Text(
                                text = "Codigo Seguridad",
                                color = if (errorCodigo) MaterialTheme.colorScheme.error else VerdePetroleo
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFE6F2F3),
                            unfocusedContainerColor = Color(0xFFF2F8F8),
                            focusedIndicatorColor = VerdePetroleo,
                            unfocusedIndicatorColor = VerdePetroleo.copy(alpha = 0.55f),
                            cursorColor = VerdePetroleo
                        ),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = errorCodigo,
                        supportingText = {
                            if (errorCodigo) {
                                Text(
                                    text = if (codigoSeguridad.isBlank()) "CÓDIGO OBLIGATORIO!" else "CÓDIGO DE ADMIN INCORRECTO",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorRegistro?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (guardando) return@Button
                            errorRegistro = null
                            intentoGuardar = true
                            if (nombreEsValido && correoEsValido && passwordEsValida && codigoEsValido) {
                                guardando = true
                                val nombreIngresado = nombre
                                val correoIngresado = correo
                                val passwordIngresada = password
                                val codigoIngresado = codigoSeguridad
                                codigoRechazado = false
                                scope.launch {
                                    try {
                                        val confirmado = registro.crear(nombreIngresado, correoIngresado, passwordIngresada, codigoIngresado)
                                        val mensaje = if (confirmado) "Cuenta creada." else "Solicitud guardada. El rol se habilitará al validar tu código."
                                        Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
                                        startActivity(Intent(this@CapaRegistroAdm, MainActivity::class.java))
                                        finish()
                                    } catch (error: ErrorUsuarios) {
                                        if (error.estadoHttp == 403 && codigoSeguridad == codigoIngresado) {
                                            codigoRechazado = true
                                        }
                                        errorRegistro = error.message ?: "No se pudo registrar la cuenta. Inténtalo nuevamente."
                                    } catch (_: java.security.GeneralSecurityException) {
                                        errorRegistro = "No se pudo guardar el código de forma protegida en este dispositivo."
                                    } finally {
                                        guardando = false
                                    }
                                }
                            } else {
                                Toast.makeText(context, "COMPLETE LOS CAMPOS", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = !guardando,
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
                            text = if (guardando) "Guardando…" else if (errorRegistro != null) "Reintentar" else "Ingresar",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }

    private fun correoValido(correo: String): Boolean {
        val correoLimpio = correo.trim()
        return correoLimpio.endsWith("@gmail.com") && correoLimpio.length > 18
    }

    private fun passwordValida(password: String): Boolean {
        return password.isNotBlank() && password.length >= 8
    }
}
