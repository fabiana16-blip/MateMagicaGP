package com.lrpd.matemagicagp.estilos

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val ColorGuindaPrincipal = Color(0xFF800020)
val ColorGrisBeige = Color(0xFFF7F3EE)
val ColorBlanco = Color(0xFFFFFFFF)
val ColorNegro = Color(0xFF000000)
val ColorAmarilloOscuro = Color(0xFFB57C2D)
val ColorNaranjaClaro = Color(0xFFECCB95)
val ColorBeigeSecundario = Color(0xFFF6EDE1)

val ColorVerdePrincipal = Color(0xFF2EB171)
val ColorCelesteClaro = Color(0xFFA4DEFF)
val ColorCelesteIntenso = Color(0xFF61BFF2)
val ColorRosadoClaro = Color(0xFFFFEFF7)
val estiloPrincipal = Modifier
    .fillMaxSize()
    .background(ColorGrisBeige)

val estiloBotonPrincipal = Modifier
    .fillMaxWidth(0.5f)
    .padding(vertical = 8.dp)

val FormaCurvaSuperior = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height * 0.95f)
    cubicTo(
        size.width * 0.85f, size.height * 0.7f,
        size.width * 0.4f, size.height * 1.1f,
        0f, size.height * 0.75f
    )
    close()
}

val FormaOndasSuaves = GenericShape { size, _ ->
    moveTo(0f, size.height)
    lineTo(0f, size.height * 0.4f)
    cubicTo(
        size.width * 0.3f, size.height * -0.1f,
        size.width * 0.65f, size.height * 0.8f,
        size.width, size.height * 0.3f
    )
    lineTo(size.width, size.height)
    close()
}

@Composable
fun Estrellita(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        val path = Path().apply {
            val cx = size.toPx() / 2
            val cy = size.toPx() / 2
            val outerRadius = size.toPx() / 2
            val innerRadius = outerRadius * 0.45f

            for (i in 0 until 10) {
                val radius = if (i % 2 == 0) outerRadius else innerRadius
                val angle = Math.toRadians((i * 36 - 90).toDouble())
                val x = cx + radius * Math.cos(angle).toFloat()
                val y = cy + radius * Math.sin(angle).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }

        drawPath(path, color, style = Fill)

        drawPath(path = path, color = color,
            style = Stroke(width = 4f,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
fun Puntito(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(size)
            .background(color, shape = CircleShape)
    )
}