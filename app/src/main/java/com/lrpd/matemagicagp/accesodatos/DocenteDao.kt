package com.lrpd.matemagicagp.accesodatos

import androidx.room.*
import com.lrpd.matemagicagp.modelo.Docente

@Dao
interface DocenteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertarDocente(docente: Docente)
    @Query("SELECT * FROM docentes WHERE usuario = :id OR dni = :id LIMIT 1")
    fun buscarPorUsuarioODni(id: String): Docente?

    @Query("SELECT * FROM docentes WHERE dni = :dni LIMIT 1")
    fun obtenerDocentePorDni(dni: String): Docente?
}
