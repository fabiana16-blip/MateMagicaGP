package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lrpd.matemagicagp.estilos.*
import com.lrpd.matemagicagp.accesodatos.ManejadorRT
import com.lrpd.matemagicagp.modelo.Logro
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialLogrosUI(usuarioId: String, onBack: () -> Unit
) {
    var historial by remember { mutableStateOf<List<Logro>>(emptyList()) }

    LaunchedEffect(usuarioId) {
        ManejadorRT.obtenerLogrosEstudiante(usuarioId) { lista ->
            historial = lista.sortedByDescending { it.fecha }
        }
    }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Historial de Logros", color = ColorBlanco,
                    fontSize = 20.sp, fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = { IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = ColorBlanco)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ColorGuindaPrincipal,
                    titleContentColor = ColorBlanco, navigationIconContentColor = ColorBlanco
                )
            )
        },
        bottomBar = {
            Box(modifier = Modifier.fillMaxWidth().height(80.dp).clip(FormaOndasSuaves)
                    .background(ColorGuindaPrincipal), contentAlignment = Alignment.Center
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp), horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = ColorAmarilloOscuro,
                        modifier = Modifier.size(20.dp))
                    Icon(Icons.Default.Star, contentDescription = null, tint = ColorAmarilloOscuro,
                        modifier = Modifier.size(24.dp))
                    Icon(Icons.Default.Star, contentDescription = null, tint = ColorAmarilloOscuro,
                        modifier = Modifier.size(20.dp))
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().background(ColorBeigeSecundario).padding(padding)
        ) {
            if (historial.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color.LightGray,
                            modifier = Modifier.size(100.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Aún no tienes actividades realizadas", color = Color.Gray)
                        Text("¡Empieza a practicar para ver tus logros!", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(historial) { item -> ItemHistorial(item)
                    }
                }
            }
        }
    }
}

@Composable
fun ItemHistorial(logro: Logro) {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val fechaStr = sdf.format(Date(logro.fecha))
    val porcentaje = (logro.puntaje * 100 / logro.maxPuntaje)

    Card(modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ColorBlanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(modifier = Modifier.size(50.dp), shape = RoundedCornerShape(12.dp),
                color = when {porcentaje >= 80 -> ColorVerdePrincipal.copy(alpha = 0.1f)
                    porcentaje >= 50 -> ColorAmarilloOscuro.copy(alpha = 0.1f)
                    else -> ColorGuindaPrincipal.copy(alpha = 0.1f)
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.EmojiEvents,
                        contentDescription = null, tint = when {
                            porcentaje >= 80 -> ColorVerdePrincipal
                            porcentaje >= 50 -> ColorAmarilloOscuro
                            else -> ColorGuindaPrincipal
                        }, 
                        modifier = Modifier.size(30.dp))
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(fechaStr, fontSize = 12.sp, color = Color.Gray)
                Text(logro.actividad, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ColorNegro)
                Row { repeat(logro.estrellas) {
                        Icon(Icons.Default.Star, contentDescription = null,
                            tint = ColorAmarilloOscuro, modifier = Modifier.size(16.dp))
                    }
                }
            }
            
            Text("$porcentaje%", fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = when {
                    porcentaje >= 80 -> ColorVerdePrincipal
                    porcentaje >= 50 -> ColorAmarilloOscuro
                    else -> ColorGuindaPrincipal }
            )
        }
    }
}
