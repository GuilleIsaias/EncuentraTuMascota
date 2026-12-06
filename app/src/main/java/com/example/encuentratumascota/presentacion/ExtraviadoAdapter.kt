package com.example.encuentratumascota.presentacion

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.encuentratumascota.R
import com.example.encuentratumascota.negocio.ExtravioConMascotaModelo

class ExtraviadoAdapter(
    private var lista: List<ExtravioConMascotaModelo>,
    private val alHacerClic: (ExtravioConMascotaModelo) -> Unit
) : RecyclerView.Adapter<ExtraviadoAdapter.ExtraviadoViewHolder>() {

    fun actualizarLista(nuevaLista: List<ExtravioConMascotaModelo>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExtraviadoViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mascota_extraviada, parent, false)
        return ExtraviadoViewHolder(vista)
    }

    override fun onBindViewHolder(holder: ExtraviadoViewHolder, position: Int) {
        holder.vincular(lista[position])
    }

    override fun getItemCount(): Int = lista.size

    inner class ExtraviadoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNombreMascota: TextView = itemView.findViewById(R.id.tvNombreMascota)
        private val tvDiasExtraviado: TextView = itemView.findViewById(R.id.tvDiasExtraviado)

        fun vincular(extravio: ExtravioConMascotaModelo) {
            tvNombreMascota.text = extravio.nombreMascota

            // Calculo simple de días
            val diferenciaMs = System.currentTimeMillis() - extravio.fechaHoraExtravio
            val dias = (diferenciaMs / (1000 * 60 * 60 * 24)).toInt()

            tvDiasExtraviado.text = if (dias == 0) {
                "Hoy"
            } else if (dias == 1) {
                "Hace 1 día"
            } else {
                "Hace $dias días"
            }

            itemView.setOnClickListener { alHacerClic(extravio) }
        }
    }
}
