package com.utp.p2_rafaelaboulafia_hpa4.model

import java.io.Serializable

data class Leccion(
    val id: Long = 0,
    val titulo: String,
    val categoria: String,
    val contenido: String,
    val imagenUrl: String,
    val fechaGuardado: String = ""
) : Serializable
