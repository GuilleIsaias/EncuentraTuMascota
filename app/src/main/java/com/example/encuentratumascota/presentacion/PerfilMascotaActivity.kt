package com.example.encuentratumascota.presentacion

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.encuentratumascota.R
import com.example.encuentratumascota.negocio.MascotaModelo
import com.example.encuentratumascota.negocio.MascotaRepositorio
import com.google.android.material.button.MaterialButton

/** Pantalla 3: datos de una mascota. Recibe su id por Intent. */
class PerfilMascotaActivity : AppCompatActivity() {

    private var mascotaId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_perfil_mascota)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        mascotaId = intent.getIntExtra(MascotaExtras.ID, -1)

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.btnEditarMascota).setOnClickListener {
            val intent = Intent(this, FormularioMascotaActivity::class.java)
            intent.putExtra(MascotaExtras.ID, mascotaId)
            startActivity(intent)
        }
    }

    // Se recargan los datos al volver de editar.
    override fun onResume() {
        super.onResume()
        val mascota = MascotaRepositorio.obtenerPorId(mascotaId)
        if (mascota == null) {
            finish()
            return
        }
        mostrar(mascota)
    }

    private fun mostrar(mascota: MascotaModelo) {
        findViewById<TextView>(R.id.tvNombrePerfil).text = mascota.nombre
        findViewById<TextView>(R.id.tvEspeciePerfil).text = mascota.especie
        findViewById<TextView>(R.id.tvRazaPerfil).text =
            mascota.raza.ifBlank { getString(R.string.mascotas_sin_dato) }
        findViewById<TextView>(R.id.tvDescripcionPerfil).text =
            mascota.descripcion.ifBlank { getString(R.string.mascotas_sin_dato) }
    }
}
