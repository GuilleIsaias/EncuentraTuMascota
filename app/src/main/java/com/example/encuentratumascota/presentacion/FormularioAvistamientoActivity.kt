package com.example.encuentratumascota.presentacion

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.encuentratumascota.R
import com.example.encuentratumascota.negocio.ReporteAvistamientoRepositorio
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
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

class FormularioAvistamientoActivity : AppCompatActivity() {

    private lateinit var repositorio: ReporteAvistamientoRepositorio
    private lateinit var mapView: MapView
    private lateinit var etComentario: TextInputEditText

    private var idExtravio: Int = -1
    private var coordenadaSeleccionada: GeoPoint? = null
    private var marcador: Marker? = null

    private val permReqLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            centrarEnUbicacionActual()
        } else {
            Toast.makeText(this, "Permiso de ubicación denegado. Selecciona la ubicación manualmente.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val config = Configuration.getInstance()
        config.load(applicationContext, getSharedPreferences("osmdroid", MODE_PRIVATE))
        config.userAgentValue = "EncuentraTuMascota/1.0 (Android; ${applicationContext.packageName})"

        enableEdgeToEdge()
        setContentView(R.layout.activity_formulario_avistamiento)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        idExtravio = intent.getIntExtra("ID_EXTRAVIO", -1)
        if (idExtravio == -1) {
            finish()
            return
        }

        repositorio = ReporteAvistamientoRepositorio(this)

        etComentario = findViewById(R.id.etComentario)
        mapView = findViewById(R.id.mapView)

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener { finish() }

        findViewById<MaterialCardView>(R.id.cardFotografia).setOnClickListener {
            Toast.makeText(this, "Funcionalidad de fotografía en desarrollo", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialButton>(R.id.btnReportar).setOnClickListener { validarYConfirmar() }

        configurarMapa()
        pedirPermisosUbicacion()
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

        // Centro por defecto de Chile (se actualizará con ubicación si hay permiso)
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

    private fun pedirPermisosUbicacion() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            centrarEnUbicacionActual()
        } else {
            permReqLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    private fun centrarEnUbicacionActual() {
        try {
            val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val location: Location? = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

            if (location != null) {
                val miUbicacion = GeoPoint(location.latitude, location.longitude)
                mapView.controller.setZoom(15)
                mapView.controller.setCenter(miUbicacion)
                colocarMarcador(miUbicacion)
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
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

    private fun validarYConfirmar() {
        if (coordenadaSeleccionada == null) {
            Toast.makeText(this, "Debes marcar el lugar de avistamiento en el mapa", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Confirmar Reporte")
            .setMessage("¿Los datos ingresados son correctos? Se registrará el avistamiento.")
            .setPositiveButton("Sí, registrar") { _, _ ->
                guardarReporte()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun guardarReporte() {
        val coord = coordenadaSeleccionada ?: return
        val descripcion = etComentario.text.toString().trim()

        lifecycleScope.launch {
            repositorio.registrarAvistamiento(
                idExtravio = idExtravio,
                latitud = coord.latitude,
                longitud = coord.longitude,
                comentario = descripcion,
                rutaFotografia = null
            )
            Toast.makeText(this@FormularioAvistamientoActivity, "Avistamiento reportado exitosamente", Toast.LENGTH_SHORT).show()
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
