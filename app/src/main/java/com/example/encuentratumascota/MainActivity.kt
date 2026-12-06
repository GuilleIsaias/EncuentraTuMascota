package com.example.encuentratumascota

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.encuentratumascota.negocio.UsuarioNegocio
import com.example.encuentratumascota.presentacion.ListaExtraviadosActivity
import com.example.encuentratumascota.presentacion.MapaActivity
import com.example.encuentratumascota.presentacion.MisMascotasActivity
import com.example.encuentratumascota.presentacion.ReporteExtravioActivity
import com.example.encuentratumascota.presentacion.UsuarioActivity
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var usuarioNegocio: UsuarioNegocio
    private lateinit var tvSaludo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inicialización que faltaba
        usuarioNegocio = UsuarioNegocio(applicationContext)
        tvSaludo = findViewById(R.id.tvSaludo) // <-- Revisa el ID abajo

        findViewById<MaterialCardView>(R.id.cardMapa).setOnClickListener {
            startActivity(Intent(this, MapaActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardMisMascotas).setOnClickListener {
            startActivity(Intent(this, MisMascotasActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardReporteExtravio).setOnClickListener {
            startActivity(Intent(this, ReporteExtravioActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardAvistamiento).setOnClickListener {
            startActivity(Intent(this, ListaExtraviadosActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.btnPerfil).setOnClickListener {
            startActivity(Intent(this, UsuarioActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        cargarSaludo()
    }

    private fun cargarSaludo() {
        lifecycleScope.launch {
            val primerNombre = usuarioNegocio.obtenerPrimerNombre()
            tvSaludo.text = "¡Hola $primerNombre!"
        }
    }
}