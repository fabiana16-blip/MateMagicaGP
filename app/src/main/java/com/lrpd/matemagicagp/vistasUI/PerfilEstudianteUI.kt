package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lrpd.matemagicagp.accesodatos.ManejadorRT
import com.lrpd.matemagicagp.estilos.*
import com.lrpd.matemagicagp.modelo.Logro
@Composable
fun PerfilEstudianteUI(usuarioId: String, onBack: () -> Unit
) {
    var nombreEstudiante by remember { mutableStateOf("Cargando...") }
    var seccionEstudiante by remember { mutableStateOf("") }
    var estaCargando by remember { mutableStateOf(true) }
    var logros by remember { mutableStateOf<List<Logro>>(emptyList()) }
    val inicial = nombreEstudiante.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "E"

    LaunchedEffect(usuarioId) {
        estaCargando = true
        ManejadorRT.validarUsuario(usuarioId) { usuario, _ ->
            if (usuario != null) {
                nombreEstudiante = "${usuario.nombre} ${usuario.apellido}"
                
                if (usuario.idDocente.isNotBlank()) {
                    ManejadorRT.validarUsuario(usuario.idDocente) { docente, _ ->
                        if (docente != null && docente.seccion.isNotBlank()) {
                            seccionEstudiante = docente.seccion
                        } else {
                            seccionEstudiante = usuario.seccion.ifBlank { "1ro A" }
                        }
                        estaCargando = false
                    }
                } else {
                    seccionEstudiante = usuario.seccion.ifBlank { "1ro A" }
                    estaCargando = false
                }
            } else {
                estaCargando = false
            }
        }
        ManejadorRT.obtenerLogrosEstudiante(usuarioId) { lista ->
            logros = lista
        }
    }

    val totalEstrellas = logros.sumOf { it.estrellas }
    val progresoGeneral = if (logros.isEmpty()) 0f else (logros.sumOf { it.puntaje }.toFloat() / (logros.size * 10))

    val letraSeccion = remember(seccionEstudiante, estaCargando) {
        if (estaCargando && seccionEstudiante.isEmpty()) "..."
        else if (seccionEstudiante.isNotEmpty()) {
            seccionEstudiante.trim().takeLast(1).uppercase()
        } else {
            "A"
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(ColorBeigeSecundario)) {
        Box(modifier = Modifier.fillMaxWidth().height(140.dp)
                .clip(FormaCurvaSuperior).background(ColorGuindaPrincipal)
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 40.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = ColorBlanco)
                }
                Text("Mi Perfil", color = ColorBlanco, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = ColorBlanco)
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Box(modifier = Modifier.size(120.dp).clip(CircleShape).background(ColorRosadoClaro)
                    .border(2.dp, ColorGuindaPrincipal.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = inicial, fontSize = 60.sp, fontWeight = FontWeight.Black, color = ColorGuindaPrincipal)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = nombreEstudiante, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = ColorNegro)
            
            Text(text = "1° Primaria - Sección $letraSeccion", fontSize = 16.sp, color = Color.Gray)
            Text(text = "I.E.P. Gregoria Porras", fontSize = 14.sp, color = ColorGuindaPrincipal, fontWeight = FontWeight.Medium)

            Spacer(modifier = Modifier.height(32.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CardEstadistica("Nivel", "1° Primaria", Modifier.weight(1f))
                CardEstadistica("Sección", letraSeccion, Modifier.weight(1f))
                CardEstadistica("Estrellas", totalEstrellas.toString(), Modifier.weight(1f), icon = true)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ColorBlanco),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mi Progreso General", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ColorNegro)
                        Text("${(progresoGeneral * 100).toInt()}%", fontSize = 24.sp, fontWeight = FontWeight.Black, color = ColorNegro)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { progresoGeneral },
                        modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(10.dp)),
                        color = ColorVerdePrincipal,
                        trackColor = Color.LightGray.copy(alpha = 0.3f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = when {
                            progresoGeneral >= 0.8f -> "¡Eres un experto!"
                            progresoGeneral >= 0.5f -> "¡Vas muy bien!"
                            else -> "¡Sigue practicando!"
                        },
                        fontSize = 14.sp, color = Color.Gray, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        }
    }
}

@Composable
fun CardEstadistica(titulo: String, valor: String, modifier: Modifier = Modifier, icon: Boolean = false) {
    Card(modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ColorBlanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(titulo, fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = ColorAmarilloOscuro,
                        modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(valor, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ColorNegro)
            }
        }
    }
}
