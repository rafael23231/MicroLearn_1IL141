package com.utp.p2_rafaelaboulafia_hpa4.repository

import android.content.Context
import com.utp.p2_rafaelaboulafia_hpa4.data.LeccionDbHelper
import com.utp.p2_rafaelaboulafia_hpa4.data.LeccionesDataSource
import com.utp.p2_rafaelaboulafia_hpa4.data.remote.LeccionRemoteDataSource
import com.utp.p2_rafaelaboulafia_hpa4.model.Leccion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LeccionRepository(context: Context) {

    private val db     = LeccionDbHelper(context)
    private val remote = LeccionRemoteDataSource()

    // Feed: intenta traer contenido de Wikipedia; si falla usa el contenido local
    suspend fun getFeed(categorias: Set<String>): List<Leccion> = withContext(Dispatchers.IO) {
        try {
            val remotas = remote.getLecciones(categorias)
            remotas.ifEmpty { LeccionesDataSource.getLecciones() }
        } catch (e: Exception) {
            LeccionesDataSource.getLecciones()
        }
    }

    suspend fun getAll(): List<Leccion> = withContext(Dispatchers.IO) { db.getAll() }

    suspend fun insertar(leccion: Leccion): Long = withContext(Dispatchers.IO) { db.insertar(leccion) }

    suspend fun eliminar(id: Long) = withContext(Dispatchers.IO) { db.eliminar(id) }

    suspend fun estaGuardada(titulo: String): Boolean = withContext(Dispatchers.IO) { db.estaGuardada(titulo) }
}
