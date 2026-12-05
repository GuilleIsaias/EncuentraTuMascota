package com.example.encuentratumascota.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.encuentratumascota.database.dao.MascotaDao
import com.example.encuentratumascota.database.dao.ReporteAvistamientoDao
import com.example.encuentratumascota.database.dao.ReporteExtravioDao
import com.example.encuentratumascota.database.dao.UsuarioDao
import com.example.encuentratumascota.database.entity.Mascota
import com.example.encuentratumascota.database.entity.ReporteAvistamiento
import com.example.encuentratumascota.database.entity.ReporteExtravio
import com.example.encuentratumascota.database.entity.Usuario

@Database(
    entities = [
        Usuario::class,
        Mascota::class,
        ReporteExtravio::class,
        ReporteAvistamiento::class
    ],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun mascotaDao(): MascotaDao
    abstract fun reporteExtravioDao(): ReporteExtravioDao
    abstract fun reporteAvistamientoDao(): ReporteAvistamientoDao

    companion object {
        @Volatile
        private var INSTANCIA: AppDatabase? = null

        fun obtenerInstancia(context: Context): AppDatabase {
            return INSTANCIA ?: synchronized(this) {
                val instancia = Room.databaseBuilder<AppDatabase>(
                    context = context.applicationContext,
                    name = "mascotas_app.db"
                )
                    .setDriver(AndroidSQLiteDriver())
                    .build()

                INSTANCIA = instancia
                instancia
            }
        }
    }
}