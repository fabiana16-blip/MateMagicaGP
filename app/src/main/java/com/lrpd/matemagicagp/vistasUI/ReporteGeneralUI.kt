package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.*
import com.lrpd.matemagicagp.modelo.Usuario
import com.lrpd.matemagicagp.accesodatos.AppDatabase
import com.lrpd.matemagicagp.accesodatos.ManejadorRT
import com.lrpd.matemagicagp.estilos.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReporteGeneralUI(usuarioId: String, onBack: () -> Unit
) {
    var listaRanking by remember { mutableStateOf(emptyList<Triple<Usuario, Int, Int>>()) }
    var promedioAula by remember { mutableIntStateOf(0) }
    var estaCargando by remember { mutableStateOf(true) }
    var seccionAula by remember { mutableStateOf("") }
    val context = LocalContext.current

    LaunchedEffect(usuarioId) {
        val db = AppDatabase.getDatabase(context)
        val docenteLocal = withContext(Dispatchers.IO) {
            db.docenteDao().obtenerDocentePorDni(usuarioId)
        }
        
        if (docenteLocal != null) {
            seccionAula = docenteLocal.seccion
        }

        ManejadorRT.obtenerMisEstudiantes(usuarioId) { estudiantes ->
            ManejadorRT.obtenerTodosLosLogros { todosLosLogros ->
                val ranking = mutableListOf<Triple<Usuario, Int, Int>>()
                var sumaTotales = 0
                var contadorEstudiantesConLogros = 0
                val actividadesPermitidas = listOf("Conteo", "Comparación", "Sumas Básicas", "Restas")

                estudiantes.forEach { est ->
                    val logrosEst = todosLosLogros.filter { 
                        it.idEstudiante == est.usuario && it.actividad in actividadesPermitidas 
                    }
                    if (logrosEst.isNotEmpty()) {
                        val promedio = logrosEst.sumOf { it.puntaje * 100 / it.maxPuntaje } / logrosEst.size
                        ranking.add(Triple(est, promedio, logrosEst.size))
                        sumaTotales += promedio
                        contadorEstudiantesConLogros++
                    } else {
                        ranking.add(Triple(est, 0, 0))
                    }
                }
                promedioAula = if (contadorEstudiantesConLogros > 0) sumaTotales / contadorEstudiantesConLogros else 0
                listaRanking = ranking.sortedByDescending { it.second }
                estaCargando = false
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Reporte General del Aula", color = ColorBlanco, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        val letraSeccion = if (seccionAula.isNotEmpty()) {
                            seccionAula.trim().takeLast(1).uppercase()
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
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = ColorGuindaPrincipal)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().background(ColorGrisBeige)
                .padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ColorBlanco),
                border = androidx.compose.foundation.BorderStroke(1.dp, ColorAmarilloOscuro.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Promedio del aula", fontSize = 18.sp,
                        fontWeight = FontWeight.Bold, color = ColorNegro
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        Text("$promedioAula%", fontSize = 48.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ColorGuindaPrincipal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ColorBlanco),
                border = androidx.compose.foundation.BorderStroke(1.dp, ColorAmarilloOscuro.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Ranking de estudiantes", fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorGuindaPrincipal
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (estaCargando) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = ColorGuindaPrincipal)
                        }
                    } else if (listaRanking.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No hay datos suficientes aún", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            itemsIndexed(listaRanking) { index, (estudiante, promedio, cant) ->
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "${index + 1}°", fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold, modifier = Modifier.width(32.dp),
                                        color = if (index < 3) ColorGuindaPrincipal else Color.Gray
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${estudiante.nombre} ${estudiante.apellido}",
                                            fontSize = 15.sp, fontWeight = FontWeight.Medium
                                        )
                                        Text("$cant actividades", fontSize = 12.sp, color = Color.Gray
                                        )
                                    }
                                    Text("$promedio%", fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = when {
                                            promedio == 0 -> Color.Gray
                                            promedio < 50 -> Color.Red
                                            promedio < 70 -> Color(0xFFFFB300)
                                            else -> ColorVerdePrincipal
                                        }
                                    )
                                }
                                if (index < listaRanking.size - 1) {
                                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f)) }
                            }
                        }
                    }
                }
            }

        }
    }
}
