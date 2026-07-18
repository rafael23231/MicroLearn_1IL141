package com.utp.p2_rafaelaboulafia_hpa4.ui

import com.utp.p2_rafaelaboulafia_hpa4.model.Leccion

data class QuizPregunta(
    val texto: String,
    val opciones: List<String>,
    val indiceCorrecta: Int
)

// Genera un mini-quiz de 2-3 preguntas desde el texto de la leccion, con reglas
// fijas (sin IA): una de categoria y una o dos de "que frase aparece en el texto".
object QuizGenerator {

    private val categorias = listOf(
        "Ciencia", "Tecnología", "Historia", "Matemáticas", "Arte",
        "Geografía", "Psicología", "Economía", "Espacio"
    )

    private val fraseDistractoraGenerica = listOf(
        "La receta original requiere dos tazas de harina y un huevo.",
        "El equipo local ganó el campeonato por primera vez el año pasado.",
        "Este dato fue confirmado por una agencia espacial en 2020.",
        "El proceso fue documentado por primera vez a mediados del siglo XIX.",
        "Los expertos coinciden en que el efecto es completamente reversible.",
        "La compañía anunció el producto durante una conferencia de prensa."
    )

    fun generar(leccion: Leccion): List<QuizPregunta> {
        val preguntas = mutableListOf<QuizPregunta>()

        preguntas += preguntaCategoria(leccion)

        val oraciones = extraerOraciones(leccion.contenido)
        oraciones.take(2).forEach { oracion ->
            preguntaComprension(oracion)?.let { preguntas += it }
        }

        return preguntas
    }

    private fun preguntaCategoria(leccion: Leccion): QuizPregunta {
        val distractores = categorias.filter { it != leccion.categoria }.shuffled().take(3)
        val opciones = (distractores + leccion.categoria).shuffled()
        return QuizPregunta(
            texto = "¿A qué categoría pertenece \"${leccion.titulo}\"?",
            opciones = opciones,
            indiceCorrecta = opciones.indexOf(leccion.categoria)
        )
    }

    private fun preguntaComprension(oracionReal: String): QuizPregunta? {
        if (oracionReal.length < 15) return null
        val correcta = acortar(oracionReal)
        val distractores = fraseDistractoraGenerica.shuffled().take(3)
        val opciones = (distractores + correcta).shuffled()
        return QuizPregunta(
            texto = "¿Cuál de estas frases SÍ aparece en la lección que acabas de leer?",
            opciones = opciones,
            indiceCorrecta = opciones.indexOf(correcta)
        )
    }

    // Parte el contenido en oraciones, descartando solo los fragmentos muy cortos.
    private fun extraerOraciones(contenido: String): List<String> =
        contenido.split(". ")
            .map { it.trim().trimEnd('.') + "." }
            .filter { it.length >= 20 }

    private fun acortar(texto: String, max: Int = 140): String =
        if (texto.length <= max) texto else texto.substring(0, max).substringBeforeLast(' ') + "…"
}
