package com.utp.p2_rafaelaboulafia_hpa4.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.utp.p2_rafaelaboulafia_hpa4.model.Leccion

class LeccionDbHelper(context: Context) : SQLiteOpenHelper(
    context, DATABASE_NAME, null, DATABASE_VERSION
) {

    companion object {
        const val DATABASE_NAME    = "microlearn.db"
        const val DATABASE_VERSION = 2
        const val TABLE_GUARDADOS  = "lecciones_guardadas"
        const val TABLE_CACHE      = "lecciones_cache"
        const val COL_ID           = "id"
        const val COL_TITULO       = "titulo"
        const val COL_CATEGORIA    = "categoria"
        const val COL_CONTENIDO    = "contenido"
        const val COL_IMAGEN_URL   = "imagen_url"
        const val COL_FECHA        = "fecha_guardado"

        const val MAX_CACHE = 50 // tope de lecciones en cache offline
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_GUARDADOS (
                $COL_ID         INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITULO     TEXT NOT NULL,
                $COL_CATEGORIA  TEXT NOT NULL,
                $COL_CONTENIDO  TEXT NOT NULL,
                $COL_IMAGEN_URL TEXT NOT NULL,
                $COL_FECHA      TEXT NOT NULL
            )
        """)
        crearTablaCache(db)
    }

    private fun crearTablaCache(db: SQLiteDatabase) {
        // Cache del feed para el modo sin conexion. titulo UNIQUE para no duplicar.
        db.execSQL("""
            CREATE TABLE $TABLE_CACHE (
                $COL_ID         INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITULO     TEXT NOT NULL UNIQUE,
                $COL_CATEGORIA  TEXT NOT NULL,
                $COL_CONTENIDO  TEXT NOT NULL,
                $COL_IMAGEN_URL TEXT NOT NULL
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // v2 agrego la cache; no se tocan las lecciones guardadas del usuario.
        if (oldVersion < 2) crearTablaCache(db)
    }

    fun insertar(leccion: Leccion): Long {
        val values = ContentValues().apply {
            put(COL_TITULO,     leccion.titulo)
            put(COL_CATEGORIA,  leccion.categoria)
            put(COL_CONTENIDO,  leccion.contenido)
            put(COL_IMAGEN_URL, leccion.imagenUrl)
            put(COL_FECHA,      leccion.fechaGuardado)
        }
        return writableDatabase.insert(TABLE_GUARDADOS, null, values)
    }

    fun getAll(): List<Leccion> {
        val lista  = mutableListOf<Leccion>()
        val cursor = readableDatabase.query(
            TABLE_GUARDADOS, null, null, null, null, null, "$COL_FECHA DESC"
        )
        cursor.use { c ->
            while (c.moveToNext()) {
                lista.add(
                    Leccion(
                        id            = c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                        titulo        = c.getString(c.getColumnIndexOrThrow(COL_TITULO)),
                        categoria     = c.getString(c.getColumnIndexOrThrow(COL_CATEGORIA)),
                        contenido     = c.getString(c.getColumnIndexOrThrow(COL_CONTENIDO)),
                        imagenUrl     = c.getString(c.getColumnIndexOrThrow(COL_IMAGEN_URL)),
                        fechaGuardado = c.getString(c.getColumnIndexOrThrow(COL_FECHA))
                    )
                )
            }
        }
        return lista
    }

    fun eliminar(id: Long): Int =
        writableDatabase.delete(TABLE_GUARDADOS, "$COL_ID = ?", arrayOf(id.toString()))

    fun estaGuardada(titulo: String): Boolean {
        val cursor = readableDatabase.query(
            TABLE_GUARDADOS, arrayOf(COL_ID), "$COL_TITULO = ?", arrayOf(titulo),
            null, null, null
        )
        val existe = cursor.count > 0
        cursor.close()
        return existe
    }

    // Guarda lecciones en la cache y la recorta a las MAX_CACHE mas recientes.
    fun cachear(lecciones: List<Leccion>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            lecciones.forEach { leccion ->
                val values = ContentValues().apply {
                    put(COL_TITULO,     leccion.titulo)
                    put(COL_CATEGORIA,  leccion.categoria)
                    put(COL_CONTENIDO,  leccion.contenido)
                    put(COL_IMAGEN_URL, leccion.imagenUrl)
                }
                db.insertWithOnConflict(TABLE_CACHE, null, values, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.execSQL("""
                DELETE FROM $TABLE_CACHE WHERE $COL_ID NOT IN (
                    SELECT $COL_ID FROM $TABLE_CACHE ORDER BY $COL_ID DESC LIMIT $MAX_CACHE
                )
            """)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getCache(): List<Leccion> {
        val lista  = mutableListOf<Leccion>()
        val cursor = readableDatabase.query(
            TABLE_CACHE, null, null, null, null, null, "$COL_ID DESC"
        )
        cursor.use { c ->
            while (c.moveToNext()) {
                lista.add(
                    Leccion(
                        id        = c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                        titulo    = c.getString(c.getColumnIndexOrThrow(COL_TITULO)),
                        categoria = c.getString(c.getColumnIndexOrThrow(COL_CATEGORIA)),
                        contenido = c.getString(c.getColumnIndexOrThrow(COL_CONTENIDO)),
                        imagenUrl = c.getString(c.getColumnIndexOrThrow(COL_IMAGEN_URL))
                    )
                )
            }
        }
        return lista
    }
}
