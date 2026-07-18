package com.utp.p2_rafaelaboulafia_hpa4.model

// Un logro desbloqueable de la seccion de gamificacion.
data class Logro(
    val emoji: String,
    val titulo: String,
    val descripcion: String,
    val desbloqueado: Boolean
)
