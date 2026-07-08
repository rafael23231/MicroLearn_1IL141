package com.utp.p2_rafaelaboulafia_hpa4.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ImageView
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
        const val EXTRA_LECCION = "extra_leccion" // clave definida en la Activity destino
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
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

        // Imagen del articulo traida de Wikipedia. Se muestra la imagen y se
        // oculta el emoji; si el articulo no tiene imagen, se usa el emoji.
        // Wikimedia exige un User-Agent descriptivo o devuelve 403 en la imagen.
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
