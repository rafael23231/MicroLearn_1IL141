package com.utp.p2_rafaelaboulafia_hpa4.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.utp.p2_rafaelaboulafia_hpa4.R
import com.utp.p2_rafaelaboulafia_hpa4.model.Leccion
import com.utp.p2_rafaelaboulafia_hpa4.viewmodel.FeedViewModel
import kotlinx.coroutines.launch

class FeedActivity : AppCompatActivity() {

    private val vm: FeedViewModel by viewModels()
    private lateinit var adapter: LeccionAdapter

    private val detalleResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            vm.cargarTitulosGuardados()
            Toast.makeText(this, "✅ Lección guardada", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feed)
        findViewById<View>(R.id.toolbar).aplicarInsetStatusBar()

        configurarRecyclerView()
        configurarObservadores()
        configurarBottomNav()
    }

    private fun configurarRecyclerView() {
        adapter = LeccionAdapter(
            lecciones        = emptyList(),
            titulosGuardados = emptySet(),
            onVerDetalle     = { leccion -> abrirDetalle(leccion) },
            onGuardar        = { leccion -> vm.guardarLeccion(leccion) },
            onCompartir      = { leccion -> compartirLeccion(leccion) }
        )
        findViewById<RecyclerView>(R.id.rvFeed).apply {
            val layout = LinearLayoutManager(this@FeedActivity)
            layoutManager = layout
            adapter       = this@FeedActivity.adapter
            PagerSnapHelper().attachToRecyclerView(this) // snap tipo TikTok: una leccion por pantalla

            // Al acercarse al final, pide la siguiente pagina (feed infinito).
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                    val ultimaVisible = layout.findLastVisibleItemPosition()
                    if (ultimaVisible >= this@FeedActivity.adapter.itemCount - 3) {
                        vm.cargarMasLecciones()
                    }
                }
            })
        }
    }

    private fun configurarObservadores() {
        lifecycleScope.launch {
            vm.lecciones.collect { lecciones ->
                adapter.actualizar(lecciones, vm.titulosGuardados.value)
                findViewById<RecyclerView>(R.id.rvFeed).scheduleLayoutAnimation()
            }
        }
        lifecycleScope.launch {
            vm.titulosGuardados.collect { guardados ->
                adapter.actualizarGuardados(guardados)
            }
        }
        lifecycleScope.launch {
            vm.cargando.collect { cargando ->
                findViewById<View>(R.id.layoutCargando).visibility =
                    if (cargando) View.VISIBLE else View.GONE
            }
        }
        lifecycleScope.launch {
            vm.cargandoMas.collect { cargandoMas ->
                findViewById<View>(R.id.layoutCargandoMas).visibility =
                    if (cargandoMas) View.VISIBLE else View.GONE
            }
        }
        lifecycleScope.launch {
            vm.sinConexion.collect { sinConexion ->
                findViewById<View>(R.id.tvSinConexion).visibility =
                    if (sinConexion) View.VISIBLE else View.GONE
            }
        }
        lifecycleScope.launch {
            vm.mensaje.collect { msg ->
                if (msg != null) {
                    Toast.makeText(this@FeedActivity, msg, Toast.LENGTH_SHORT).show()
                    vm.limpiarMensaje()
                }
            }
        }
    }

    private fun configurarBottomNav() {
        findViewById<BottomNavigationView>(R.id.bottomNav).apply {
            selectedItemId = R.id.nav_feed
            setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_feed      -> true
                    R.id.nav_guardados -> { irATab(GuardadosActivity::class.java); false }
                    R.id.nav_logros    -> { irATab(LogrosActivity::class.java); false }
                    R.id.nav_perfil    -> { irATab(PerfilActivity::class.java); false }
                    else               -> false
                }
            }
        }
    }

    private fun abrirDetalle(leccion: Leccion) {
        detalleResult.launch(
            Intent(this, DetalleActivity::class.java).apply {
                putExtra(DetalleActivity.EXTRA_LECCION, leccion)
            }
        )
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

    override fun onResume() {
        super.onResume()
        vm.cargarTitulosGuardados()
    }
}
