package org.lumenpatrum.bubble.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.lumenpatrum.bubble.ui.theme.LocalLumenColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Luminous floating pearl bubble hero for the in-app Sanctuary screen.
 * Leads with the Catholic Bible reference inside the pearl; touching it opens
 * Sacred Scripture first, with CCC and Church Father explanations waiting deeper inside.
 */
@Composable
fun PearlBubbleHero(
    previewLabel: String,
    referenceHint: String,
    onTouchBubble: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 232.dp
) {
    val colors = LocalLumenColors.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "pearlBreath")
    val breath by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val drift by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "pressScale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size + 52.dp)
            .graphicsLayer {
                translationY = drift * 7.dp.toPx()
                scaleX = pressScale
                scaleY = pressScale
            }
            .semantics {
                contentDescription = "Floating Catholic Bible pearl. Touch to open $referenceHint, then dig inside for CCC and Church Fathers."
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onTouchBubble()
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val sphereR = size.toPx() * 0.44f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.gold.copy(alpha = 0.24f + 0.14f * breath),
                        colors.gold.copy(alpha = 0.06f + 0.05f * breath),
                        Color.Transparent
                    ),
                    center = center,
                    radius = sphereR * (1.56f + 0.14f * breath)
                ),
                radius = sphereR * (1.56f + 0.14f * breath),
                center = center
            )

            val ringScales = listOf(1.14f, 1.28f, 1.42f)
            ringScales.forEachIndexed { idx, scale ->
                drawCircle(
                    color = colors.gold.copy(alpha = (0.28f - idx * 0.07f) + 0.06f * breath),
                    radius = sphereR * (scale + 0.02f * breath),
                    center = center,
                    style = Stroke(width = (1.3f - idx * 0.2f).dp.toPx())
                )
            }

            val orbitRadius = sphereR * 1.28f
            val rad1 = Math.toRadians(orbitAngle.toDouble())
            val rad2 = Math.toRadians((orbitAngle + 180f).toDouble())
            drawCircle(
                color = colors.gold.copy(alpha = 0.72f),
                radius = 3.2.dp.toPx(),
                center = Offset(
                    center.x + (cos(rad1) * orbitRadius).toFloat(),
                    center.y + (sin(rad1) * orbitRadius).toFloat()
                )
            )
            drawCircle(
                color = colors.pearlTop.copy(alpha = if (colors.isDark) 0.55f else 0.9f),
                radius = 2.4.dp.toPx(),
                center = Offset(
                    center.x + (cos(rad2) * orbitRadius * 0.89f).toFloat(),
                    center.y + (sin(rad2) * orbitRadius * 0.89f).toFloat()
                )
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0C1220).copy(alpha = if (colors.isDark) 0.55f else 0.20f),
                        Color.Transparent
                    ),
                    center = Offset(center.x, center.y + sphereR * 0.22f),
                    radius = sphereR * 1.12f
                ),
                radius = sphereR * 1.12f,
                center = Offset(center.x, center.y + sphereR * 0.22f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.pearlTop.copy(alpha = 0.98f),
                        colors.pearlMid.copy(alpha = 0.94f),
                        colors.pearlEdge.copy(alpha = 0.90f),
                        if (colors.isDark) Color(0xFF7B6F84).copy(alpha = 0.92f)
                        else Color(0xFFB5A495).copy(alpha = 0.86f)
                    ),
                    center = Offset(center.x - sphereR * 0.26f, center.y - sphereR * 0.28f),
                    radius = sphereR * 1.48f
                ),
                radius = sphereR,
                center = center
            )

            drawCircle(
                color = Color.White.copy(alpha = 0.58f),
                radius = sphereR * 0.89f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            drawCircle(
                color = colors.gold.copy(alpha = 0.65f + 0.22f * breath),
                radius = sphereR,
                center = center,
                style = Stroke(width = 1.8.dp.toPx())
            )

            rotate(degrees = -30f, pivot = Offset(center.x - sphereR * 0.34f, center.y - sphereR * 0.42f)) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.68f),
                    topLeft = Offset(center.x - sphereR * 0.52f, center.y - sphereR * 0.51f),
                    size = Size(sphereR * 0.38f, sphereR * 0.16f),
                    cornerRadius = CornerRadius(sphereR * 0.1f, sphereR * 0.1f)
                )
            }

            val crossY = center.y - sphereR * 0.52f
            val crossStroke = 1.9.dp.toPx()
            drawLine(
                color = Color(0xFF28344E).copy(alpha = 0.72f),
                start = Offset(center.x, crossY - 10.dp.toPx()),
                end = Offset(center.x, crossY + 12.dp.toPx()),
                strokeWidth = crossStroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF28344E).copy(alpha = 0.72f),
                start = Offset(center.x - 7.dp.toPx(), crossY - 3.dp.toPx()),
                end = Offset(center.x + 7.dp.toPx(), crossY - 3.dp.toPx()),
                strokeWidth = crossStroke,
                cap = StrokeCap.Round
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 42.dp)
                .padding(top = 18.dp)
        ) {
            Text(
                text = referenceHint,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontSize = 19.sp,
                    lineHeight = 24.sp
                ),
                color = Color(0xFF1D273B),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = previewLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                color = Color(0xFF6B532A),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
