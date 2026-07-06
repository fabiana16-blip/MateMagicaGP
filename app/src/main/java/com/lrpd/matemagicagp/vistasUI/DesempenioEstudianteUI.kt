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
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lrpd.matemagicagp.modelo.Logro
import com.lrpd.matemagicagp.accesodatos.ManejadorRT
import com.lrpd.matemagicagp.estilos.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesempenioEstudianteUI(estudianteId: String, estudianteNombre: String, onBack: () -> Unit
) {
    var listaLogros by remember { mutableStateOf(emptyList<Logro>()) }
    var estaCargando by remember { mutableStateOf(true) }
    var seccionEstudiante by remember { mutableStateOf("") }

    LaunchedEffect(estudianteId) {
        estaCargando = true
        ManejadorRT.validarUsuario(estudianteId) { usuario, _ ->
            if (usuario != null) {
                if (usuario.idDocente.isNotBlank()) {
                    ManejadorRT.validarUsuario(usuario.idDocente) { docente, _ ->
                        if (docente != null && docente.seccion.isNotBlank()) {
                            seccionEstudiante = docente.seccion
                        } else {
                            seccionEstudiante = usuario.seccion.ifBlank { "1ro A" }
                        }
                        ManejadorRT.obtenerLogrosEstudiante(estudianteId) { logros ->
                            listaLogros = logros
                            estaCargando = false
                        }
                    }
                } else {
                    seccionEstudiante = usuario.seccion.ifBlank { "1ro A" }
                    ManejadorRT.obtenerLogrosEstudiante(estudianteId) { logros ->
                        listaLogros = logros
                        estaCargando = false
                    }
                }
            } else {
                estaCargando = false
            }
        }
    }

    val letraSeccion = remember(seccionEstudiante, estaCargando) {
        if (estaCargando && seccionEstudiante.isEmpty()) "..."
        else if (seccionEstudiante.isNotEmpty()) {
            seccionEstudiante.trim().takeLast(1).uppercase()
        } else {
            "A"
        }
    }

    val actividadesPermitidas = listOf("Conteo", "Comparación", "Sumas Básicas", "Restas")
    val logrosFiltrados = listaLogros.filter { it.actividad in actividadesPermitidas }

    val promedioGeneral = if (logrosFiltrados.isEmpty()) 0 
        else logrosFiltrados.sumOf { it.puntaje * 100 / it.maxPuntaje } / logrosFiltrados.size

    val logrosPorActividad = logrosFiltrados.groupBy { it.actividad }

    val debilidades = actividadesPermitidas.mapNotNull { act ->
        val logrosAct = logrosPorActividad[act] ?: emptyList()
        if (logrosAct.isNotEmpty()) {
            val avg = logrosAct.sumOf { it.puntaje * 100 / it.maxPuntaje } / logrosAct.size
            if (avg < 70) Pair(act, avg) else null
        } else null
    }

    Scaffold(topBar = {
            Box(modifier = Modifier.fillMaxWidth().height(130.dp)
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(ColorGuindaPrincipal)
            ) {
                Column(modifier = Modifier.fillMaxSize()
                        .padding(top = 40.dp, start = 16.dp, end = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Atrás", tint = ColorBlanco,
                                modifier = Modifier.border(1.dp, ColorBlanco, CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("Reporte de Desempeño", color = ColorBlanco,
                                fontSize = 22.sp, fontWeight = FontWeight.Bold
                            )
                            val textoSubtitulo = "$estudianteNombre | 1° Primaria - Sección $letraSeccion"
                            Text(textoSubtitulo, color = ColorBlanco.copy(alpha = 0.8f), fontSize = 14.sp
                            )
                        }
                        Box(modifier = Modifier.size(50.dp).clip(CircleShape)
                                .background(ColorNaranjaClaro),
                            contentAlignment = Alignment.Center
                        ) {
                             Text(estudianteNombre.take(1).uppercase(),
                                 color = ColorGuindaPrincipal, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (estaCargando) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ColorGuindaPrincipal)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().background(ColorGrisBeige)
                    .padding(padding).verticalScroll(rememberScrollState())
                    .padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                CardDesempenio {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🏆", fontSize = 32.sp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Puntaje promedio", fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = ColorNegro
                            )
                        }
                        Text("$promedioGeneral%", fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = when {
                                promedioGeneral < 50 -> Color.Red
                                promedioGeneral < 70 -> Color(0xFFFFB300)
                                else -> ColorVerdePrincipal
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (debilidades.isNotEmpty()) {
                    CardDesempenio {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null,
                                    tint = Color.Red, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Debilidades Pedagógicas", fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                    color = Color.Red)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            debilidades.forEach { (act, avg) ->
                                val mensaje = when {
                                    avg < 50 -> "• El estudiante presenta dificultades en '$act' ($avg%). " +
                                            "Se recomienda refuerzo."
                                    else -> "• El estudiante puede mejorar en '$act' ($avg%)."
                                }
                                Text(text = mensaje, fontSize = 14.sp,
                                    color = Color.DarkGray, modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                CardDesempenio {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📊", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Progreso por Actividad",
                                fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                color = ColorGuindaPrincipal
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        actividadesPermitidas.forEach { act ->
                            val logrosAct = logrosPorActividad[act] ?: emptyList()
                            val porc = if (logrosAct.isEmpty()) 0 else logrosAct.sumOf { it.puntaje * 100 / it.maxPuntaje } / logrosAct.size
                            
                            ItemProgreso(titulo = act,
                                progreso = porc / 100f, 
                                porcentaje = "$porc%"
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CardDesempenio(content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ColorBlanco), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        content()
    }
}

@Composable
fun ItemProgreso(titulo: String, progreso: Float, porcentaje: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(titulo, modifier = Modifier.width(110.dp), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        
        LinearProgressIndicator(progress = { progreso },
            modifier = Modifier.weight(1f).height(12.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = when {
                progreso < 0.5f -> Color.Red
                progreso < 0.7f -> Color(0xFFFFB300)
                else -> ColorVerdePrincipal
            },
            trackColor = Color.LightGray.copy(alpha = 0.3f),
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        Text(porcentaje, fontSize = 14.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.width(40.dp))
    }
}
