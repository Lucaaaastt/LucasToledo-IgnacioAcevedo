package com.example.prueba2.ui.theme

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object PreferenciasTema {
    private const val PREFS_NAME = "preferencias_tema_prueba2"
    private const val KEY_MODO_NOCTURNO = "modo_nocturno"

    private val _modoNocturno = MutableStateFlow(false)
    val modoNocturno: StateFlow<Boolean> = _modoNocturno.asStateFlow()

    fun inicializar(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _modoNocturno.value = prefs.getBoolean(KEY_MODO_NOCTURNO, false)
    }

    fun establecerModoNocturno(context: Context, activado: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_MODO_NOCTURNO, activado).apply()
        _modoNocturno.value = activado
    }
}

data class ColoresApp(
    val nocturno: Boolean,
    val acento: Color,
    val acentoSuave: Color,
    val fondo: Color,
    val superficie: Color,
    val bloqueSecundario: Color,
    val textoPrincipal: Color,
    val textoSecundario: Color,
    val borde: Color,
    val barraInferior: Color,
    val iconoInactivo: Color
)

fun coloresParaModo(nocturno: Boolean): ColoresApp = if (nocturno) {
    ColoresApp(
        nocturno = true,
        acento = Color(0xFF4FA3AE),
        acentoSuave = Color(0xFF1A3A3F),
        fondo = Color(0xFF0E1718),
        superficie = Color(0xFF162325),
        bloqueSecundario = Color(0xFF1E3033),
        textoPrincipal = Color(0xFFEAF3F4),
        textoSecundario = Color(0xFFA6B9BC),
        borde = Color(0xFF4FA3AE).copy(alpha = 0.40f),
        barraInferior = Color(0xFF131F21),
        iconoInactivo = Color(0xFF8CA0A3)
    )
} else {
    ColoresApp(
        nocturno = false,
        acento = Color(0xFF1F6E78),
        acentoSuave = Color(0xFFE6F2F3),
        fondo = Color(0xFFF6FAFA),
        superficie = Color.White,
        bloqueSecundario = Color(0xFFF2F8F8),
        textoPrincipal = Color(0xFF1A2527),
        textoSecundario = Color(0xFF5C6B6E),
        borde = Color(0xFF1F6E78).copy(alpha = 0.35f),
        barraInferior = Color.White,
        iconoInactivo = Color(0xFF6B7280)
    )
}

val LocalColoresApp = staticCompositionLocalOf { coloresParaModo(false) }

private val VerdePetroleoClaro = Color(0xFF1F6E78)
private val VerdePetroleoOscuro = Color(0xFF4FA3AE)

private val DarkColorScheme = darkColorScheme(
    primary = VerdePetroleoOscuro,
    onPrimary = Color(0xFF062327),
    primaryContainer = Color(0xFF1A3A3F),
    onPrimaryContainer = Color(0xFFBDF0F5),
    secondary = Color(0xFF7EC4CD),
    onSecondary = Color(0xFF072529),
    secondaryContainer = Color(0xFF162E32),
    onSecondaryContainer = Color(0xFFD7F2F5),
    background = Color(0xFF0E1718),
    onBackground = Color(0xFFEAF3F4),
    surface = Color(0xFF162325),
    onSurface = Color(0xFFEAF3F4),
    surfaceVariant = Color(0xFF1E3033),
    onSurfaceVariant = Color(0xFFA6B9BC)
)

private val LightColorScheme = lightColorScheme(
    primary = VerdePetroleoClaro,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6F2F3),
    onPrimaryContainer = Color(0xFF0D3B41),
    secondary = Color(0xFF2B5B62),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2F1),
    onSecondaryContainer = Color(0xFF1F6E78),
    background = Color(0xFFF6FAFA),
    onBackground = Color(0xFF1A2527),
    surface = Color.White,
    onSurface = Color(0xFF1A2527),
    surfaceVariant = Color(0xFFF2F8F8),
    onSurfaceVariant = Color(0xFF5C6B6E)
)

@Composable
fun Prueba2Theme(
    darkTheme: Boolean? = null,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val modoGuardado by PreferenciasTema.modoNocturno.collectAsState()
    val usarOscuro = darkTheme ?: modoGuardado
    val colores = coloresParaModo(usarOscuro)

    val colorScheme = when {
        dynamicColor -> {
            if (usarOscuro) DarkColorScheme else LightColorScheme
        }
        usarOscuro -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(LocalColoresApp provides colores) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}