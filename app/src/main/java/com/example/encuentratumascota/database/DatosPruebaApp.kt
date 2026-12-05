package com.example.encuentratumascota.database

import android.app.Application
import com.example.encuentratumascota.database.entity.Usuario // Ajusta el paquete si Usuario está en otra carpeta
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DatosPruebaApp : Application() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        scope.launch {
            val usuarioDao = AppDatabase.obtenerInstancia(applicationContext).usuarioDao()

            // Solo inserta si aún no existe, para no sobrescribir cambios que edites después
            if (usuarioDao.obtenerPorId(1) == null) {
                val usuarioPrueba = Usuario(
                    email = "snunez@mail.com",
                    idUsuario = 1,
                    nombre = "Sergio Nuñez",
                    direccion = ""
                )
                usuarioDao.insertar(usuarioPrueba)
            }
        }
    }
}