package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lrpd.matemagicagp.accesodatos.AppDatabase
import com.lrpd.matemagicagp.accesodatos.ManejadorRT
import com.lrpd.matemagicagp.estilos.*
import com.lrpd.matemagicagp.modelo.Logro
import com.lrpd.matemagicagp.modelo.Usuario
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisEstudiantesUI(usuarioId: String, onBack: () -> Unit,
    onRegistrarEstudiante: () -> Unit, onVerDesempenio: (String, String) -> Unit,
    onVerReporteGeneral: () -> Unit
) {
    var queryBusqueda by remember { mutableStateOf("") }
    var listaEstudiantes by remember { mutableStateOf<List<Usuario>>(emptyList()) }
    var todosLosLogros by remember { mutableStateOf<List<Logro>>(emptyList()) }
    var estaCargando by remember { mutableStateOf(true) }
    var seccionDocente by remember { mutableStateOf("") }
    
    var estudianteAEliminar by remember { mutableStateOf<Usuario?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    fun cargarDatos() {
        estaCargando = true
        scope.launch(Dispatchers.IO) {
            val db = AppDatabase.getDatabase(context)
            val docente = db.docenteDao().obtenerDocentePorDni(usuarioId)

            withContext(Dispatchers.Main) {
                if (docente != null) {
                    seccionDocente = docente.seccion
                }
            }

            ManejadorRT.obtenerMisEstudiantes(usuarioId) { lista ->
                listaEstudiantes = lista
                ManejadorRT.obtenerTodosLosLogros { logros ->
                    val actividadesPermitidas = listOf("Conteo", "Comparación", "Sumas Básicas", "Restas")
                    todosLosLogros = logros.filter { it.actividad in actividadesPermitidas }
                    estaCargando = false
                }
            }
        }
    }

    LaunchedEffect(usuarioId) {
        cargarDatos()
    }

    val estudiantesFiltrados = listaEstudiantes.filter {
        it.nombre.contains(queryBusqueda, ignoreCase = true) || 
        it.apellido.contains(queryBusqueda, ignoreCase = true)
    }.sortedBy { it.nombre }

    Scaffold(topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Mis Estudiantes", color = ColorBlanco, fontWeight = FontWeight.Bold)
                        val letraSeccion = if (seccionDocente.isNotEmpty()) {
                            seccionDocente.trim().takeLast(1).uppercase()
                        } else {
                            "..."
                        }
                        Text("1° Primaria - Sección $letraSeccion", color = ColorBlanco.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = ColorBlanco)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = ColorGuindaPrincipal
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().background(ColorGrisBeige)
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(value = queryBusqueda,
                onValueChange = { queryBusqueda = it },
                modifier = Modifier.fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp)),
                placeholder = { Text("Buscar estudiante...", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ColorGuindaPrincipal.copy(alpha = 0.5f),
                    unfocusedBorderColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (estaCargando) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ColorGuindaPrincipal)
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(estudiantesFiltrados) { estudiante ->
                        val logrosEst = todosLosLogros.filter { it.idEstudiante == estudiante.usuario }
                        val promedio = if (logrosEst.isEmpty()) 0 else logrosEst.sumOf { it.puntaje * 100 / it.maxPuntaje } / logrosEst.size
                        
                        TarjetaEstudiante(estudiante = estudiante, promedio = promedio,
                            onClick = { onVerDesempenio(estudiante.usuario, "${estudiante.nombre} ${estudiante.apellido}") },
                            onDelete = { estudianteAEliminar = estudiante }
                        )
                    }
                }

                OutlinedButton(onClick = onVerReporteGeneral,
                    modifier = Modifier.fillMaxWidth().height(55.dp).padding(bottom = 8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorGuindaPrincipal),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ColorGuindaPrincipal),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Reporte general del aula", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Button(onClick = onRegistrarEstudiante,
                    modifier = Modifier.fillMaxWidth().height(55.dp).padding(bottom = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorGuindaPrincipal),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = ColorBlanco)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Registrar estudiante", color = ColorBlanco, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    if (estudianteAEliminar != null) {
        AlertDialog(onDismissRequest = { estudianteAEliminar = null },
            title = { Text("¿Eliminar estudiante?") },
            text = { Text("Esta acción eliminará permanentemente a ${estudianteAEliminar?.nombre} " +
                    "y todos sus registros de progreso. ¿Deseas continuar?") },
            confirmButton = { TextButton(onClick = {
                    val est = estudianteAEliminar!!
                    ManejadorRT.eliminarEstudiante(est.dni, est.usuario, {
                        Toast.makeText(context, "Estudiante eliminado", Toast.LENGTH_SHORT).show()
                        estudianteAEliminar = null
                        cargarDatos()
                    }, {
                        Toast.makeText(context, "Error: $it", Toast.LENGTH_SHORT).show()
                    })
                }) {
                    Text("Eliminar", color = Color.Red)
                }
            },
            dismissButton = { TextButton(onClick = { estudianteAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun TarjetaEstudiante(estudiante: Usuario, promedio: Int,
    onClick: () -> Unit, onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(45.dp).clip(CircleShape)
                    .background(ColorCelesteClaro.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = estudiante.nombre.take(1).uppercase(),
                    fontWeight = FontWeight.Bold, color = ColorCelesteIntenso,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = "${estudiante.nombre} ${estudiante.apellido}",
                    fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(text = "DNI: ${estudiante.dni}",
                    fontSize = 12.sp, color = Color.Gray
                )
            }

            val colorFondo = when {
                promedio == 0 -> Color.LightGray.copy(alpha = 0.2f)
                promedio < 50 -> ColorRosadoClaro
                promedio < 70 -> Color(0xFFFFF9C4)
                else -> ColorVerdePrincipal.copy(alpha = 0.1f)
            }
            val colorTexto = when {
                promedio == 0 -> Color.Gray
                promedio < 50 -> Color.Red
                promedio < 70 -> Color(0xFFFFB300)
                else -> ColorVerdePrincipal
            }

            Surface(color = colorFondo,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "$promedio%",
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    color = colorTexto,
                    fontWeight = FontWeight.Bold, fontSize = 12.sp
                )
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar",
                    tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
            }

            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = ColorGuindaPrincipal
            )
        }
    }
}
