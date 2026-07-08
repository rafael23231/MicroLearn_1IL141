package com.utp.p2_rafaelaboulafia_hpa4.repository

import android.content.Context
import android.content.Context.MODE_PRIVATE

class PrefsRepository(context: Context) {

    private val prefs = context.getSharedPreferences("microlearn_prefs", MODE_PRIVATE)

    companion object {
        const val KEY_NOMBRE           = "nombre_usuario"
        const val KEY_ONBOARDING_HECHO = "onboarding_completado"
        const val KEY_CATEGORIAS       = "categorias_seleccionadas"
    }

    fun getNombre(): String = prefs.getString(KEY_NOMBRE, "") ?: ""

    fun guardarNombre(nombre: String) {
        prefs.edit().putString(KEY_NOMBRE, nombre).apply() // apply = async
    }

    fun isOnboardingHecho(): Boolean = prefs.getBoolean(KEY_ONBOARDING_HECHO, false)

    fun setOnboardingHecho() {
        prefs.edit().putBoolean(KEY_ONBOARDING_HECHO, true).apply()
    }

    fun getCategorias(): Set<String> =
        prefs.getStringSet(KEY_CATEGORIAS, emptySet()) ?: emptySet()

    fun guardarCategorias(categorias: Set<String>) {
        prefs.edit().putStringSet(KEY_CATEGORIAS, categorias).apply()
    }
}
