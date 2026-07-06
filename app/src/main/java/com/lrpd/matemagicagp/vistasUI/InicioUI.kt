package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.lrpd.matemagicagp.utilidad.PreferenciasUsuario
import com.lrpd.matemagicagp.R
import com.lrpd.matemagicagp.accesodatos.AppDatabase
import com.lrpd.matemagicagp.accesodatos.ManejadorRT
import com.lrpd.matemagicagp.estilos.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioUI(onDocenteLogin: (String) -> Unit, onEstudianteLogin: () -> Unit, onRegistrarDocente: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { PreferenciasUsuario(context) }
    var mostrarDialogo by remember { mutableStateOf(false) }
    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }

    Box(modifier = estiloPrincipal) {
        DecoracionesFondo()

        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.fillMaxWidth()
                .height(60.dp).background(ColorGuindaPrincipal).statusBarsPadding()
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).padding(horizontal = 24.dp), verticalArrangement = Arrangement.Center
            ) {
                Text(text = "MateMágica G.P.", fontSize = 42.sp, fontWeight = FontWeight.ExtraBold,
                    color = ColorGuindaPrincipal, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 32.dp)
                )

                Image(painter = painterResource(id = R.drawable.logo), contentDescription = "Logo IEP Gregoria Porras",
                    modifier = Modifier.size(280.dp).padding(bottom = 40.dp)
                )

                Button(onClick = { mostrarDialogo = true }, colors = ButtonDefaults.buttonColors(containerColor = ColorGuindaPrincipal),
                    shape = RoundedCornerShape(12.dp), modifier = estiloBotonPrincipal.height(55.dp)
                ) {
                    Text(text = "Ingresar", color = ColorBlanco, fontSize = 20.sp, fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = onRegistrarDocente, colors = ButtonDefaults.buttonColors(
                        containerColor = ColorNaranjaClaro, contentColor = ColorGuindaPrincipal
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, ColorGuindaPrincipal),
                    shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth(0.65f)
                        .height(64.dp).padding(vertical = 4.dp)
                ) {
                    Text(text = "Registrarme\ncomo docente", color = ColorGuindaPrincipal,
                        fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        lineHeight = 16.sp, textAlign = TextAlign.Center
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.BottomCenter
            ) {
                Box(modifier = Modifier.fillMaxSize().clip(FormaOndasSuaves).background(ColorGuindaPrincipal)
                )
            }
        }

        if (mostrarDialogo) {
            var mensajeError by remember { mutableStateOf("") }
            var estaCargando by remember { mutableStateOf(false) }
            var mostrarContrasenia by remember { mutableStateOf(false) }

            AlertDialog(onDismissRequest = {
                if (!estaCargando) mostrarDialogo = false
            },
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
                modifier = Modifier.padding(horizontal = 28.dp).border(1.5.dp, Color(0xFFC49A6C),
                        RoundedCornerShape(16.dp)), containerColor = Color(0xFFF7F2E9),
                shape = RoundedCornerShape(16.dp), confirmButton = {},
                text = { Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Iniciar Sesión", fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold, color = ColorGuindaPrincipal,
                            modifier = Modifier.padding(bottom = 24.dp)
                        )

                        OutlinedTextField(value = usuario, onValueChange = {
                            usuario = it
                            mensajeError = "" },
                            label = { Text("Usuario", color = Color.Black, fontWeight = FontWeight.Medium) },
                            placeholder = { Text("Ejemplo: nombre.apellido", fontSize = 12.sp) },
                            singleLine = true, enabled = !estaCargando,
                            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White, focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        )
                        OutlinedTextField(value = contrasena, onValueChange = {
                            contrasena = it
                            mensajeError = ""
                        },
                            label = { Text("Contraseña", color = Color.Black, fontWeight = FontWeight.Medium) },
                            placeholder = { Text("Ejemplo: GPDNI", fontSize = 12.sp) },
                            singleLine = true,
                            enabled = !estaCargando,
                            visualTransformation = if (mostrarContrasenia) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                val imagen = if (mostrarContrasenia) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                                IconButton(onClick = { mostrarContrasenia = !mostrarContrasenia }) {
                                    Icon(imageVector = imagen, contentDescription = null, tint = ColorGuindaPrincipal)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White, focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )

                        if (mensajeError.isNotEmpty()) {
                            Text(text = mensajeError, color = Color.Red, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 10.dp)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        if (estaCargando) {
                            CircularProgressIndicator(color = ColorGuindaPrincipal,
                                modifier = Modifier.size(32.dp).padding(bottom = 16.dp)
                            )
                        } else {
                            Button(onClick = {
                                val userInput = usuario.trim().lowercase()
                                val passInput = contrasena.trim()

                                if (userInput.isEmpty() || passInput.isEmpty()) {
                                    mensajeError = "Por favor, completar todos los cuadros."
                                    return@Button
                                }

                                estaCargando = true
                                
                                scope.launch {
                                    estaCargando = true
                                    val db = AppDatabase.getDatabase(context)
                                    
                                    val docenteExiste = withContext(Dispatchers.IO) {
                                        db.docenteDao().buscarPorUsuarioODni(userInput)
                                    }

                                    if (docenteExiste != null) {
                                        val passNormalizada = if (passInput.lowercase().startsWith("gp")) {
                                            "GP" + passInput.substring(2)
                                        } else {
                                            passInput
                                        }

                                        if (docenteExiste.contrasenia == passInput || docenteExiste.contrasenia == passNormalizada) {
                                            estaCargando = false
                                            mostrarDialogo = false
                                            prefs.guardarSesion(docenteExiste.dni, "docente")
                                            onDocenteLogin(docenteExiste.dni)
                                        } else {
                                            estaCargando = false
                                            mensajeError = "Contraseña incorrecta."
                                            contrasena = ""
                                        }
                                    } else {
                                        ManejadorRT.validarUsuario(userInput) { userDb, errorStr ->
                                            estaCargando = false
                                            if (userDb != null) {
                                                if (userDb.contrasenia == passInput) {
                                                    mostrarDialogo = false
                                                    prefs.guardarSesion(userDb.usuario, "estudiante")
                                                    onEstudianteLogin()
                                                } else {
                                                    mensajeError = "Contraseña incorrecta."
                                                    contrasena = ""
                                                }
                                            } else {
                                                mensajeError = errorStr ?: "Usuario no encontrado."
                                            }
                                        }
                                    }
                                }
                            },
                                colors = ButtonDefaults.buttonColors(containerColor = ColorGuindaPrincipal),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(0.7f).height(48.dp)
                            ) {
                                Text(text = "Ingresar", color = ColorBlanco, fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        TextButton(onClick = { mostrarDialogo = false },
                            enabled = !estaCargando
                        ) {
                            Text(text = "Cancelar",
                                color = if (estaCargando) Color.Gray else ColorGuindaPrincipal,
                                fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun DecoracionesFondo() {
    Box(modifier = Modifier.fillMaxSize()) {
        Estrellita(ColorNaranjaClaro, 34.dp, Modifier.offset(x = 45.dp, y = 100.dp))
        Estrellita(ColorCelesteClaro, 34.dp, Modifier.offset(x = 220.dp, y = 90.dp))
        Puntito(ColorVerdePrincipal, 10.dp, Modifier.offset(x = 310.dp, y = 130.dp))
        Puntito(ColorVerdePrincipal, 10.dp, Modifier.offset(x = 35.dp, y = 230.dp))

        Puntito(ColorCelesteClaro, 9.dp, Modifier.offset(x = 80.dp, y = 380.dp))
        Puntito(ColorNaranjaClaro, 9.dp, Modifier.offset(x = 40.dp, y = 470.dp))
        Estrellita(ColorCelesteClaro, 32.dp, Modifier.offset(x = 60.dp, y = 540.dp))

        Estrellita(ColorCelesteClaro, 36.dp, Modifier.offset(x = 330.dp, y = 350.dp))
        Puntito(ColorNaranjaClaro, 9.dp, Modifier.offset(x = 320.dp, y = 460.dp))
        Puntito(ColorVerdePrincipal, 10.dp, Modifier.offset(x = 315.dp, y = 520.dp))

        Puntito(ColorVerdePrincipal, 11.dp, Modifier.offset(x = 90.dp, y = 650.dp))
        Estrellita(ColorNaranjaClaro, 32.dp, Modifier.offset(x = 310.dp, y = 660.dp))
        Estrellita(ColorNaranjaClaro, 30.dp, Modifier.offset(x = 65.dp, y = 720.dp))
    }
}
