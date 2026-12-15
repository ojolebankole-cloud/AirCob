package com.koledev.aircob.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Original, vector-drawn onboarding collage.
 * This is intentionally a provisional visual identity, not a permanent Aircob logo.
 */
@Composable
fun AircobHeroArtwork(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Fit the complete 360 × 280 composition to both dimensions. The previous
            // width-only scale left excessive empty space on compact and tall phones.
            val unit = minOf(w / 360f, h / 280f)
            val originX = (w - 360f * unit) / 2f
            val originY = (h - 280f * unit) / 2f
            fun u(value: Float) = value * unit
            fun p(x: Float, y: Float) = Offset(originX + u(x), originY + u(y))

            // Soft atmospheric field ties the four story cards into one composition.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFEDE7FA), Color(0x00EDE7FA)),
                    center = p(180f, 151f),
                    radius = u(165f)
                ),
                radius = u(165f),
                center = p(180f, 151f)
            )

            // Delicate orbit arcs behind the collage.
            drawCircle(
                color = Color(0x267C67A9),
                radius = u(111f),
                center = p(180f, 151f),
                style = Stroke(width = u(1f))
            )
            drawCircle(
                color = Color(0x1C7C67A9),
                radius = u(132f),
                center = p(180f, 151f),
                style = Stroke(width = u(1f))
            )

            // Music card — upper left.
            card(28f, 34f, 112f, 91f, 22f, Color(0xFFFFF9F1), Color(0xFFF2DCC8), unit, originX, originY)
            drawCircle(Color(0xFFE7B98F), u(17f), p(56f, 61f))
            // Vinyl grooves.
            drawCircle(Color(0xFF9C6C55), u(12f), p(56f, 61f), style = Stroke(u(1f)))
            drawCircle(Color(0xFF9C6C55), u(6f), p(56f, 61f), style = Stroke(u(1f)))
            drawCircle(Color(0xFFFFF5E9), u(2.3f), p(56f, 61f))
            // Sound bars.
            listOf(9f, 17f, 26f, 19f, 12f).forEachIndexed { i, bar ->
                drawRoundRect(
                    color = Color(0xFFB67B62),
                    topLeft = p(79f + i * 8f, 83f - bar / 2),
                    size = Size(u(4f), u(bar)),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(u(2f))
                )
            }

            // Technology card — upper right.
            card(220f, 27f, 112f, 96f, 22f, Color(0xFFF2F5FF), Color(0xFFDCE4FA), unit, originX, originY)
            drawRoundRect(
                color = Color(0xFF6579B5),
                topLeft = p(244f, 49f),
                size = Size(u(63f), u(43f)),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(u(8f)),
                style = Stroke(width = u(2f))
            )
            val code = Path().apply {
                moveTo(p(261f, 62f).x, p(261f, 62f).y)
                lineTo(p(254f, 70f).x, p(254f, 70f).y)
                lineTo(p(261f, 78f).x, p(261f, 78f).y)
                moveTo(p(278f, 62f).x, p(278f, 62f).y)
                lineTo(p(285f, 70f).x, p(285f, 70f).y)
                lineTo(p(278f, 78f).x, p(278f, 78f).y)
                moveTo(p(273f, 59f).x, p(273f, 59f).y)
                lineTo(p(267f, 81f).x, p(267f, 81f).y)
            }
            drawPath(code, Color(0xFF6579B5), style = Stroke(width = u(2.2f), cap = StrokeCap.Round))
            drawCircle(Color(0xFF9DAAD1), u(2f), p(253f, 100f))
            drawLine(Color(0xFF9DAAD1), p(260f, 100f), p(296f, 100f), u(2f), StrokeCap.Round)

            // Business / creative project card — lower left.
            card(16f, 157f, 120f, 101f, 23f, Color(0xFFF1F8F3), Color(0xFFD8EBDD), unit, originX, originY)
            drawRoundRect(
                color = Color(0xFF6D9C7C),
                topLeft = p(42f, 179f),
                size = Size(u(67f), u(49f)),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(u(8f))
            )
            drawRoundRect(
                color = Color(0xFFF8FFFA),
                topLeft = p(49f, 187f),
                size = Size(u(53f), u(34f)),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(u(4f))
            )
            drawLine(Color(0xFF6D9C7C), p(56f, 197f), p(94f, 197f), u(2f), StrokeCap.Round)
            drawLine(Color(0xFFB0CDB7), p(56f, 204f), p(87f, 204f), u(2f), StrokeCap.Round)
            drawLine(Color(0xFFB0CDB7), p(56f, 211f), p(78f, 211f), u(2f), StrokeCap.Round)
            drawCircle(Color(0xFFFFD18B), u(7f), p(106f, 181f))

            // Daily life / planning card — lower right.
            card(224f, 160f, 120f, 100f, 23f, Color(0xFFFFF4F4), Color(0xFFF3DEDF), unit, originX, originY)
            drawRoundRect(
                color = Color(0xFFFFFFFF),
                topLeft = p(246f, 177f),
                size = Size(u(75f), u(66f)),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(u(9f))
            )
            drawRoundRect(
                color = Color(0xFFE8A6A9),
                topLeft = p(246f, 177f),
                size = Size(u(75f), u(15f)),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(u(8f))
            )
            for (row in 0..2) {
                val yy = 202f + row * 12f
                drawCircle(Color(0xFF7D9E83), u(3f), p(257f, yy))
                drawLine(Color(0xFFD4D8D5), p(266f, yy), p(307f - row * 5f, yy), u(2f), StrokeCap.Round)
            }

            // Soft connector threads: the four domains meet at the same centre.
            val connector = Color(0x667D6AA8)
            drawLine(connector, p(128f, 112f), p(151f, 132f), u(1.4f), StrokeCap.Round)
            drawLine(connector, p(235f, 112f), p(209f, 132f), u(1.4f), StrokeCap.Round)
            drawLine(connector, p(130f, 184f), p(151f, 170f), u(1.4f), StrokeCap.Round)
            drawLine(connector, p(231f, 185f), p(209f, 170f), u(1.4f), StrokeCap.Round)

            // Central provisional AI presence: layered pearl, violet core and waveform.
            drawCircle(Color(0x1A51447C), u(48f), p(180f, 151f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFE7E0F7), Color(0xFFD1C4EE)),
                    center = p(166f, 136f),
                    radius = u(52f)
                ),
                radius = u(42f),
                center = p(180f, 151f)
            )
            drawCircle(
                color = Color(0xFFB6A3DC),
                radius = u(29f),
                center = p(180f, 151f),
                style = Stroke(width = u(1f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF9C82CE), Color(0xFF69558F), Color(0xFF4E416F)),
                    center = p(170f, 140f),
                    radius = u(34f)
                ),
                radius = u(25f),
                center = p(180f, 151f)
            )
            // Waveform pulses across the centre.
            val wave = listOf(7f, 12f, 18f, 11f, 22f, 12f, 17f, 9f, 6f)
            var x = 155f
            wave.forEachIndexed { index, height ->
                drawRoundRect(
                    color = Color(0xFFF9F6FF),
                    topLeft = p(x, 151f - height / 2),
                    size = Size(u(2.6f), u(height)),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(u(2f))
                )
                x += 6.2f
            }

            // Small light glints, intentionally restrained.
            drawCircle(Color(0xFFB59FD9), u(3f), p(180f, 96f))
            drawCircle(Color(0xFFDFC5A7), u(2.5f), p(151f, 208f))
            drawCircle(Color(0xFFB9C6E7), u(2.5f), p(205f, 207f))
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.card(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    radius: Float,
    fill: Color,
    edge: Color,
    unit: Float,
    originX: Float,
    originY: Float
) {
    val topLeft = Offset(originX + x * unit, originY + y * unit)
    val cardSize = Size(width * unit, height * unit)
    drawRoundRect(
        color = Color(0x120D1630),
        topLeft = Offset(topLeft.x, topLeft.y + 4f * unit),
        size = cardSize,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * unit)
    )
    drawRoundRect(
        color = fill,
        topLeft = topLeft,
        size = cardSize,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * unit)
    )
    drawRoundRect(
        color = edge,
        topLeft = topLeft,
        size = cardSize,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * unit),
        style = Stroke(width = 0.8f * unit)
    )
}
