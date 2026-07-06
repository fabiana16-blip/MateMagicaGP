package com.lrpd.matemagicagp.utilidad

import android.content.Context
import android.content.SharedPreferences

class PreferenciasUsuario(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("SesionUsuario", Context.MODE_PRIVATE)
    fun guardarSesion(usuarioId: String, rol: String) {
        prefs.edit().apply {
            putString("usuario_id", usuarioId)
            putString("rol", rol)
            apply()
        }
    }
    fun obtenerUsuarioId(): String? = prefs.getString("usuario_id", null)
    fun obtenerRol(): String? = prefs.getString("rol", null)
    fun cerrarSesion() {
        prefs.edit().clear().apply()
    }
}
