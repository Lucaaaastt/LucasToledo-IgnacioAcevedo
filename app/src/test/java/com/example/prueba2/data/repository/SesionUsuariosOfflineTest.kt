package com.example.prueba2.data.repository

import android.content.Context
import android.content.ContextWrapper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.prueba2.data.local.AppDatabase
import com.example.prueba2.data.local.Usuario
import com.example.prueba2.data.remote.ErrorUsuarios
import com.example.prueba2.data.remote.UsuariosApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SesionUsuariosOfflineTest {
    @Test
    fun sinRedUsaLaCuentaDeRoomYValidaLaContrasena() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sinRed = object : ContextWrapper(context) {
            override fun getSystemService(name: String): Any? =
                if (name == Context.CONNECTIVITY_SERVICE) null else super.getSystemService(name)
        }
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val usuario = Usuario(
                nombre = "Ana", correo = "ana@example.com", password = "prueba123",
                rol = "SOLICITANTE", remotoId = 51
            )
            val id = db.usuarioDao().registrarUsuario(usuario).toInt()
            // Si se intenta usar esta URL por HTTP, la prueba falla antes de leer Room.
            val sesion = SesionUsuarios(db, UsuariosApi("sin-url-remota", sinRed))

            assertEquals(usuario.copy(id = id), sesion.login(usuario.correo, usuario.password))
            try {
                sesion.login(usuario.correo, "incorrecta")
                fail("La contraseña incorrecta no debe abrir la sesión local.")
            } catch (error: ErrorUsuarios) {
                assertEquals("Sin conexión a internet. Conéctate a una red para continuar.", error.message)
            }
        } finally {
            db.close()
        }
    }
}
