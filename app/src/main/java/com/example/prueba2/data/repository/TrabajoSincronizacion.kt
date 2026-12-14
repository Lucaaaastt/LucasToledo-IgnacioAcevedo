package com.example.prueba2.data.repository

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import com.example.prueba2.data.local.AppDatabase
import com.example.prueba2.data.remote.UsuariosApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val TRABAJO_SINCRONIZACION = 4201

internal fun Context.programarSincronizacion() {
    val scheduler = getSystemService(JobScheduler::class.java) ?: return
    if (scheduler.getPendingJob(TRABAJO_SINCRONIZACION) != null) return
    scheduler.schedule(JobInfo.Builder(TRABAJO_SINCRONIZACION, ComponentName(this, TrabajoSincronizacion::class.java))
        .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
        .setPersisted(true)
        .build())
}

class TrabajoSincronizacion : JobService() {
    private var trabajo: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        trabajo = CoroutineScope(Dispatchers.Main).launch {
            val reintentar = try {
                val db = AppDatabase.getDatabase(applicationContext)
                val registro = RegistroPendiente(db, UsuariosApi(context = applicationContext))
                val reservas = ReservasCompartidas(db, applicationContext)
                val reportes = ReporteRepository(db, applicationContext)
                val cola = db.respaldoDao()
                for (id in cola.usuariosConEnviosPendientes()) {
                    registro.sincronizar(id)
                    reservas.sincronizar(id)
                    reportes.sincronizar(id)
                }
                cola.quedanEnviosProcesables()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                true
            }
            jobFinished(params, reintentar)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        trabajo?.cancel()
        return true
    }
}
