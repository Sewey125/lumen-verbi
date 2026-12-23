package org.lumenpatrum.bubble

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import org.lumenpatrum.bubble.data.BubblePreferences
import org.lumenpatrum.bubble.data.CatholicWordEntry
import org.lumenpatrum.bubble.data.CatholicWordRepository
import org.lumenpatrum.bubble.data.DepthLayer
import org.lumenpatrum.bubble.overlay.FloatingBubbleService
import org.lumenpatrum.bubble.ui.screens.BubbleRevealOverlay
import org.lumenpatrum.bubble.ui.screens.SanctuaryHomeScreen
import org.lumenpatrum.bubble.ui.theme.LumenPatrumTheme

class MainActivity : ComponentActivity() {

    private lateinit var prefs: BubblePreferences
    private val hasOverlayPermissionState = mutableStateOf(false)
    private var pendingStartBubbleAfterPermission = false

    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        val granted = Settings.canDrawOverlays(this)
        hasOverlayPermissionState.value = granted
        if (granted && pendingStartBubbleAfterPermission) {
            pendingStartBubbleAfterPermission = false
            startBubbleWithNotificationCheck()
        } else {
            pendingStartBubbleAfterPermission = false
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        if (Settings.canDrawOverlays(this)) {
            FloatingBubbleService.start(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        prefs = BubblePreferences(this)
        hasOverlayPermissionState.value = Settings.canDrawOverlays(this)

        val allEntries = CatholicWordRepository.getAll(this)
        val dailyEntry = CatholicWordRepository.getDailyEntry(this)

        setContent {
            val prefsState by prefs.state.collectAsState()
            val isBubbleRunning by FloatingBubbleService.isRunning.collectAsState()
            val hasOverlayPermission by hasOverlayPermissionState

            var featuredEntry by remember { mutableStateOf(dailyEntry) }
            var activeDiveEntry by remember { mutableStateOf<CatholicWordEntry?>(null) }
            var activeDepth by remember { mutableStateOf(DepthLayer.SCRIPTURE) }

            LumenPatrumTheme(themeMode = prefsState.themeMode) {
                Box(modifier = Modifier.fillMaxSize()) {
                    SanctuaryHomeScreen(
                        allEntries = allEntries,
                        featuredEntry = featuredEntry,
                        dailyEntry = dailyEntry,
                        prefsState = prefsState,
                        hasOverlayPermission = hasOverlayPermission,
                        isBubbleServiceRunning = isBubbleRunning,
                        onTouchFeaturedBubble = {
                            activeDiveEntry = featuredEntry
                            activeDepth = DepthLayer.SCRIPTURE
                            prefs.recordOpen(featuredEntry.id)
                        },
                        onSummonNewBubble = {
                            featuredEntry = CatholicWordRepository.getRandomEntry(
                                context = this@MainActivity,
                                excludingId = featuredEntry.id
                            )
                        },
                        onOpenEntry = { entry ->
                            featuredEntry = entry
                            activeDiveEntry = entry
                            activeDepth = DepthLayer.SCRIPTURE
                            prefs.recordOpen(entry.id)
                        },
                        onToggleFavorite = { entry ->
                            prefs.toggleFavorite(entry.id)
                        },
                        onToggleOverlayBubble = { enable ->
                            if (enable) {
                                if (Settings.canDrawOverlays(this@MainActivity)) {
                                    startBubbleWithNotificationCheck()
                                } else {
                                    pendingStartBubbleAfterPermission = true
                                    openOverlaySettings()
                                }
                            } else {
                                FloatingBubbleService.stop(this@MainActivity)
                            }
                        },
                        onOpenOverlaySettings = {
                            pendingStartBubbleAfterPermission = true
                            openOverlaySettings()
                        },
                        onSelectBubbleSize = { size ->
                            prefs.setBubbleSize(size)
                            FloatingBubbleService.refreshAppearance(this@MainActivity)
                        },
                        onChangeBubbleOpacity = { opacity ->
                            prefs.setBubbleOpacity(opacity)
                            FloatingBubbleService.refreshAppearance(this@MainActivity)
                        },
                        onSelectThemeMode = { mode ->
                            prefs.setThemeMode(mode)
                        }
                    )

                    activeDiveEntry?.let { entry ->
                        val related = remember(entry.id) {
                            CatholicWordRepository.getRelated(this@MainActivity, entry)
                        }
                        BubbleRevealOverlay(
                            entry = entry,
                            relatedEntries = related,
                            isFavorite = entry.id in prefsState.favoriteIds,
                            depth = activeDepth,
                            onDepthChange = { newDepth ->
                                activeDepth = newDepth
                                prefs.recordDepth(newDepth.level)
                            },
                            onToggleFavorite = { prefs.toggleFavorite(entry.id) },
                            onShare = { shareEntry(entry) },
                            onNewBubble = {
                                val next = CatholicWordRepository.getRandomEntry(
                                    context = this@MainActivity,
                                    excludingId = entry.id
                                )
                                featuredEntry = next
                                activeDiveEntry = next
                                activeDepth = DepthLayer.SCRIPTURE
                                prefs.recordOpen(next.id)
                            },
                            onOpenRelated = { relatedEntry ->
                                featuredEntry = relatedEntry
                                activeDiveEntry = relatedEntry
                                activeDepth = DepthLayer.SCRIPTURE
                                prefs.recordOpen(relatedEntry.id)
                            },
                            onDismissFinished = { activeDiveEntry = null },
                            originFractionX = 0.5f,
                            originFractionY = 0.32f,
                            isSystemOverlay = false
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hasOverlayPermissionState.value = Settings.canDrawOverlays(this)
        prefs.refresh()
    }

    private fun openOverlaySettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        overlayPermissionLauncher.launch(intent)
    }

    private fun startBubbleWithNotificationCheck() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        FloatingBubbleService.start(this)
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
}
