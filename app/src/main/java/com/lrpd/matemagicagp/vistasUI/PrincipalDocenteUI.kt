package com.lrpd.matemagicagp.vistasUI

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Group
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import androidx.compose.ui.platform.LocalContext
import com.lrpd.matemagicagp.modelo.Usuario
import com.lrpd.matemagicagp.modelo.Logro
import com.lrpd.matemagicagp.modelo.Docente
import com.lrpd.matemagicagp.accesodatos.AppDatabase
import com.lrpd.matemagicagp.accesodatos.ManejadorRT
import com.lrpd.matemagicagp.estilos.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PrincipalDocenteUI(usuarioId: String,
    onIrAPerfil: () -> Unit, onRegistrarEstudiante: () -> Unit,
    onIrAMisEstudiantes: () -> Unit, onIrAReportes: () -> Unit,
    onIrAAlertas: () -> Unit, onCerrarSesion: () -> Unit
) {
    val context = LocalContext.current
    var nombreDocenteReal by remember { mutableStateOf("Cargando...") }
    var totalEstudiantes by remember { mutableStateOf(0) }
    var actividadesRealizadas by remember { mutableStateOf(0) }
    var alumnosApoyo by remember { mutableStateOf(0) }
    var estaCargando by remember { mutableStateOf(true) }
    var mostrarAlertaCierre by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val inicial = nombreDocenteReal.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "D"

    LaunchedEffect(usuarioId) {
        val dbRoom = AppDatabase.getDatabase(context)
        val docenteLocal = withContext(Dispatchers.IO) {
            dbRoom.docenteDao().obtenerDocentePorDni(usuarioId)
        }
        if (docenteLocal != null) {
            nombreDocenteReal = "${docenteLocal.nombre} ${docenteLocal.apellido}".trim()
        }

        val dbUsuarios = FirebaseDatabase.getInstance().reference.child("usuarios")

        dbUsuarios.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val misEstudiantes = mutableListOf<Usuario>()

                for (usuarioSnap in snapshot.children) {
                    val user = usuarioSnap.getValue(Usuario::class.java) ?: continue
                    
                    if (user.rol.equals("Estudiante", ignoreCase = true) && user.idDocente == usuarioId) {
                        misEstudiantes.add(user)
                    }
                }
                totalEstudiantes = misEstudiantes.size
                
                ManejadorRT.obtenerTodosLosLogros { logros ->
                    val actividadesPermitidas = listOf("Conteo", "Comparación", "Sumas Básicas", "Restas")
                    val logrosDeMisEstudiantes = logros.filter { logro ->
                        misEstudiantes.any { it.usuario == logro.idEstudiante } && logro.actividad in actividadesPermitidas
                    }
                    actividadesRealizadas = logrosDeMisEstudiantes.size
                    
                    var contadorApoyo = 0
                    misEstudiantes.forEach { est ->
                        val logrosEst = logrosDeMisEstudiantes.filter { it.idEstudiante == est.usuario }
                        if (logrosEst.isNotEmpty()) {
                            val promedio = logrosEst.sumOf { it.puntaje * 100 / it.maxPuntaje } / logrosEst.size
                            if (promedio < 50) contadorApoyo++
                        }
                    }
                    alumnosApoyo = contadorApoyo
                    estaCargando = false
                }
            }
            override fun onCancelled(error: DatabaseError) { estaCargando = false }
        })
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = { ModalDrawerSheet(
                drawerContainerColor = ColorBlanco,
                modifier = Modifier.width(290.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().background(ColorGuindaPrincipal)
                    .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Box(modifier = Modifier.size(64.dp).clip(CircleShape)
                        .background(ColorBlanco),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = inicial, fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = ColorGuindaPrincipal
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = nombreDocenteReal, fontSize = 18.sp,
                        fontWeight = FontWeight.Bold, color = ColorBlanco
                    )
                    Text(text = "Docente", fontSize = 13.sp,
                        color = ColorBlanco.copy(alpha = 0.7f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                ItemMenuLateral(icono = Icons.Default.Home,
                    titulo = "Inicio", colorTinte = Color.DarkGray
                ) {
                    scope.launch { drawerState.close() }
                }
                ItemMenuLateral(icono = Icons.Default.Person,
                    titulo = "Mis Estudiantes", colorTinte = Color.DarkGray
                ) {
                    scope.launch { drawerState.close() }
                    onIrAMisEstudiantes()
                }
                ItemMenuLateral(icono = Icons.Default.List,
                    titulo = "Reportes", colorTinte = Color.DarkGray
                ) {
                    scope.launch { drawerState.close() }
                    onIrAReportes()
                }
                ItemMenuLateral(icono = Icons.Default.AccountCircle,
                    titulo = "Registrar Estudiante", colorTinte = Color.DarkGray
                ) {
                    scope.launch { drawerState.close() }
                    onRegistrarEstudiante()
                }
                ItemMenuLateral(icono = Icons.Default.Notifications,
                    titulo = "Alertas", colorTinte = Color.DarkGray
                ) {
                    scope.launch { drawerState.close() }
                    onIrAAlertas()
                }
                ItemMenuLateral(icono = Icons.Default.Person,
                    titulo = "Perfil Docente", colorTinte = Color.DarkGray
                ) {
                    scope.launch { drawerState.close() }
                    onIrAPerfil()
                }

                Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray.copy(alpha = 0.5f))

                ItemMenuLateral(icono = Icons.Default.ExitToApp, titulo = "Cerrar sesión", colorTinte = Color.Red) {
                    scope.launch { drawerState.close() }
                    mostrarAlertaCierre = true
                }
            }
        }
    ) {
        Scaffold(containerColor = Color(0xFFFBF8F3),
            bottomBar = { 
            BarraNavegacionDocente(
                onInicio = { }, onEstudiantes = onIrAMisEstudiantes,
                onReportes = onIrAReportes, onAlertas = onIrAAlertas
            )
        }
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {

                    Box(modifier = Modifier.fillMaxWidth().height(150.dp)
                        .clip(FormaCurvaDocente)
                        .background(ColorGuindaPrincipal)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = 25.dp).offset(y = (-14).dp).align(Alignment.Center),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "☰", fontSize = 28.sp,
                                color = ColorBlanco, modifier = Modifier.padding(bottom = 4.dp)
                                    .clickable { scope.launch { drawerState.open() } }
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                            ) {
                                Text(text = "¡Bienvenido Docente!", fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold, color = ColorBlanco
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = "Panel de Control", fontSize = 13.sp,
                                    color = ColorBlanco.copy(alpha = 0.8f)
                                )
                            }

                            Box(modifier = Modifier.size(46.dp).clip(CircleShape)
                                .background(ColorBlanco).clickable { onIrAPerfil() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = inicial, fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = ColorGuindaPrincipal
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.fillMaxSize()
                        .padding(horizontal = 20.dp)
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))

                        Text(text = "Resumen del aula", fontSize = 18.sp,
                            fontWeight = FontWeight.Bold, color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        LazyVerticalGrid(columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth().height(190.dp)
                        ) {
                            item { TarjetaResumen(
                                titulo = "Estudiantes registrados",
                                valor = if (estaCargando) "..." else totalEstudiantes.toString(),
                                colorIndicador = ColorCelesteClaro
                            )
                            }
                            item { TarjetaResumen(
                                titulo = "Actividades realizadas",
                                valor = actividadesRealizadas.toString(),
                                colorIndicador = ColorVerdePrincipal
                            )
                            }
                            item { TarjetaResumen(
                                titulo = "Alumnos que necesitan apoyo",
                                valor = alumnosApoyo.toString(),
                                colorIndicador = ColorNaranjaClaro
                            )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(text = "Accesos rápidos", fontSize = 18.sp,
                            fontWeight = FontWeight.Bold, color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        ) {
                            item {
                                TarjetaAccesoRapido(titulo = "Mis Estudiantes",
                                    colorIndicador = ColorGuindaPrincipal,
                                    icono = Icons.Default.Group,
                                    onClick = { onIrAMisEstudiantes() }
                                )
                            }
                            item {
                                TarjetaAccesoRapido(titulo = "Registrar Estudiante",
                                    colorIndicador = ColorVerdePrincipal,
                                    icono = Icons.Default.AccountCircle,
                                    onClick = { onRegistrarEstudiante() })
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarAlertaCierre) {
        AlertDialog(onDismissRequest = { mostrarAlertaCierre = false },
            containerColor = Color(0xFFF7F2E9),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.border(1.5.dp, Color(0xFFC49A6C), RoundedCornerShape(16.dp)),
            title = {
                Text(text = "Cerrar Sesión", fontSize = 22.sp,
                    fontWeight = FontWeight.Bold, color = ColorGuindaPrincipal
                )
            },
            text = {
                Text(text = "¿Estás seguro que deseas cerrar sesión?",
                    fontSize = 16.sp, color = Color.Black)
            },
            confirmButton = {
                Button(onClick = { mostrarAlertaCierre = false
                        onCerrarSesion()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorGuindaPrincipal),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Aceptar", color = ColorBlanco, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarAlertaCierre = false }
                ) {
                    Text("Cancelar", color = ColorGuindaPrincipal, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun ItemMenuLateral(icono: ImageVector, titulo: String,
                    colorTinte: Color = Color.DarkGray, onClick: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(8.dp))
        .clickable { onClick() }
        .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icono, contentDescription = titulo,
            tint = colorTinte, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(20.dp))
        Text(text = titulo, fontSize = 15.sp,
            fontWeight = FontWeight.Medium, color = colorTinte)
    }
}

val FormaCurvaDocente = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height * 0.75f)
    cubicTo(
        size.width * 0.7f, size.height,
        size.width * 0.3f, size.height * 0.6f,
        0f, size.height * 0.85f
    )
    close()
}

@Composable
fun TarjetaResumen(titulo: String, valor: String, colorIndicador: Color) {
    Card(shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ColorBlanco
        ),
        modifier = Modifier.fillMaxWidth().height(85.dp)
            .border(0.5.dp, Color.LightGray, RoundedCornerShape(16.dp))
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(colorIndicador))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = titulo, fontSize = 11.sp, color = Color.Gray,
                    fontWeight = FontWeight.Medium, maxLines = 2
                )
                Text(text = valor, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = ColorGuindaPrincipal)
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarjetaAccesoRapido(titulo: String, colorIndicador: Color,
    icono: ImageVector, onClick: () -> Unit
) {
    Card(onClick = onClick, shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ColorBlanco
        ),
        modifier = Modifier.fillMaxWidth().height(65.dp)
            .border(0.5.dp, Color.LightGray, RoundedCornerShape(16.dp))
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icono, contentDescription = titulo,
                tint = colorIndicador, modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = titulo, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray
            )
        }
    }
}

@Composable
fun BarraNavegacionDocente(onInicio: () -> Unit, onEstudiantes: () -> Unit,
    onReportes: () -> Unit, onAlertas: () -> Unit
) {
    var itemSeleccionado by remember { mutableStateOf(0) }

    NavigationBar(containerColor = ColorGuindaPrincipal,
        modifier = Modifier.height(100.dp), tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = itemSeleccionado == 0,
            onClick = { 
                itemSeleccionado = 0
                onInicio()
            },
            label = { Text(text = "Inicio", fontSize = 11.sp) },
            icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Inicio") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ColorBlanco, selectedTextColor = ColorBlanco,
                unselectedIconColor = ColorBlanco.copy(alpha = 0.5f),
                unselectedTextColor = ColorBlanco.copy(alpha = 0.5f),
                indicatorColor = ColorBlanco.copy(alpha = 0.22f)
            )
        )

        NavigationBarItem(
            selected = itemSeleccionado == 1,
            onClick = {
                itemSeleccionado = 1
                onEstudiantes()
            },
            label = { Text(text = "Estudiantes", fontSize = 11.sp) },
            icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Estudiantes") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ColorBlanco, selectedTextColor = ColorBlanco,
                unselectedIconColor = ColorBlanco.copy(alpha = 0.5f),
                unselectedTextColor = ColorBlanco.copy(alpha = 0.5f),
                indicatorColor = ColorBlanco.copy(alpha = 0.22f)
            )
        )

        NavigationBarItem(
            selected = itemSeleccionado == 2,
            onClick = {
                itemSeleccionado = 2
                onReportes()
            },
            label = { Text(text = "Reportes", fontSize = 11.sp) },
            icon = { Icon(imageVector = Icons.Default.List, contentDescription = "Reportes") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ColorBlanco, selectedTextColor = ColorBlanco,
                unselectedIconColor = ColorBlanco.copy(alpha = 0.5f),
                unselectedTextColor = ColorBlanco.copy(alpha = 0.5f),
                indicatorColor = ColorBlanco.copy(alpha = 0.22f)
            )
        )

        NavigationBarItem(
            selected = itemSeleccionado == 3,
            onClick = {
                itemSeleccionado = 3
                onAlertas()
            },
            label = { Text(text = "Alertas", fontSize = 11.sp) },
            icon = { Icon(imageVector = Icons.Default.Notifications, contentDescription = "Alertas") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ColorBlanco, selectedTextColor = ColorBlanco,
                unselectedIconColor = ColorBlanco.copy(alpha = 0.5f),
                unselectedTextColor = ColorBlanco.copy(alpha = 0.5f),
                indicatorColor = ColorBlanco.copy(alpha = 0.22f)
            )
        )
    }
}