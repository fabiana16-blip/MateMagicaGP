package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lrpd.matemagicagp.estilos.*
import kotlin.random.Random

@Composable
fun JuegoRestasUI(usuarioId: String, onBack: () -> Unit, onFinalizar: (Int) -> Unit
) {
    var puntaje by remember { mutableIntStateOf(0) }
    var nivelActual by remember { mutableIntStateOf(1) }
    val maxNiveles = 10
    
    var num1 by remember { mutableIntStateOf(Random.nextInt(5, 11)) }
    var num2 by remember { mutableIntStateOf(Random.nextInt(1, num1)) }
    
    val elementos = listOf(Pair("🐟", "peces"), Pair("⭐", "estrellas"),
        Pair("🍪", "galletas"), Pair("🦋", "mariposas"), Pair("🧁", "cupcakes"),
        Pair("🐥", "pollitos")
    )
    var elementoActual by remember { mutableStateOf(elementos.random()) }
    
    var opciones by remember { mutableStateOf(generarOpcionesRestas(num1 - num2)) }
    var juegoFinalizado by remember { mutableStateOf(false) }
    var respuestaSeleccionada by remember { mutableStateOf<Int?>(null) }
    var mostrarFeedback by remember { mutableStateOf(false) }
    var mostrarDialogoSalida by remember { mutableStateOf(false) }

    if (mostrarDialogoSalida) {
        AlertDialog(onDismissRequest = { mostrarDialogoSalida = false },
            title = { Text("¿Abandonar el proceso?", fontWeight = FontWeight.Bold) },
            text = { Text("Si sales ahora, perderás tu progreso en este juego.") },
            confirmButton = {
                Button(onClick = { onBack() },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorGuindaPrincipal)
                ) {
                    Text("Salir", color = ColorBlanco)
                }
            },
            dismissButton = { TextButton(onClick = { mostrarDialogoSalida = false }) {
                    Text("Continuar", color = ColorVerdePrincipal)
                }
            },
            containerColor = ColorBlanco,
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (juegoFinalizado) {
        PantallaResultado(puntaje = puntaje, maxPuntaje = maxNiveles,
            onReiniciar = {
                puntaje = 0
                nivelActual = 1
                juegoFinalizado = false
                num1 = Random.nextInt(5, 11)
                num2 = Random.nextInt(1, num1)
                elementoActual = elementos.random()
                opciones = generarOpcionesRestas(num1 - num2)
                respuestaSeleccionada = null
                mostrarFeedback = false
            },
            onSalir = { onFinalizar(puntaje) }
        )
    } else {
        Column(modifier = Modifier.fillMaxSize()
                .background(ColorBeigeSecundario)
                .statusBarsPadding()
        ) {
            Box(modifier = Modifier.fillMaxWidth()
                    .height(100.dp).clip(FormaCurvaSuperior)
                    .background(Color(0xFFE91E63))
            ) {
                Row(modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { mostrarDialogoSalida = true }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = ColorBlanco)
                    }
                    Text("¡A quitar!", color = ColorBlanco,
                        fontSize = 24.sp, fontWeight = FontWeight.ExtraBold
                    )
                    Text("$nivelActual / $maxNiveles",
                        color = ColorBlanco,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(modifier = Modifier.fillMaxWidth().padding(8.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = ColorBlanco),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(num1.toString(), fontSize = 50.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5C6BC0))
                            Text(" - ", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE91E63))
                            Text(num2.toString(), fontSize = 50.sp, fontWeight = FontWeight.Bold, color = Color(0xFF66BB6A))
                            Text(" = ?", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF5350))
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        FlowRow(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            maxItemsInEachRow = 5
                        ) {
                            repeat(num1) { index ->
                                val estaQuitado = index >= (num1 - num2)
                                Box(modifier = Modifier.padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(elementoActual.first, fontSize = 35.sp,
                                        modifier = Modifier.alpha(if (estaQuitado) 0.3f else 1f)
                                    )
                                    if (estaQuitado) {
                                        Text("❌", fontSize = 24.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("¿Cuántos ${elementoActual.second} quedan?", fontSize = 18.sp, fontWeight = FontWeight.Medium,
                    color = Color.DarkGray, modifier = Modifier.padding(vertical = 8.dp)
                )

                Column(modifier = Modifier.weight(0.8f), verticalArrangement = Arrangement.Center
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        opciones.forEach { opcion ->
                            val isCorrect = opcion == (num1 - num2)
                            val isSelected = respuestaSeleccionada == opcion
                            
                            Button(onClick = {
                                    if (respuestaSeleccionada == null) {
                                        respuestaSeleccionada = opcion
                                        if (isCorrect) puntaje++
                                        mostrarFeedback = true
                                    }
                                },
                                modifier = Modifier.size(95.dp).padding(4.dp), shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) {
                                        if (isCorrect) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)
                                    } else ColorBlanco,
                                    contentColor = ColorNegro
                                ),
                                border = if (isSelected) {
                                    androidx.compose.foundation.BorderStroke(2.dp, if (isCorrect) Color.Green else Color.Red)
                                } else null,
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                            ) {
                                Text(opcion.toString(), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Start,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🧠", fontSize = 60.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Card(shape = RoundedCornerShape(topStart = 0.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                            colors = CardDefaults.cardColors(containerColor = ColorBlanco),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(modifier = Modifier.padding(16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(text = if (!mostrarFeedback) "¡Piensa bien!"
                                           else if (respuestaSeleccionada == (num1 - num2)) "¡Muy bien! 🤩" 
                                           else "¡Ánimo! Eran ${num1 - num2}",
                                    fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE91E63)
                                )
                            }
                        }
                    }

                    if (mostrarFeedback) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                                if (nivelActual < maxNiveles) {
                                    val nuevoMax = if (nivelActual >= 5) 21 else 11
                                    num1 = Random.nextInt(5, nuevoMax)
                                    num2 = Random.nextInt(1, num1)
                                    elementoActual = elementos.random()
                                    opciones = generarOpcionesRestas(num1 - num2)
                                    nivelActual++
                                    respuestaSeleccionada = null
                                    mostrarFeedback = false
                                } else {
                                    juegoFinalizado = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
                        ) {
                            Text("Siguiente", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = ColorBlanco)
                        }
                    }
                }
            }
        }
    }
}

private fun generarOpcionesRestas(correcto: Int): List<Int> {
    val opciones = mutableSetOf(correcto)
    while (opciones.size < 3) {
        val offset = Random.nextInt(-3, 4)
        val posible = correcto + offset
        if (posible >= 0 && posible != correcto) {
            opciones.add(posible)
        }
    }
    return opciones.toList().shuffled()
}
