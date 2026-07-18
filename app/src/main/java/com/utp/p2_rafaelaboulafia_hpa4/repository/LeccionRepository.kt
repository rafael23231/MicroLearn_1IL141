package com.utp.p2_rafaelaboulafia_hpa4.repository

import android.content.Context
import com.utp.p2_rafaelaboulafia_hpa4.data.LeccionDbHelper
import com.utp.p2_rafaelaboulafia_hpa4.data.hayConexionInternet
import com.utp.p2_rafaelaboulafia_hpa4.data.remote.LeccionRemoteDataSource
import com.utp.p2_rafaelaboulafia_hpa4.model.Leccion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LeccionRepository(context: Context) {

    private val appContext = context.applicationContext
    private val db     = LeccionDbHelper(context)
    private val remote = LeccionRemoteDataSource()

    fun tamanoPool(categorias: Set<String>): Int = remote.tamanoPool(categorias)

    fun hayInternet(): Boolean = hayConexionInternet(appContext)

    // Trae lecciones de Wikipedia y las cachea de paso para el modo sin conexion.
    suspend fun getMasLecciones(
        categorias: Set<String>,
        excluir: Set<Pair<String, String>>,
        cantidad: Int = 10
    ): Pair<List<Leccion>, Set<Pair<String, String>>> = withContext(Dispatchers.IO) {
        try {
            val resultado = remote.getMasLecciones(categorias, excluir, cantidad)
            if (resultado.first.isNotEmpty()) db.cachear(resultado.first)
            resultado
        } catch (e: Exception) {
            emptyList<Leccion>() to emptySet()
        }
    }

    suspend fun getCache(): List<Leccion> = withContext(Dispatchers.IO) { db.getCache() }

    suspend fun getAll(): List<Leccion> = withContext(Dispatchers.IO) { db.getAll() }

    suspend fun insertar(leccion: Leccion): Long = withContext(Dispatchers.IO) { db.insertar(leccion) }

    suspend fun eliminar(id: Long) = withContext(Dispatchers.IO) { db.eliminar(id) }

    suspend fun estaGuardada(titulo: String): Boolean = withContext(Dispatchers.IO) { db.estaGuardada(titulo) }
}
