package com.utp.p2_rafaelaboulafia_hpa4.data.remote

import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path

interface WikipediaApi {

    // Wikimedia exige un User-Agent descriptivo o devuelve 403
    @Headers("User-Agent: MicroLearn/1.0 (proyecto educativo UTP)")
    @GET("page/summary/{titulo}")
    suspend fun getResumen(@Path("titulo") titulo: String): WikiSummaryDto
}
