package com.example.encuentratumascota.negocio

import android.content.Context
import com.example.encuentratumascota.database.AppDatabase
import com.example.encuentratumascota.database.entity.Usuario

class UsuarioNegocio(context: Context) {

    private val usuarioDao = AppDatabase.obtenerInstancia(context).usuarioDao()

    suspend fun obtenerUsuarioActual(idUsuario: Int = 1): Usuario? {
        return usuarioDao.obtenerPorId(idUsuario)
    }

    suspend fun obtenerPrimerNombre(idUsuario: Int = 1): String {
        val usuario = usuarioDao.obtenerPorId(idUsuario)
        val nombreCompleto = usuario?.nombre?.trim().orEmpty()
        return nombreCompleto.substringBefore(" ").ifEmpty { "Usuario" }
    }

    suspend fun actualizarPerfil(
        idUsuario: Int,
        nuevoNombre: String,
        nuevaDireccion: String
    ): Result<Usuario> {
        val nombreLimpio = nuevoNombre.trim()
        val direccionLimpia = nuevaDireccion.trim()

        if (nombreLimpio.isEmpty()) {
            return Result.failure(IllegalArgumentException("El nombre no puede estar vacío."))
        }
        if (nombreLimpio.length < 2) {
            return Result.failure(IllegalArgumentException("Ingresa un nombre válido (mínimo 2 caracteres)."))
        }

        val usuarioActual = usuarioDao.obtenerPorId(idUsuario)
            ?: return Result.failure(IllegalStateException("No se encontró el usuario en la base de datos."))

        val usuarioActualizado = usuarioActual.copy(
            nombre = nombreLimpio,
            direccion = direccionLimpia
        )

        usuarioDao.actualizar(usuarioActualizado)
        return Result.success(usuarioActualizado)
    }
}