package com.utp.p2_rafaelaboulafia_hpa4.data.remote

import android.util.Log
import com.utp.p2_rafaelaboulafia_hpa4.model.Leccion
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

private const val TAG = "FeedMix"

class LeccionRemoteDataSource(
    private val api: WikipediaApi = RetrofitClient.wikipediaApi
) {

    // Pool de titulos por categoria (20-32 c/u) para que el feed tarde en repetirse.
    private val temasPorCategoria = mapOf(
        "Ciencia"      to listOf("ADN", "Agujero_negro", "Bacteria", "Big_Bang", "Biología",
                                 "Cambio_climático", "Cromosoma", "Célula", "Ecosistema",
                                 "Electricidad", "Electrón", "Energía", "Evolución",
                                 "Fotosíntesis", "Fuerza_nuclear", "Física", "Genética",
                                 "Gravedad", "Magnetismo", "Mitosis", "Molécula", "Neurona",
                                 "Proteína", "Química", "Radiactividad", "Sistema_inmunitario",
                                 "Sistema_nervioso", "Teoría_de_la_relatividad", "Termodinámica",
                                 "Vacuna", "Virus", "Átomo"),
        "Tecnología"   to listOf("Algoritmo", "Aprendizaje_automático", "Automóvil_eléctrico",
                                 "Base_de_datos", "Bitcoin", "Blockchain", "Ciberseguridad",
                                 "Computación_en_la_nube", "Computadora", "Criptomoneda", "Dron",
                                 "Energía_solar", "Fibra_óptica", "Hardware", "Impresión_3D",
                                 "Inteligencia_artificial", "Internet", "Lenguaje_de_programación",
                                 "Microprocesador", "Nanotecnología", "Realidad_aumentada",
                                 "Realidad_virtual", "Red_social", "Robótica",
                                 "Satélite_artificial", "Sistema_operativo", "Software",
                                 "Teléfono_inteligente", "Videojuego", "Wifi"),
        "Historia"     to listOf("Alejandro_Magno", "Antigua_Grecia", "Antigua_Roma",
                                 "Antiguo_Egipto", "Civilización_maya", "Cleopatra",
                                 "Cristóbal_Colón", "Cruzada", "Edad_Media", "Feudalismo",
                                 "Gran_Muralla_China", "Guerra_Fría", "Ilustración",
                                 "Imperio_azteca", "Imperio_bizantino", "Imperio_inca",
                                 "Imperio_mongol", "Imperio_otomano", "Imperio_romano",
                                 "Napoleón_Bonaparte", "Primera_Guerra_Mundial", "Renacimiento",
                                 "Revolución_francesa", "Revolución_industrial", "Revolución_rusa",
                                 "Segunda_Guerra_Mundial", "Vikingo"),
        "Matemáticas"  to listOf("Aritmética", "Cálculo", "Derivada", "Ecuación", "Estadística",
                                 "Fracción", "Fractal", "Función_matemática", "Geometría",
                                 "Infinito", "Integral", "Logaritmo", "Matriz_(matemática)",
                                 "Número_complejo", "Número_irracional", "Número_primo",
                                 "Número_π", "Poliedro", "Probabilidad", "Sucesión_de_Fibonacci",
                                 "Teorema_de_Pitágoras", "Teoría_de_conjuntos", "Trigonometría",
                                 "Vector", "Álgebra"),
        "Arte"         to listOf("Acuarela", "Andy_Warhol", "Arte_abstracto", "Arte_gótico",
                                 "Ballet", "Barroco", "Claude_Monet", "Cubismo", "Diego_Velázquez",
                                 "Escultura", "Fotografía", "Frida_Kahlo", "Grafiti",
                                 "Impresionismo", "La_Gioconda", "Leonardo_da_Vinci",
                                 "Miguel_Ángel", "Música", "Pablo_Picasso", "Pintura", "Rembrandt",
                                 "Salvador_Dalí", "Surrealismo", "Vincent_van_Gogh", "Ópera"),
        "Geografía"    to listOf("Alpes", "Antártida", "Cataratas_del_Niágara", "Continente",
                                 "Cordillera_de_los_Andes", "Desierto_del_Sahara", "Glaciar",
                                 "Gran_Barrera_de_Coral", "Gran_Cañón", "Groenlandia", "Himalaya",
                                 "Islandia", "Mar_Mediterráneo", "Monte_Everest", "Monte_Fuji",
                                 "Océano_Atlántico", "Océano_Pacífico", "Río_Amazonas", "Río_Nilo",
                                 "Sabana", "Selva", "Selva_amazónica", "Terremoto", "Tsunami",
                                 "Volcán"),
        "Psicología"   to listOf("Ansiedad", "Aprendizaje", "Autoestima", "Cerebro_humano",
                                 "Cognición", "Conducta", "Conductismo", "Depresión", "Emoción",
                                 "Empatía", "Estrés", "Inteligencia", "Inteligencia_emocional",
                                 "Motivación", "Percepción", "Personalidad", "Psicoanálisis",
                                 "Psicología", "Sigmund_Freud", "Trastorno_mental"),
        "Economía"     to listOf("Adam_Smith", "Banco", "Bolsa_de_valores", "Capitalismo",
                                 "Comercio", "Comercio_internacional", "Desempleo", "Deuda",
                                 "Dinero", "Emprendimiento", "Empresa",
                                 "Fondo_Monetario_Internacional", "Globalización", "Impuesto",
                                 "Inflación", "Interés", "Macroeconomía", "Microeconomía",
                                 "Moneda", "Oferta_y_demanda", "Producto_interno_bruto",
                                 "Recesión", "Salario"),
        "Espacio"      to listOf("Asteroide", "Astronauta", "Cohete_espacial", "Cometa",
                                 "Constelación", "Estación_Espacial_Internacional", "Estrella",
                                 "Exploración_espacial", "Galaxia", "Júpiter_(planeta)", "Luna",
                                 "Marte_(planeta)", "Mercurio_(planeta)", "Nebulosa",
                                 "Neptuno_(planeta)", "Planeta", "Plutón_(planeta_enano)",
                                 "Saturno_(planeta)", "Sistema_solar", "Sol", "Supernova",
                                 "Telescopio_espacial_Hubble", "Universo", "Urano_(planeta)",
                                 "Venus_(planeta)", "Vía_Láctea")
    )

    // Total de titulos del pool; el ViewModel lo usa para saber cuando reiniciar el ciclo.
    fun tamanoPool(categorias: Set<String>): Int {
        val cats = if (categorias.isEmpty()) temasPorCategoria.keys else categorias
        return cats.sumOf { (temasPorCategoria[it] ?: emptyList()).size }
    }

    // Trae la siguiente pagina de lecciones evitando los pares ya usados. Devuelve
    // los pares intentados (incluso los que fallaron) para no reintentarlos en loop.
    suspend fun getMasLecciones(
        categorias: Set<String>,
        excluir: Set<Pair<String, String>>,
        cantidad: Int = 10
    ): Pair<List<Leccion>, Set<Pair<String, String>>> = coroutineScope {
        val cats = if (categorias.isEmpty()) temasPorCategoria.keys else categorias

        val pool = cats.flatMap { cat ->
            (temasPorCategoria[cat] ?: emptyList()).map { titulo -> cat to titulo }
        }
        val disponibles = pool.filterNot { it in excluir }.shuffled().take(cantidad)

        val lecciones = disponibles.map { (cat, titulo) ->
            async {
                try {
                    val dto = api.getResumen(titulo)
                    // Descarta desambiguaciones (type != "standard") y extractos vacios/muy cortos.
                    if (dto.type != "standard" || dto.extract.isNullOrBlank() || dto.extract.trim().length < 40) null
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

        Log.d(TAG, "feed conceptos=${lecciones.size} (categorias=${cats.joinToString()}, excluidos=${excluir.size})")
        lecciones to disponibles.toSet()
    }

    // Acorta el resumen sin cortar a mitad de oracion: suma oraciones completas
    // hasta acercarse al maximo (si la primera ya se pasa, la deja igual).
    private fun resumir(texto: String, max: Int = 320): String {
        if (texto.length <= max) return texto
        val oraciones = texto.trim().split(". ")
        val elegidas = mutableListOf<String>()
        var longitud = 0
        for (oracionCruda in oraciones) {
            val oracion = oracionCruda.trim().trimEnd('.')
            if (oracion.isEmpty()) continue
            val agregada = "$oracion."
            if (elegidas.isNotEmpty() && longitud + agregada.length + 1 > max) break
            elegidas += agregada
            longitud += agregada.length + 1
        }
        return if (elegidas.isEmpty()) texto.trim() else elegidas.joinToString(" ")
    }
}
