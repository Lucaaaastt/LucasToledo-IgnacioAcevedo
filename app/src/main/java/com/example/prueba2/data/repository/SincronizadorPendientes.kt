package com.example.prueba2.data.repository

import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.prueba2.data.local.AppDatabase
import com.example.prueba2.BuildConfig
import com.example.prueba2.data.remote.UsuariosApi
import com.example.prueba2.data.remote.tieneConexionPara
import android.widget.Toast
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Reanuda la cola al abrir la app; no necesita un servicio permanente en segundo plano. */
internal fun ComponentActivity.sincronizarPendientes(usuarioId: Int) {
    if (usuarioId <= 0) return
    val database = AppDatabase.getDatabase(applicationContext)
    val reservas = ReservasCompartidas(database, applicationContext)
    val reportes = ReporteRepository(database, applicationContext)
    val registro = RegistroPendiente(database, UsuariosApi(context = applicationContext))
    lifecycleScope.launch {
        repeatOnLifecycle(Lifecycle.State.STARTED) {
            var avisoMostrado: String? = null
            while (true) {
                try {
                    if (applicationContext.tieneConexionPara(BuildConfig.USUARIOS_API_URL)) {
                        val eraAdminPendiente = database.usuarioDao().obtenerPorId(usuarioId)?.rol == ADMIN_PENDIENTE
                        val aviso = registro.sincronizar(usuarioId)
                        if (aviso != null && aviso != avisoMostrado) {
                            Toast.makeText(applicationContext, aviso, Toast.LENGTH_LONG).show()
                            avisoMostrado = aviso
                        }
                        if (eraAdminPendiente && database.usuarioDao().obtenerPorId(usuarioId)?.rol == "ADMIN") {
                            Toast.makeText(applicationContext, "Cuenta validada. Vuelve a iniciar sesión para abrir administración.", Toast.LENGTH_LONG).show()
                        }
                    }
                    reservas.sincronizar(usuarioId)
                    reportes.sincronizar(usuarioId)
                    val errorAccion = database.respaldoDao().ultimoError(usuarioId,
                        listOf(TIPO_DECISION_RESERVA, TIPO_RESPUESTA_REPORTE))
                    if (errorAccion?.error != null && errorAccion.error != avisoMostrado) {
                        val mensaje = "Una acción de administración no se pudo sincronizar: ${errorAccion.error}"
                        Toast.makeText(applicationContext, mensaje, Toast.LENGTH_LONG).show()
                        avisoMostrado = errorAccion.error
                    }
                } catch (cancelacion: CancellationException) {
                    throw cancelacion
                } catch (_: Exception) {
                    // La cola sigue en Room y se reintenta al recuperar el servicio.
                }
                delay(5_000)
            }
        }
    }
}
