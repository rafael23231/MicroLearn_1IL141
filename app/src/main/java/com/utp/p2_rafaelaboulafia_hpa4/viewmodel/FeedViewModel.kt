package com.utp.p2_rafaelaboulafia_hpa4.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.utp.p2_rafaelaboulafia_hpa4.model.Leccion
import com.utp.p2_rafaelaboulafia_hpa4.repository.LeccionRepository
import com.utp.p2_rafaelaboulafia_hpa4.repository.PrefsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FeedViewModel(app: Application) : AndroidViewModel(app) {

    private val repo  = LeccionRepository(app)
    private val prefs = PrefsRepository(app)

    private val _lecciones = MutableStateFlow<List<Leccion>>(emptyList())
    val lecciones: StateFlow<List<Leccion>> = _lecciones.asStateFlow()

    // Titulos guardados para mostrar el ícono de estrella relleno en el feed
    private val _titulosGuardados = MutableStateFlow<Set<String>>(emptySet())
    val titulosGuardados: StateFlow<Set<String>> = _titulosGuardados.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    init {
        cargarFeed()
        cargarTitulosGuardados()
    }

    fun cargarFeed() {
        viewModelScope.launch {
            _cargando.value  = true
            _lecciones.value = repo.getFeed(prefs.getCategorias())
            _cargando.value  = false
        }
    }

    fun cargarTitulosGuardados() {
        viewModelScope.launch {
            _titulosGuardados.value = repo.getAll().map { it.titulo }.toSet()
        }
    }

    fun guardarLeccion(leccion: Leccion) {
        viewModelScope.launch {
            if (repo.estaGuardada(leccion.titulo)) {
                _mensaje.value = "\"${leccion.titulo}\" ya está guardada"
            } else {
                val conFecha = if (leccion.fechaGuardado.isEmpty()) {
                    val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                    leccion.copy(fechaGuardado = fecha)
                } else leccion
                repo.insertar(conFecha)
                cargarTitulosGuardados()
                _mensaje.value = "Lección guardada correctamente"
            }
        }
    }

    fun limpiarMensaje() { _mensaje.value = null }
}
