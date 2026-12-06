package com.example.encuentratumascota.presentacion

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.encuentratumascota.R
import com.example.encuentratumascota.negocio.ReporteAvistamientoRepositorio
import kotlinx.coroutines.launch

class ListaExtraviadosActivity : AppCompatActivity() {

    private lateinit var repositorio: ReporteAvistamientoRepositorio
    private lateinit var rvExtraviados: RecyclerView
    private lateinit var tvEstadoVacio: TextView
    private lateinit var adaptador: ExtraviadoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista_extraviados)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        repositorio = ReporteAvistamientoRepositorio(this)

        rvExtraviados = findViewById(R.id.rvExtraviados)
        rvExtraviados.layoutManager = LinearLayoutManager(this)
        tvEstadoVacio = findViewById(R.id.tvEstadoVacio)

        adaptador = ExtraviadoAdapter(emptyList()) { extravio ->
            val intent = Intent(this, FormularioAvistamientoActivity::class.java)
            intent.putExtra("ID_EXTRAVIO", extravio.idExtravio)
            startActivity(intent)
        }
        rvExtraviados.adapter = adaptador

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener { finish() }

        cargarDatos()
    }

    private fun cargarDatos() {
        lifecycleScope.launch {
            repositorio.obtenerExtraviosActivos().collect { lista ->
                adaptador.actualizarLista(lista)
                if (lista.isEmpty()) {
                    tvEstadoVacio.visibility = View.VISIBLE
                    rvExtraviados.visibility = View.GONE
                } else {
                    tvEstadoVacio.visibility = View.GONE
                    rvExtraviados.visibility = View.VISIBLE
                }
            }
        }
    }
}
