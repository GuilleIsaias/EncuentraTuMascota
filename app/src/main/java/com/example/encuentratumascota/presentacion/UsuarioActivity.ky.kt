package com.example.encuentratumascota.presentacion

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.encuentratumascota.R
import com.example.encuentratumascota.negocio.UsuarioNegocio
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch

class UsuarioActivity : AppCompatActivity() {

    private lateinit var usuarioNegocio: UsuarioNegocio

    private lateinit var tvEmailUsuario: TextView
    private lateinit var etNombre: EditText
    private lateinit var etDireccion: EditText
    private lateinit var tvError: TextView
    private lateinit var btnEditarGuardar: MaterialButton

    private var enModoEdicion = false
    private val idUsuarioActual = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_usuario)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainUsuario)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Comunicación exclusiva con la capa de negocio
        usuarioNegocio = UsuarioNegocio(applicationContext)

        tvEmailUsuario = findViewById(R.id.tvEmailUsuario)
        etNombre = findViewById(R.id.etNombre)
        etDireccion = findViewById(R.id.etDireccion)
        tvError = findViewById(R.id.tvError)
        btnEditarGuardar = findViewById(R.id.btnEditarGuardar)

        // Volver atrás (superior izquierda)
        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener {
            finish()
        }

        // Botón foto de usuario (reservado para futura carga de imagen)
        findViewById<MaterialCardView>(R.id.btnFotoUsuario).setOnClickListener {
            Toast.makeText(this, "Próximamente podrás agregar tu foto de perfil", Toast.LENGTH_SHORT).show()
        }

        // Botón Editar / Guardar
        btnEditarGuardar.setOnClickListener {
            if (!enModoEdicion) {
                activarModoEdicion(true)
                etNombre.requestFocus()
                etNombre.setSelection(etNombre.text.length)
            } else {
                guardarCambios()
            }
        }

        cargarDatosUsuario()
    }

    private fun cargarDatosUsuario() {
        lifecycleScope.launch {
            val usuario = usuarioNegocio.obtenerUsuarioActual(idUsuarioActual)
            if (usuario != null) {
                tvEmailUsuario.text = usuario.email
                etNombre.setText(usuario.nombre)
                etDireccion.setText(usuario.direccion)
            } else {
                tvError.text = "No se encontró el usuario registrado."
                tvError.visibility = View.VISIBLE
            }
            activarModoEdicion(false)
        }
    }

    private fun activarModoEdicion(habilitar: Boolean) {
        enModoEdicion = habilitar
        etNombre.isEnabled = habilitar
        etDireccion.isEnabled = habilitar
        btnEditarGuardar.text = if (habilitar) "Guardar" else "Editar"
        tvError.visibility = View.GONE
    }

    private fun guardarCambios() {
        val nombre = etNombre.text.toString()
        val direccion = etDireccion.text.toString()

        lifecycleScope.launch {
            val resultado = usuarioNegocio.actualizarPerfil(
                idUsuario = idUsuarioActual,
                nuevoNombre = nombre,
                nuevaDireccion = direccion
            )

            resultado.onSuccess { usuarioActualizado ->
                etNombre.setText(usuarioActualizado.nombre)
                etDireccion.setText(usuarioActualizado.direccion)
                activarModoEdicion(false)
                Toast.makeText(this@UsuarioActivity, "Datos guardados correctamente", Toast.LENGTH_SHORT).show()
            }.onFailure { error ->
                tvError.text = error.message ?: "Error al guardar los datos"
                tvError.visibility = View.VISIBLE
            }
        }
    }
}