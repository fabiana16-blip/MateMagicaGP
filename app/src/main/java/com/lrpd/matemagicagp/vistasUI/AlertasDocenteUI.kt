package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lrpd.matemagicagp.accesodatos.ManejadorRT
import com.lrpd.matemagicagp.estilos.*
import com.lrpd.matemagicagp.modelo.Usuario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertasDocenteUI(usuarioId: String, onBack: () -> Unit) {
    var listaAlertas by remember { mutableStateOf(emptyList<Pair<Usuario, List<String>>>()) }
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
                listaAlertas = problemas
                estaCargando = false
            }
        }
    }

    Scaffold(topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Alertas y Notificaciones", color = ColorBlanco,
                        fontWeight = FontWeight.Bold, fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atrás", tint = ColorBlanco
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = ColorGuindaPrincipal)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize()
                .background(ColorGrisBeige)
                .padding(padding)
        ) {
            if (estaCargando) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ColorGuindaPrincipal)
                }
            } else if (listaAlertas.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ColorBlanco),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ColorGuindaPrincipal.copy(alpha = 0.3f))
                    ) {
                        Box(modifier = Modifier.padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No tienes alertas nuevas en este momento.",
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = Color.Gray, fontSize = 16.sp
                            )
                        }
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(listaAlertas) { (estudiante, temas) ->
                        Card(modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Row(modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color.Red,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column { Text(text = "Alerta de Rendimiento",
                                        fontSize = 14.sp, fontWeight = FontWeight.Bold,
                                        color = Color.Red
                                    )
                                    Text(text = "${estudiante.nombre} ${estudiante.apellido}" +
                                            " tiene un bajo promedio en: ${temas.joinToString(", ")}",
                                        fontSize = 14.sp, color = ColorNegro) }
                            }
                        }
                    }
                }
            }
        }
    }
}
