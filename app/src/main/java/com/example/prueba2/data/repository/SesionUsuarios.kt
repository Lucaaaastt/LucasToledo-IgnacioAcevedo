package com.example.prueba2.data.repository

import android.database.sqlite.SQLiteException
import androidx.room.withTransaction
import android.content.Context
import com.example.prueba2.data.local.AppDatabase
import com.example.prueba2.data.local.Usuario
import com.example.prueba2.data.remote.ErrorUsuarios
import com.example.prueba2.data.remote.UsuariosApi

internal class SesionUsuarios(
    private val database: AppDatabase,
    private val api: UsuariosApi = UsuariosApi()
) {
    constructor(database: AppDatabase, context: Context) :
        this(database, UsuariosApi(context = context.applicationContext))

    suspend fun login(correo: String, password: String): Usuario {
        val correoLimpio = correo.trim()
        val usuarios = database.usuarioDao()
        try {
            val local = usuarios.login(correoLimpio, password)
            if (local != null && local.remotoId == null && database.respaldoDao().ultimoEnvio(local.id, TIPO_REGISTRO) != null) {
                return usuarios.obtenerPorId(local.id) ?: local
            }
            val perfil = try {
                api.login(correoLimpio, password)
            } catch (error: ErrorUsuarios) {
                if (!error.servicioInaccesible) throw error
                return local ?: throw error
            }

            return database.withTransaction {
                // Conserva el ID de Room para los datos locales. El ID del backend vincula la cuenta
                // y habilita los flujos compartidos de reservas y reportes.
                val existente = usuarios.obtenerPorIdRemoto(perfil.id)
                    ?: usuarios.obtenerCuentaLocalSinVincular(correoLimpio, password)
                val cuenta = Usuario(
                    id = existente?.id ?: 0,
                    nombre = perfil.nombre,
                    correo = correoLimpio,
                    password = password,
                    rol = perfil.rol,
                    remotoId = perfil.id
                )
                if (existente == null) {
                    cuenta.copy(id = usuarios.registrarUsuario(cuenta).toInt())
                } else {
                    usuarios.actualizarUsuario(cuenta)
                    cuenta
                }
            }
        } catch (_: SQLiteException) {
            throw ErrorUsuarios(mensaje = "No se pudo preparar el acceso a tus reservas locales.")
        }
    }
}
