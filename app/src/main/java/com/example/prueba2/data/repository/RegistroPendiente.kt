package com.example.prueba2.data.repository

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.room.withTransaction
import com.example.prueba2.data.local.AppDatabase
import com.example.prueba2.data.local.Usuario
import com.example.prueba2.data.remote.ErrorUsuarios
import com.example.prueba2.data.remote.UsuariosApi
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal const val TIPO_REGISTRO = "registro"
internal const val ADMIN_PENDIENTE = "ADMIN_PENDIENTE"

internal class RegistroPendiente(private val db: AppDatabase, private val api: UsuariosApi) {
    private val usuarios = db.usuarioDao()
    private val envios = db.respaldoDao()

    suspend fun crear(nombre: String, correo: String, password: String, codigo: String? = null): Boolean =
        bloqueo.withLock {
            val email = correo.trim()
            val anterior = usuarios.obtenerCuentaLocalSinVincular(email, password)
            if (usuarios.existeCorreo(email) && (anterior == null || envios.ultimoEnvio(anterior.id, TIPO_REGISTRO) != null)) {
                throw ErrorUsuarios(mensaje = "Ya hay una cuenta con ese correo en este dispositivo. Inicia sesión.")
            }
            val perfil = try {
                api.registrar(nombre, email, password, codigo)
                api.login(email, password)
            } catch (error: ErrorUsuarios) {
                if (!error.servicioInaccesible) throw error
                null
            }
            val datos = JSONObject()
            if (perfil == null && codigo != null) {
                datos.put("codigo", withContext(Dispatchers.IO) { cifrarCodigo(codigo) })
            }
            db.withTransaction {
                val cuenta = Usuario(
                    id = anterior?.id ?: 0, nombre = nombre.trim(), correo = email, password = password,
                    rol = perfil?.rol ?: if (codigo == null) "SOLICITANTE" else ADMIN_PENDIENTE,
                    remotoId = perfil?.id
                )
                val id = if (anterior == null) usuarios.registrarUsuario(cuenta).toInt() else {
                    usuarios.actualizarUsuario(cuenta)
                    anterior.id
                }
                if (perfil == null) RespaldoRemoto(db, TIPO_REGISTRO).encolar(id, datos)
            }
            if (perfil == null) api.programarEnvios()
            perfil != null
        }

    suspend fun sincronizar(usuarioId: Int): String? = bloqueo.withLock {
        val usuario = usuarios.obtenerPorId(usuarioId) ?: return@withLock null
        if (usuario.remotoId != null) return@withLock null
        val pendiente = envios.ultimoEnvio(usuarioId, TIPO_REGISTRO) ?: return@withLock null
        pendiente.error?.let { return@withLock it }
        val datos = JSONObject(pendiente.datos)
        try {
            val codigo = datos.optString("codigo").takeIf(String::isNotEmpty)?.let {
                withContext(Dispatchers.IO) { descifrarCodigo(it) }
            }
            val perfil = try {
                api.registrar(usuario.nombre, usuario.correo, usuario.password, codigo)
                api.login(usuario.correo, usuario.password)
            } catch (error: ErrorUsuarios) {
                if (error.estadoHttp != 409) throw error
                // El POST pudo haberse completado antes de que se perdiera la respuesta.
                api.login(usuario.correo, usuario.password)
            }
            val rol = if (usuario.rol == ADMIN_PENDIENTE) "ADMIN" else "SOLICITANTE"
            if (perfil.rol != rol) throw ErrorUsuarios(mensaje = "El rol de la cuenta remota no coincide con el registro pendiente.")
            db.withTransaction {
                usuarios.actualizarUsuario(usuario.copy(nombre = perfil.nombre, rol = perfil.rol, remotoId = perfil.id))
                envios.confirmarRegistro(pendiente.id, perfil.id.toLong())
            }
            null
        } catch (error: ErrorUsuarios) {
            if (error.servicioInaccesible) return@withLock null
            val mensaje = "No se pudo confirmar tu cuenta. Tus datos siguen guardados en este dispositivo."
            envios.marcarError(pendiente.id, mensaje)
            mensaje
        } catch (_: java.security.GeneralSecurityException) {
            val mensaje = "No se pudo recuperar el código de administrador de este dispositivo."
            envios.marcarError(pendiente.id, mensaje)
            mensaje
        }
    }

    private companion object {
        val bloqueo = Mutex()
        const val ALIAS = "marcela-paz-registro-admin"

        fun clave(): SecretKey {
            val almacen = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            return (almacen.getKey(ALIAS, null) as? SecretKey)
                ?: KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
                    init(KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
                    generateKey()
                }
        }

        fun cifrarCodigo(codigo: String): String = Cipher.getInstance("AES/GCM/NoPadding").run {
            init(Cipher.ENCRYPT_MODE, clave())
            val cifrado = doFinal(codigo.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(iv + cifrado, Base64.NO_WRAP)
        }

        fun descifrarCodigo(codigo: String): String = Cipher.getInstance("AES/GCM/NoPadding").run {
            val bytes = Base64.decode(codigo, Base64.NO_WRAP)
            init(Cipher.DECRYPT_MODE, clave(), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
            doFinal(bytes, 12, bytes.size - 12).toString(Charsets.UTF_8)
        }
    }
}
