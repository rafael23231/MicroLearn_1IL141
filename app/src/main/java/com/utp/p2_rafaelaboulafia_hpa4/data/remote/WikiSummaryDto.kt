package com.utp.p2_rafaelaboulafia_hpa4.data.remote

// Mapea la respuesta JSON del endpoint de resumen de Wikipedia
data class WikiSummaryDto(
    val title: String,
    val extract: String?,
    val thumbnail: WikiThumbnail?,
    val type: String?
)

data class WikiThumbnail(
    val source: String?
)
