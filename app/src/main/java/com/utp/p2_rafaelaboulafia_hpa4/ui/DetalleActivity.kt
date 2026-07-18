package com.utp.p2_rafaelaboulafia_hpa4.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import coil.load
import com.google.android.material.button.MaterialButton
import com.utp.p2_rafaelaboulafia_hpa4.R
import com.utp.p2_rafaelaboulafia_hpa4.model.Leccion
import com.utp.p2_rafaelaboulafia_hpa4.viewmodel.FeedViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetalleActivity : AppCompatActivity() {

    private val vm: FeedViewModel by viewModels()

    companion object {
        const val EXTRA_LECCION = "extra_leccion"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        toolbar.aplicarInsetStatusBar()
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false) // sin titulo, solo la flecha
        toolbar.setNavigationOnClickListener { finish() }

        @Suppress("DEPRECATION") // minSdk 24 — usar versión deprecada
        val leccion = intent.getSerializableExtra(EXTRA_LECCION) as? Leccion

        if (leccion == null) {
            Toast.makeText(this, "Error al cargar la lección", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val colorCategoria = CategoriaEstilo.color(leccion.categoria)

        val tvEmoji = findViewById<TextView>(R.id.tvEmoji)
        tvEmoji.text = CategoriaEstilo.emoji(leccion.categoria)
        findViewById<TextView>(R.id.tvCategoria).apply {
            text = leccion.categoria
            backgroundTintList = ColorStateList.valueOf(colorCategoria)
        }
        findViewById<TextView>(R.id.tvTitulo).text    = leccion.titulo
        findViewById<TextView>(R.id.tvContenido).text = leccion.contenido

        // Imagen de Wikipedia si existe, si no el emoji. User-Agent obligatorio o da 403.
        val ivImagen = findViewById<ImageView>(R.id.ivImagen)
        if (leccion.imagenUrl.isNotBlank()) {
            ivImagen.visibility = View.VISIBLE
            tvEmoji.visibility  = View.GONE
            ivImagen.load(leccion.imagenUrl) {
                crossfade(true)
                setHeader("User-Agent", "MicroLearn/1.0 (proyecto educativo UTP)")
            }
        } else {
            ivImagen.visibility = View.GONE
            tvEmoji.visibility  = View.VISIBLE
        }
        findViewById<View>(R.id.viewSeparador).setBackgroundColor(colorCategoria)

        configurarQuiz(leccion)

        lifecycleScope.launch {
            vm.mensaje.collect { msg ->
                if (msg != null) {
                    Toast.makeText(this@DetalleActivity, msg, Toast.LENGTH_SHORT).show()
                    vm.limpiarMensaje()
                }
            }
        }

        findViewById<MaterialButton>(R.id.btnGuardar).setOnClickListener {
            val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            vm.guardarLeccion(leccion.copy(fechaGuardado = fecha))
            setResult(RESULT_OK)
            finish()
        }

        findViewById<MaterialButton>(R.id.btnCompartir).setOnClickListener {
            compartirLeccion(leccion)
        }
    }

    // Arma el quiz con RadioGroups y calcula el puntaje al comprobar.
    private fun configurarQuiz(leccion: Leccion) {
        val preguntas = QuizGenerator.generar(leccion)
        val container = findViewById<LinearLayout>(R.id.containerQuiz)
        val btnComprobar = findViewById<MaterialButton>(R.id.btnComprobarQuiz)
        val tvResultado  = findViewById<TextView>(R.id.tvResultadoQuiz)

        val radioGroups = preguntas.map { pregunta ->
            val bloque = crearPreguntaView(pregunta)
            container.addView(bloque)
            bloque.findViewWithTag<RadioGroup>("grupo")
        }

        btnComprobar.setOnClickListener {
            val todasRespondidas = radioGroups.all { it?.checkedRadioButtonId != -1 && it?.checkedRadioButtonId != null }
            if (!todasRespondidas) {
                Toast.makeText(this, "Responde todas las preguntas antes de comprobar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            var correctas = 0
            preguntas.forEachIndexed { i, pregunta ->
                val grupo = radioGroups.getOrNull(i) ?: return@forEachIndexed
                val idSeleccionado = grupo.checkedRadioButtonId
                val radioSeleccionado = grupo.findViewById<RadioButton>(idSeleccionado)
                val opcionCorrecta = pregunta.opciones[pregunta.indiceCorrecta]
                if (radioSeleccionado.text == opcionCorrecta) {
                    correctas++
                    radioSeleccionado.setTextColor(getColor(android.R.color.holo_green_dark))
                } else {
                    radioSeleccionado.setTextColor(getColor(android.R.color.holo_red_dark))
                    for (j in 0 until grupo.childCount) {
                        val radio = grupo.getChildAt(j) as RadioButton
                        if (radio.text == opcionCorrecta) radio.setTextColor(getColor(android.R.color.holo_green_dark))
                    }
                }
            }
            tvResultado.visibility = View.VISIBLE
            tvResultado.text = if (correctas == preguntas.size)
                "🎉 ¡$correctas de ${preguntas.size} correctas!"
            else
                "Obtuviste $correctas de ${preguntas.size} correctas"
            btnComprobar.isEnabled = false
        }
    }

    private fun crearPreguntaView(pregunta: QuizPregunta): View {
        val bloque = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(16) }
        }
        bloque.addView(TextView(this).apply {
            text = pregunta.texto
            textSize = 14f
            setTextColor(getColor(R.color.text_primary))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        })
        val grupo = RadioGroup(this).apply {
            tag = "grupo"
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(4) }
        }
        pregunta.opciones.forEach { opcion ->
            grupo.addView(RadioButton(this).apply {
                text = opcion
                textSize = 13.5f
                setTextColor(getColor(R.color.text_body))
            })
        }
        bloque.addView(grupo)
        return bloque
    }

    private fun dp(valor: Int): Int = (valor * resources.displayMetrics.density).toInt()

    private fun compartirLeccion(leccion: Leccion) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "📚 ${leccion.titulo}\n\n${leccion.contenido}\n\n— MicroLearn")
            putExtra(Intent.EXTRA_SUBJECT, leccion.titulo)
        }
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(Intent.createChooser(intent, "Compartir lección"))
        } else {
            Toast.makeText(this, "No hay apps disponibles para compartir", Toast.LENGTH_SHORT).show()
        }
    }
}
