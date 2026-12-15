package com.koledev.aircob.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/** Visual state of Aircob's identity orb. */
enum class AircobOrbState { IDLE, LISTENING, THINKING, SPEAKING }

/**
 * Aircob's glass-core identity orb.
 *
 * The rendering is intentionally procedural: it stays crisp at every size and
 * requires no bitmap assets. All appearances across Home, Chat and onboarding
 * share this component, so the visual identity remains consistent.
 */
@Composable
fun AircobOrb(
    modifier: Modifier = Modifier,
    size: Dp = 116.dp,
    state: AircobOrbState = AircobOrbState.IDLE,
    audioLevel: Float = 0f,
    onClick: () -> Unit = {}
) {
    val primary = MaterialTheme.colorScheme.primary
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 1.035f else 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 380f),
        label = "aircob-orb-press-scale"
    )
    val motion = rememberInfiniteTransition(label = "aircob-glass-orb")
    val cycleMs = when (state) {
        AircobOrbState.IDLE -> 9200
        AircobOrbState.LISTENING -> 2600
        AircobOrbState.THINKING -> 4200
        AircobOrbState.SPEAKING -> 1800
    }
    val phase by motion.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(cycleMs, easing = LinearEasing), RepeatMode.Restart),
        label = "orb-fluid-phase"
    )
    val rotation by motion.animateFloat(
        -12f, 348f,
        infiniteRepeatable(tween(cycleMs * 2, easing = LinearEasing), RepeatMode.Restart),
        label = "orb-inner-rotation"
    )
    val level = audioLevel.coerceIn(0f, 1f)
    val pulse = when (state) {
        AircobOrbState.IDLE -> 0.012f
        AircobOrbState.LISTENING -> 0.030f
        AircobOrbState.THINKING -> 0.020f
        AircobOrbState.SPEAKING -> 0.018f + level * 0.035f
    }
    val breathing = 1f + sin(phase * 2f * PI).toFloat() * pulse

    Box(
        modifier = modifier.size(size).scale(breathing * pressScale)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .semantics { contentDescription = "Aircob luminous glass AI orb, ${state.name.lowercase()}" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(size)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val diameter = minOf(this.size.width, this.size.height)
            val radius = diameter * 0.435f
            val shellRadius = radius * 0.985f
            val coreRadius = radius * 0.755f

            // Aircob's original blue/teal identity remains dominant. Violet is
            // used only as a subtle refracted highlight, not a palette change.
            val navy = Color(0xFF123B58)
            val blue = androidx.compose.ui.graphics.lerp(primary, Color(0xFF247FB0), 0.38f)
            val teal = Color(0xFF54D8D2)
            val ice = Color(0xFFEAFBFF)
            val violet = Color(0xFF9B8CFF)
            val pink = Color(0xFFFFB8D7)

            // Diffused light behind the glass.
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(primary.copy(alpha = 0.20f), teal.copy(alpha = 0.075f), Color.Transparent),
                    center = center,
                    radius = radius * 1.42f
                ),
                radius = radius * 1.42f,
                center = center
            )

            // Outer sphere: cool glass body, layered rim and a soft refractive edge.
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color.White.copy(alpha = 0.74f),
                    0.48f to Color(0xFFDDF8FF).copy(alpha = 0.26f),
                    0.82f to blue.copy(alpha = 0.11f),
                    1.0f to Color(0xFFB9EAF4).copy(alpha = 0.24f),
                    center = Offset(center.x - radius * 0.38f, center.y - radius * 0.50f),
                    radius = radius * 2.0f
                ),
                radius = shellRadius,
                center = center
            )
            drawCircle(
                color = ice.copy(alpha = 0.72f),
                radius = shellRadius,
                center = center,
                style = Stroke(width = diameter * 0.018f)
            )
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(
                        teal.copy(alpha = 0.68f), Color.White.copy(alpha = 0.10f),
                        violet.copy(alpha = 0.24f), Color.White.copy(alpha = 0.70f),
                        teal.copy(alpha = 0.68f)
                    ),
                    center
                ),
                radius = shellRadius * 0.965f,
                center = center,
                style = Stroke(width = diameter * 0.012f)
            )

            // Everything below is clipped to the spherical glass boundary.
            val sphereClip = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        center.x - shellRadius * 0.94f,
                        center.y - shellRadius * 0.94f,
                        center.x + shellRadius * 0.94f,
                        center.y + shellRadius * 0.94f
                    )
                )
            }
            clipPath(sphereClip) {
                // Deep, luminous inner volume.
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFF6DA9C9),
                        0.42f to blue,
                        0.78f to navy,
                        1.0f to Color(0xFF071F35),
                        center = Offset(center.x - coreRadius * 0.34f, center.y - coreRadius * 0.44f),
                        radius = coreRadius * 1.72f
                    ),
                    radius = coreRadius,
                    center = center
                )

                // A broad curved energy ribbon gives the orb the flowing,
                // layered inner form of the supplied glass reference.
                rotate(rotation * 0.42f, center) {
                    val ribbon = Path().apply {
                        moveTo(center.x - coreRadius * 1.08f, center.y - coreRadius * 0.60f)
                        cubicTo(
                            center.x - coreRadius * 0.42f, center.y - coreRadius * 1.18f,
                            center.x + coreRadius * 0.30f, center.y - coreRadius * 1.05f,
                            center.x + coreRadius * 0.92f, center.y - coreRadius * 0.36f
                        )
                        cubicTo(
                            center.x + coreRadius * 0.52f, center.y + coreRadius * 0.28f,
                            center.x - coreRadius * 0.08f, center.y + coreRadius * 0.92f,
                            center.x - coreRadius * 0.84f, center.y + coreRadius * 0.52f
                        )
                        cubicTo(
                            center.x - coreRadius * 1.18f, center.y + coreRadius * 0.20f,
                            center.x - coreRadius * 1.20f, center.y - coreRadius * 0.20f,
                            center.x - coreRadius * 1.08f, center.y - coreRadius * 0.60f
                        )
                        close()
                    }
                    drawPath(
                        ribbon,
                        Brush.linearGradient(
                            listOf(
                                teal.copy(alpha = 0.86f),
                                Color(0xFF4D9EEB).copy(alpha = 0.94f),
                                violet.copy(alpha = 0.48f),
                                blue.copy(alpha = 0.18f)
                            ),
                            start = Offset(center.x - coreRadius, center.y - coreRadius),
                            end = Offset(center.x + coreRadius, center.y + coreRadius)
                        )
                    )
                }

                // A second translucent crescent slides independently, creating
                // parallax and the impression of curved glass layers.
                rotate(-rotation * 0.30f + 38f, center) {
                    drawOval(
                        brush = Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.72f),
                                teal.copy(alpha = 0.48f),
                                Color(0xFF5E9FEA).copy(alpha = 0.10f)
                            ),
                            start = Offset(center.x - coreRadius, center.y - coreRadius),
                            end = Offset(center.x + coreRadius, center.y + coreRadius)
                        ),
                        topLeft = Offset(center.x - coreRadius * 1.02f, center.y - coreRadius * 0.82f),
                        size = Size(coreRadius * 0.62f, coreRadius * 1.78f)
                    )
                }

                // Soft colour refraction near the lower edge.
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(teal.copy(alpha = 0.62f), teal.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(center.x + coreRadius * 0.40f, center.y + coreRadius * 0.72f),
                        radius = coreRadius * 0.92f
                    ),
                    radius = coreRadius * 0.92f,
                    center = Offset(center.x + coreRadius * 0.40f, center.y + coreRadius * 0.72f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(pink.copy(alpha = 0.22f), violet.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(center.x - coreRadius * 0.42f, center.y + coreRadius * 0.34f),
                        radius = coreRadius * 0.88f
                    ),
                    radius = coreRadius * 0.88f,
                    center = Offset(center.x - coreRadius * 0.42f, center.y + coreRadius * 0.34f)
                )

                // Moving specular sheen; deliberately broad and feathered,
                // never a hard rotating radar ring.
                rotate(rotation, center) {
                    drawOval(
                        brush = Brush.linearGradient(
                            listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.04f),
                                Color.White.copy(alpha = 0.42f),
                                Color.White.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            start = Offset(center.x - coreRadius, center.y),
                            end = Offset(center.x + coreRadius, center.y)
                        ),
                        topLeft = Offset(center.x - coreRadius * 0.18f, center.y - coreRadius * 1.05f),
                        size = Size(coreRadius * 0.38f, coreRadius * 2.10f)
                    )
                }
            }

            // Inner glass boundary and soft, offset studio reflections.
            drawCircle(
                color = Color.White.copy(alpha = 0.23f),
                radius = coreRadius * 0.985f,
                center = center,
                style = Stroke(width = diameter * 0.009f)
            )
            drawOval(
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.68f), Color.White.copy(alpha = 0.02f)),
                    start = Offset(center.x - radius * 0.78f, center.y - radius * 0.72f),
                    end = Offset(center.x - radius * 0.20f, center.y + radius * 0.12f)
                ),
                topLeft = Offset(center.x - radius * 0.78f, center.y - radius * 0.79f),
                size = Size(radius * 0.18f, radius * 0.78f)
            )
            drawArc(
                color = Color.White.copy(alpha = 0.58f),
                startAngle = 204f,
                sweepAngle = 72f,
                useCenter = false,
                topLeft = Offset(center.x - shellRadius * 0.91f, center.y - shellRadius * 0.91f),
                size = Size(shellRadius * 1.82f, shellRadius * 1.82f),
                style = Stroke(width = diameter * 0.014f, cap = StrokeCap.Round)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.90f), Color.White.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(center.x - radius * 0.43f, center.y - radius * 0.52f),
                    radius = radius * 0.22f
                ),
                radius = radius * 0.22f,
                center = Offset(center.x - radius * 0.43f, center.y - radius * 0.52f)
            )
        }
    }
}
