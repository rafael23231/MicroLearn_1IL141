package com.utp.p2_rafaelaboulafia_hpa4.repository

import android.content.Context
import android.content.Context.MODE_PRIVATE
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrefsRepository(context: Context) {

    private val prefs = context.getSharedPreferences("microlearn_prefs", MODE_PRIVATE)

    companion object {
        const val KEY_NOMBRE           = "nombre_usuario"
        const val KEY_ONBOARDING_HECHO = "onboarding_completado"
        const val KEY_CATEGORIAS       = "categorias_seleccionadas"
        const val KEY_RACHA_ACTUAL     = "racha_actual"
        const val KEY_RACHA_MEJOR      = "racha_mejor"
        const val KEY_RACHA_ULTIMO_DIA = "racha_ultimo_dia"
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

    // Actualiza la racha al abrir la app: +1 si entro ayer, reinicia si falto un dia.
    fun registrarActividadDiaria() {
        val hoy = formatoFecha.format(Date())
        val ultimoDia = prefs.getString(KEY_RACHA_ULTIMO_DIA, null)
        if (ultimoDia == hoy) return

        val racha = if (ultimoDia == null) {
            1
        } else {
            val dias = diasEntre(ultimoDia, hoy)
            if (dias == 1L) getRacha() + 1 else 1
        }
        val mejor = maxOf(racha, getMejorRacha())

        prefs.edit()
            .putString(KEY_RACHA_ULTIMO_DIA, hoy)
            .putInt(KEY_RACHA_ACTUAL, racha)
            .putInt(KEY_RACHA_MEJOR, mejor)
            .apply()
    }

    fun getRacha(): Int = prefs.getInt(KEY_RACHA_ACTUAL, 0)

    fun getMejorRacha(): Int = prefs.getInt(KEY_RACHA_MEJOR, 0)

    private val formatoFecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private fun diasEntre(desde: String, hasta: String): Long {
        val d1 = formatoFecha.parse(desde)?.time ?: return Long.MAX_VALUE
        val d2 = formatoFecha.parse(hasta)?.time ?: return Long.MAX_VALUE
        return (d2 - d1) / (24 * 60 * 60 * 1000)
    }
}
