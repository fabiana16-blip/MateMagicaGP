package com.lrpd.matemagicagp.navegacion

import androidx.compose.runtime.*
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.fillMaxSize
import com.lrpd.matemagicagp.ui.theme.MateMagicaGPTheme
import com.lrpd.matemagicagp.utilidad.PreferenciasUsuario
import com.lrpd.matemagicagp.vistasUI.InicioUI
import com.lrpd.matemagicagp.vistasUI.HistorialLogrosUI
import com.lrpd.matemagicagp.vistasUI.MisEstudiantesUI
import com.lrpd.matemagicagp.vistasUI.MisLogrosUI
import com.lrpd.matemagicagp.vistasUI.PerfilDocenteUI
import com.lrpd.matemagicagp.vistasUI.PerfilEstudianteUI
import com.lrpd.matemagicagp.vistasUI.PrincipalDocenteUI
import com.lrpd.matemagicagp.vistasUI.PrincipalEstudianteUI
import com.lrpd.matemagicagp.vistasUI.RegistrarEstudianteUI
import com.lrpd.matemagicagp.vistasUI.JuegoConteoUI
import com.lrpd.matemagicagp.vistasUI.JuegoComparacionUI
import com.lrpd.matemagicagp.vistasUI.JuegoSumasUI
import com.lrpd.matemagicagp.vistasUI.JuegoRestasUI
import com.lrpd.matemagicagp.vistasUI.SeleccionActividadUI
import com.lrpd.matemagicagp.estilos.ColorGrisBeige
import com.lrpd.matemagicagp.accesodatos.ManejadorRT
import com.lrpd.matemagicagp.modelo.Logro

@Composable
fun Navegacion() {
    val context = LocalContext.current
    val prefs = remember { PreferenciasUsuario(context) }

    MateMagicaGPTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = ColorGrisBeige
        ) {
            val usuarioId = prefs.obtenerUsuarioId()
            val rol = prefs.obtenerRol()
            val rutaInicial = remember {
                when {
                    usuarioId != null && rol == "docente" -> RutasNav.PrincipalDocente(usuarioId)
                    usuarioId != null && rol == "estudiante" -> RutasNav.PrincipalEstudiante(usuarioId)
                    else -> RutasNav.Inicio
                }
            }

            val listaNav = rememberNavBackStack(rutaInicial)

            ContenidoNavegacion(listaNav = listaNav, prefs = prefs
            )
        }
    }
}

@Composable
private fun ContenidoNavegacion(
    listaNav: NavBackStack<NavKey>,
    prefs: PreferenciasUsuario
) {
    NavDisplay(modifier = Modifier.fillMaxSize(), backStack = listaNav,
        onBack = { listaNav.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<RutasNav.Inicio> {
                InicioUI(onDocenteLogin = { usuarioLogueado ->
                        listaNav.clear()
                        listaNav.add(RutasNav.PrincipalDocente(usuarioId = usuarioLogueado))
                    },
                    onEstudianteLogin = {
                        val usuarioLogueado = prefs.obtenerUsuarioId() ?: ""
                        listaNav.clear()
                        listaNav.add(RutasNav.PrincipalEstudiante(usuarioId = usuarioLogueado))
                    },
                    onRegistrarDocente = {
                        listaNav.add(RutasNav.RegistrarDocente)
                    }
                )
            }
            entry<RutasNav.RegistrarDocente> {
                com.lrpd.matemagicagp.vistasUI.RegistrarDocenteUI(
                    onBack = { listaNav.removeLastOrNull() },
                    onRegistroExitoso = {
                        listaNav.clear()
                        listaNav.add(RutasNav.Inicio)
                    }
                )
            }
            entry<RutasNav.PrincipalDocente> { ruta ->
                PrincipalDocenteUI(usuarioId = ruta.usuarioId,
                    onIrAPerfil = {
                        listaNav.add(RutasNav.PerfilDocente(usuarioId = ruta.usuarioId))
                    },
                    onRegistrarEstudiante = {
                        listaNav.add(RutasNav.RegistrarEstudiante(usuarioId = ruta.usuarioId))
                    },
                    onIrAMisEstudiantes = {
                        listaNav.add(RutasNav.MisEstudiantes(usuarioId = ruta.usuarioId))
                    },
                    onIrAReportes = {
                        listaNav.add(RutasNav.MenuReportes(usuarioId = ruta.usuarioId))
                    },
                    onIrAAlertas = {
                        listaNav.add(RutasNav.AlertasDocente(usuarioId = ruta.usuarioId))
                    },
                    onCerrarSesion = {
                        prefs.cerrarSesion()
                        listaNav.clear()
                        listaNav.add(RutasNav.Inicio)
                    }
                )
            }
            entry<RutasNav.PerfilDocente> { ruta ->
                PerfilDocenteUI(usuarioId = ruta.usuarioId,
                    onBack = { listaNav.removeLastOrNull() }
                )
            }
            entry<RutasNav.RegistrarEstudiante> { ruta ->
                RegistrarEstudianteUI(usuarioId = ruta.usuarioId,
                    onBack = { listaNav.removeLastOrNull() },
                    onRegistroExitoso = {
                        listaNav.removeLastOrNull()
                        listaNav.add(RutasNav.MisEstudiantes(usuarioId = ruta.usuarioId))
                    }
                )
            }
            entry<RutasNav.MisEstudiantes> { ruta ->
                MisEstudiantesUI(usuarioId = ruta.usuarioId,
                    onBack = { listaNav.removeLastOrNull() },
                    onRegistrarEstudiante = {
                        listaNav.add(RutasNav.RegistrarEstudiante(usuarioId = ruta.usuarioId))
                    },
                    onVerDesempenio = { id, nombre ->
                        listaNav.add(RutasNav.DesempenioEstudiante(estudianteId = id, estudianteNombre = nombre))
                    },
                    onVerReporteGeneral = {
                        listaNav.add(RutasNav.ReporteGeneral(usuarioId = ruta.usuarioId))
                    }
                )
            }
            entry<RutasNav.DesempenioEstudiante> { ruta -> 
                com.lrpd.matemagicagp.vistasUI.DesempenioEstudianteUI(
                    estudianteId = ruta.estudianteId,
                    estudianteNombre = ruta.estudianteNombre,
                    onBack = { listaNav.removeLastOrNull() }
                )
            }
            entry<RutasNav.MenuReportes> { ruta ->
                com.lrpd.matemagicagp.vistasUI.MenuReportesUI(
                    usuarioId = ruta.usuarioId,
                    onVerReporteGeneral = {
                        listaNav.add(RutasNav.ReporteGeneral(usuarioId = ruta.usuarioId))
                    },
                    onVerEstudiantesProblemas = {
                        listaNav.add(RutasNav.EstudiantesProblemas(usuarioId = ruta.usuarioId))
                    },
                    onBack = { listaNav.removeLastOrNull() }
                )
            }
            entry<RutasNav.ReporteGeneral> { ruta ->
                com.lrpd.matemagicagp.vistasUI.ReporteGeneralUI(
                    usuarioId = ruta.usuarioId,
                    onBack = { listaNav.removeLastOrNull() }
                )
            }
            entry<RutasNav.EstudiantesProblemas> { ruta ->
                com.lrpd.matemagicagp.vistasUI.EstudiantesProblemasUI(
                    usuarioId = ruta.usuarioId,
                    onBack = { listaNav.removeLastOrNull() }
                )
            }
            entry<RutasNav.AlertasDocente> { ruta ->
                com.lrpd.matemagicagp.vistasUI.AlertasDocenteUI(
                    usuarioId = ruta.usuarioId,
                    onBack = { listaNav.removeLastOrNull() }
                )
            }
            entry<RutasNav.PrincipalEstudiante> { ruta ->
                PrincipalEstudianteUI(
                    usuarioId = ruta.usuarioId,
                    onIrAPracticar = {
                        listaNav.add(RutasNav.SeleccionActividad(usuarioId = ruta.usuarioId))
                    },
                    onIrAMisLogros = {
                        listaNav.add(RutasNav.MisLogros(usuarioId = ruta.usuarioId))
                    },
                    onIrAPerfil = {
                        listaNav.add(RutasNav.PerfilEstudiante(usuarioId = ruta.usuarioId))
                    },
                    onCerrarSesion = {
                        prefs.cerrarSesion()
                        listaNav.clear()
                        listaNav.add(RutasNav.Inicio)
                    }
                )
            }
            entry<RutasNav.PerfilEstudiante> { ruta ->
                PerfilEstudianteUI(usuarioId = ruta.usuarioId, onBack = { listaNav.removeLastOrNull() }
                )
            }
            entry<RutasNav.SeleccionActividad> { ruta ->
                SeleccionActividadUI(usuarioId = ruta.usuarioId, onBack = { listaNav.removeLastOrNull() },
                    onSeleccionarActividad = { tipo: String ->
                        when (tipo) {
                            "conteo" -> listaNav.add(RutasNav.JuegoConteo(usuarioId = ruta.usuarioId))
                            "comparacion" -> listaNav.add(RutasNav.JuegoComparacion(usuarioId = ruta.usuarioId))
                            "sumas_basicas" -> listaNav.add(RutasNav.JuegoSumas(usuarioId = ruta.usuarioId))
                            "restas" -> listaNav.add(RutasNav.JuegoRestas(usuarioId = ruta.usuarioId))
                        }
                    }
                )
            }
            entry<RutasNav.JuegoConteo> { ruta ->
                JuegoConteoUI(usuarioId = ruta.usuarioId, onBack = { listaNav.removeLastOrNull() },
                    onFinalizar = { puntaje ->
                        val estrellas = when {
                            puntaje >= 10 -> 3
                            puntaje >= 8 -> 2
                            puntaje >= 6 -> 1
                            else -> 0
                        }
                        val nuevoLogro = Logro(idEstudiante = ruta.usuarioId,
                            actividad = "Conteo", puntaje = puntaje,
                            maxPuntaje = 10, estrellas = estrellas
                        )
                        ManejadorRT.guardarLogro(nuevoLogro)
                        listaNav.removeLastOrNull()
                    }
                )
            }
            entry<RutasNav.JuegoComparacion> { ruta ->
                JuegoComparacionUI(usuarioId = ruta.usuarioId,
                    onBack = { listaNav.removeLastOrNull() },
                    onFinalizar = { puntaje ->
                        val estrellas = when {
                            puntaje >= 10 -> 3
                            puntaje >= 8 -> 2
                            puntaje >= 6 -> 1
                            else -> 0
                        }
                        val nuevoLogro = Logro(idEstudiante = ruta.usuarioId,
                            actividad = "Comparación", puntaje = puntaje,
                            maxPuntaje = 10, estrellas = estrellas
                        )
                        ManejadorRT.guardarLogro(nuevoLogro)
                        listaNav.removeLastOrNull()
                    }
                )
            }
            entry<RutasNav.JuegoSumas> { ruta ->
                JuegoSumasUI(usuarioId = ruta.usuarioId,
                    onBack = { listaNav.removeLastOrNull() },
                    onFinalizar = { puntaje ->
                        val estrellas = when {
                            puntaje >= 10 -> 3
                            puntaje >= 8 -> 2
                            puntaje >= 6 -> 1
                            else -> 0
                        }
                        val nuevoLogro = Logro(idEstudiante = ruta.usuarioId,
                            actividad = "Sumas Básicas", puntaje = puntaje,
                            maxPuntaje = 10, estrellas = estrellas
                        )
                        ManejadorRT.guardarLogro(nuevoLogro)
                        listaNav.removeLastOrNull()
                    }
                )
            }
            entry<RutasNav.JuegoRestas> { ruta ->
                JuegoRestasUI(usuarioId = ruta.usuarioId,
                    onBack = { listaNav.removeLastOrNull() },
                    onFinalizar = { puntaje ->
                        val estrellas = when {
                            puntaje >= 10 -> 3
                            puntaje >= 8 -> 2
                            puntaje >= 6 -> 1
                            else -> 0
                        }
                        val nuevoLogro = Logro(idEstudiante = ruta.usuarioId,
                            actividad = "Restas", puntaje = puntaje,
                            maxPuntaje = 10, estrellas = estrellas
                        )
                        ManejadorRT.guardarLogro(nuevoLogro)
                        listaNav.removeLastOrNull()
                    }
                )
            }
            entry<RutasNav.MisLogros> { ruta ->
                MisLogrosUI(usuarioId = ruta.usuarioId,
                    onBack = { listaNav.removeLastOrNull() },
                    onVerHistorial = {
                        listaNav.add(RutasNav.HistorialLogros(usuarioId = ruta.usuarioId))
                    }
                )
            }
            entry<RutasNav.HistorialLogros> { ruta ->
                HistorialLogrosUI(usuarioId = ruta.usuarioId, onBack = { listaNav.removeLastOrNull() }
                )
            }
        }
    )
}