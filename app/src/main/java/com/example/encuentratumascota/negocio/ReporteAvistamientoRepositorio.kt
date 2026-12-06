package com.example.encuentratumascota.negocio

import android.content.Context
import com.example.encuentratumascota.database.AppDatabase
import com.example.encuentratumascota.database.entity.ReporteAvistamiento
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReporteAvistamientoRepositorio(context: Context) {
    private val db = AppDatabase.obtenerInstancia(context)
    private val avistamientoDao = db.reporteAvistamientoDao()
    private val extravioDao = db.reporteExtravioDao()
    private val mascotaDao = db.mascotaDao()

    // Asumimos el usuario con ID 1 como el logueado
    private val usuarioLogueadoId = 1

    fun obtenerExtraviosActivos(): Flow<List<ExtravioConMascotaModelo>> {
        return extravioDao.obtenerActivos().map { extravios ->
            extravios.mapNotNull { extravio ->
                val mascota = mascotaDao.obtenerPorId(extravio.idMascota)
                if (mascota != null) {
                    ExtravioConMascotaModelo(
                        idExtravio = extravio.idExtravio,
                        idMascota = mascota.idMascota,
                        nombreMascota = mascota.nombre,
                        rutaFotografia = mascota.rutaFotografia,
                        fechaHoraExtravio = extravio.fechaHora,
                        descripcionExtravio = extravio.descripcion
                    )
                } else {
                    null
                }
            }
        }
    }

    suspend fun registrarAvistamiento(idExtravio: Int, latitud: Double, longitud: Double, comentario: String, rutaFotografia: String?) {
        val reporte = ReporteAvistamiento(
            idUsuario = usuarioLogueadoId,
            idExtravio = idExtravio,
            latitud = latitud,
            longitud = longitud,
            comentario = comentario,
            rutaFotografia = rutaFotografia
        )
        avistamientoDao.insertar(reporte)
    }
}
