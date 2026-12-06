package com.example.encuentratumascota.presentacion

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.encuentratumascota.R
import com.example.encuentratumascota.negocio.MascotaModelo
import com.example.encuentratumascota.negocio.MascotaRepositorio
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

/** Pantalla 3: datos de una mascota. Recibe su id por Intent. */
class PerfilMascotaActivity : AppCompatActivity() {

    private var mascotaId = -1
    private lateinit var repositorio: MascotaRepositorio
    private var mascotaActual: MascotaModelo? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_perfil_mascota)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        repositorio = MascotaRepositorio(this)

        mascotaId = intent.getIntExtra(MascotaExtras.ID, -1)

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener { finish() }

        findViewById<MaterialButton>(R.id.btnEditarMascota).setOnClickListener {
            val intent = Intent(this, FormularioMascotaActivity::class.java)
            intent.putExtra(MascotaExtras.ID, mascotaId)
            startActivity(intent)
        }
        
        findViewById<MaterialButton>(R.id.btnEliminarMascota).setOnClickListener {
            mostrarDialogoEliminar()
        }
    }

    private fun mostrarDialogoEliminar() {
        AlertDialog.Builder(this)
            .setTitle("Eliminar mascota")
            .setMessage("¿Estás seguro de que deseas eliminar esta mascota? Esta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ ->
                eliminarMascota()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarMascota() {
        mascotaActual?.let { mascota ->
            lifecycleScope.launch {
                repositorio.eliminar(mascota)
                Toast.makeText(this@PerfilMascotaActivity, "Mascota eliminada", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    // Se recargan los datos al volver de editar.
    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            val mascota = repositorio.obtenerPorId(mascotaId)
            if (mascota == null) {
                finish()
                return@launch
            }
            mascotaActual = mascota
            mostrar(mascota)
        }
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
