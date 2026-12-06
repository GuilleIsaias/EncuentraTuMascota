package com.example.encuentratumascota.negocio

import android.content.Context
import com.example.encuentratumascota.database.AppDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

enum class TipoMarcador {
    EXTRAVIO,
    AVISTAMIENTO
}

data class MarcadorMapa(
    val id: Int,
    val latitud: Double,
    val longitud: Double,
    val tipo: TipoMarcador,
    val titulo: String,
    val descripcion: String
)

class MapaRepositorio(context: Context) {
    private val db = AppDatabase.obtenerInstancia(context)
    private val extravioDao = db.reporteExtravioDao()
    private val avistamientoDao = db.reporteAvistamientoDao()
    private val mascotaDao = db.mascotaDao()

    fun obtenerMarcadoresGlobales(): Flow<List<MarcadorMapa>> {
        return combine(
            extravioDao.obtenerActivos(),
            avistamientoDao.obtenerTodos()
        ) { extravios, avistamientos ->
            val listaMarcadores = mutableListOf<MarcadorMapa>()

            // Agrupar los reportes de extravío (Color Rojo)
            for (extravio in extravios) {
                val mascota = mascotaDao.obtenerPorId(extravio.idMascota)
                val nombreMascota = mascota?.nombre ?: "Mascota desconocida"

                listaMarcadores.add(
                    MarcadorMapa(
                        id = extravio.idExtravio,
                        latitud = extravio.latitud,
                        longitud = extravio.longitud,
                        tipo = TipoMarcador.EXTRAVIO,
                        titulo = "Extravío: $nombreMascota",
                        descripcion = extravio.descripcion.ifBlank { "Sin detalles" }
                    )
                )
            }

            // Agrupar los reportes de avistamiento (Color Amarillo)
            for (avistamiento in avistamientos) {
                listaMarcadores.add(
                    MarcadorMapa(
                        id = avistamiento.idAvistamiento,
                        latitud = avistamiento.latitud,
                        longitud = avistamiento.longitud,
                        tipo = TipoMarcador.AVISTAMIENTO,
                        titulo = "Avistamiento Reportado",
                        descripcion = avistamiento.comentario.ifBlank { "Sin detalles" }
                    )
                )
            }

            listaMarcadores
        }
    }
}
