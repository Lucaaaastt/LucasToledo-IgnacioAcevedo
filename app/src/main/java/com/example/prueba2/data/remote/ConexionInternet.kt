package com.example.prueba2.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import com.example.prueba2.BuildConfig

internal fun Context.tieneConexionPara(baseUrl: String): Boolean {
    // El backend local de desarrollo puede funcionar sin salida a internet.
    val host = Uri.parse(baseUrl).host
    if (BuildConfig.DEBUG && (host == "10.0.2.2" || host == "127.0.0.1" || host == "localhost")) return true

    val conectividad = getSystemService(ConnectivityManager::class.java) ?: return false
    val capacidades = conectividad.getNetworkCapabilities(conectividad.activeNetwork) ?: return false
    return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
