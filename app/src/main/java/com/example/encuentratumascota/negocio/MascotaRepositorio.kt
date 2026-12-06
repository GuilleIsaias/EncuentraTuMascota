package com.example.encuentratumascota.negocio

import android.content.Context
import com.example.encuentratumascota.database.AppDatabase
import com.example.encuentratumascota.database.entity.Mascota
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repositorio de mascotas.
 * Los datos se guardan en la base de datos "mascotas_app.db" (Room).
 */
class MascotaRepositorio(context: Context) {

    private val mascotaDao = AppDatabase.obtenerInstancia(context).mascotaDao()
    // Asumimos el usuario con ID 1 como el logueado en esta etapa
    private val usuarioLogueadoId = 1

    fun obtenerTodas(): Flow<List<MascotaModelo>> {
        return mascotaDao.obtenerPorUsuario(usuarioLogueadoId).map { entidades ->
            entidades.map { it.toModelo() }
        }
    }

    suspend fun obtenerPorId(id: Int): MascotaModelo? {
        return mascotaDao.obtenerPorId(id)?.toModelo()
    }

    suspend fun agregar(
        nombre: String,
        especie: String,
        raza: String,
        descripcion: String
    ) {
        val nuevaMascota = Mascota(
            idUsuario = usuarioLogueadoId,
            nombre = nombre,
            especie = especie,
            raza = raza,
            descripcion = descripcion
        )
        mascotaDao.insertar(nuevaMascota)
    }

    suspend fun actualizar(mascota: MascotaModelo) {
        val mascotaEntidad = Mascota(
            idMascota = mascota.id,
            idUsuario = usuarioLogueadoId,
            nombre = mascota.nombre,
            especie = mascota.especie,
            raza = mascota.raza,
            descripcion = mascota.descripcion,
            rutaFotografia = mascota.rutaFoto
        )
        mascotaDao.actualizar(mascotaEntidad)
    }

    suspend fun eliminar(mascota: MascotaModelo) {
        val mascotaEntidad = Mascota(
            idMascota = mascota.id,
            idUsuario = usuarioLogueadoId,
            nombre = mascota.nombre,
            especie = mascota.especie,
            raza = mascota.raza,
            descripcion = mascota.descripcion,
            rutaFotografia = mascota.rutaFoto
        )
        mascotaDao.eliminar(mascotaEntidad)
    }

    private fun Mascota.toModelo(): MascotaModelo {
        return MascotaModelo(
            id = idMascota,
            nombre = nombre,
            especie = especie,
            raza = raza,
            descripcion = descripcion,
            rutaFoto = rutaFotografia
        )
    }
}
