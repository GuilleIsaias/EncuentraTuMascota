package com.example.encuentratumascota.negocio

data class ExtravioConMascotaModelo(
    val idExtravio: Int,
    val idMascota: Int,
    val nombreMascota: String,
    val rutaFotografia: String?,
    val fechaHoraExtravio: Long,
    val descripcionExtravio: String
)
