package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lrpd.matemagicagp.accesodatos.AppDatabase
import com.lrpd.matemagicagp.accesodatos.ManejadorRT
import com.lrpd.matemagicagp.estilos.*
import com.lrpd.matemagicagp.modelo.Usuario
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarEstudianteUI(usuarioId: String, onBack: () -> Unit, onRegistroExitoso: () -> Unit
) {
    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var dni by remember { mutableStateOf("") }
    var usuarioSugerido by remember { mutableStateOf("") }
    var claveGenerada by remember { mutableStateOf("") }
    
    var seccionDocente by remember { mutableStateOf("1ro A") }
    
    var mostrarClave by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf("") }
    var mostrarExito by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val context = LocalContext.current

    LaunchedEffect(usuarioId) {
        val db = AppDatabase.getDatabase(context)
        val docente = withContext(Dispatchers.IO) {
            db.docenteDao().obtenerDocentePorDni(usuarioId)
        }
        if (docente != null) {
            seccionDocente = docente.seccion
        }
    }

    LaunchedEffect(nombres, apellidos) {
        val n = nombres.trim().split(" ").firstOrNull()?.lowercase() ?: ""
        val a = apellidos.trim().split(" ").firstOrNull()?.lowercase() ?: ""
        usuarioSugerido = if (n.isNotEmpty() && a.isNotEmpty()) "$n.$a" else ""
    }

    LaunchedEffect(dni) {
        claveGenerada = if (dni.isNotEmpty()) "GP$dni" else ""
    }

    Scaffold(containerColor = ColorGrisBeige,
        topBar = { CenterAlignedTopAppBar(
                title = { Text("Registrar Estudiante", color = ColorBlanco, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = ColorBlanco)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = ColorGuindaPrincipal)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ColorRosadoClaro.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ColorGuindaPrincipal.copy(alpha = 0.2f))
            ) {
                Row(modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = ColorGuindaPrincipal)
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    val aulaLetra = if (seccionDocente.isNotEmpty()) {
                        seccionDocente.trim().takeLast(1).uppercase()
                    } else {
                        "..."
                    }
                    Text(text = "I.E. Gregoria Porras - 1° Primaria $aulaLetra",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorGuindaPrincipal
                    )
                }
            }

            BloqueRegistro(titulo = "DATOS DEL ESTUDIANTE") {
                OutlinedTextField(value = nombres,
                    onValueChange = { nombres = it }, label = { Text("Nombres Completos") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black, unfocusedTextColor = Color.Black,
                        focusedLabelColor = ColorGuindaPrincipal, unfocusedLabelColor = Color.Gray
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(value = apellidos, onValueChange = { apellidos = it },
                    label = { Text("Apellidos Completos") }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true, shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black, focusedLabelColor = ColorGuindaPrincipal,
                        unfocusedLabelColor = Color.Gray
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(value = dni,
                    onValueChange = { 
                        if (it.all { char -> char.isDigit() } && it.length <= 8) {
                            dni = it 
                        }
                    },
                    label = { Text("DNI (8 dígitos)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = ColorGuindaPrincipal,
                        unfocusedLabelColor = Color.Gray
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            BloqueRegistro(titulo = "CREAR CUENTA DE ACCESO") {
                OutlinedTextField(value = usuarioSugerido, onValueChange = { },
                    label = { Text("Usuario (Automático)") }, modifier = Modifier.fillMaxWidth(),
                    readOnly = true, singleLine = true,
                    placeholder = { Text("Se generará automáticamente") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.LightGray.copy(alpha = 0.1f),
                        unfocusedContainerColor = Color.LightGray.copy(alpha = 0.1f),
                        focusedTextColor = Color.DarkGray,
                        unfocusedTextColor = Color.DarkGray
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(value = claveGenerada,
                    onValueChange = { },
                    label = { Text("Clave (Automático)") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    singleLine = true,
                    visualTransformation = if (mostrarClave) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { mostrarClave = !mostrarClave }) {
                            Icon(
                                imageVector = if (mostrarClave) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null,
                                tint = Color.DarkGray
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.LightGray.copy(alpha = 0.1f),
                        unfocusedContainerColor = Color.LightGray.copy(alpha = 0.1f),
                        focusedTextColor = Color.DarkGray,
                        unfocusedTextColor = Color.DarkGray
                    )
                )
                Text(text = "Generado: GP + DNI", fontSize = 11.sp, color = Color.Gray,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }

            if (mensajeError.isNotEmpty()) {
                Text(text = mensajeError, color = Color.Red,
                    fontSize = 14.sp, modifier = Modifier.padding(top = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(onClick = {
                    if (nombres.isBlank() || apellidos.isBlank() || dni.isBlank() || usuarioSugerido.isBlank()) {
                        mensajeError = "Por favor completa todos los campos"
                    } else if (dni.length != 8) {
                        mensajeError = "El DNI debe tener exactamente 8 dígitos"
                    } else {
                        guardando = true
                        val nuevoEstudiante = Usuario(nombre = nombres.trim(), apellido = apellidos.trim(),
                            dni = dni.trim(), seccion = seccionDocente, usuario = usuarioSugerido.trim(),
                            contrasenia = claveGenerada, rol = "Estudiante", idDocente = usuarioId
                        )
                        
                        ManejadorRT.registrarUsuario(
                            nuevoEstudiante,
                            onExito = {
                                guardando = false
                                mostrarExito = true
                                scope.launch {
                                    delay(2000)
                                    onRegistroExitoso()
                                }
                            },
                            onFalla = { error ->
                                guardando = false
                                mensajeError = "Error al guardar: $error"
                            }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(55.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ColorGuindaPrincipal),
                shape = RoundedCornerShape(12.dp),
                enabled = !guardando
            ) {
                if (guardando) {
                    CircularProgressIndicator(color = ColorBlanco, modifier = Modifier.size(24.dp))
                } else {
                    Text("Guardar Estudiante", color = ColorBlanco, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    if (mostrarExito) {
        AlertDialog(onDismissRequest = { },
            confirmButton = { },
            title = { Text("¡Registro Exitoso!", color = ColorVerdePrincipal, fontWeight = FontWeight.Bold) },
            text = { Text("El estudiante ha sido registrado correctamente.") },
            containerColor = ColorBlanco,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun BloqueRegistro(titulo: String, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = titulo, fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.DarkGray, letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 1.dp, color = Color.LightGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}
