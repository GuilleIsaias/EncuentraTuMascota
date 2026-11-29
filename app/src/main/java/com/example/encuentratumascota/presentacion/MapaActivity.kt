package com.example.encuentratumascota.presentacion

import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import com.example.encuentratumascota.R
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.tileprovider.tilesource.TileSourcePolicy
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay

class MapaActivity : AppCompatActivity() {

    private lateinit var mapView: MapView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configuración de osmdroid
        val config = Configuration.getInstance()

        config.load(
            applicationContext,
            getSharedPreferences("osmdroid", MODE_PRIVATE)
        )

        // Identificador explícito de nuestra aplicación
        config.userAgentValue =
            "EncuentraTuMascota/1.0 (Android; ${applicationContext.packageName})"

        setContentView(R.layout.activity_mapa)

        // Botón volver
        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener {
            finish()
        }

        // Política de uso de teselas
        // Importante: NO incluimos FLAG_USER_AGENT_NORMALIZED
        val politicaOSM = TileSourcePolicy(
            2,
            TileSourcePolicy.FLAG_NO_BULK or
                    TileSourcePolicy.FLAG_NO_PREVENTIVE or
                    TileSourcePolicy.FLAG_USER_AGENT_MEANINGFUL
        )

        // Fuente personalizada utilizando el servidor oficial OSM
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

        // Inicializar mapa
        mapView = findViewById(R.id.mapView)

        mapView.setTileSource(openStreetMap)
        mapView.setMultiTouchControls(true)

        // Atribución obligatoria
        val copyright = CopyrightOverlay(this)
        copyright.setAlignRight(true)

        mapView.overlays.add(copyright)

        // Centro de Chile
        val centroChile = GeoPoint(-35.6751, -71.5430)

        mapView.controller.setZoom(4.5)
        mapView.controller.setCenter(centroChile)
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