package com.uii.crud

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// @Dao: Le avisa a Android Studio que este contrato contiene las órdenes
// para interactuar con la base de datos
@Dao
interface AlumnoDao {

    // 1. LEER: Trae todos los alumnos y los ordena alfabéticamente por nombre
    // Flow es un "listener" de base de datos; si algo cambia, refresca los datos automaticamente
    @Query("SELECT * FROM tabla_alumnos ORDER BY nombre ASC")
    fun obtenerTodosLosAlumnos(): Flow<List<Alumno>>
    //Se utiliza flow para refrescar datos con las corutinas de room

    // 2. BUSCAR: Buscamos un alumno por id
    @Query("SELECT * FROM tabla_alumnos WHERE id = :idBuscar")
    suspend fun obtenerAlumnoPorId(idBuscar: Int): Alumno?
    //se utiliza una función de suspensión suspend fun para generar multiprocesos después de realizar
    //la consulta principal en la base de datos.

    // 3. CREAR Recibe el objeto Alumno lleno y lo mete a la tabla.
    // Si ingresamos un Alumno con un ID que ya existía, reemplaza los datos
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertarAlumno(alumno: Alumno)

    // 4. ACTUALIZAR: Busca al alumno por su ID y cambia sus campos (nombre, apellido, edad, etc.)
    @Update
    suspend fun actualizarAlumno(alumno: Alumno)

    // 5. BORRAR: Elimina por completo al alumno seleccionado de la tabla
    @Delete
    suspend fun borrarAlumno(alumno: Alumno)
}