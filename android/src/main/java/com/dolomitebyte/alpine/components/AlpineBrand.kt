package com.dolomitebyte.alpine.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme

/**
 * DolomiteByte mountain mark. The filled silhouette matches the brand logo:
 * a tall left peak, a saddle, a lower right peak, and a jagged ridge line.
 */
@Composable
fun AlpineDolomiteByteMark(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = alpineColors(alpineDarkTheme()).textPrimary,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val color = if (tint == Color.Unspecified) alpineColors(darkTheme).textPrimary else tint
    Canvas(
        modifier = modifier
            .size(width = size * MarkAspect, height = size)
            .clearAndSetSemantics {},
    ) {
        val path = Path()
        val top = MarkTop
        val bottom = MarkBottom
        fun point(nx: Float, ny: Float) = Offset(nx * this.size.width, ny * this.size.height)
        val start = point(top.first().first, top.first().second)
        path.moveTo(start.x, start.y)
        top.drop(1).forEach { (nx, ny) ->
            val p = point(nx, ny)
            path.lineTo(p.x, p.y)
        }
        bottom.forEach { (nx, ny) ->
            val p = point(nx, ny)
            path.lineTo(p.x, p.y)
        }
        path.close()
        drawPath(path, color)
    }
}

private const val MarkAspect = 1.9644444f

private val MarkTop = listOf(
    0.000f to 0.736f, 0.020f to 0.700f, 0.042f to 0.660f, 0.062f to 0.620f, 0.084f to 0.578f,
    0.104f to 0.538f, 0.124f to 0.496f, 0.146f to 0.453f, 0.166f to 0.411f, 0.188f to 0.369f,
    0.208f to 0.327f, 0.230f to 0.284f, 0.250f to 0.242f, 0.270f to 0.202f, 0.292f to 0.158f,
    0.312f to 0.116f, 0.334f to 0.073f, 0.354f to 0.036f, 0.376f to 0.004f, 0.396f to 0.004f,
    0.416f to 0.040f, 0.438f to 0.098f, 0.458f to 0.158f, 0.480f to 0.222f, 0.500f to 0.282f,
    0.520f to 0.344f, 0.542f to 0.407f, 0.562f to 0.467f, 0.584f to 0.509f, 0.604f to 0.507f,
    0.624f to 0.482f, 0.646f to 0.444f, 0.666f to 0.409f, 0.688f to 0.373f, 0.708f to 0.347f,
    0.730f to 0.336f, 0.750f to 0.353f, 0.770f to 0.393f, 0.792f to 0.442f, 0.812f to 0.489f,
    0.834f to 0.540f, 0.854f to 0.587f, 0.876f to 0.636f, 0.896f to 0.684f, 0.916f to 0.731f,
    0.938f to 0.782f, 0.958f to 0.831f, 0.980f to 0.862f, 1.000f to 0.860f,
)

private val MarkBottom = listOf(
    1.000f to 0.860f, 0.980f to 0.953f, 0.958f to 0.976f, 0.938f to 0.927f, 0.916f to 0.880f,
    0.896f to 0.836f, 0.876f to 0.791f, 0.854f to 0.747f, 0.834f to 0.704f, 0.812f to 0.660f,
    0.792f to 0.620f, 0.770f to 0.593f, 0.750f to 0.593f, 0.730f to 0.620f, 0.708f to 0.671f,
    0.688f to 0.736f, 0.666f to 0.773f, 0.646f to 0.769f, 0.624f to 0.740f, 0.604f to 0.709f,
    0.584f to 0.680f, 0.562f to 0.651f, 0.542f to 0.633f, 0.520f to 0.831f, 0.500f to 0.838f,
    0.480f to 0.793f, 0.458f to 0.731f, 0.438f to 0.669f, 0.416f to 0.604f, 0.396f to 0.560f,
    0.376f to 0.551f, 0.354f to 0.580f, 0.334f to 0.613f, 0.312f to 0.649f, 0.292f to 0.673f,
    0.270f to 0.671f, 0.250f to 0.609f, 0.230f to 0.536f, 0.208f to 0.509f, 0.188f to 0.538f,
    0.166f to 0.576f, 0.146f to 0.613f, 0.124f to 0.653f, 0.104f to 0.693f, 0.084f to 0.733f,
    0.062f to 0.776f, 0.042f to 0.816f, 0.020f to 0.860f, 0.000f to 0.742f,
)
