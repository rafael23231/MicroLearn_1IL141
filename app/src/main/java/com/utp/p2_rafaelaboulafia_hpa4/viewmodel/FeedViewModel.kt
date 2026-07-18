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

    // Titulos ya guardados, para pintar el bookmark relleno en el feed
    private val _titulosGuardados = MutableStateFlow<Set<String>>(emptySet())
    val titulosGuardados: StateFlow<Set<String>> = _titulosGuardados.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _cargandoMas = MutableStateFlow(false)
    val cargandoMas: StateFlow<Boolean> = _cargandoMas.asStateFlow()

    // true cuando el feed se llenó desde la cache por falta de internet
    private val _sinConexion = MutableStateFlow(false)
    val sinConexion: StateFlow<Boolean> = _sinConexion.asStateFlow()

    // Pares (categoria, titulo) ya usados en el ciclo actual del feed
    private var titulosPoolUsados = emptySet<Pair<String, String>>()
    private var paginandoEnCurso = false

    init {
        cargarFeedInicial()
        cargarTitulosGuardados()
    }

    private fun cargarFeedInicial() {
        viewModelScope.launch {
            _cargando.value = true

            if (!repo.hayInternet()) {
                // Sin conexion: mostrar lo ultimo visto en vez de pedirle nada a Wikipedia.
                val cache = repo.getCache()
                _lecciones.value  = cache
                _sinConexion.value = true
                _cargando.value   = false
                if (cache.isEmpty()) {
                    _mensaje.value = "Sin conexión y sin lecciones guardadas todavía"
                }
                return@launch
            }

            val categorias = prefs.getCategorias()
            val (nuevas, usados) = repo.getMasLecciones(categorias, emptySet(), cantidad = 14)
            titulosPoolUsados  = usados
            _sinConexion.value = false
            _lecciones.value   = nuevas
            _cargando.value    = false
        }
    }

    // Siguiente pagina del feed. Solo reinicia el ciclo cuando el pool se agoto
    // de verdad, para no repetir contenido antes de tiempo.
    fun cargarMasLecciones() {
        if (paginandoEnCurso || _cargando.value || _sinConexion.value) return
        paginandoEnCurso = true
        viewModelScope.launch {
            _cargandoMas.value = true
            val categorias = prefs.getCategorias()
            val poolTotal  = repo.tamanoPool(categorias)

            val (nuevas, usadosNuevos) = repo.getMasLecciones(categorias, titulosPoolUsados)
            titulosPoolUsados = titulosPoolUsados + usadosNuevos

            if (nuevas.isNotEmpty()) {
                _lecciones.value = _lecciones.value + nuevas
            } else if (titulosPoolUsados.size >= poolTotal) {
                // Se recorrio todo el pool: reiniciar el ciclo y traer una pagina nueva.
                titulosPoolUsados = emptySet()
                val (reNuevas, reUsados) = repo.getMasLecciones(categorias, titulosPoolUsados)
                titulosPoolUsados = reUsados
                if (reNuevas.isNotEmpty()) _lecciones.value = _lecciones.value + reNuevas
            }
            _cargandoMas.value = false
            paginandoEnCurso = false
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
