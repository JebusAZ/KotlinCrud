package com.uii.crud

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

// Heredamos de : ViewModel() para que Android sepa que este objeto
// sobrevive a cambios como rotar la pantalla. (Inyección de dependencias)
class AlumnoViewModel(private val dao: AlumnoDao) : ViewModel() {

    // 1. Aquí guardamos la lista viva de alumnos que viene del DAO (Usa Flow)
    val listaAlumnos: Flow<List<Alumno>> = dao.obtenerTodosLosAlumnos()
    //dao.obtenerTodosLosAlumnos(), es una función de la interfaz AlumnoDao, obtendrá la consulta realizada
    //Utilizando Flow, indicamos que no es una lista estática, si no que los datos cambiarán y serán
    //extraídos en tiempo real

    // 2. Función para mandar a insertar un alumno usando corrutinas
    fun agregarAlumno(alumno: Alumno) {
        // viewModelScope.launch abre el hilo secundario
        // para que la suspend fun pueda ejecutarse sin freezear la consulta
        viewModelScope.launch {
            dao.insertarAlumno(alumno)
        }
    }
    // 3. Función para borrar un alumno
    fun eliminarAlumno(alumno: Alumno) {
        viewModelScope.launch {
            dao.borrarAlumno(alumno)
        }
    }
}