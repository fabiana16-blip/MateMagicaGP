package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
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
import com.lrpd.matemagicagp.accesodatos.ManejadorRT
import com.lrpd.matemagicagp.estilos.*
import kotlinx.coroutines.launch

@Composable
fun PrincipalEstudianteUI(usuarioId: String,
    onIrAPracticar: () -> Unit, onIrAMisLogros: () -> Unit,
    onIrAPerfil: () -> Unit, onCerrarSesion: () -> Unit
) {
    var nombreEstudiante by remember { mutableStateOf("Cargando...") }
    var seccionEstudiante by remember { mutableStateOf("") }
    var estaCargando by remember { mutableStateOf(true) }
    var mostrarAlertaCierre by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val inicial = nombreEstudiante.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "E"

    LaunchedEffect(usuarioId) {
        estaCargando = true
        ManejadorRT.validarUsuario(usuarioId) { usuario, _ ->
            if (usuario != null) {
                nombreEstudiante = usuario.nombre
                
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
    }

    val letraSeccion = remember(seccionEstudiante, estaCargando) {
        if (estaCargando && seccionEstudiante.isEmpty()) "..."
        else if (seccionEstudiante.isNotEmpty()) {
            seccionEstudiante.trim().takeLast(1).uppercase()
        } else {
            "A"
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = { ModalDrawerSheet(drawerContainerColor = ColorBlanco,
                modifier = Modifier.width(300.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(60.dp).clip(CircleShape)
                                .background(ColorRosadoClaro)
                                .border(1.dp, ColorGuindaPrincipal.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = inicial, fontSize = 28.sp, fontWeight = FontWeight.Black, color = ColorGuindaPrincipal)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column { 
                            Text(text = nombreEstudiante, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ColorNegro)
                            Text(text = "1° Primaria - Sección $letraSeccion", fontSize = 14.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { scope.launch { drawerState.close() } }) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.Gray)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    ItemMenuEstudiante(Icons.Default.Home, "Inicio") {
                        scope.launch { drawerState.close() }
                    }
                    ItemMenuEstudiante(Icons.Default.Games, "Practicar") {
                        scope.launch { drawerState.close() }
                        onIrAPracticar()
                    }
                    ItemMenuEstudiante(Icons.Default.EmojiEvents, "Mis Logros") {
                        scope.launch { drawerState.close() }
                        onIrAMisLogros()
                    }
                    ItemMenuEstudiante(Icons.Default.Person, "Mi Perfil") {
                        scope.launch { drawerState.close() }
                        onIrAPerfil()
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp), thickness = 0.5.dp, color = Color.LightGray)

                    ItemMenuEstudiante(Icons.AutoMirrored.Filled.ExitToApp, "Cerrar Sesión", color = Color.Red) {
                        scope.launch { drawerState.close() }
                        mostrarAlertaCierre = true
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    ) {
        Scaffold(
            bottomBar = {
                Box(modifier = Modifier.fillMaxWidth().height(100.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(modifier = Modifier.fillMaxSize()
                        .clip(FormaOndasSuaves)
                        .background(ColorGuindaPrincipal)
                    )
                    
                    Surface(modifier = Modifier.offset(y = (-20).dp).size(65.dp)
                            .border(4.dp, ColorGrisBeige, CircleShape),
                        shape = CircleShape,
                        color = ColorGuindaPrincipal,
                        shadowElevation = 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Home, contentDescription = null, tint = ColorBlanco, modifier = Modifier.size(32.dp))
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text("🌸", fontSize = 24.sp)
                        Text("🌻", fontSize = 24.sp)
                    }
                }
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize()
                    .background(ColorGrisBeige)
                    .padding(bottom = padding.calculateBottomPadding())
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(180.dp)
                        .clip(FormaCurvaSuperior)
                        .background(ColorGuindaPrincipal)
                ) {
                    Column(modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(40.dp))
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menú",
                                    tint = ColorBlanco, modifier = Modifier.size(30.dp))
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "¡Hola, ${nombreEstudiante.split(" ").firstOrNull() ?: "Estudiante"}!",
                                    fontSize = 24.sp, fontWeight = FontWeight.ExtraBold,
                                    color = ColorBlanco
                                )
                                Text(text = "¿Qué quieres aprender hoy?", fontSize = 14.sp, color = ColorBlanco.copy(alpha = 0.8f))
                            }

                            Box(
                                modifier = Modifier.size(50.dp).clip(CircleShape)
                                    .background(ColorBlanco).clickable { onIrAPerfil() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = inicial, fontSize = 22.sp, fontWeight = FontWeight.Black, color = ColorGuindaPrincipal)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TarjetaEstudiante(titulo = "Practicar", subtitulo = "Juega y aprende", icono = Icons.Default.Games,
                        colorIcono = ColorVerdePrincipal, onClick = onIrAPracticar
                    )
                    TarjetaEstudiante(titulo = "Mis Logros", subtitulo = "Revisa tus avances", icono = Icons.Default.EmojiEvents,
                        colorIcono = ColorAmarilloOscuro, onClick = onIrAMisLogros
                    )
                    TarjetaEstudiante(titulo = "Mi Perfil", subtitulo = "", icono = Icons.Default.AccountCircle,
                        colorIcono = ColorCelesteIntenso, onClick = onIrAPerfil
                    )
                }
            }
        }
    }

    if (mostrarAlertaCierre) {
        AlertDialog(onDismissRequest = { mostrarAlertaCierre = false },
            containerColor = ColorBlanco, shape = RoundedCornerShape(16.dp),
            title = { Text("Cerrar Sesión", fontWeight = FontWeight.Bold, color = ColorGuindaPrincipal) },
            text = { Text("¿Estás seguro que deseas salir?") },
            confirmButton = {
                Button(onClick = {
                        mostrarAlertaCierre = false
                        onCerrarSesion()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorGuindaPrincipal)
                ) {
                    Text("Sí, salir", color = ColorBlanco)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarAlertaCierre = false }) {
                    Text("Cancelar", color = ColorGuindaPrincipal)
                }
            }
        )
    }
}

@Composable
fun TarjetaEstudiante(titulo: String, subtitulo: String,
    icono: ImageVector, colorIcono: Color, onClick: () -> Unit
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().height(100.dp),
        shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = ColorBlanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(modifier = Modifier.size(60.dp), shape = RoundedCornerShape(12.dp), color = colorIcono.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icono, contentDescription = null, tint = colorIcono, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ColorNegro)
                if (subtitulo.isNotEmpty()) {
                    Text(text = subtitulo, fontSize = 13.sp, color = Color.Gray)
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
        }
    }
}

@Composable
fun ItemMenuEstudiante(icono: ImageVector, titulo: String, color: Color = ColorNegro, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(24.dp))
        Text(text = titulo, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = color)
    }
}
