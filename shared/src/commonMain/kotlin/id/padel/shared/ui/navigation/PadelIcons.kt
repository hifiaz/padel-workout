package id.padel.shared.ui.navigation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ikon vektor 24dp kustom (tanpa material-icons-extended — tak stabil di CMP 1.13).
 * Sederhana: home, pustaka, dumbbell, grafik, plus.
 */
object PadelIcons {

    private fun builder(
        name: String,
        block: androidx.compose.ui.graphics.vector.ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

    val Home: ImageVector by lazy {
        builder("Home") {
            path(
                fill = SolidColor(Color.Black),
                fillAlpha = 1f,
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(12f, 3f)
                lineTo(2f, 12f)
                horizontalLineToRelative(3f)
                verticalLineToRelative(8f)
                horizontalLineToRelative(6f)
                verticalLineToRelative(-6f)
                horizontalLineToRelative(2f)
                verticalLineToRelative(6f)
                horizontalLineToRelative(6f)
                verticalLineToRelative(-8f)
                horizontalLineToRelative(3f)
                close()
            }
        }
    }

    val Library: ImageVector by lazy {
        builder("Library") {
            path(
                fill = SolidColor(Color.Black),
            ) {
                // tumpukan kartu
                moveTo(4f, 5f)
                horizontalLineToRelative(12f)
                verticalLineToRelative(2f)
                horizontalLineTo(4f)
                close()
                moveTo(4f, 9f)
                horizontalLineToRelative(12f)
                verticalLineToRelative(2f)
                horizontalLineTo(4f)
                close()
                moveTo(4f, 13f)
                horizontalLineToRelative(9f)
                verticalLineToRelative(2f)
                horizontalLineTo(4f)
                close()
                moveTo(4f, 17f)
                horizontalLineToRelative(9f)
                verticalLineToRelative(2f)
                horizontalLineTo(4f)
                close()
                moveTo(16f, 13f)
                lineTo(21f, 15f)
                verticalLineTo(19f)
                lineTo(16f, 17f)
                close()
            }
        }
    }

    val Dumbbell: ImageVector by lazy {
        builder("Dumbbell") {
            path(
                fill = SolidColor(Color.Black),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(2f, 10f)
                verticalLineTo(14f)
                horizontalLineTo(5f)
                verticalLineTo(10f)
                close()
                moveTo(19f, 10f)
                verticalLineTo(14f)
                horizontalLineTo(22f)
                verticalLineTo(10f)
                close()
                moveTo(6f, 8f)
                verticalLineTo(16f)
                horizontalLineTo(8f)
                verticalLineTo(8f)
                close()
                moveTo(16f, 8f)
                verticalLineTo(16f)
                horizontalLineTo(18f)
                verticalLineTo(8f)
                close()
                moveTo(8f, 11f)
                horizontalLineTo(16f)
                verticalLineTo(13f)
                horizontalLineTo(8f)
                close()
            }
        }
    }

    val Chart: ImageVector by lazy {
        builder("Chart") {
            path(
                fill = SolidColor(Color.Black),
            ) {
                moveTo(4f, 20f)
                horizontalLineTo(20f)
                verticalLineTo(18f)
                horizontalLineTo(4f)
                close()
                moveTo(6f, 16f)
                verticalLineTo(10f)
                horizontalLineTo(9f)
                verticalLineTo(16f)
                close()
                moveTo(11f, 16f)
                verticalLineTo(5f)
                horizontalLineTo(14f)
                verticalLineTo(16f)
                close()
                moveTo(16f, 16f)
                verticalLineTo(12f)
                horizontalLineTo(19f)
                verticalLineTo(16f)
                close()
            }
        }
    }

    val Plus: ImageVector by lazy {
        builder("Plus") {
            path(
                fill = SolidColor(Color.Black),
            ) {
                moveTo(11f, 5f)
                horizontalLineTo(13f)
                verticalLineTo(11f)
                horizontalLineTo(19f)
                verticalLineTo(13f)
                horizontalLineTo(13f)
                verticalLineTo(19f)
                horizontalLineTo(11f)
                verticalLineTo(13f)
                horizontalLineTo(5f)
                verticalLineTo(11f)
                horizontalLineTo(11f)
                close()
            }
        }
    }

    val Settings: ImageVector by lazy {
        builder("Settings") {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                // lingkaran luar bergerigi 8 gigi
                val outer = 11f
                val inner = 8.6f
                val hole = 3.4f
                for (i in 0 until 16) {
                    val angle = PI.toFloat() * i / 8f - PI.toFloat() / 16f
                    val r = if (i % 2 == 0) outer else inner
                    val x = 12f + r * cos(angle)
                    val y = 12f + r * sin(angle)
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
                moveTo(12f + hole, 12f)
                lineTo(12f, 12f + hole)
                lineTo(12f - hole, 12f)
                lineTo(12f, 12f - hole)
                close()
            }
        }
    }
}
