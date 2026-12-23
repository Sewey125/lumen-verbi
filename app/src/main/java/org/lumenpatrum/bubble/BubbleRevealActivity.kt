package org.lumenpatrum.bubble

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import org.lumenpatrum.bubble.data.BubblePreferences
import org.lumenpatrum.bubble.data.CatholicWordEntry
import org.lumenpatrum.bubble.data.CatholicWordRepository
import org.lumenpatrum.bubble.data.DepthLayer
import org.lumenpatrum.bubble.ui.screens.BubbleRevealOverlay
import org.lumenpatrum.bubble.ui.theme.LumenPatrumTheme

/**
 * Translucent floating overlay Activity launched directly from the floating pearl bubble.
 * Opens straight onto Sacred Scripture (Catholic Bible), with CCC and Church Father
 * explanations revealed progressively as the user touches deeper inside.
 */
class BubbleRevealActivity : ComponentActivity() {

    private lateinit var prefs: BubblePreferences
    private var currentEntryState = mutableStateOf<CatholicWordEntry?>(null)
    private var currentDepthState = mutableStateOf(DepthLayer.SCRIPTURE)
    private var originXState = mutableStateOf(0.85f)
    private var originYState = mutableStateOf(0.35f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        prefs = BubblePreferences(this)
        handleLaunchIntent(intent)

        setContent {
            val prefsState by prefs.state.collectAsState()
            val entry = currentEntryState.value ?: CatholicWordRepository.getDailyEntry(this)
            val depth by currentDepthState
            val originX by originXState
            val originY by originYState

            val related = remember(entry.id) {
                CatholicWordRepository.getRelated(this, entry)
            }

            LumenPatrumTheme(themeMode = prefsState.themeMode) {
                BubbleRevealOverlay(
                    entry = entry,
                    relatedEntries = related,
                    isFavorite = entry.id in prefsState.favoriteIds,
                    depth = depth,
                    onDepthChange = { newDepth ->
                        currentDepthState.value = newDepth
                        prefs.recordDepth(newDepth.level)
                    },
                    onToggleFavorite = { prefs.toggleFavorite(entry.id) },
                    onShare = { shareEntry(entry) },
                    onNewBubble = {
                        val next = CatholicWordRepository.getRandomEntry(this, excludingId = entry.id)
                        currentEntryState.value = next
                        currentDepthState.value = DepthLayer.SCRIPTURE
                        prefs.recordOpen(next.id)
                    },
                    onOpenRelated = { relatedEntry ->
                        currentEntryState.value = relatedEntry
                        currentDepthState.value = DepthLayer.SCRIPTURE
                        prefs.recordOpen(relatedEntry.id)
                    },
                    onDismissFinished = {
                        finish()
                        @Suppress("DEPRECATION")
                        overridePendingTransition(0, 0)
                    },
                    originFractionX = originX,
                    originFractionY = originY,
                    isSystemOverlay = true
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent) {
        val screenW = intent.getFloatExtra(EXTRA_SCREEN_W, 1080f).coerceAtLeast(1f)
        val screenH = intent.getFloatExtra(EXTRA_SCREEN_H, 2400f).coerceAtLeast(1f)
        val rawX = intent.getFloatExtra(EXTRA_ORIGIN_X, screenW * 0.85f)
        val rawY = intent.getFloatExtra(EXTRA_ORIGIN_Y, screenH * 0.35f)
        originXState.value = (rawX / screenW).coerceIn(0.08f, 0.92f)
        originYState.value = (rawY / screenH).coerceIn(0.08f, 0.92f)

        val chosenId = intent.getStringExtra(EXTRA_ENTRY_ID)
        val entry = CatholicWordRepository.getById(this, chosenId)
            ?: CatholicWordRepository.getRandomEntry(this, excludingId = currentEntryState.value?.id)
        currentEntryState.value = entry
        currentDepthState.value = DepthLayer.SCRIPTURE
        prefs.recordOpen(entry.id)
    }

    private fun shareEntry(entry: CatholicWordEntry) {
        val text = buildString {
            append("“").append(entry.verseText).append("”\n\n")
            append("— ").append(entry.displayReference).append(" (").append(entry.translation).append(")\n")
            append("CCC: ").append(entry.catechism.reference).append(" · ").append(entry.catechism.heading).append("\n")
            append("Church Father: ").append(entry.fatherWitness.name)
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(shareIntent, "Share Catholic Bible verse"))
    }

    companion object {
        const val EXTRA_ORIGIN_X = "extra_origin_x"
        const val EXTRA_ORIGIN_Y = "extra_origin_y"
        const val EXTRA_SCREEN_W = "extra_screen_w"
        const val EXTRA_SCREEN_H = "extra_screen_h"
        const val EXTRA_ENTRY_ID = "extra_entry_id"
    }
}
