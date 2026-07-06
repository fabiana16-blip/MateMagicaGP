package com.lrpd.matemagicagp.modelo

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "docentes")
data class Docente(
    @PrimaryKey val dni: String,
    val nombre: String,
    val apellido: String,
    val seccion: String,
    val usuario: String,
    val contrasenia: String,
    val rol: String = "Docente"
)

