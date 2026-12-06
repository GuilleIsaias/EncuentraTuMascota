package com.example.encuentratumascota.presentacion

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.encuentratumascota.R
import com.example.encuentratumascota.negocio.MascotaRepositorio
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

/**
 * Pantallas 2 y 4: registrar o editar una mascota.
 * Sin extra de id -> registro nuevo. Con MascotaExtras.ID -> edición.
 */
class FormularioMascotaActivity : AppCompatActivity() {

    private var mascotaId = -1
    private var modoEdicion = false

    private lateinit var tilNombre: TextInputLayout
    private lateinit var tilEspecie: TextInputLayout
    private lateinit var etNombre: TextInputEditText
    private lateinit var etEspecie: TextInputEditText
    private lateinit var etRaza: TextInputEditText
    private lateinit var etDescripcion: TextInputEditText

    private lateinit var repositorio: MascotaRepositorio

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_formulario_mascota)
        // Se incluye el teclado (ime) para que el formulario no quede tapado.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        repositorio = MascotaRepositorio(this)

        tilNombre = findViewById(R.id.tilNombre)
        tilEspecie = findViewById(R.id.tilEspecie)
        etNombre = findViewById(R.id.etNombre)
        etEspecie = findViewById(R.id.etEspecie)
        etRaza = findViewById(R.id.etRaza)
        etDescripcion = findViewById(R.id.etDescripcion)

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener { finish() }

        // Se quita el mensaje de error apenas el usuario escribe.
        etNombre.doAfterTextChanged { tilNombre.error = null }
        etEspecie.doAfterTextChanged { tilEspecie.error = null }

        // La fotografía queda para una etapa posterior.
        findViewById<MaterialCardView>(R.id.cardSeleccionarFoto).setOnClickListener {
            Toast.makeText(this, R.string.form_foto_pendiente, Toast.LENGTH_SHORT).show()
        }

        mascotaId = intent.getIntExtra(MascotaExtras.ID, -1)
        modoEdicion = mascotaId != -1
        if (modoEdicion) {
            lifecycleScope.launch {
                val mascota = repositorio.obtenerPorId(mascotaId)
                if (mascota == null) {
                    finish()
                    return@launch
                }
                findViewById<TextView>(R.id.tvTituloFormulario)
                    .setText(R.string.form_titulo_edicion)
                etNombre.setText(mascota.nombre)
                etEspecie.setText(mascota.especie)
                etRaza.setText(mascota.raza)
                etDescripcion.setText(mascota.descripcion)
            }
        }

        findViewById<MaterialButton>(R.id.btnGuardarMascota).setOnClickListener {
            guardar()
        }
    }

    private fun guardar() {
        val nombre = etNombre.text.toString().trim()
        val especie = etEspecie.text.toString().trim()
        val raza = etRaza.text.toString().trim()
        val descripcion = etDescripcion.text.toString().trim()

        // Nombre y especie son obligatorios.
        var valido = true
        if (nombre.isEmpty()) {
            tilNombre.error = getString(R.string.form_error_obligatorio)
            valido = false
        }
        if (especie.isEmpty()) {
            tilEspecie.error = getString(R.string.form_error_obligatorio)
            valido = false
        }
        if (!valido) return

        lifecycleScope.launch {
            if (modoEdicion) {
                val actual = repositorio.obtenerPorId(mascotaId)
                if (actual != null) {
                    repositorio.actualizar(
                        actual.copy(
                            nombre = nombre,
                            especie = especie,
                            raza = raza,
                            descripcion = descripcion
                        )
                    )
                }
            } else {
                repositorio.agregar(nombre, especie, raza, descripcion)
            }

            Toast.makeText(this@FormularioMascotaActivity, R.string.form_guardada, Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
