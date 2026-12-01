package com.example.encuentratumascota.presentacion

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.encuentratumascota.R
import com.example.encuentratumascota.negocio.MascotaModelo

/** Muestra la lista de mascotas usando el layout item_mascota. */
class MascotaAdapter(
    private var mascotas: List<MascotaModelo>,
    private val alHacerClic: (MascotaModelo) -> Unit
) : RecyclerView.Adapter<MascotaAdapter.MascotaViewHolder>() {

    class MascotaViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val nombre: TextView = vista.findViewById(R.id.tvNombreMascota)
        val especieRaza: TextView = vista.findViewById(R.id.tvEspecieRaza)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MascotaViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mascota, parent, false)
        return MascotaViewHolder(vista)
    }

    override fun onBindViewHolder(holder: MascotaViewHolder, position: Int) {
        val mascota = mascotas[position]
        holder.nombre.text = mascota.nombre
        holder.especieRaza.text = if (mascota.raza.isBlank()) {
            mascota.especie
        } else {
            "${mascota.especie} · ${mascota.raza}"
        }
        holder.itemView.setOnClickListener { alHacerClic(mascota) }
    }

    override fun getItemCount(): Int = mascotas.size

    fun actualizarLista(nuevas: List<MascotaModelo>) {
        mascotas = nuevas
        notifyDataSetChanged()
    }
}
