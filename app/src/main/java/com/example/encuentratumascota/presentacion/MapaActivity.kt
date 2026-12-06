package com.example.encuentratumascota.presentacion

import android.graphics.Color
import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.encuentratumascota.R
import com.example.encuentratumascota.negocio.MapaRepositorio
import com.example.encuentratumascota.negocio.TipoMarcador
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.tileprovider.tilesource.TileSourcePolicy
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker

class MapaActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var repositorio: MapaRepositorio

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configuración de osmdroid
        val config = Configuration.getInstance()
        config.load(
            applicationContext,
            getSharedPreferences("osmdroid", MODE_PRIVATE)
        )
        config.userAgentValue = "EncuentraTuMascota/1.0 (Android; ${applicationContext.packageName})"

        setContentView(R.layout.activity_mapa)
        
        repositorio = MapaRepositorio(this)

        // Botón volver
        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener {
            finish()
        }

        // Política de uso de teselas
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

        val copyright = CopyrightOverlay(this)
        copyright.setAlignRight(true)
        mapView.overlays.add(copyright)

        // Centro de Chile
        val centroChile = GeoPoint(-33.4489, -70.6693)
        mapView.controller.setZoom(13)
        mapView.controller.setCenter(centroChile)
        
        cargarMarcadores()
    }
    
    private fun cargarMarcadores() {
        lifecycleScope.launch {
            repositorio.obtenerMarcadoresGlobales().collect { marcadores ->
                // Limpiamos los marcadores anteriores dejando otros overlays como el copyright
                mapView.overlays.removeAll { it is Marker }
                
                for (marcador in marcadores) {
                    val marker = Marker(mapView)
                    marker.position = GeoPoint(marcador.latitud, marcador.longitud)
                    marker.title = marcador.titulo
                    marker.snippet = marcador.descripcion
                    
                    // Configuramos el color según el tipo (Rojo para extravío, Amarillo para avistamiento)
                    val defaultIcon = ContextCompat.getDrawable(
                        this@MapaActivity, 
                        org.osmdroid.library.R.drawable.marker_default
                    )?.mutate()
                    
                    if (marcador.tipo == TipoMarcador.EXTRAVIO) {
                        defaultIcon?.setTint(Color.parseColor("#D32F2F")) // Rojo
                    } else {
                        defaultIcon?.setTint(Color.parseColor("#FBC02D")) // Amarillo
                    }
                    
                    marker.icon = defaultIcon
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    
                    mapView.overlays.add(marker)
                }
                
                mapView.invalidate()
            }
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