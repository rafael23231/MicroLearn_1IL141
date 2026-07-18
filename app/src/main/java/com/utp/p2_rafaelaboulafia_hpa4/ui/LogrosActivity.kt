package com.utp.p2_rafaelaboulafia_hpa4.ui

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView
import com.utp.p2_rafaelaboulafia_hpa4.R
import com.utp.p2_rafaelaboulafia_hpa4.model.Logro
import com.utp.p2_rafaelaboulafia_hpa4.viewmodel.LogrosViewModel
import kotlinx.coroutines.launch

class LogrosActivity : AppCompatActivity() {

    private val vm: LogrosViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_logros)
        findViewById<View>(R.id.toolbar).aplicarInsetStatusBar()

        configurarObservadores()
        configurarBottomNav()
    }

    private fun configurarObservadores() {
        val tvRacha    = findViewById<TextView>(R.id.tvRachaDias)
        val tvLabel    = findViewById<TextView>(R.id.tvRachaLabel)
        val tvMejor    = findViewById<TextView>(R.id.tvMejorRacha)
        val tvProgreso = findViewById<TextView>(R.id.tvProgreso)
        val container  = findViewById<LinearLayout>(R.id.containerLogros)

        lifecycleScope.launch {
            vm.racha.collect { racha ->
                tvRacha.text = racha.toString()
                tvLabel.text = if (racha == 1) "día seguido" else "días seguidos"
            }
        }
        lifecycleScope.launch {
            vm.mejorRacha.collect { mejor ->
                tvMejor.text = "🏆 Mejor racha: $mejor ${if (mejor == 1) "día" else "días"}"
            }
        }
        lifecycleScope.launch {
            vm.logros.collect { logros ->
                val desbloqueados = logros.count { it.desbloqueado }
                tvProgreso.text = "$desbloqueados de ${logros.size} desbloqueados"
                container.removeAllViews()
                logros.forEach { container.addView(crearFilaLogro(it)) }
            }
        }
    }

    // Construye una tarjeta por logro. Los bloqueados se muestran atenuados.
    private fun crearFilaLogro(logro: Logro): View {
        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }
            radius = dp(16).toFloat()
            cardElevation = dp(1).toFloat()
            setCardBackgroundColor(getColor(R.color.surface_card))
            alpha = if (logro.desbloqueado) 1f else 0.45f
        }

        val fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }

        val tvEmoji = TextView(this).apply {
            text = logro.emoji
            textSize = 30f
            layoutParams = LinearLayout.LayoutParams(dp(48), LinearLayout.LayoutParams.WRAP_CONTENT)
        }

        val textos = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        textos.addView(TextView(this).apply {
            text = logro.titulo
            textSize = 16f
            setTextColor(getColor(R.color.ink))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        })
        textos.addView(TextView(this).apply {
            text = logro.descripcion
            textSize = 13f
            setTextColor(getColor(R.color.text_muted))
        })

        val estado = TextView(this).apply {
            text = if (logro.desbloqueado) "✅" else "🔒"
            textSize = 20f
        }

        fila.addView(tvEmoji)
        fila.addView(textos)
        fila.addView(estado)
        card.addView(fila)
        return card
    }

    private fun configurarBottomNav() {
        findViewById<BottomNavigationView>(R.id.bottomNav).apply {
            selectedItemId = R.id.nav_logros
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_feed      -> { irATab(FeedActivity::class.java); false }
                    R.id.nav_guardados -> { irATab(GuardadosActivity::class.java); false }
                    R.id.nav_logros    -> true
                    R.id.nav_perfil    -> { irATab(PerfilActivity::class.java); false }
                    else               -> false
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.cargar() // refresca por si se guardaron lecciones o cambio la racha
    }

    private fun dp(valor: Int): Int = (valor * resources.displayMetrics.density).toInt()
}
