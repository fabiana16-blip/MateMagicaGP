package com.lrpd.matemagicagp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.firebase.database.FirebaseDatabase
import com.lrpd.matemagicagp.navegacion.Navegacion
import com.lrpd.matemagicagp.ui.theme.MateMagicaGPTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        } catch (e: Exception) {
        }
        enableEdgeToEdge()
        setContent {
            MateMagicaGPTheme {
                Navegacion()
            }
        }
    }
}
