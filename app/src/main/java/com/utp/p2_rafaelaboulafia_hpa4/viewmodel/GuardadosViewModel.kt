package com.utp.p2_rafaelaboulafia_hpa4.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.utp.p2_rafaelaboulafia_hpa4.model.Leccion
import com.utp.p2_rafaelaboulafia_hpa4.repository.LeccionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GuardadosViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = LeccionRepository(app)

    private val _guardadas = MutableStateFlow<List<Leccion>>(emptyList())
    val guardadas: StateFlow<List<Leccion>> = _guardadas.asStateFlow()

    init { cargar() }

    fun cargar() {
        viewModelScope.launch { _guardadas.value = repo.getAll() }
    }

    fun eliminar(id: Long) {
        viewModelScope.launch {
            repo.eliminar(id)
            cargar()
        }
    }
}
