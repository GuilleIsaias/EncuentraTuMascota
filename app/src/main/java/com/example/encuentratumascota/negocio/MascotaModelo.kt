package com.example.encuentratumascota.negocio

/**
 * Datos de una mascota tal como los usa la interfaz.
 * Sigue los campos del DER del informe (nombre, especie, raza, descripción, fotografía).
 */
data class MascotaModelo(
    val id: Int,
    val nombre: String,
    val especie: String,
    val raza: String,
    val descripcion: String,
    val rutaFoto: String? = null
)
