package com.utp.p2_rafaelaboulafia_hpa4.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.utp.p2_rafaelaboulafia_hpa4.R
import com.utp.p2_rafaelaboulafia_hpa4.viewmodel.PerfilViewModel
import kotlinx.coroutines.launch

class PerfilActivity : AppCompatActivity() {

    private val vm: PerfilViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)
        findViewById<View>(R.id.toolbar).aplicarInsetStatusBar()

        val etNombre             = findViewById<TextInputEditText>(R.id.etNombre)
        val btnGuardarNombre     = findViewById<MaterialButton>(R.id.btnGuardarNombre)
        val chipGroupCategorias  = findViewById<ChipGroup>(R.id.chipGroupCategorias)
        val btnCambiarCategorias = findViewById<MaterialButton>(R.id.btnCambiarCategorias)
        val btnSitioWeb          = findViewById<MaterialButton>(R.id.btnSitioWeb)

        lifecycleScope.launch {
            vm.nombre.collect { nombre ->
                if (etNombre.text.isNullOrEmpty()) etNombre.setText(nombre)
            }
        }

        lifecycleScope.launch {
            vm.categorias.collect { categorias ->
                chipGroupCategorias.removeAllViews()
                categorias.forEach { categoria ->
                    val chip = Chip(this@PerfilActivity).apply {
                        text        = "${CategoriaEstilo.emoji(categoria)} $categoria"
                        isCheckable = false
                        isClickable = false
                        chipBackgroundColor =
                            ColorStateList.valueOf(CategoriaEstilo.color(categoria))
                        setTextColor(resources.getColor(android.R.color.white, theme))
                    }
                    chipGroupCategorias.addView(chip)
                }
            }
        }

        btnGuardarNombre.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            if (nombre.isEmpty()) {
                Toast.makeText(this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            vm.guardarNombre(nombre)
            Toast.makeText(this, "✅ Nombre guardado", Toast.LENGTH_SHORT).show()
        }

        btnCambiarCategorias.setOnClickListener {
            startActivity(Intent(this, OnboardingActivity::class.java))
        }

        btnSitioWeb.setOnClickListener { abrirSitioWeb() }

        configurarBottomNav()
    }

    private fun abrirSitioWeb() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.android.com"))
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "No hay navegador disponible", Toast.LENGTH_SHORT).show()
        }
    }

    private fun configurarBottomNav() {
        findViewById<BottomNavigationView>(R.id.bottomNav).apply {
            selectedItemId = R.id.nav_perfil
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_feed      -> { irATab(FeedActivity::class.java); false }
                    R.id.nav_guardados -> { irATab(GuardadosActivity::class.java); false }
                    R.id.nav_logros    -> { irATab(LogrosActivity::class.java); false }
                    R.id.nav_perfil    -> true
                    else               -> false
                }
            }
        }
    }
}
