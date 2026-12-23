package org.lumenpatrum.bubble.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.lumenpatrum.bubble.R
import org.lumenpatrum.bubble.data.BubblePrefsState
import org.lumenpatrum.bubble.data.BubbleSize
import org.lumenpatrum.bubble.data.CatholicWordEntry
import org.lumenpatrum.bubble.data.MoodCategory
import org.lumenpatrum.bubble.data.Testament
import org.lumenpatrum.bubble.data.ThemeMode
import org.lumenpatrum.bubble.ui.components.PearlBubbleHero
import org.lumenpatrum.bubble.ui.theme.LocalLumenColors
import org.lumenpatrum.bubble.ui.theme.QuoteItalicStyle

enum class HomeTab(val label: String, val iconRes: Int) {
    SANCTUARY("Bubble", R.drawable.ic_bubble_toggle),
    LIBRARY("Bible", R.drawable.ic_book_open),
    SAVED("Saved", R.drawable.ic_heart_outline),
    SETTINGS("Calm", R.drawable.ic_settings)
}

@Composable
fun SanctuaryHomeScreen(
    allEntries: List<CatholicWordEntry>,
    featuredEntry: CatholicWordEntry,
    dailyEntry: CatholicWordEntry,
    prefsState: BubblePrefsState,
    hasOverlayPermission: Boolean,
    isBubbleServiceRunning: Boolean,
    onTouchFeaturedBubble: () -> Unit,
    onSummonNewBubble: () -> Unit,
    onOpenEntry: (CatholicWordEntry) -> Unit,
    onToggleFavorite: (CatholicWordEntry) -> Unit,
    onToggleOverlayBubble: (Boolean) -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onSelectBubbleSize: (BubbleSize) -> Unit,
    onChangeBubbleOpacity: (Float) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLumenColors.current
    var currentTab by remember { mutableStateOf(HomeTab.SANCTUARY) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.background,
                        colors.backgroundDeep
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.gold.copy(alpha = if (colors.isDark) 0.14f else 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.22f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.5f, size.height * 0.22f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "homeTab"
                ) { tab ->
                    when (tab) {
                        HomeTab.SANCTUARY -> SanctuaryTab(
                            featuredEntry = featuredEntry,
                            dailyEntry = dailyEntry,
                            prefsState = prefsState,
                            hasOverlayPermission = hasOverlayPermission,
                            isBubbleServiceRunning = isBubbleServiceRunning,
                            onTouchFeaturedBubble = onTouchFeaturedBubble,
                            onSummonNewBubble = onSummonNewBubble,
                            onOpenEntry = onOpenEntry,
                            onToggleOverlayBubble = onToggleOverlayBubble,
                            onOpenOverlaySettings = onOpenOverlaySettings
                        )

                        HomeTab.LIBRARY -> LibraryTab(
                            allEntries = allEntries,
                            favoriteIds = prefsState.favoriteIds,
                            onOpenEntry = onOpenEntry,
                            onToggleFavorite = onToggleFavorite
                        )

                        HomeTab.SAVED -> SavedTab(
                            allEntries = allEntries,
                            favoriteIds = prefsState.favoriteIds,
                            recentIds = prefsState.recentIds,
                            onOpenEntry = onOpenEntry,
                            onToggleFavorite = onToggleFavorite,
                            onGoToBubble = { currentTab = HomeTab.SANCTUARY }
                        )

                        HomeTab.SETTINGS -> SettingsTab(
                            prefsState = prefsState,
                            hasOverlayPermission = hasOverlayPermission,
                            isBubbleServiceRunning = isBubbleServiceRunning,
                            onSelectBubbleSize = onSelectBubbleSize,
                            onChangeBubbleOpacity = onChangeBubbleOpacity,
                            onSelectThemeMode = onSelectThemeMode,
                            onToggleOverlayBubble = onToggleOverlayBubble,
                            onOpenOverlaySettings = onOpenOverlaySettings
                        )
                    }
                }
            }

            SanctuaryBottomBar(
                currentTab = currentTab,
                onSelectTab = { currentTab = it },
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun SanctuaryTab(
    featuredEntry: CatholicWordEntry,
    dailyEntry: CatholicWordEntry,
    prefsState: BubblePrefsState,
    hasOverlayPermission: Boolean,
    isBubbleServiceRunning: Boolean,
    onTouchFeaturedBubble: () -> Unit,
    onSummonNewBubble: () -> Unit,
    onOpenEntry: (CatholicWordEntry) -> Unit,
    onToggleOverlayBubble: (Boolean) -> Unit,
    onOpenOverlaySettings: () -> Unit
) {
    val colors = LocalLumenColors.current
    val scrollState = rememberScrollState()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Text(
            text = "LUMEN VERBI",
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 2.4.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = colors.gold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Word of God · Catholic Bible",
            style = MaterialTheme.typography.headlineSmall,
            color = colors.primaryText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Touch the bubble for Scripture — dig inside for the CCC & Church Fathers.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.mutedText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        PearlBubbleHero(
            previewLabel = featuredEntry.moodLabel,
            referenceHint = featuredEntry.shortReference,
            onTouchBubble = onTouchFeaturedBubble,
            size = 228.dp
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = colors.gold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { onTouchFeaturedBubble() }
            ) {
                Text(
                    text = "Open the Word",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (colors.isDark) Color(0xFF141923) else Color(0xFFFFFCF5),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 11.dp)
                )
            }
            Surface(
                shape = CircleShape,
                color = colors.surface,
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { onSummonNewBubble() }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_refresh),
                        contentDescription = null,
                        tint = colors.secondaryText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "New Verse",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primaryText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        FloatingOverlayControlCard(
            hasPermission = hasOverlayPermission,
            isRunning = isBubbleServiceRunning,
            onToggle = onToggleOverlayBubble,
            onOpenSettings = onOpenOverlaySettings
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .clickable(role = Role.Button) { onOpenEntry(dailyEntry) }
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "DAILY WORD · CATHOLIC BIBLE",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = colors.gold
                    )
                    Text(
                        text = dailyEntry.testament.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "“${dailyEntry.verseText}”",
                    style = QuoteItalicStyle.copy(fontSize = 16.5.sp, lineHeight = 24.sp),
                    color = colors.primaryText,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = dailyEntry.displayReference,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 15.sp
                    ),
                    color = colors.secondaryText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Touch for ${dailyEntry.catechism.reference} & ${dailyEntry.fatherWitness.name.substringBefore(" of ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            QuietStatPill(
                value = prefsState.totalOpens.toString(),
                label = "Verses Opened",
                modifier = Modifier.weight(1f)
            )
            QuietStatPill(
                value = prefsState.favoriteIds.size.toString(),
                label = "Saved Verses",
                modifier = Modifier.weight(1f)
            )
            QuietStatPill(
                value = "${prefsState.deepestReached}/5",
                label = "Deepest Layer",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun FloatingOverlayControlCard(
    hasPermission: Boolean,
    isRunning: Boolean,
    onToggle: (Boolean) -> Unit,
    onOpenSettings: () -> Unit
) {
    val colors = LocalLumenColors.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isRunning) colors.gold.copy(alpha = 0.55f) else colors.cardBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colors.goldSoft)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_bubble_toggle),
                            contentDescription = null,
                            tint = colors.gold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Floating Bubble on Screen",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.primaryText
                        )
                        Text(
                            text = when {
                                isRunning -> "Floating gently over your apps"
                                hasPermission -> "Off · Tap switch to show bubble"
                                else -> "Needs permission to appear over apps"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isRunning) colors.gold else colors.mutedText
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = isRunning,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = if (colors.isDark) Color(0xFF141923) else Color(0xFFFFFCF5),
                        checkedTrackColor = colors.gold
                    )
                )
            }

            if (!hasPermission) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.goldSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button) { onOpenSettings() }
                ) {
                    Text(
                        text = "Allow “Display over other apps” →",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.gold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap for Scripture · Touch deeper for CCC & Fathers · Drag to edges · Bottom X hides",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText
                )
            }
        }
    }
}

@Composable
private fun LibraryTab(
    allEntries: List<CatholicWordEntry>,
    favoriteIds: Set<String>,
    onOpenEntry: (CatholicWordEntry) -> Unit,
    onToggleFavorite: (CatholicWordEntry) -> Unit
) {
    val colors = LocalLumenColors.current
    var query by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf(MoodCategory.ALL) }
    var selectedTestament by remember { mutableStateOf(Testament.ALL) }

    val filtered = remember(allEntries, query, selectedMood, selectedTestament) {
        val byMood = if (selectedMood == MoodCategory.ALL) allEntries else allEntries.filter { it.mood == selectedMood }
        val byTestament = if (selectedTestament == Testament.ALL) byMood else byMood.filter { it.testament == selectedTestament }
        val q = query.trim().lowercase()
        if (q.isEmpty()) byTestament else byTestament.filter { entry ->
            entry.reference.lowercase().contains(q) ||
                entry.altReference?.lowercase()?.contains(q) == true ||
                entry.book.lowercase().contains(q) ||
                entry.verseText.lowercase().contains(q) ||
                entry.catechism.reference.lowercase().contains(q) ||
                entry.catechism.heading.lowercase().contains(q) ||
                entry.fatherWitness.name.lowercase().contains(q) ||
                entry.fatherWitness.workTitle.lowercase().contains(q) ||
                entry.languageGem.original.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 14.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = "Catholic Bible Treasury",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.primaryText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${allEntries.size} passages · Old, Deuterocanonical & New Testament · CCC & Fathers inside",
                style = MaterialTheme.typography.labelMedium,
                color = colors.mutedText
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search verse, book, CCC #, or Father…") },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = null,
                        tint = colors.mutedText,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface,
                    focusedBorderColor = colors.gold,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedTextColor = colors.primaryText,
                    unfocusedTextColor = colors.primaryText
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Testament filter row (showcases Catholic Deuterocanonical books clearly!)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Testament.entries.forEach { testament ->
                val selected = testament == selectedTestament
                Surface(
                    shape = CircleShape,
                    color = if (selected) colors.indigo else colors.surface,
                    border = BorderStroke(1.dp, if (selected) colors.indigo else colors.cardBorder),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { selectedTestament = testament }
                ) {
                    Text(
                        text = testament.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (selected) Color.White else colors.secondaryText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Mood filter row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            MoodCategory.entries.forEach { mood ->
                val selected = mood == selectedMood
                Surface(
                    shape = CircleShape,
                    color = if (selected) colors.gold else colors.surface,
                    border = BorderStroke(1.dp, if (selected) colors.gold else colors.cardBorder),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { selectedMood = mood }
                ) {
                    Text(
                        text = mood.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (selected) {
                            if (colors.isDark) Color(0xFF141923) else Color(0xFFFFFCF5)
                        } else colors.secondaryText,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { entry ->
                ScriptureEntryCard(
                    entry = entry,
                    isFavorite = entry.id in favoriteIds,
                    onClick = { onOpenEntry(entry) },
                    onToggleFavorite = { onToggleFavorite(entry) }
                )
            }
            if (filtered.isEmpty()) {
                item {
                    Text(
                        text = "No verses match your filter yet. Try another book, CCC number, or mood.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.mutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedTab(
    allEntries: List<CatholicWordEntry>,
    favoriteIds: Set<String>,
    recentIds: List<String>,
    onOpenEntry: (CatholicWordEntry) -> Unit,
    onToggleFavorite: (CatholicWordEntry) -> Unit,
    onGoToBubble: () -> Unit
) {
    val colors = LocalLumenColors.current
    val byId = remember(allEntries) { allEntries.associateBy { it.id } }
    val favorites = remember(allEntries, favoriteIds) { allEntries.filter { it.id in favoriteIds } }
    val recents = remember(byId, recentIds) { recentIds.mapNotNull { byId[it] } }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Saved Verses",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.primaryText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Scripture you keep close for difficult hours.",
                style = MaterialTheme.typography.labelMedium,
                color = colors.mutedText
            )
        }

        if (favorites.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_heart_outline),
                            contentDescription = null,
                            tint = colors.gold,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No saved verses yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.primaryText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap the heart inside any bubble to gather comforting Bible verses here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.mutedText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = CircleShape,
                            color = colors.goldSoft,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(role = Role.Button) { onGoToBubble() }
                        ) {
                            Text(
                                text = "Return to Bubble",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.gold,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        } else {
            items(favorites, key = { "fav-${it.id}" }) { entry ->
                ScriptureEntryCard(
                    entry = entry,
                    isFavorite = true,
                    onClick = { onOpenEntry(entry) },
                    onToggleFavorite = { onToggleFavorite(entry) }
                )
            }
        }

        if (recents.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "RECENTLY OPENED",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = colors.mutedText
                )
            }
            items(recents.take(6), key = { "rec-${it.id}" }) { entry ->
                ScriptureEntryCard(
                    entry = entry,
                    isFavorite = entry.id in favoriteIds,
                    onClick = { onOpenEntry(entry) },
                    onToggleFavorite = { onToggleFavorite(entry) }
                )
            }
        }
    }
}

@Composable
private fun SettingsTab(
    prefsState: BubblePrefsState,
    hasOverlayPermission: Boolean,
    isBubbleServiceRunning: Boolean,
    onSelectBubbleSize: (BubbleSize) -> Unit,
    onChangeBubbleOpacity: (Float) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onToggleOverlayBubble: (Boolean) -> Unit,
    onOpenOverlaySettings: () -> Unit
) {
    val colors = LocalLumenColors.current
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Text(
            text = "Bubble & Atmosphere",
            style = MaterialTheme.typography.headlineSmall,
            color = colors.primaryText
        )
        Text(
            text = "Tune how gently the pearl rests on your screen.",
            style = MaterialTheme.typography.labelMedium,
            color = colors.mutedText
        )

        FloatingOverlayControlCard(
            hasPermission = hasOverlayPermission,
            isRunning = isBubbleServiceRunning,
            onToggle = onToggleOverlayBubble,
            onOpenSettings = onOpenOverlaySettings
        )

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Pearl Size & Opacity",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primaryText
                    )
                    Canvas(modifier = Modifier.size(48.dp)) {
                        val r = (prefsState.bubbleSize.dp / 76f) * size.minDimension * 0.44f
                        val c = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.pearlTop.copy(alpha = prefsState.bubbleOpacity),
                                    colors.pearlMid.copy(alpha = prefsState.bubbleOpacity),
                                    colors.pearlEdge.copy(alpha = prefsState.bubbleOpacity)
                                ),
                                center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                                radius = r * 1.4f
                            ),
                            radius = r,
                            center = c
                        )
                        drawCircle(
                            color = colors.gold.copy(alpha = prefsState.bubbleOpacity),
                            radius = r,
                            center = c,
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BubbleSize.entries.forEach { sizeOption ->
                        val selected = prefsState.bubbleSize == sizeOption
                        Surface(
                            shape = CircleShape,
                            color = if (selected) colors.gold else colors.surfaceElevated,
                            border = BorderStroke(1.dp, if (selected) colors.gold else colors.cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable(role = Role.Button) { onSelectBubbleSize(sizeOption) }
                        ) {
                            Text(
                                text = sizeOption.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (selected) {
                                    if (colors.isDark) Color(0xFF141923) else Color(0xFFFFFCF5)
                                } else colors.primaryText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }

                Column {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Translucency",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.secondaryText
                        )
                        Text(
                            text = "${(prefsState.bubbleOpacity * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.gold
                        )
                    }
                    Slider(
                        value = prefsState.bubbleOpacity,
                        onValueChange = onChangeBubbleOpacity,
                        valueRange = 0.45f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.gold,
                            activeTrackColor = colors.gold
                        )
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "Sanctuary Light",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = prefsState.themeMode == mode
                        Surface(
                            shape = CircleShape,
                            color = if (selected) colors.gold else colors.surfaceElevated,
                            border = BorderStroke(1.dp, if (selected) colors.gold else colors.cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable(role = Role.Button) { onSelectThemeMode(mode) }
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (selected) {
                                    if (colors.isDark) Color(0xFF141923) else Color(0xFFFFFCF5)
                                } else colors.primaryText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.surfaceElevated,
            border = BorderStroke(0.8.dp, colors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "ABOUT LUMEN VERBI",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = colors.gold
                )
                Text(
                    text = "Sacred Scripture from the 73-book Catholic Bible (Douay-Rheims public-domain edition) always comes first. Touch deeper anytime for Catechism of the Catholic Church (CCC) explanations, early Church Father witnesses, original Hebrew/Greek/Latin study, and quiet Lectio Divina prayer.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText
                )
                Text(
                    text = "Works 100% offline. No accounts, no tracking, no ads.",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mutedText
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun ScriptureEntryCard(
    entry: CatholicWordEntry,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val colors = LocalLumenColors.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${entry.moodLabel.uppercase()}  ·  ${entry.testament.label.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                    color = colors.gold
                )
                Icon(
                    painter = painterResource(
                        if (isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
                    ),
                    contentDescription = if (isFavorite) "Remove saved" else "Save verse",
                    tint = if (isFavorite) colors.crimson else colors.mutedText,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(role = Role.Button, onClick = onToggleFavorite)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "“${entry.verseText}”",
                style = QuoteItalicStyle.copy(fontSize = 16.sp, lineHeight = 23.sp),
                color = colors.primaryText,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = entry.displayReference,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 14.5.sp
                    ),
                    color = colors.secondaryText
                )
                Text(
                    text = "${entry.catechism.reference}  →",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText
                )
            }
        }
    }
}

@Composable
private fun QuietStatPill(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalLumenColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface.copy(alpha = 0.78f),
        border = BorderStroke(0.8.dp, colors.cardBorder),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp
                ),
                color = colors.gold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedText,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SanctuaryBottomBar(
    currentTab: HomeTab,
    onSelectTab: (HomeTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLumenColors.current
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colors.surface.copy(alpha = 0.96f),
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
        ) {
            HomeTab.entries.forEach { tab ->
                val selected = tab == currentTab
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) colors.goldSoft else Color.Transparent)
                        .clickable(role = Role.Button) { onSelectTab(tab) }
                        .padding(vertical = 8.dp)
                ) {
                    Icon(
                        painter = painterResource(tab.iconRes),
                        contentDescription = tab.label,
                        tint = if (selected) colors.gold else colors.mutedText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (selected) colors.gold else colors.mutedText
                    )
                }
            }
        }
    }
}
