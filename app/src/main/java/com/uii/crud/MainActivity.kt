package com.uii.crud

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// ComponentActivity es la clase base de Jetpack Compose
class MainActivity : ComponentActivity() {

    // onCreate inicia la pantalla;
    override fun onCreate(savedInstanceState: Bundle?) {
        //Guardamos el estado de la aplicacion
        super.onCreate(savedInstanceState)

        // Inicializamos la base de datos local SQLite (patrón Singleton)
        val database = AppDatabase.getDatabase(this)

        // Creamos el acceso a la interfaz para la tabla Alumnos
        val dao = database.alumnoDao()

        // Creamos el ViewModel (asistente de UI) pasándole el DAO para separar la lógica de la vista
        val viewModel = AlumnoViewModel(dao)

        // setContent define el bloque visual de Jetpack Compose que se va a renderizar en el dispositivo
        setContent {
            // Surface es el contenedor base que aplica el color de fondo del sistema de diseño
            Surface(
                modifier = Modifier.fillMaxSize(),
                // Fuerza a que ocupe el espacio completo en la pantalla
                color = MaterialTheme.colorScheme.background // Toma el color de fondo por defecto del tema
            ) {
                // Iniciamos la interfaz visual principal pasándole al ViewModel
                PantallaPrincipal(viewModel = viewModel)
            }
        }
    }
}

// @Composable indica que esta función diseña una pieza de la interfaz gráfica interactiva
@Composable
fun PantallaPrincipal(viewModel: AlumnoViewModel) {

    // 'by remember' guarda los textos en la memoria a corto plazo de la pantalla para no perderlos al redibujar
    // 'mutableStateOf("")' hace que la interfaz se actualice en tiempo real cada vez que cambia el texto
    var nombreText by remember { mutableStateOf("") }
    var apellidoText by remember { mutableStateOf("") }
    var edadText by remember { mutableStateOf("") }
    var controlText by remember { mutableStateOf("") }

    // collectAsState escucha los cambios en la base de datos mediante el Flow del ViewModel
    // y actualiza la lista visual automáticamente sin necesidad de recargar la pantalla manualmente
    val listaAlumnos by viewModel.listaAlumnos.collectAsState(initial = emptyList())

    // Column acomoda todos los elementos visuales que se pongan dentro de ella de manera vertical (uno abajo del otro)
    Column(modifier = Modifier.padding(16.dp)) {

        // Formulario de captura de datos utilizando cajas de texto estilizadas (OutlinedTextField)
        // value: texto actual que muestra la caja | onValueChange: actualiza la variable en tiempo real al teclear
        OutlinedTextField(value = nombreText, onValueChange = { nombreText = it }, label = { Text("Nombre") })
        OutlinedTextField(value = apellidoText, onValueChange = { apellidoText = it }, label = { Text("Apellido") })
        OutlinedTextField(value = edadText, onValueChange = { edadText = it }, label = { Text("Edad") })
        OutlinedTextField(value = controlText, onValueChange = { controlText = it }, label = { Text("No. Control") })

        // Crea un espacio en blanco de 8 píxeles de alto para separar el formulario del botón
        Spacer(modifier = Modifier.height(8.dp))

        // Botón encargado de procesar la inserción del registro
        Button(
            onClick = {
                // Validación básica de seguridad: no permite guardar si los campos obligatorios están vacíos
                if (nombreText.isNotEmpty() && controlText.isNotEmpty()) {

                    // Instanciamos el objeto Alumno con la información recuperada de las cajas de texto
                    val nuevoAlumno = Alumno(
                        nombre = nombreText,
                        apellido = apellidoText,
                        // toIntOrNull evita que la app truene si el usuario escribe letras en el campo edad; asigna 0 por defecto
                        edad = edadText.toIntOrNull() ?: 0,
                        numeroControl = controlText
                    )

                    // Ordenamos al ViewModel que procese e inserte el registro en segundo plano
                    viewModel.agregarAlumno(nuevoAlumno)

                    // Reseteamos las cajas de texto de la interfaz limpiando las variables de estado
                    nombreText = ""; apellidoText = ""; edadText = ""; controlText = ""
                }
            },
            modifier = Modifier.fillMaxWidth() // Hace que el botón abarque todo el ancho disponible de la columna
        ) {
            Text("Guardar Alumno")
        }

        Spacer(modifier = Modifier.height(16.dp)) // Separador visual antes del listado
        Text(text = "Lista de Alumnos:", style = MaterialTheme.typography.titleMedium)

        // LazyColumn es un listado con scroll optimizado (solo procesa y dibuja los elementos visibles en pantalla)
        LazyColumn {
            // items recorre la lista de alumnos recolectada de la base de datos y genera un diseño por cada uno
            items(listaAlumnos) { alumno ->
                // Card encapsula el contenido de cada alumno dentro de una tarjeta visual con relieve
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    // Row distribuye sus elementos hijos de manera horizontal (de izquierda a derecha)
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween // Alinea los textos al extremo izquierdo y el botón al derecho
                    ) {
                        // Columna interna para mostrar los datos de texto del alumno encimados correctamente
                        Column {
                            Text(text = "${alumno.nombre} ${alumno.apellido}")
                            Text(text = "Edad: ${alumno.edad} | NC: ${alumno.numeroControl}", style = MaterialTheme.typography.bodySmall)
                        }

                        // Botón de texto plano diseñado para eliminar al alumno seleccionado
                        TextButton(onClick = { viewModel.eliminarAlumno(alumno) }) {
                            Text("Borrar", color = MaterialTheme.colorScheme.error) // Pinta el texto "Borrar" en color rojo de advertencia
                        }
                    }
                }
            }
        }
    }
}