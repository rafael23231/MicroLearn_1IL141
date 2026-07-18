package com.utp.p2_rafaelaboulafia_hpa4.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.utp.p2_rafaelaboulafia_hpa4.R
import com.utp.p2_rafaelaboulafia_hpa4.model.Leccion
import com.utp.p2_rafaelaboulafia_hpa4.viewmodel.GuardadosViewModel
import kotlinx.coroutines.launch

class GuardadosActivity : AppCompatActivity() {

    private val vm: GuardadosViewModel by viewModels()
    private lateinit var adapter: GuardadoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guardados)
        findViewById<View>(R.id.toolbar).aplicarInsetStatusBar()

        configurarRecyclerView()
        configurarObservadores()
        configurarBottomNav()
    }

    private fun configurarRecyclerView() {
        adapter = GuardadoAdapter(
            guardadas    = emptyList(),
            onVerDetalle = { leccion -> abrirDetalle(leccion) },
            onEliminar   = { leccion -> eliminarLeccion(leccion) }
        )
        findViewById<RecyclerView>(R.id.rvGuardados).apply {
            layoutManager = LinearLayoutManager(this@GuardadosActivity)
            adapter       = this@GuardadosActivity.adapter
        }
    }

    private fun configurarObservadores() {
        lifecycleScope.launch {
            vm.guardadas.collect { lista ->
                adapter.actualizar(lista)
                val layoutVacio = findViewById<View>(R.id.layoutVacio)
                val rvGuardados = findViewById<RecyclerView>(R.id.rvGuardados)
                layoutVacio.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
                rvGuardados.visibility = if (lista.isEmpty()) View.GONE else View.VISIBLE
            }
        }
    }

    private fun configurarBottomNav() {
        findViewById<BottomNavigationView>(R.id.bottomNav).apply {
            selectedItemId = R.id.nav_guardados
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_feed      -> { irATab(FeedActivity::class.java); false }
                    R.id.nav_guardados -> true
                    R.id.nav_logros    -> { irATab(LogrosActivity::class.java); false }
                    R.id.nav_perfil    -> { irATab(PerfilActivity::class.java); false }
                    else               -> false
                }
            }
        }
    }

    private fun abrirDetalle(leccion: Leccion) {
        startActivity(
            Intent(this, DetalleActivity::class.java).apply {
                putExtra(DetalleActivity.EXTRA_LECCION, leccion)
            }
        )
    }

    private fun eliminarLeccion(leccion: Leccion) {
        vm.eliminar(leccion.id)
        Toast.makeText(this, "\"${leccion.titulo}\" eliminada", Toast.LENGTH_SHORT).show()
    }
}
