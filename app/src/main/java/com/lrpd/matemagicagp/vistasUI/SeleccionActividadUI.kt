package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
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

@Composable
fun SeleccionActividadUI(usuarioId: String, onBack: () -> Unit,
    onSeleccionarActividad: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(ColorBeigeSecundario)
            .statusBarsPadding()
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(140.dp)
                .clip(FormaCurvaSuperior)
                .background(ColorGuindaPrincipal)
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = ColorBlanco)
                }
                Text("¿Qué practicamos hoy?", color = ColorBlanco,
                    fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        Column(modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Selecciona un tema:", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ColorNegro
            )

            CardActividad(titulo = "Conteo", descripcion = "Cuenta y aprende",
                icono = Icons.Default.ExposurePlus1, color = ColorVerdePrincipal,
                onClick = { onSeleccionarActividad("conteo") }
            )

            CardActividad(titulo = "Comparación", descripcion = "¿Cuál es mayor o menor?",
                icono = Icons.Default.Scale, color = ColorAmarilloOscuro, onClick = { onSeleccionarActividad("comparacion") }
            )

            CardActividad(titulo = "Sumas Básicas", descripcion = "¡A sumar!", icono = Icons.Default.AddCircle,
                color = ColorCelesteIntenso,
                onClick = { onSeleccionarActividad("sumas_basicas") }
            )

            CardActividad(titulo = "Restas", descripcion = "¡A quitar!", icono = Icons.Default.RemoveCircle,
                color = Color(0xFFE91E63), onClick = { onSeleccionarActividad("restas") }
            )
        }
    }
}

@Composable
fun CardActividad(titulo: String, descripcion: String, icono: ImageVector,
    color: Color, onClick: () -> Unit
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().height(100.dp), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ColorBlanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(modifier = Modifier.size(60.dp), shape = RoundedCornerShape(12.dp), color = color.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icono, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ColorNegro)
                Text(text = descripcion, fontSize = 13.sp, color = Color.Gray)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
        }
    }
}
