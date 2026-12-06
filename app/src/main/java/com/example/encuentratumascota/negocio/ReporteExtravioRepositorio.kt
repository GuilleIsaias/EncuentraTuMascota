package com.example.encuentratumascota.negocio

import android.content.Context
import com.example.encuentratumascota.database.AppDatabase
import com.example.encuentratumascota.database.entity.Mascota
import com.example.encuentratumascota.database.entity.ReporteExtravio
import kotlinx.coroutines.flow.Flow

class ReporteExtravioRepositorio(context: Context) {
    private val db = AppDatabase.obtenerInstancia(context)
    private val reporteDao = db.reporteExtravioDao()
    private val mascotaDao = db.mascotaDao()

    // Asumimos el usuario con ID 1 como el logueado
    private val usuarioLogueadoId = 1

    fun obtenerMascotasUsuario(): Flow<List<Mascota>> {
        return mascotaDao.obtenerPorUsuario(usuarioLogueadoId)
    }

    suspend fun registrarExtravio(idMascota: Int, latitud: Double, longitud: Double, descripcion: String) {
        val reporte = ReporteExtravio(
            idUsuario = usuarioLogueadoId,
            idMascota = idMascota,
            latitud = latitud,
            longitud = longitud,
            descripcion = descripcion
        )
        reporteDao.insertar(reporte)
    }
}
