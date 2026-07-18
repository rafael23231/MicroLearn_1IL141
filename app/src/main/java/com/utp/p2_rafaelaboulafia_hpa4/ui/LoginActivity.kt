package com.utp.p2_rafaelaboulafia_hpa4.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.utp.p2_rafaelaboulafia_hpa4.R
import com.utp.p2_rafaelaboulafia_hpa4.repository.PrefsRepository
import com.utp.p2_rafaelaboulafia_hpa4.viewmodel.PerfilViewModel
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private val vm: PerfilViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        findViewById<android.view.View>(R.id.root).aplicarInsetStatusBar()

        val prefs = PrefsRepository(this)
        prefs.registrarActividadDiaria()

        if (prefs.isOnboardingHecho()) {
            startActivity(Intent(this, FeedActivity::class.java))
            finish()
            return
        }

        val etNombre    = findViewById<TextInputEditText>(R.id.etNombre)
        val btnComenzar = findViewById<MaterialButton>(R.id.btnComenzar)

        lifecycleScope.launch {
            vm.nombre.collect { nombre ->
                if (nombre.isNotEmpty() && etNombre.text.isNullOrEmpty()) {
                    etNombre.setText(nombre)
                }
            }
        }

        btnComenzar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            if (nombre.isEmpty()) {
                Toast.makeText(this, "Por favor ingresa tu nombre", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            vm.guardarNombre(nombre)
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
        }
    }
}
