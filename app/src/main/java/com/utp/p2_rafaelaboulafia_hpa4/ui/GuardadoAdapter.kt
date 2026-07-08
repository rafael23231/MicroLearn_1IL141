package com.utp.p2_rafaelaboulafia_hpa4.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.utp.p2_rafaelaboulafia_hpa4.R
import com.utp.p2_rafaelaboulafia_hpa4.model.Leccion

class GuardadoAdapter(
    private var guardadas: List<Leccion>,
    private val onVerDetalle: (Leccion) -> Unit,
    private val onEliminar: (Leccion) -> Unit
) : RecyclerView.Adapter<GuardadoAdapter.GuardadoViewHolder>() {

    inner class GuardadoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCategoria: TextView    = itemView.findViewById(R.id.tvCategoria)
        val tvEmoji: TextView        = itemView.findViewById(R.id.tvEmoji)
        val tvTitulo: TextView       = itemView.findViewById(R.id.tvTitulo)
        val tvContenido: TextView    = itemView.findViewById(R.id.tvContenido)
        val tvFecha: TextView        = itemView.findViewById(R.id.tvFecha)
        val btnEliminar: ImageButton = itemView.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuardadoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_guardado, parent, false)
        return GuardadoViewHolder(view)
    }

    override fun onBindViewHolder(holder: GuardadoViewHolder, position: Int) {
        val leccion = guardadas[position]

        holder.tvCategoria.text = leccion.categoria
        holder.tvCategoria.backgroundTintList =
            ColorStateList.valueOf(CategoriaEstilo.color(leccion.categoria))
        holder.tvEmoji.text     = CategoriaEstilo.emoji(leccion.categoria)
        (holder.itemView as MaterialCardView)
            .setCardBackgroundColor(CategoriaEstilo.colorSuave(leccion.categoria))
        holder.tvTitulo.text    = leccion.titulo
        holder.tvContenido.text = leccion.contenido
        holder.tvFecha.text     = "📅 Guardado el ${leccion.fechaGuardado}"

        holder.itemView.setOnClickListener { onVerDetalle(leccion) }
        holder.btnEliminar.setOnClickListener { onEliminar(leccion) }
    }

    override fun getItemCount(): Int = guardadas.size

    fun actualizar(nuevas: List<Leccion>) {
        guardadas = nuevas
        notifyDataSetChanged()
    }
}
