package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun JuegoConteoUI(usuarioId: String, onBack: () -> Unit, onFinalizar: (Int) -> Unit
) {
    var puntaje by remember { mutableIntStateOf(0) }
    var nivelActual by remember { mutableIntStateOf(1) }
    val maxNiveles = 10
    var numeroAContar by remember { mutableIntStateOf(Random.nextInt(1, 11)) }
    
    val elementos = listOf(
        Pair("🍎", "manzanas"),
        Pair("🍦", "helados"),
        Pair("🌈", "arcoíris"),
        Pair("🐶", "perritos"),
        Pair("🍔", "hamburguesas"),
        Pair("🎁", "regalos")
    )
    var elementoActual by remember { mutableStateOf(elementos.random()) }
    
    var opciones by remember { mutableStateOf(generarOpciones(numeroAContar)) }
    var juegoFinalizado by remember { mutableStateOf(false) }
    var respuestaSeleccionada by remember { mutableStateOf<Int?>(null) }
    var mostrarFeedback by remember { mutableStateOf(false) }
    var mostrarDialogoSalida by remember { mutableStateOf(false) }

    if (mostrarDialogoSalida) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoSalida = false },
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
                numeroAContar = Random.nextInt(1, 11)
                elementoActual = elementos.random()
                opciones = generarOpciones(numeroAContar)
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
            Box(modifier = Modifier.fillMaxWidth().height(100.dp)
                    .clip(FormaCurvaSuperior)
                    .background(ColorVerdePrincipal)
            ) {
                Row(modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { mostrarDialogoSalida = true }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = ColorBlanco)
                    }
                    Text("Cuenta y aprende",
                        color = ColorBlanco, fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("$nivelActual / $maxNiveles",
                        color = ColorBlanco, fontSize = 18.sp,
                        fontWeight = FontWeight.Bold)
                }
            }

            Column(modifier = Modifier.fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(modifier = Modifier.fillMaxWidth().weight(1.2f).padding(8.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = ColorBlanco),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        val tamanoEmoji = when {
                            numeroAContar > 15 -> 30.sp
                            numeroAContar > 10 -> 38.sp
                            else -> 48.sp
                        }
                        val paddingEmoji = when {
                            numeroAContar > 15 -> 2.dp
                            else -> 6.dp
                        }

                        FlowRow(modifier = Modifier.padding(8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalArrangement = Arrangement.Center,
                            maxItemsInEachRow = if (numeroAContar > 10) 5 else 4
                        ) {
                            repeat(numeroAContar) {
                                Text(elementoActual.first,
                                    fontSize = tamanoEmoji,
                                    modifier = Modifier.padding(paddingEmoji)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("¿Cuántos ${elementoActual.second} puedes ver?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.DarkGray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Column(modifier = Modifier.weight(0.8f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        opciones.forEach { opcion ->
                            val isCorrect = opcion == numeroAContar
                            val isSelected = respuestaSeleccionada == opcion
                            
                            Button(onClick = {
                                    if (respuestaSeleccionada == null) {
                                        respuestaSeleccionada = opcion
                                        if (isCorrect) puntaje++
                                        mostrarFeedback = true
                                    }
                                },
                                modifier = Modifier
                                    .size(95.dp)
                                    .padding(4.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) {
                                        if (isCorrect) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)
                                    } else ColorBlanco,
                                    contentColor = ColorNegro
                                ),
                                border = if (isSelected) {
                                    androidx.compose.foundation.BorderStroke(2.dp,
                                        if (isCorrect) Color.Green else Color.Red)
                                } else null,
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                            ) {
                                Text(opcion.toString(), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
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
                                Text(text = if (!mostrarFeedback) "¡Tú puedes contar!"
                                           else if (respuestaSeleccionada == numeroAContar) "¡Genial! 🌈" 
                                           else "¡Sigue practicando! Eran $numeroAContar",
                                    fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                    color = ColorVerdePrincipal
                                )
                            }
                        }
                    }

                    if (mostrarFeedback) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                                if (nivelActual < maxNiveles) {
                                    val nuevoRango = if (nivelActual >= 5) 21 else 11
                                    numeroAContar = Random.nextInt(1, nuevoRango)
                                    elementoActual = elementos.random()
                                    opciones = generarOpciones(numeroAContar)
                                    nivelActual++
                                    respuestaSeleccionada = null
                                    mostrarFeedback = false
                                } else {
                                    juegoFinalizado = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ColorVerdePrincipal)
                        ) {
                            Text("Siguiente", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = ColorBlanco)
                        }
                    }
                }
            }
        }
    }
}

private fun generarOpciones(correcto: Int): List<Int> {
    val opciones = mutableSetOf(correcto)
    while (opciones.size < 3) {
        val offset = Random.nextInt(-3, 4)
        val posible = correcto + offset
        if (posible > 0 && posible != correcto) {
            opciones.add(posible)
        }
    }
    return opciones.toList().shuffled()
}

@Composable
fun PantallaResultado(puntaje: Int, maxPuntaje: Int,
    onReiniciar: () -> Unit, onSalir: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(ColorBeigeSecundario),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("¡Juego Terminado!", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = ColorGuindaPrincipal)
        Spacer(modifier = Modifier.height(24.dp))
        
        Box(modifier = Modifier.size(200.dp)
                .background(ColorBlanco, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Puntaje", fontSize = 18.sp, color = Color.Gray)
                Text("$puntaje / $maxPuntaje", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = ColorVerdePrincipal)
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Button(onClick = onReiniciar,
            modifier = Modifier.fillMaxWidth(0.7f).height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ColorVerdePrincipal)
        ) {
            Text("Jugar de nuevo", fontSize = 18.sp, color = ColorBlanco)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedButton(onClick = onSalir,
            modifier = Modifier.fillMaxWidth(0.7f).height(56.dp),
            border = androidx.compose.foundation.BorderStroke(2.dp, ColorGuindaPrincipal)
        ) {
            Text("Regresar al menú", fontSize = 18.sp, color = ColorGuindaPrincipal)
        }
    }
}
