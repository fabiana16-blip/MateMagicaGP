package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import kotlin.random.Random

@Composable
fun JuegoComparacionUI(usuarioId: String, onBack: () -> Unit, onFinalizar: (Int) -> Unit
) {
    var puntaje by remember { mutableIntStateOf(0) }
    var nivelActual by remember { mutableIntStateOf(1) }
    val maxNiveles = 10
    var num1 by remember { mutableIntStateOf(0) }
    var num2 by remember { mutableIntStateOf(0) }
    var num3 by remember { mutableIntStateOf(0) }
    var tipoPregunta by remember { mutableStateOf(if (Random.nextBoolean()) "MAYOR" else "MENOR") }
    
    val elementos = listOf("🦉", "🦁", "🦒", "🦊", "🐘", "🦓")
    var elementoActual by remember { mutableStateOf(elementos.random()) }
    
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
                Button(
                    onClick = { onBack() },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorGuindaPrincipal)
                ) {
                    Text("Salir", color = ColorBlanco)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoSalida = false }) {
                    Text("Continuar", color = ColorVerdePrincipal)
                }
            },
            containerColor = ColorBlanco,
            shape = RoundedCornerShape(16.dp)
        )
    }

    LaunchedEffect(Unit) {
        val numeros = mutableSetOf<Int>()
        while (numeros.size < 3) {
            numeros.add(Random.nextInt(1, 21))
        }
        val lista = numeros.toList()
        num1 = lista[0]
        num2 = lista[1]
        num3 = lista[2]
    }

    if (juegoFinalizado) {
        PantallaResultado(
            puntaje = puntaje,
            maxPuntaje = maxNiveles,
            onReiniciar = {
                val numeros = mutableSetOf<Int>()
                while (numeros.size < 3) {
                    numeros.add(Random.nextInt(1, 21))
                }
                val lista = numeros.toList()
                num1 = lista[0]
                num2 = lista[1]
                num3 = lista[2]
                puntaje = 0
                nivelActual = 1
                juegoFinalizado = false
                elementoActual = elementos.random()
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
                    .background(ColorAmarilloOscuro)
            ) {
                Row(modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { mostrarDialogoSalida = true }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = ColorBlanco)
                    }
                    Text("¿Cuál es el ${tipoPregunta.lowercase()}?",
                        color = ColorBlanco, fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("$nivelActual / $maxNiveles",
                        color = ColorBlanco, fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(modifier = Modifier.fillMaxWidth().weight(1f).padding(8.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = ColorBlanco),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val listaNumeros = listOf(num1, num2, num3)
                        val correcto = if (tipoPregunta == "MAYOR") listaNumeros.maxOrNull() else listaNumeros.minOrNull()

                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listaNumeros.forEach { numero ->
                                BoxNumero(
                                    numero = numero,
                                    elemento = elementoActual,
                                    isSelected = respuestaSeleccionada == numero,
                                    isCorrect = numero == correcto,
                                    mostrarFeedback = mostrarFeedback,
                                    onClick = {
                                        if (!mostrarFeedback) {
                                            respuestaSeleccionada = numero
                                            if (numero == correcto) puntaje++
                                            mostrarFeedback = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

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
                                val listaNumeros = listOf(num1, num2, num3)
                                val correcto = if (tipoPregunta == "MAYOR") listaNumeros.maxOrNull() else listaNumeros.minOrNull()
                                
                                Text(text = if (!mostrarFeedback) "¡Elige el correcto!"
                                           else if (respuestaSeleccionada == correcto) "¡Muy bien! 🏆" 
                                           else "¡Tú puedes lograrlo!",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorAmarilloOscuro
                                )
                            }
                        }
                    }

                    if (mostrarFeedback) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = {
                                if (nivelActual < maxNiveles) {
                                    val numeros = mutableSetOf<Int>()
                                    while (numeros.size < 3) {
                                        numeros.add(Random.nextInt(1, 21))
                                    }
                                    val lista = numeros.toList()
                                    num1 = lista[0]
                                    num2 = lista[1]
                                    num3 = lista[2]
                                    
                                    elementoActual = elementos.random()
                                    tipoPregunta = if (Random.nextBoolean()) "MAYOR" else "MENOR"
                                    nivelActual++
                                    respuestaSeleccionada = null
                                    mostrarFeedback = false
                                } else {
                                    juegoFinalizado = true
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ColorAmarilloOscuro)
                        ) {
                            Text("Siguiente", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = ColorBlanco)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BoxNumero(numero: Int, elemento: String, isSelected: Boolean,
    isCorrect: Boolean, mostrarFeedback: Boolean, onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(4.dp)
    ) {
        Card(modifier = Modifier.size(100.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (mostrarFeedback && isSelected) {
                    if (isCorrect) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)
                } else if (mostrarFeedback && isCorrect) {
                    Color(0xFFE8F5E9)
                } else ColorBeigeSecundario
            ),
            border = if (mostrarFeedback && isCorrect) {
                androidx.compose.foundation.BorderStroke(2.dp, Color.Green)
            } else null
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = numero.toString(), fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = ColorAmarilloOscuro)
                    Text(text = elemento, fontSize = 20.sp)
                }
            }
        }
    }
}
