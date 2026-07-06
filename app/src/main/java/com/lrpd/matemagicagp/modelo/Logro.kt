package com.lrpd.matemagicagp.modelo

data class Logro(
    val id: String = "",
    val idEstudiante: String = "",
    val actividad: String = "",
    val puntaje: Int = 0,
    val maxPuntaje: Int = 0,
    val estrellas: Int = 0,
    val fecha: Long = System.currentTimeMillis(),
    val intentos: Int = 0,
    val tiempoSegundos: Int = 0
)

