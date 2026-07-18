package com.utp.p2_rafaelaboulafia_hpa4.ui

import android.app.Activity
import android.content.Intent

// Cambia de pestaña sin apilar Activities: reutiliza la instancia si ya existe
// y cierra la de origen, para que "atras" salga de la app en un solo toque.
fun Activity.irATab(destino: Class<out Activity>) {
    startActivity(Intent(this, destino).apply {
        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
    })
    finish()
}
