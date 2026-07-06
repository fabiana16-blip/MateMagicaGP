package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.lrpd.matemagicagp.accesodatos.AppDatabase
import com.lrpd.matemagicagp.estilos.*
import com.lrpd.matemagicagp.modelo.Docente
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarDocenteUI(onBack: () -> Unit, onRegistroExitoso: () -> Unit) {
    val context = LocalContext.current
    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var dni by remember { mutableStateOf("") }
    var seccion by remember { mutableStateOf("1ro A") }
    var codigoSecreto by remember { mutableStateOf("") }
    var usuarioSugerido by remember { mutableStateOf("") }

    var mostrarClave by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf("") }
    var mostrarExito by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val codigoCorrecto = "GP2026"

    LaunchedEffect(nombres, apellidos) {
        val n = nombres.trim().split(" ").firstOrNull()?.lowercase() ?: ""
        val a = apellidos.trim().split(" ").firstOrNull()?.lowercase() ?: ""
        usuarioSugerido = if (n.isNotEmpty() && a.isNotEmpty()) "$n.$a" else ""
    }

    Scaffold(
        containerColor = ColorGrisBeige,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Registro de Docente", color = ColorBlanco, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = ColorBlanco)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = ColorGuindaPrincipal)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                colors = CardDefaults.cardColors(containerColor = ColorNaranjaClaro.copy(alpha = 0.2f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, ColorAmarilloOscuro)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = ColorAmarilloOscuro)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Validación Institucional", fontWeight = FontWeight.Bold, color = ColorAmarilloOscuro)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = codigoSecreto, onValueChange = { codigoSecreto = it },
                        label = { Text("Código Secreto Institucional") }, modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = if (mostrarClave) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            val imagen = if (mostrarClave) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                            IconButton(onClick = { mostrarClave = !mostrarClave }) {
                                Icon(imageVector = imagen, contentDescription = null, tint = ColorAmarilloOscuro)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            BloqueRegistro(titulo = "DATOS PERSONALES") {
                OutlinedTextField(value = nombres, onValueChange = { nombres = it },
                    label = { Text("Nombres") }, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(value = apellidos, onValueChange = { apellidos = it },
                    label = { Text("Apellidos") }, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(value = dni, onValueChange = { if (it.length <= 8) dni = it },
                    label = { Text("DNI") }, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            BloqueRegistro(titulo = "ASIGNACIÓN") {
                Text("Sección a cargo:", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf("1ro A", "1ro B", "1ro C").forEach { opcion ->
                        FilterChip(selected = seccion == opcion, onClick = { seccion = opcion },
                            label = { Text(opcion) }, colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ColorGuindaPrincipal, selectedLabelColor = ColorBlanco
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Tu usuario será: $usuarioSugerido\nTu clave será: GP$dni",
                    fontSize = 13.sp, color = Color.Gray, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth())
            }

            if (mensajeError.isNotEmpty()) {
                Text(text = mensajeError, color = Color.Red, modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(30.dp))

            Button(onClick = {
                    when {
                        codigoSecreto != codigoCorrecto -> mensajeError = "Código Institucional incorrecto."
                        nombres.isBlank() || apellidos.isBlank() || dni.length != 8 -> mensajeError =
                            "Completa tus datos correctamente (DNI 8 dígitos)."
                        else -> {
                            guardando = true
                            scope.launch {
                                try {
                                    val db = AppDatabase.getDatabase(context)
                                    
                                    val docenteExistente = withContext(Dispatchers.IO) {
                                        db.docenteDao().obtenerDocentePorDni(dni.trim())
                                    }
                                    
                                    if (docenteExistente != null) {
                                        mensajeError = "El DNI ya se encuentra registrado localmente."
                                        guardando = false
                                    } else {
                                        val dniLimpio = dni.trim()
                                        val nuevoDocente = Docente(dni = dniLimpio,
                                            nombre = nombres.trim(), apellido = apellidos.trim(),
                                            seccion = seccion, usuario = usuarioSugerido.trim().lowercase(),
                                            contrasenia = "GP$dniLimpio"
                                        )
                                        withContext(Dispatchers.IO) {
                                            db.docenteDao().insertarDocente(nuevoDocente)
                                        }
                                        guardando = false
                                        mostrarExito = true
                                        delay(2000)
                                        onRegistroExitoso()
                                    }
                                } catch (e: Exception) {
                                    guardando = false
                                    mensajeError = "Error al guardar: ${e.message}"
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(0.8f).height(55.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ColorNaranjaClaro,
                    contentColor = ColorGuindaPrincipal
                ),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, ColorGuindaPrincipal),
                shape = RoundedCornerShape(12.dp),
                enabled = !guardando
            ) {
                if (guardando) CircularProgressIndicator(color = ColorGuindaPrincipal)
                else Text("Finalizar Registro", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    if (mostrarExito) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            title = { Text("¡Bienvenido(a) Docente!", color = ColorVerdePrincipal) },
            text = { Text("Su cuenta ha sido creada. Ahora puede iniciar sesión con su usuario y clave GP+DNI.") }
        )
    }
}
