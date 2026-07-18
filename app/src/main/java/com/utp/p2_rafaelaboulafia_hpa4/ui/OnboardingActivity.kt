package com.utp.p2_rafaelaboulafia_hpa4.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.utp.p2_rafaelaboulafia_hpa4.R
import com.utp.p2_rafaelaboulafia_hpa4.repository.PrefsRepository
import com.utp.p2_rafaelaboulafia_hpa4.viewmodel.PerfilViewModel

class OnboardingActivity : AppCompatActivity() {

    private val vm: PerfilViewModel by viewModels()

    private val categorias = listOf(
        "🔬 Ciencia", "💻 Tecnología", "📜 Historia", "🔢 Matemáticas",
        "🎨 Arte", "🌍 Geografía", "🧠 Psicología", "💰 Economía", "🚀 Espacio"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)
        findViewById<android.view.View>(R.id.root).aplicarInsetStatusBar()

        val chipGroup    = findViewById<ChipGroup>(R.id.chipGroupCategorias)
        val btnContinuar = findViewById<MaterialButton>(R.id.btnContinuar)

        categorias.forEach { categoria ->
            val colorCat = CategoriaEstilo.color(categoria.substringAfter(" "))
            val chip = Chip(this).apply {
                text        = categoria
                isCheckable = true
                isClickable = true
                chipBackgroundColor = ColorStateList.valueOf(Color.parseColor("#E8E0F7"))
                setTextColor(Color.parseColor("#1A1A1A"))
                // Seleccionado = color de su categoria, no seleccionado = lila claro
                setOnCheckedChangeListener { _, marcado ->
                    chipBackgroundColor = ColorStateList.valueOf(
                        if (marcado) colorCat else Color.parseColor("#E8E0F7")
                    )
                    setTextColor(if (marcado) Color.WHITE else Color.parseColor("#1A1A1A"))
                }
            }
            chipGroup.addView(chip)
        }

        btnContinuar.setOnClickListener {
            val seleccionadas = mutableSetOf<String>()
            for (i in 0 until chipGroup.childCount) {
                val chip = chipGroup.getChildAt(i) as Chip
                if (chip.isChecked) seleccionadas.add(chip.text.toString().substringAfter(" "))
            }

            if (seleccionadas.isEmpty()) {
                Toast.makeText(this, "Selecciona al menos una categoría", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            vm.guardarCategorias(seleccionadas)
            PrefsRepository(this).setOnboardingHecho()
            startActivity(Intent(this, FeedActivity::class.java))
            finish()
        }
    }
}
