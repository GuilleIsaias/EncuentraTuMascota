package com.example.encuentratumascota.presentacion

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.encuentratumascota.R
import com.example.encuentratumascota.database.entity.Mascota
import com.example.encuentratumascota.negocio.ReporteExtravioRepositorio
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourcePolicy
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

class ReporteExtravioActivity : AppCompatActivity() {

    private lateinit var repositorio: ReporteExtravioRepositorio
    private lateinit var mapView: MapView
    private lateinit var actvMascota: AutoCompleteTextView
    private lateinit var tilMascota: TextInputLayout
    private lateinit var etComentario: TextInputEditText

    private var mascotasDisponibles = listOf<Mascota>()
    private var mascotaSeleccionadaId: Int? = null
    private var coordenadaSeleccionada: GeoPoint? = null
    private var marcador: Marker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val config = Configuration.getInstance()
        config.load(applicationContext, getSharedPreferences("osmdroid", MODE_PRIVATE))
        config.userAgentValue = "EncuentraTuMascota/1.0 (Android; ${applicationContext.packageName})"

        enableEdgeToEdge()
        setContentView(R.layout.activity_reporte_extravio)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        repositorio = ReporteExtravioRepositorio(this)

        actvMascota = findViewById(R.id.actvMascota)
        tilMascota = findViewById(R.id.tilMascota)
        etComentario = findViewById(R.id.etComentario)
        mapView = findViewById(R.id.mapView)

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.btnReportar).setOnClickListener { validarYConfirmar() }

        configurarMapa()
        cargarMascotas()
    }

    private fun configurarMapa() {
        val politicaOSM = TileSourcePolicy(
            2,
            TileSourcePolicy.FLAG_NO_BULK or
                    TileSourcePolicy.FLAG_NO_PREVENTIVE or
                    TileSourcePolicy.FLAG_USER_AGENT_MEANINGFUL
        )

        val openStreetMap = XYTileSource(
            "OpenStreetMapChile",
            0,
            19,
            256,
            ".png",
            arrayOf("https://tile.openstreetmap.org/"),
            "© OpenStreetMap contributors",
            politicaOSM
        )

        mapView.setTileSource(openStreetMap)
        mapView.setMultiTouchControls(true)

        val copyright = CopyrightOverlay(this)
        copyright.setAlignRight(true)
        mapView.overlays.add(copyright)

        // Centro de Chile
        mapView.controller.setZoom(8)
        mapView.controller.setCenter(GeoPoint(-33.4489, -70.6693))

        val mapEventsReceiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                colocarMarcador(p)
                return true
            }
            override fun longPressHelper(p: GeoPoint): Boolean = false
        }
        mapView.overlays.add(MapEventsOverlay(mapEventsReceiver))
    }

    private fun colocarMarcador(p: GeoPoint) {
        coordenadaSeleccionada = p
        if (marcador == null) {
            marcador = Marker(mapView)
            marcador?.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            mapView.overlays.add(marcador)
        }
        marcador?.position = p
        mapView.invalidate()
    }

    private fun cargarMascotas() {
        lifecycleScope.launch {
            repositorio.obtenerMascotasUsuario().collect { mascotas ->
                mascotasDisponibles = mascotas
                val nombres = mascotas.map { it.nombre }

                val adapter = ArrayAdapter(this@ReporteExtravioActivity, android.R.layout.simple_dropdown_item_1line, nombres)
                actvMascota.setAdapter(adapter)

                actvMascota.setOnItemClickListener { _, _, position, _ ->
                    tilMascota.error = null
                    mascotaSeleccionadaId = mascotas[position].idMascota
                }
            }
        }
    }

    private fun validarYConfirmar() {
        if (mascotaSeleccionadaId == null) {
            tilMascota.error = "Debes seleccionar una mascota"
            return
        }

        if (coordenadaSeleccionada == null) {
            Toast.makeText(this, "Debes marcar el lugar de extravío en el mapa", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Confirmar Reporte")
            .setMessage("¿Los datos ingresados son correctos? Se registrará el extravío de tu mascota.")
            .setPositiveButton("Sí, registrar") { _, _ ->
                guardarReporte()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun guardarReporte() {
        val idMascota = mascotaSeleccionadaId ?: return
        val coord = coordenadaSeleccionada ?: return
        val descripcion = etComentario.text.toString().trim()

        lifecycleScope.launch {
            repositorio.registrarExtravio(
                idMascota = idMascota,
                latitud = coord.latitude,
                longitud = coord.longitude,
                descripcion = descripcion
            )
            Toast.makeText(this@ReporteExtravioActivity, "Extravío reportado exitosamente", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }
}
