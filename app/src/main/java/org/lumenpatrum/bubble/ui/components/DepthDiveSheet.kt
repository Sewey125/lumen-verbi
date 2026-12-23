package org.lumenpatrum.bubble.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.lumenpatrum.bubble.R
import org.lumenpatrum.bubble.data.CatholicWordEntry
import org.lumenpatrum.bubble.data.DepthLayer
import org.lumenpatrum.bubble.ui.theme.LocalLumenColors
import org.lumenpatrum.bubble.ui.theme.QuoteItalicStyle

/**
 * Scripture-first 5-layer "digging inside the bubble" reading card:
 *   1. Word of God       — Comforting Catholic Bible verse (primary priority!)
 *   2. Catechism (CCC)   — Teaching of the Catholic Church (if user wants more detail)
 *   3. Church Fathers    — Early Church Father explaining and illuminating the verse
 *   4. Deeper Study      — Original Hebrew/Greek/Latin term, setting, insights, cross-references
 *   5. Prayer & Sources  — Meditation, breathing halo, prayer, citations & kindred verses
 */
@Composable
fun DepthDiveCard(
    entry: CatholicWordEntry,
    relatedEntries: List<CatholicWordEntry>,
    isFavorite: Boolean,
    depth: DepthLayer,
    onDepthChange: (DepthLayer) -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onNewBubble: () -> Unit,
    onOpenRelated: (CatholicWordEntry) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    isOverlayMode: Boolean = false
) {
    val colors = LocalLumenColors.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    LaunchedEffect(depth, entry.id) {
        scrollState.scrollTo(0)
    }

    BackHandler {
        val prev = depth.previous()
        if (prev != null) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onDepthChange(prev)
        } else {
            onClose()
        }
    }

    val chamberColor by animateColorAsState(
        targetValue = colors.depthTints[(depth.level - 1).coerceIn(0, colors.depthTints.lastIndex)],
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "chamberColor"
    )

    val diveIn: () -> Unit = {
        val next = depth.next()
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onDepthChange(next ?: DepthLayer.SCRIPTURE)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 440.dp, max = 690.dp),
        shape = RoundedCornerShape(32.dp),
        color = chamberColor,
        tonalElevation = 0.dp,
        shadowElevation = if (isOverlayMode) 22.dp else 10.dp,
        border = BorderStroke(
            width = 1.2.dp,
            color = colors.gold.copy(alpha = 0.28f + depth.level * 0.06f)
        )
    ) {
        Box {
            Canvas(modifier = Modifier.matchParentSize()) {
                val cx = size.width * 0.5f
                val cy = size.height * 0.48f
                val baseR = size.minDimension * 0.34f
                for (i in 0 until depth.level) {
                    val radius = baseR + i * 38.dp.toPx()
                    drawCircle(
                        color = colors.gold.copy(alpha = (0.11f - i * 0.014f).coerceAtLeast(0.03f)),
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.gold.copy(alpha = if (colors.isDark) 0.14f else 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(cx, 0f),
                        radius = size.width * 0.78f
                    ),
                    radius = size.width * 0.78f,
                    center = Offset(cx, 0f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (depth.previous() != null) {
                            RoundIconChip(
                                iconRes = R.drawable.ic_back,
                                contentDescription = "Step outward to ${depth.previous()?.title}",
                                onClick = {
                                    depth.previous()?.let {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDepthChange(it)
                                    }
                                }
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.goldSoft)
                                .border(0.8.dp, colors.gold.copy(alpha = 0.35f), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = entry.moodLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                                color = colors.gold
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RoundIconChip(
                            iconRes = if (isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline,
                            tint = if (isFavorite) colors.crimson else colors.secondaryText,
                            contentDescription = if (isFavorite) "Remove from saved verses" else "Save this verse",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleFavorite()
                            }
                        )
                        RoundIconChip(
                            iconRes = R.drawable.ic_share,
                            contentDescription = "Share Catholic Bible verse",
                            onClick = onShare
                        )
                        RoundIconChip(
                            iconRes = R.drawable.ic_close,
                            contentDescription = "Return to bubble",
                            onClick = onClose
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "LAYER ${depth.level} OF ${DepthLayer.TOTAL}  ·  ${depth.title.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.05.sp),
                        color = colors.mutedText
                    )
                    Text(
                        text = entry.testament.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(scrollState)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = depth != DepthLayer.PRAYER_SOURCES
                        ) { diveIn() }
                ) {
                    AnimatedContent(
                        targetState = Pair(entry, depth),
                        transitionSpec = {
                            val goingDeeper = targetState.second.level >= initialState.second.level
                            val enterScale = if (goingDeeper) 0.91f else 1.07f
                            val exitScale = if (goingDeeper) 1.06f else 0.92f
                            (fadeIn(tween(340, easing = FastOutSlowInEasing)) +
                                scaleIn(
                                    initialScale = enterScale,
                                    animationSpec = tween(380, easing = FastOutSlowInEasing)
                                )) togetherWith (
                                fadeOut(tween(220)) +
                                    scaleOut(
                                        targetScale = exitScale,
                                        animationSpec = tween(260)
                                    )
                                )
                        },
                        label = "depthDiveTransition"
                    ) { (currentEntry, currentLayer) ->
                        when (currentLayer) {
                            DepthLayer.SCRIPTURE -> LayerOneScripture(entry = currentEntry)
                            DepthLayer.CATECHISM -> LayerTwoCatechism(entry = currentEntry)
                            DepthLayer.FATHERS -> LayerThreeChurchFather(entry = currentEntry)
                            DepthLayer.STUDY -> LayerFourDeeperStudy(entry = currentEntry)
                            DepthLayer.PRAYER_SOURCES -> LayerFivePrayerAndSources(
                                entry = currentEntry,
                                relatedEntries = relatedEntries,
                                onOpenRelated = { related ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenRelated(related)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                PearlDepthBar(
                    currentDepth = depth,
                    onSelectDepth = { selected ->
                        if (selected != depth) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDepthChange(selected)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(role = Role.Button) { diveIn() },
                        shape = RoundedCornerShape(18.dp),
                        color = if (depth == DepthLayer.PRAYER_SOURCES) colors.surfaceElevated else colors.gold,
                        border = if (depth == DepthLayer.PRAYER_SOURCES) {
                            BorderStroke(1.dp, colors.gold.copy(alpha = 0.45f))
                        } else null
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp)
                        ) {
                            Icon(
                                painter = painterResource(
                                    if (depth == DepthLayer.PRAYER_SOURCES) R.drawable.ic_back
                                    else R.drawable.ic_layers
                                ),
                                contentDescription = null,
                                tint = if (depth == DepthLayer.PRAYER_SOURCES) colors.gold else {
                                    if (colors.isDark) Color(0xFF131924) else Color(0xFFFFFCF5)
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = depth.whisperCue,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.2.sp
                                ),
                                color = if (depth == DepthLayer.PRAYER_SOURCES) colors.primaryText else {
                                    if (colors.isDark) Color(0xFF131924) else Color(0xFFFFFCF5)
                                }
                            )
                        }
                    }

                    RoundIconChip(
                        iconRes = R.drawable.ic_refresh,
                        contentDescription = "Open another Catholic Bible verse",
                        size = 44.dp,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onNewBubble()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LayerOneScripture(entry: CatholicWordEntry) {
    val colors = LocalLumenColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_cross_light),
            contentDescription = null,
            tint = colors.gold.copy(alpha = 0.88f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "“${entry.verseText}”",
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = if (entry.verseText.length > 170) 21.sp else 25.sp,
                lineHeight = if (entry.verseText.length > 170) 31.sp else 35.sp
            ),
            color = colors.primaryText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        HorizontalDivider(
            modifier = Modifier.width(68.dp),
            thickness = 1.dp,
            color = colors.gold.copy(alpha = 0.50f)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = entry.displayReference,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontSize = 19.sp
            ),
            color = colors.primaryText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = entry.translation,
            style = MaterialTheme.typography.labelMedium,
            color = colors.mutedText,
            textAlign = TextAlign.Center
        )
        if (!entry.verseNote.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = entry.verseNote,
                style = QuoteItalicStyle.copy(fontSize = 13.5.sp, lineHeight = 20.sp),
                color = colors.secondaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        // Quiet preview pills hinting at optional deeper Catholic explanations
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            SubtleHintPill(text = entry.catechism.reference)
            SubtleHintPill(text = entry.fatherWitness.name.substringBefore(" of "))
        }
    }
}

@Composable
private fun LayerTwoCatechism(entry: CatholicWordEntry) {
    val colors = LocalLumenColors.current
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = "CATECHISM OF THE CATHOLIC CHURCH",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
            color = colors.gold
        )
        Text(
            text = entry.catechism.heading,
            style = MaterialTheme.typography.headlineSmall,
            color = colors.primaryText
        )
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.goldSoft)
                .border(0.8.dp, colors.gold.copy(alpha = 0.35f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = "${entry.catechism.reference}  ·  On ${entry.shortReference}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.gold
            )
        }

        InfoPlate(
            eyebrow = "CHURCH TEACHING",
            body = entry.catechism.summary,
            accentBorder = true
        )

        if (!entry.catechism.excerpt.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.goldSoft,
                border = BorderStroke(0.9.dp, colors.gold.copy(alpha = 0.38f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "FROM THE CATECHISM",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                        color = colors.gold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "“${entry.catechism.excerpt}”",
                        style = QuoteItalicStyle.copy(fontSize = 15.5.sp, lineHeight = 23.sp),
                        color = colors.primaryText
                    )
                }
            }
        }

        Text(
            text = "Want an ancient saint's voice on this verse? Touch to hear the Church Fathers.",
            style = QuoteItalicStyle.copy(fontSize = 13.sp),
            color = colors.gold.copy(alpha = 0.88f)
        )
    }
}

@Composable
private fun LayerThreeChurchFather(entry: CatholicWordEntry) {
    val colors = LocalLumenColors.current
    val father = entry.fatherWitness
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = "CHURCH FATHER ON ${entry.shortReference.uppercase()}",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
            color = colors.gold
        )
        Column {
            Text(
                text = father.name,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.primaryText
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${father.title}  ·  ${father.era}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.secondaryText
            )
            Text(
                text = "${father.seeOrCity}  ·  ${father.tradition}  ·  Feast: ${father.feastDay}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedText
            )
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = colors.goldSoft,
            border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.42f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "“${father.quote}”",
                    style = QuoteItalicStyle.copy(fontSize = 17.sp, lineHeight = 26.sp),
                    color = colors.primaryText
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "— ${father.workTitle}, ${father.citation}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.gold
                )
            }
        }

        InfoPlate(
            eyebrow = "HOW HE UNLOCKS THIS VERSE",
            body = father.howHeIlluminates
        )
    }
}

@Composable
private fun LayerFourDeeperStudy(entry: CatholicWordEntry) {
    val colors = LocalLumenColors.current
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        InfoPlate(
            eyebrow = "BIBLICAL SETTING · ${entry.book.uppercase()}",
            body = entry.biblicalContext
        )

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colors.goldSoft,
            border = BorderStroke(0.9.dp, colors.gold.copy(alpha = 0.42f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "KEY WORD · ${entry.languageGem.language.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                    color = colors.gold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = entry.languageGem.original,
                    style = QuoteItalicStyle.copy(
                        fontSize = 18.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = colors.primaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = entry.languageGem.transliteration,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mutedText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = entry.languageGem.literalMeaning,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText
                )
            }
        }

        Text(
            text = "UNPACKING THE VERSE",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
            color = colors.mutedText
        )
        entry.phraseInsights.forEach { insight ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 7.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(colors.gold)
                )
                Column {
                    Text(
                        text = "“${insight.phrase}”",
                        style = QuoteItalicStyle.copy(
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = colors.primaryText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = insight.reflection,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText
                    )
                }
            }
        }

        Text(
            text = "ECHOES ACROSS THE CATHOLIC BIBLE",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
            color = colors.mutedText
        )
        entry.crossReferences.forEach { verse ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surface.copy(alpha = 0.72f),
                border = BorderStroke(0.8.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = verse.reference,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.gold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "“${verse.text}”",
                        style = QuoteItalicStyle.copy(fontSize = 14.5.sp, lineHeight = 21.sp),
                        color = colors.primaryText
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LayerFivePrayerAndSources(
    entry: CatholicWordEntry,
    relatedEntries: List<CatholicWordEntry>,
    onOpenRelated: (CatholicWordEntry) -> Unit
) {
    val colors = LocalLumenColors.current
    var breathingActive by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        InfoPlate(
            eyebrow = "LECTIO · SIT WITH THE WORD",
            body = entry.meditation
        )

        BreathingPrayerRing(
            active = breathingActive,
            onToggle = { breathingActive = !breathingActive }
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = colors.goldSoft,
            border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "A SHORT PRAYER",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = colors.gold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = entry.prayer,
                    style = QuoteItalicStyle.copy(fontSize = 16.sp, lineHeight = 25.sp),
                    color = colors.primaryText,
                    textAlign = TextAlign.Center
                )
            }
        }

        InfoPlate(
            eyebrow = "ONE SMALL STEP TODAY",
            body = entry.practiceStep
        )

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.surface.copy(alpha = 0.78f),
            border = BorderStroke(0.8.dp, colors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.padding(15.dp)
            ) {
                Text(
                    text = "SOURCES",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = colors.gold
                )
                Text(
                    text = "Scripture: ${entry.displayReference} (${entry.translation})",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primaryText
                )
                Text(
                    text = "Catechism: ${entry.catechism.reference} — ${entry.catechism.heading}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText
                )
                Text(
                    text = "Church Father: ${entry.fatherWitness.name}, ${entry.fatherWitness.workTitle} (${entry.fatherWitness.citation})",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText
                )
                Text(
                    text = entry.fatherWitness.translationNote,
                    style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                    color = colors.mutedText
                )
            }
        }

        if (relatedEntries.isNotEmpty()) {
            Text(
                text = "MORE COMFORTING VERSES",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                color = colors.mutedText
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                relatedEntries.forEach { related ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.surfaceElevated,
                        border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(role = Role.Button) { onOpenRelated(related) }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = related.shortReference,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 14.5.sp
                                ),
                                color = colors.primaryText
                            )
                            Text(
                                text = "${related.moodLabel} · ${related.testament.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubtleHintPill(text: String) {
    val colors = LocalLumenColors.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(colors.surfaceElevated.copy(alpha = 0.9f))
            .border(0.7.dp, colors.cardBorder, CircleShape)
            .padding(horizontal = 11.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = colors.secondaryText
        )
    }
}

@Composable
private fun BreathingPrayerRing(
    active: Boolean,
    onToggle: () -> Unit
) {
    val colors = LocalLumenColors.current
    val transition = rememberInfiniteTransition(label = "prayerBreath")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val phase = if (active) pulse else 0.18f
    val label = when {
        !active -> "Tap to breathe quietly with the Word"
        pulse > 0.5f -> "Breathe in gently · Receive His peace"
        else -> "Breathe out slowly · Rest in His Word"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface.copy(alpha = 0.65f),
        border = BorderStroke(0.8.dp, colors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(role = Role.Button) { onToggle() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(44.dp)
            ) {
                Canvas(modifier = Modifier.size(44.dp)) {
                    val maxR = size.minDimension * 0.48f
                    drawCircle(
                        color = colors.gold.copy(alpha = 0.20f + 0.18f * phase),
                        radius = maxR * (0.62f + 0.36f * phase)
                    )
                    drawCircle(
                        color = colors.gold.copy(alpha = 0.72f),
                        radius = maxR * 0.42f,
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                }
            }
            Column {
                Text(
                    text = if (active) "Quiet Breathing Active" else "Pause & Breathe",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    color = colors.primaryText
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mutedText
                )
            }
        }
    }
}

@Composable
private fun InfoPlate(
    eyebrow: String,
    body: String,
    accentBorder: Boolean = false
) {
    val colors = LocalLumenColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface.copy(alpha = 0.78f),
        border = BorderStroke(
            width = if (accentBorder) 1.dp else 0.8.dp,
            color = if (accentBorder) colors.gold.copy(alpha = 0.42f) else colors.cardBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                color = colors.gold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.8.sp, lineHeight = 22.sp),
                color = colors.primaryText
            )
        }
    }
}

@Composable
private fun PearlDepthBar(
    currentDepth: DepthLayer,
    onSelectDepth: (DepthLayer) -> Unit
) {
    val colors = LocalLumenColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        DepthLayer.entries.forEachIndexed { idx, layer ->
            val reached = layer.level <= currentDepth.level
            val isCurrent = layer == currentDepth
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { onSelectDepth(layer) }
                    .padding(horizontal = 5.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(
                            width = if (isCurrent) 24.dp else 9.dp,
                            height = 9.dp
                        )
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> colors.gold
                                reached -> colors.gold.copy(alpha = 0.45f)
                                else -> colors.cardBorder
                            }
                        )
                )
            }
            if (idx < DepthLayer.entries.lastIndex) {
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .height(1.dp)
                        .background(
                            if (layer.level < currentDepth.level) colors.gold.copy(alpha = 0.45f)
                            else colors.cardBorder
                        )
                )
            }
        }
    }
}

@Composable
private fun RoundIconChip(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    size: androidx.compose.ui.unit.Dp = 36.dp,
    tint: Color? = null
) {
    val colors = LocalLumenColors.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.surfaceElevated.copy(alpha = 0.85f))
            .border(0.8.dp, colors.cardBorder, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = tint ?: colors.secondaryText,
            modifier = Modifier.size(18.dp)
        )
    }
}
