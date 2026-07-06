package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import com.lrpd.matemagicagp.modelo.Usuario
import com.lrpd.matemagicagp.modelo.Logro
import com.lrpd.matemagicagp.accesodatos.ManejadorRT
import com.lrpd.matemagicagp.estilos.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstudiantesProblemasUI(
    usuarioId: String,
    onBack: () -> Unit
) {
    var listaEstudiantesProblemas by remember { mutableStateOf(emptyList<Pair<Usuario, List<String>>>()) }
    var estaCargando by remember { mutableStateOf(true) }

    LaunchedEffect(usuarioId) {
        ManejadorRT.obtenerMisEstudiantes(usuarioId) { estudiantes ->
            ManejadorRT.obtenerTodosLosLogros { todosLosLogros ->
                val problemas = mutableListOf<Pair<Usuario, List<String>>>()
                val actividadesPermitidas = listOf("Conteo", "Comparación", "Sumas Básicas", "Restas")
                
                estudiantes.forEach { est ->
                    val logrosEst = todosLosLogros.filter { 
                        it.idEstudiante == est.usuario && it.actividad in actividadesPermitidas 
                    }
                    if (logrosEst.isNotEmpty()) {
                        val temasConProblemas = logrosEst.groupBy { it.actividad }
                            .mapValues { entry ->
                                entry.value.sumOf { it.puntaje * 100 / it.maxPuntaje } / entry.value.size
                            }
                            .filter { it.value < 50 }
                            .keys.toList()
                        
                        if (temasConProblemas.isNotEmpty()) {
                            problemas.add(est to temasConProblemas)
                        }
                    }
                }
                listaEstudiantesProblemas = problemas
                estaCargando = false
            }
        }
    }

    Scaffold(topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Estudiantes con Problemas", color = ColorBlanco,
                    fontWeight = FontWeight.Bold, fontSize = 18.sp) }, navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atrás", tint = ColorBlanco)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = ColorGuindaPrincipal)
            )
        }
    ) { padding -> 
        if (estaCargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ColorGuindaPrincipal)
            }
        } else if (listaEstudiantesProblemas.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize()
                .background(ColorGrisBeige).padding(padding)
                .padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ColorBlanco),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ColorNaranjaClaro)
                ) {
                    Box(modifier = Modifier.padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No se han detectado estudiantes con dificultades críticas actualmente.",
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = Color.Gray, fontSize = 16.sp)
                    }
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().background(ColorGrisBeige)
                    .padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(listaEstudiantesProblemas) { (estudiante, temas) ->
                    Card(modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = ColorBlanco),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "${estudiante.nombre} ${estudiante.apellido}",
                                fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                color = ColorGuindaPrincipal
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Necesita refuerzo en:",
                                fontSize = 14.sp, color = Color.Gray
                            )
                            temas.forEach { tema ->
                                Text(text = "• $tema", fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Red.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }
    }
}
