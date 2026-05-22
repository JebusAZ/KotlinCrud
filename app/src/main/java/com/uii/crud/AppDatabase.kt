package com.uii.crud

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

//Esta clase se encarga de crear la base de datos, al declarar entities, estamos definiendo los datos que van a existir desde una clase llamada alumnos
//Al decirle en corchetes [estamos indicando que es una lista] y se pueden agregar más parametros a recibir
//[Alumno::class, Profesor::class, Materia::class]
//Version = 1, es el control de cambios,
//exportSchema declarado en false, significa que no estaremos que se genere un historial de cambios por el momento (para git)
@Database(entities = [Alumno::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    //Función abstracta que realizara las operaciones CRUD definidas por la interfaz Alumno
    abstract fun alumnoDao(): AlumnoDao

    //Creamos la instancia si es que no existe.
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "alumnos_database" // Nombre del archivo físico en el dispositivo
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}