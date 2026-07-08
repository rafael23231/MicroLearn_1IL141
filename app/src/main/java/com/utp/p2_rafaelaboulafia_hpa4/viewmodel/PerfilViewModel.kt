package com.utp.p2_rafaelaboulafia_hpa4.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.utp.p2_rafaelaboulafia_hpa4.repository.PrefsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PerfilViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = PrefsRepository(app)

    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre.asStateFlow()

    private val _categorias = MutableStateFlow<Set<String>>(emptySet())
    val categorias: StateFlow<Set<String>> = _categorias.asStateFlow()

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            _nombre.value     = withContext(Dispatchers.IO) { repo.getNombre() }
            _categorias.value = withContext(Dispatchers.IO) { repo.getCategorias() }
        }
    }

    fun guardarNombre(nuevo: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repo.guardarNombre(nuevo) }
            _nombre.value = nuevo
        }
    }

    fun guardarCategorias(nuevas: Set<String>) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repo.guardarCategorias(nuevas) }
            _categorias.value = nuevas
        }
    }
}
