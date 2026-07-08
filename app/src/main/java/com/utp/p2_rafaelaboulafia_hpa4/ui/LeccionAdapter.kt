package com.utp.p2_rafaelaboulafia_hpa4.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.utp.p2_rafaelaboulafia_hpa4.R
import com.utp.p2_rafaelaboulafia_hpa4.model.Leccion

class LeccionAdapter(
    private var lecciones: List<Leccion>,
    private var titulosGuardados: Set<String>,
    private val onVerDetalle: (Leccion) -> Unit,
    private val onGuardar: (Leccion) -> Unit,
    private val onCompartir: (Leccion) -> Unit
) : RecyclerView.Adapter<LeccionAdapter.LeccionViewHolder>() {

    inner class LeccionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCategoria: TextView        = itemView.findViewById(R.id.tvCategoria)
        val ivImagen: ImageView          = itemView.findViewById(R.id.ivImagen)
        val tvEmoji: TextView            = itemView.findViewById(R.id.tvEmoji)
        val tvTitulo: TextView           = itemView.findViewById(R.id.tvTitulo)
        val tvContenido: TextView        = itemView.findViewById(R.id.tvContenido)
        val btnGuardar: ImageButton      = itemView.findViewById(R.id.btnGuardar)
        val btnCompartir: MaterialButton = itemView.findViewById(R.id.btnCompartir)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LeccionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_leccion, parent, false)
        return LeccionViewHolder(view)
    }

    override fun onBindViewHolder(holder: LeccionViewHolder, position: Int) {
        val leccion = lecciones[position]

        holder.tvCategoria.text = leccion.categoria
        holder.tvCategoria.backgroundTintList =
            ColorStateList.valueOf(CategoriaEstilo.color(leccion.categoria))
        holder.tvEmoji.text     = CategoriaEstilo.emoji(leccion.categoria)

        // Imagen del articulo traida de Wikipedia. Se muestra la imagen y se
        // oculta el emoji; si el articulo no tiene imagen, se usa el emoji.
        // Wikimedia exige un User-Agent descriptivo o devuelve 403 en la imagen.
        if (leccion.imagenUrl.isNotBlank()) {
            holder.ivImagen.visibility = View.VISIBLE
            holder.tvEmoji.visibility  = View.GONE
            holder.ivImagen.load(leccion.imagenUrl) {
                crossfade(true)
                setHeader("User-Agent", "MicroLearn/1.0 (proyecto educativo UTP)")
            }
        } else {
            holder.ivImagen.visibility = View.GONE
            holder.tvEmoji.visibility  = View.VISIBLE
        }

        holder.tvTitulo.text    = leccion.titulo
        holder.tvContenido.text = leccion.contenido
        (holder.itemView as MaterialCardView)
            .setCardBackgroundColor(CategoriaEstilo.colorSuave(leccion.categoria))

        holder.btnGuardar.setImageResource(
            if (titulosGuardados.contains(leccion.titulo)) R.drawable.ic_bookmark_filled
            else R.drawable.ic_bookmark_outline
        )

        holder.itemView.setOnClickListener { onVerDetalle(leccion) }
        holder.btnGuardar.setOnClickListener { boton ->
            // Animacion bounce al guardar
            boton.animate().scaleX(1.3f).scaleY(1.3f).setDuration(120).withEndAction {
                boton.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
            }.start()
            onGuardar(leccion)
        }
        holder.btnCompartir.setOnClickListener { onCompartir(leccion) }
    }

    override fun getItemCount(): Int = lecciones.size

    fun actualizar(nuevas: List<Leccion>, guardados: Set<String>) {
        lecciones        = nuevas
        titulosGuardados = guardados
        notifyDataSetChanged()
    }

    fun actualizarGuardados(guardados: Set<String>) {
        titulosGuardados = guardados
        notifyDataSetChanged()
    }
}
