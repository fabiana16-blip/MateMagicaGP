package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lrpd.matemagicagp.accesodatos.AppDatabase
import com.lrpd.matemagicagp.accesodatos.ManejadorRT
import com.lrpd.matemagicagp.estilos.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilDocenteUI(usuarioId: String, onBack: () -> Unit
) {
    var nombreDocente by remember { mutableStateOf("Cargando...") }
    var apellidoDocente by remember { mutableStateOf("") }
    var seccionDocente by remember { mutableStateOf("") }
    var totalEstudiantes by remember { mutableIntStateOf(0) }
    var estaCargando by remember { mutableStateOf(true) }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    val inicial = nombreDocente.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "D"

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    fun cargarDatos() {
        estaCargando = true
        mensajeError = null

        scope.launch(Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val docente = db.docenteDao().obtenerDocentePorDni(usuarioId)

                withContext(Dispatchers.Main) {
                    if (docente != null) {
                        nombreDocente = docente.nombre
                        apellidoDocente = docente.apellido
                        seccionDocente = docente.seccion

                        ManejadorRT.obtenerMisEstudiantes(usuarioId) { lista ->
                            totalEstudiantes = lista.size
                            estaCargando = false
                        }
                    } else {
                        estaCargando = false
                        mensajeError = "No se encontraron datos del docente localmente"
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    estaCargando = false
                    mensajeError = "Error: ${e.message}"
                }
            }
        }
    }
    LaunchedEffect(usuarioId) {
        cargarDatos()
    }

    Scaffold(containerColor = ColorGrisBeige,
        topBar = { CenterAlignedTopAppBar(
                title = { Text("Mi Perfil", color = ColorBlanco, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = ColorBlanco)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = ColorGuindaPrincipal)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (estaCargando) {
                Box(modifier = Modifier.fillMaxSize().padding(top = 100.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ColorGuindaPrincipal)
                }
            } else if (mensajeError != null) {
                Box(modifier = Modifier.fillMaxSize().padding(top = 100.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = mensajeError!!, color = Color.Red, modifier = Modifier.padding(16.dp))
                        Button(onClick = { cargarDatos() },
                            colors = ButtonDefaults.buttonColors(containerColor = ColorGuindaPrincipal)
                        ) {
                            Text("Reintentar", color = ColorBlanco)
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(35.dp))

            Box(modifier = Modifier.size(150.dp).clip(CircleShape).background(ColorRosadoClaro)
                    .border(3.dp, ColorGuindaPrincipal.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = inicial, fontSize = 70.sp,
                    fontWeight = FontWeight.Black,
                    color = ColorGuindaPrincipal
                )
            }
            Spacer(modifier = Modifier.height(18.dp))

            Text(text = if (estaCargando) "Cargando..." else "$nombreDocente $apellidoDocente",
                fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black
            )
            Text(text = "Docente", fontSize = 14.sp, color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(color = ColorVerdePrincipal.copy(alpha = 0.12f),
                shape = RoundedCornerShape(20.dp), border = null
            ) {
                Text(text = "[ Docente Activo ]",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    color = ColorVerdePrincipal, fontWeight = FontWeight.Bold, fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            CardSeccionPerfil(tituloSeccion = "INFORMACIÓN DE USUARIO") {
                FilaInfoPerfil(Icons.Default.AccountCircle, "Usuario", usuarioId)
            }

            Spacer(modifier = Modifier.height(16.dp))

            CardSeccionPerfil(tituloSeccion = "CARGA ACADÉMICA Y GESTIÓN") {
                FilaInfoPerfil(Icons.Default.HomeWork, "Institución", "I.E. Gregoria Porras de Garcia")
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp,
                    color = Color.LightGray.copy(alpha = 0.4f))
                
                val aulaLetra = seccionDocente.split(" ").lastOrNull() ?: "A"
                FilaInfoPerfil(Icons.Default.School, "Grado y Sección", "1° Primaria - Aula $aulaLetra")

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp,
                    color = Color.LightGray.copy(alpha = 0.4f))
                FilaInfoPerfil(Icons.Default.Group, "Alumnos a Cargo", "$totalEstudiantes Estudiantes")
            }

            Spacer(modifier = Modifier.height(35.dp))

            Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun CardSeccionPerfil(tituloSeccion: String, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = tituloSeccion, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                color = Color.Gray, letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun FilaInfoPerfil(icono: ImageVector, label: String, valor: String) {
    Row(modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icono,
            contentDescription = null,
            tint = ColorGuindaPrincipal,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, fontSize = 11.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium)
            Text(text = valor, fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black)
        }
    }
}

