package com.uii.crud

import androidx.room.Entity
import androidx.room.PrimaryKey

//Agregamos anotaciones con Entity para decirle a la clase que se va a convertir
// en una base de datos y la vamos a renombrar como tabla_alumnos
@Entity(tableName = "tabla_alumnos")

//data: indicamos a kotlin que vamos a preparar la clase para almacenar datos
data class Alumno( //Creamos un objeto llamado alumno con la estructura: id, nombre y numeroControl

    @PrimaryKey(autoGenerate = true) //Indicamos que este valor será unico y autoincremental, al momento de registrarse

    //Val es una variable inmutable, es decir que no se puede modificar,
    //contrario de Var que es una variable mutable, es decir que se puede modificar cuantas veces sea necesario

    val id: Int = 0, //Inicializamos el id en 0 y lo almacenamos como número entero
    val nombre: String, //Indicamos el nombre de la variable nombre, como cadena de texto, es decir numeros y letras
    val apellido: String,
    val edad: Int,
    val numeroControl: String
)