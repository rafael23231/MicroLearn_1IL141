package com.utp.p2_rafaelaboulafia_hpa4.ui

import android.graphics.Color
import androidx.core.graphics.ColorUtils

object CategoriaEstilo {

    fun color(categoria: String): Int = Color.parseColor(
        when (categoria) {
            "Ciencia"     -> "#00897B"
            "Tecnología"  -> "#1565C0"
            "Historia"    -> "#E65100"
            "Matemáticas" -> "#C2185B"
            "Arte"        -> "#AB47BC"
            "Geografía"   -> "#2E7D32"
            "Psicología"  -> "#00ACC1"
            "Economía"    -> "#F9A825"
            "Espacio"     -> "#3949AB"
            else          -> "#6200EE"
        }
    )

    // Version muy clara del color, para fondos de tarjeta
    fun colorSuave(categoria: String): Int =
        ColorUtils.blendARGB(color(categoria), Color.WHITE, 0.92f)

    fun emoji(categoria: String): String = when (categoria) {
        "Ciencia"     -> "🔬"
        "Tecnología"  -> "💻"
        "Historia"    -> "📜"
        "Matemáticas" -> "🔢"
        "Arte"        -> "🎨"
        "Geografía"   -> "🌍"
        "Psicología"  -> "🧠"
        "Economía"    -> "💰"
        "Espacio"     -> "🚀"
        else          -> "📚"
    }
}
