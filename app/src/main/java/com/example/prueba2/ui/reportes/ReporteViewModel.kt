package com.example.prueba2.ui.reportes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.prueba2.data.local.ReporteConAutor
import com.example.prueba2.data.local.ReporteIncidencia
import com.example.prueba2.data.repository.ReporteRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/** Delega el acceso a datos al repositorio y expone listas, carga y errores a las pantallas Compose. */
class ReporteViewModel(
    private val repository: ReporteRepository
) : ViewModel() {

    val avisoConexion = repository.avisoConexion
    val actualizando = repository.actualizando

    private val _reportesUsuario = MutableStateFlow<List<ReporteIncidencia>>(emptyList())
    val reportesUsuario: StateFlow<List<ReporteIncidencia>> = _reportesUsuario.asStateFlow()

    private val _todosLosReportes = MutableStateFlow<List<ReporteConAutor>>(emptyList())
    val todosLosReportes: StateFlow<List<ReporteConAutor>> = _todosLosReportes.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _mensajeExito = MutableStateFlow<String?>(null)
    val mensajeExito: StateFlow<String?> = _mensajeExito.asStateFlow()

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    private var jobUsuario: Job? = null
    private var jobAdmin: Job? = null

    fun cargarReportesUsuario(usuarioId: Int) {
        _mensajeError.value = null
        jobUsuario?.cancel()
        jobUsuario = viewModelScope.launch {
            repository.obtenerPorUsuario(usuarioId)
                .catch { e -> _mensajeError.value = e.message ?: "Error al cargar tus reportes." }
                .collect { lista -> _reportesUsuario.value = lista }
        }
    }

    fun cargarTodosLosReportes(administradorId: Int) {
        _mensajeError.value = null
        jobAdmin?.cancel()
        jobAdmin = viewModelScope.launch {
            repository.obtenerTodosConAutor(administradorId)
                .catch { e -> _mensajeError.value = e.message ?: "Error al cargar los reportes." }
                .collect { lista -> _todosLosReportes.value = lista }
        }
    }

    fun enviarReporte(
        usuarioId: Int,
        espacioId: String,
        descripcion: String,
        fotoUri: String?
    ) {
        if (_cargando.value) return
        _cargando.value = true
        viewModelScope.launch {
            _mensajeError.value = null
            _mensajeExito.value = null
            try {
                val nuevoReporte = ReporteIncidencia(
                    usuarioId = usuarioId,
                    espacioId = espacioId,
                    descripcion = descripcion,
                    fotoUri = fotoUri
                )
                // El repositorio distingue entre guardado local, envío pendiente y confirmación remota.
                val id = repository.enviarReporte(nuevoReporte)
                _mensajeExito.value = when {
                    id > Long.MAX_VALUE / 2 -> "Reporte guardado en el dispositivo. Se enviará al recuperar conexión con la app abierta."
                    id > 0 -> "Reporte guardado en este dispositivo."
                    else -> "Reporte de incidencia enviado correctamente."
                }
                cargarReportesUsuario(usuarioId)
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (e: Exception) {
                _mensajeError.value = e.message ?: "No se pudo enviar el reporte."
            } finally {
                _cargando.value = false
            }
        }
    }

    fun responderReporte(
        administradorId: Int,
        reporteId: Long,
        comentario: String
    ) {
        if (_cargando.value) return
        _cargando.value = true
        viewModelScope.launch {
            _mensajeError.value = null
            _mensajeExito.value = null
            try {
                val confirmada = repository.responderReporte(administradorId, reporteId, comentario)
                _mensajeExito.value = if (confirmada) "Respuesta enviada y reporte marcado como revisado."
                    else "Respuesta guardada. Se enviará al recuperar conexión."
                cargarTodosLosReportes(administradorId)
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (e: Exception) {
                _mensajeError.value = e.message ?: "No se pudo guardar la respuesta."
            } finally {
                _cargando.value = false
            }
        }
    }

    fun descartarError(usuarioId: Int, reporte: ReporteIncidencia) {
        if (reporte.errorEnvio == null) return
        viewModelScope.launch {
            try {
                repository.descartarError(usuarioId, reporte.id)
                cargarReportesUsuario(usuarioId)
            } catch (cancelacion: CancellationException) { throw cancelacion }
            catch (_: Exception) { _mensajeError.value = "No se pudo descartar el reporte." }
        }
    }

    fun limpiarMensajes() {
        _mensajeExito.value = null
        _mensajeError.value = null
    }
}

class ReporteViewModelFactory(
    private val repository: ReporteRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReporteViewModel::class.java)) {
            return ReporteViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
