package com.utp.p2_rafaelaboulafia_hpa4.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.utp.p2_rafaelaboulafia_hpa4.model.Logro
import com.utp.p2_rafaelaboulafia_hpa4.repository.LeccionRepository
import com.utp.p2_rafaelaboulafia_hpa4.repository.PrefsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LogrosViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = PrefsRepository(app)
    private val repo  = LeccionRepository(app)

    private val _racha = MutableStateFlow(0)
    val racha: StateFlow<Int> = _racha.asStateFlow()

    private val _mejorRacha = MutableStateFlow(0)
    val mejorRacha: StateFlow<Int> = _mejorRacha.asStateFlow()

    private val _logros = MutableStateFlow<List<Logro>>(emptyList())
    val logros: StateFlow<List<Logro>> = _logros.asStateFlow()

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            val guardados = repo.getAll().size
            val racha     = withContext(Dispatchers.IO) { prefs.getRacha() }
            val mejor     = withContext(Dispatchers.IO) { prefs.getMejorRacha() }
            val cats      = withContext(Dispatchers.IO) { prefs.getCategorias().size }

            _racha.value      = racha
            _mejorRacha.value = mejor
            _logros.value     = construirLogros(mejor, guardados, cats)
        }
    }

    // Usa la MEJOR racha (no la actual) para que un logro no se "des-desbloquee".
    private fun construirLogros(mejorRacha: Int, guardados: Int, categorias: Int) = listOf(
        Logro("🎯", "Primeros pasos", "Abre MicroLearn por primera vez", mejorRacha >= 1),
        Logro("🔖", "Coleccionista", "Guarda tu primera lección", guardados >= 1),
        Logro("📚", "Bibliotecario", "Guarda 5 lecciones", guardados >= 5),
        Logro("🧠", "Mente curiosa", "Elige 3 o más categorías", categorias >= 3),
        Logro("🌐", "Todoterreno", "Elige las 9 categorías", categorias >= 9),
        Logro("🔥", "En racha", "Aprende 3 días seguidos", mejorRacha >= 3),
        Logro("⚡", "Imparable", "Aprende 7 días seguidos", mejorRacha >= 7)
    )
}
