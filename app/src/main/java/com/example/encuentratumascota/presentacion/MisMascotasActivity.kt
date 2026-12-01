package com.example.encuentratumascota.presentacion

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.encuentratumascota.R
import com.example.encuentratumascota.negocio.MascotaModelo
import com.example.encuentratumascota.negocio.MascotaRepositorio
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

/** Pantalla 1: lista de las mascotas del usuario. */
class MisMascotasActivity : AppCompatActivity() {

    private lateinit var adaptador: MascotaAdapter
    private lateinit var rvMascotas: RecyclerView
    private lateinit var layoutEstadoVacio: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mis_mascotas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        rvMascotas = findViewById(R.id.rvMascotas)
        layoutEstadoVacio = findViewById(R.id.layoutEstadoVacio)

        adaptador = MascotaAdapter(MascotaRepositorio.obtenerTodas()) { mascota ->
            abrirPerfil(mascota)
        }
        rvMascotas.adapter = adaptador

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener { finish() }

        findViewById<ExtendedFloatingActionButton>(R.id.fabRegistrarMascota)
            .setOnClickListener {
                startActivity(Intent(this, FormularioMascotaActivity::class.java))
            }
    }

    // Se vuelve a leer la lista al regresar de registrar o editar.
    override fun onResume() {
        super.onResume()
        refrescarLista()
    }

    private fun refrescarLista() {
        val mascotas = MascotaRepositorio.obtenerTodas()
        adaptador.actualizarLista(mascotas)

        val sinMascotas = mascotas.isEmpty()
        layoutEstadoVacio.visibility = if (sinMascotas) View.VISIBLE else View.GONE
        rvMascotas.visibility = if (sinMascotas) View.GONE else View.VISIBLE
    }

    private fun abrirPerfil(mascota: MascotaModelo) {
        val intent = Intent(this, PerfilMascotaActivity::class.java)
        intent.putExtra(MascotaExtras.ID, mascota.id)
        startActivity(intent)
    }
}
