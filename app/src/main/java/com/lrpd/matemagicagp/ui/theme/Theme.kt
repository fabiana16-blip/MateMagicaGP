package com.lrpd.matemagicagp.ui.theme

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lrpd.matemagicagp.estilos.*

private val LightColorScheme = lightColorScheme(
    primary = ColorGuindaPrincipal,
    secondary = ColorAmarilloOscuro,
    tertiary = ColorVerdePrincipal,
    background = ColorGrisBeige,
    surface = ColorBlanco,
    onPrimary = ColorBlanco,
    onSecondary = ColorBlanco,
    onTertiary = ColorBlanco,
    onBackground = ColorNegro,
    onSurface = ColorNegro
)

@Composable
fun MateMagicaGPTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    MaterialTheme(colorScheme = colorScheme, typography = Typography) {
        Surface(modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            content = content)
    }
}
