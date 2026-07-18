package com.utp.p2_rafaelaboulafia_hpa4.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

// Devuelve true si hay internet activo ahora mismo (wifi o datos).
fun hayConexionInternet(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return false
    val red = cm.activeNetwork ?: return false
    val capacidades = cm.getNetworkCapabilities(red) ?: return false
    return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}
