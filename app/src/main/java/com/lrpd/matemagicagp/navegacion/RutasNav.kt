package com.lrpd.matemagicagp.navegacion

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed class RutasNav : NavKey {
    @Serializable
    data object Inicio : RutasNav()

    @Serializable
    data object RegistrarDocente : RutasNav()

    @Serializable
    data class PrincipalDocente(val usuarioId: String) : RutasNav()

    @Serializable
    data class PerfilDocente(val usuarioId: String) : RutasNav()

    @Serializable
    data class RegistrarEstudiante(val usuarioId: String) : RutasNav()

    @Serializable
    data class MisEstudiantes(val usuarioId: String) : RutasNav()

    @Serializable
    data class DesempenioEstudiante(val estudianteId: String, val estudianteNombre: String) : RutasNav()

    @Serializable
    data class MenuReportes(val usuarioId: String) : RutasNav()

    @Serializable
    data class ReporteGeneral(val usuarioId: String) : RutasNav()

    @Serializable
    data class EstudiantesProblemas(val usuarioId: String) : RutasNav()

    @Serializable
    data class AlertasDocente(val usuarioId: String) : RutasNav()

    @Serializable
    data class PrincipalEstudiante(val usuarioId: String) : RutasNav()

    @Serializable
    data class PerfilEstudiante(val usuarioId: String) : RutasNav()

    @Serializable
    data class SeleccionActividad(val usuarioId: String) : RutasNav()

    @Serializable
    data class MisLogros(val usuarioId: String) : RutasNav()

    @Serializable
    data class HistorialLogros(val usuarioId: String) : RutasNav()

    @Serializable
    data class JuegoConteo(val usuarioId: String) : RutasNav()

    @Serializable
    data class JuegoComparacion(val usuarioId: String) : RutasNav()

    @Serializable
    data class JuegoSumas(val usuarioId: String) : RutasNav()

    @Serializable
    data class JuegoRestas(val usuarioId: String) : RutasNav()
}