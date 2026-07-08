package com.utp.p2_rafaelaboulafia_hpa4.data.remote

import com.utp.p2_rafaelaboulafia_hpa4.model.Leccion
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class LeccionRemoteDataSource(
    private val api: WikipediaApi = RetrofitClient.wikipediaApi
) {

    // Articulos de Wikipedia a traer por cada categoria
    private val temasPorCategoria = mapOf(
        "Ciencia"     to listOf("Gravedad", "ADN", "Agujero_negro", "Célula",
                                 "Fotosíntesis", "Evolución", "Átomo", "Teoría_de_la_relatividad"),
        "Tecnología"  to listOf("Internet", "Inteligencia_artificial", "Computadora", "Teléfono_inteligente",
                                 "Robótica", "Realidad_virtual", "Criptomoneda", "Impresión_3D"),
        "Historia"    to listOf("Antigua_Roma", "Renacimiento", "Revolución_industrial", "Antiguo_Egipto",
                                 "Segunda_Guerra_Mundial", "Edad_Media", "Revolución_francesa", "Imperio_romano"),
        "Matemáticas" to listOf("Teorema_de_Pitágoras", "Número_primo", "Geometría", "Álgebra",
                                 "Trigonometría", "Estadística", "Probabilidad", "Cálculo"),
        "Arte"        to listOf("Leonardo_da_Vinci", "Impresionismo", "Pablo_Picasso", "Renacimiento",
                                 "Vincent_van_Gogh", "Miguel_Ángel", "Barroco", "Pintura"),
        "Geografía"   to listOf("Monte_Everest", "Río_Amazonas", "Océano_Pacífico", "Desierto_del_Sahara",
                                 "Cordillera_de_los_Andes", "Volcán", "Antártida", "Cataratas_del_Niágara"),
        "Psicología"  to listOf("Psicología", "Inteligencia_emocional", "Cerebro_humano", "Sueño",
                                 "Memoria", "Emoción", "Aprendizaje", "Motivación"),
        "Economía"    to listOf("Inflación", "Producto_interno_bruto", "Bolsa_de_valores", "Dinero",
                                 "Capitalismo", "Oferta_y_demanda", "Banco", "Impuesto"),
        "Espacio"     to listOf("Sistema_solar", "Vía_Láctea", "Marte", "Luna",
                                 "Sol", "Júpiter", "Galaxia", "Cometa")
    )

    // Trae de Wikipedia las lecciones de las categorias seleccionadas.
    // Cada articulo se pide en paralelo; si uno falla se descarta.
    suspend fun getLecciones(categorias: Set<String>): List<Leccion> = coroutineScope {
        val cats = if (categorias.isEmpty()) temasPorCategoria.keys else categorias

        val pares = cats.flatMap { cat ->
            (temasPorCategoria[cat] ?: emptyList()).map { titulo -> cat to titulo }
        }

        pares.map { (cat, titulo) ->
            async {
                try {
                    val dto = api.getResumen(titulo)
                    if (dto.extract.isNullOrBlank()) null
                    else Leccion(
                        titulo    = dto.title,
                        categoria = cat,
                        contenido = resumir(dto.extract),
                        imagenUrl = dto.thumbnail?.source ?: ""
                    )
                } catch (e: Exception) {
                    null
                }
            }
        }.awaitAll().filterNotNull().shuffled()
    }

    // Recorta el resumen a una "pildora" corta, cortando en el final de una oracion
    private fun resumir(texto: String, max: Int = 320): String {
        if (texto.length <= max) return texto
        val corte = texto.substring(0, max)
        val finOracion = corte.lastIndexOf(". ")
        return if (finOracion > 150) corte.substring(0, finOracion + 1)
               else corte.substringBeforeLast(' ') + "…"
    }
}
