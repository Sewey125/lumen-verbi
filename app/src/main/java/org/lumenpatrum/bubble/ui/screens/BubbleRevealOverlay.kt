package org.lumenpatrum.bubble.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.lumenpatrum.bubble.data.CatholicWordEntry
import org.lumenpatrum.bubble.data.DepthLayer
import org.lumenpatrum.bubble.ui.components.DepthDiveCard

/**
 * Full-screen luminous bloom wrapper that expands the DepthDiveCard right out from
 * the bubble's normalized screen origin (originFractionX, originFractionY).
 */
@Composable
fun BubbleRevealOverlay(
    entry: CatholicWordEntry,
    relatedEntries: List<CatholicWordEntry>,
    isFavorite: Boolean,
    depth: DepthLayer,
    onDepthChange: (DepthLayer) -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onNewBubble: () -> Unit,
    onOpenRelated: (CatholicWordEntry) -> Unit,
    onDismissFinished: () -> Unit,
    originFractionX: Float = 0.5f,
    originFractionY: Float = 0.4f,
    isSystemOverlay: Boolean = false
) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
        )
    }

    val closeWithAnimation: () -> Unit = {
        scope.launch {
            progress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
            onDismissFinished()
        }
    }

    val p = progress.value
    val pivot = TransformOrigin(
        pivotFractionX = originFractionX.coerceIn(0.08f, 0.92f),
        pivotFractionY = originFractionY.coerceIn(0.08f, 0.92f)
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0F1A).copy(alpha = 0.62f * p))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { closeWithAnimation() }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    val scale = 0.16f + 0.84f * p
                    scaleX = scale
                    scaleY = scale
                    alpha = (p * 1.25f).coerceIn(0f, 1f)
                    transformOrigin = pivot
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* consume backdrop taps inside card */ }
        ) {
            DepthDiveCard(
                entry = entry,
                relatedEntries = relatedEntries,
                isFavorite = isFavorite,
                depth = depth,
                onDepthChange = onDepthChange,
                onToggleFavorite = onToggleFavorite,
                onShare = onShare,
                onNewBubble = onNewBubble,
                onOpenRelated = onOpenRelated,
                onClose = closeWithAnimation,
                isOverlayMode = isSystemOverlay
            )
        }
    }
}
