package com.example.encuentratumascota.negocio

/**
 * Repositorio de mascotas del PROTOTIPO.
 *
 * Los datos viven en memoria: se pierden al cerrar la app. Las pantallas solo
 * usan estas funciones, así que más adelante se puede reemplazar el contenido
 * por llamadas a Room (MascotaDao) sin tocar la interfaz.
 */
object MascotaRepositorio {

    // Mascotas de ejemplo para poder probar el flujo.
    private val mascotas = mutableListOf(
        MascotaModelo(
            id = 1,
            nombre = "Max",
            especie = "Perro",
            raza = "Labrador",
            descripcion = "Pelaje color miel, collar azul y una mancha blanca en el pecho."
        ),
        MascotaModelo(
            id = 2,
            nombre = "Luna",
            especie = "Gato",
            raza = "Siamés",
            descripcion = "Ojos azules, muy tranquila y con la cola oscura."
        ),
        MascotaModelo(
            id = 3,
            nombre = "Toby",
            especie = "Perro",
            raza = "",
            descripcion = ""
        )
    )

    private var siguienteId = 4

    fun obtenerTodas(): List<MascotaModelo> = mascotas.toList()

    fun obtenerPorId(id: Int): MascotaModelo? = mascotas.firstOrNull { it.id == id }

    fun agregar(
        nombre: String,
        especie: String,
        raza: String,
        descripcion: String
    ): MascotaModelo {
        val nueva = MascotaModelo(siguienteId++, nombre, especie, raza, descripcion)
        mascotas.add(nueva)
        return nueva
    }

    fun actualizar(mascota: MascotaModelo) {
        val posicion = mascotas.indexOfFirst { it.id == mascota.id }
        if (posicion >= 0) {
            mascotas[posicion] = mascota
        }
    }
}
