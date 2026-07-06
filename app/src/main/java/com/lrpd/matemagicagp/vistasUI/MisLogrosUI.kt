package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExposurePlus1
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lrpd.matemagicagp.estilos.*
import com.lrpd.matemagicagp.accesodatos.ManejadorRT
import com.lrpd.matemagicagp.modelo.Logro

@Composable
fun MisLogrosUI(usuarioId: String, onBack: () -> Unit,
    onVerHistorial: () -> Unit
) {
    var tabSeleccionada by remember { mutableIntStateOf(0) }
    var logros by remember { mutableStateOf<List<Logro>>(emptyList()) }

    LaunchedEffect(usuarioId) {
        ManejadorRT.obtenerLogrosEstudiante(usuarioId) { lista ->
            logros = lista
        }
    }

    val puntajePromedio = if (logros.isEmpty()) 0 else (logros.sumOf { it.puntaje * 100 / it.maxPuntaje } / logros.size)

    val progresoConteo = calcularProgreso(logros, "Conteo")
    val progresoComparacion = calcularProgreso(logros, "Comparación")
    val progresoSumas = calcularProgreso(logros, "Sumas Básicas")
    val progresoRestas = calcularProgreso(logros, "Restas")

    Column(modifier = Modifier.fillMaxSize().background(ColorBeigeSecundario)
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp, bottom = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = ColorGuindaPrincipal)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text("Mis Logros", color = ColorGuindaPrincipal,
                    fontSize = 24.sp, fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Box(modifier = Modifier.size(48.dp))
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp)).background(Color.White),
            horizontalArrangement = Arrangement.Center
        ) {
            val modifierResumen = Modifier.weight(1f)
                .background(if (tabSeleccionada == 0) ColorGuindaPrincipal else Color.White)
                .clickable { tabSeleccionada = 0 }
                .padding(vertical = 10.dp)
            
            val modifierHistorial = Modifier.weight(1f)
                .background(if (tabSeleccionada == 1) ColorGuindaPrincipal else Color.White)
                .clickable { onVerHistorial() }.padding(vertical = 10.dp)

            Box(modifier = modifierResumen, contentAlignment = Alignment.Center) {
                Text("Resumen", color = if (tabSeleccionada == 0) Color.White else Color.Gray, fontWeight = FontWeight.Bold)
            }
            Box(modifier = modifierHistorial, contentAlignment = Alignment.Center) {
                Text("Historial", color = if (tabSeleccionada == 1) Color.White else Color.Gray, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Puntaje promedio general", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ColorNegro)
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("$puntajePromedio%", fontSize = 48.sp, fontWeight = FontWeight.Black, color = ColorVerdePrincipal)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Actividades realizadas", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ColorNegro,
                    modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(20.dp))
                
                ItemProgresoActividad("Conteo", progresoConteo, Icons.Default.ExposurePlus1,
                    ColorVerdePrincipal)
                Spacer(modifier = Modifier.height(12.dp))
                ItemProgresoActividad("Comparación", progresoComparacion, Icons.Default.Scale,
                    Color(0xFFFFC107))
                Spacer(modifier = Modifier.height(12.dp))
                ItemProgresoActividad("Sumas Básicas", progresoSumas, Icons.Default.AddCircle,
                    ColorCelesteIntenso)
                Spacer(modifier = Modifier.height(12.dp))
                ItemProgresoActividad("Restas", progresoRestas, Icons.Default.RemoveCircle,
                    Color(0xFFE91E63))
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(20.dp))
    }
}

private fun calcularProgreso(logros: List<Logro>, actividad: String): Float {
    val filtrados = logros.filter { it.actividad == actividad }
    if (filtrados.isEmpty()) return 0f
    return (filtrados.sumOf { it.puntaje }.toFloat() / (filtrados.size * 10))
}

@Composable
fun ItemProgresoActividad(titulo: String, progreso: Float, icono: ImageVector, colorBarra: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(titulo, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
        
        LinearProgressIndicator(
            progress = { progreso },
            modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(5.dp)),
            color = colorBarra,
            trackColor = Color(0xFFF6EDE1)
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        Text("${(progreso * 100).toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
