package org.lumenpatrum.bubble.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BubblePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(readState())
    val state: StateFlow<BubblePrefsState> = _state.asStateFlow()

    fun refresh() {
        _state.value = readState()
    }

    fun toggleFavorite(entryId: String): Boolean {
        val current = prefs.getStringSet(KEY_FAVORITES, emptySet())?.toMutableSet() ?: mutableSetOf()
        val added = if (current.contains(entryId)) {
            current.remove(entryId)
            false
        } else {
            current.add(entryId)
            true
        }
        prefs.edit().putStringSet(KEY_FAVORITES, current).apply()
        refresh()
        return added
    }

    fun recordOpen(entryId: String) {
        val recent = readRecentIds().toMutableList()
        recent.remove(entryId)
        recent.add(0, entryId)
        val trimmed = recent.take(MAX_RECENTS)
        val opens = prefs.getInt(KEY_TOTAL_OPENS, 0) + 1
        prefs.edit()
            .putString(KEY_RECENTS, trimmed.joinToString(","))
            .putInt(KEY_TOTAL_OPENS, opens)
            .apply()
        refresh()
    }

    fun recordDepth(depth: Int) {
        val deepest = prefs.getInt(KEY_DEEPEST_REACHED, 1)
        if (depth > deepest) {
            prefs.edit().putInt(KEY_DEEPEST_REACHED, depth).apply()
            refresh()
        }
    }

    fun setBubbleSize(size: BubbleSize) {
        prefs.edit().putString(KEY_BUBBLE_SIZE, size.id).apply()
        refresh()
    }

    fun setBubbleOpacity(opacity: Float) {
        val clamped = opacity.coerceIn(0.45f, 1.0f)
        prefs.edit().putFloat(KEY_BUBBLE_OPACITY, clamped).apply()
        refresh()
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.id).apply()
        refresh()
    }

    fun setShowDailyHint(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_DAILY_HINT, show).apply()
        refresh()
    }

    fun saveBubblePosition(x: Int, y: Int, onRight: Boolean) {
        prefs.edit()
            .putInt(KEY_BUBBLE_X, x)
            .putInt(KEY_BUBBLE_Y, y)
            .putBoolean(KEY_BUBBLE_RIGHT, onRight)
            .apply()
    }

    fun getBubbleY(defaultY: Int): Int = prefs.getInt(KEY_BUBBLE_Y, defaultY)

    fun isBubbleOnRight(): Boolean = prefs.getBoolean(KEY_BUBBLE_RIGHT, true)

    fun getBubbleSize(): BubbleSize =
        BubbleSize.fromId(prefs.getString(KEY_BUBBLE_SIZE, BubbleSize.MEDIUM.id) ?: BubbleSize.MEDIUM.id)

    fun getBubbleOpacity(): Float =
        prefs.getFloat(KEY_BUBBLE_OPACITY, 0.92f).coerceIn(0.45f, 1.0f)

    fun isFavorite(entryId: String): Boolean =
        prefs.getStringSet(KEY_FAVORITES, emptySet())?.contains(entryId) == true

    private fun readRecentIds(): List<String> {
        val raw = prefs.getString(KEY_RECENTS, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    private fun readState(): BubblePrefsState {
        val favorites = prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()
        return BubblePrefsState(
            favoriteIds = favorites,
            recentIds = readRecentIds(),
            deepestReached = prefs.getInt(KEY_DEEPEST_REACHED, 1),
            totalOpens = prefs.getInt(KEY_TOTAL_OPENS, 0),
            bubbleSize = getBubbleSize(),
            bubbleOpacity = getBubbleOpacity(),
            themeMode = ThemeMode.fromId(
                prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.id) ?: ThemeMode.SYSTEM.id
            ),
            showDailyHint = prefs.getBoolean(KEY_SHOW_DAILY_HINT, true)
        )
    }

    companion object {
        private const val PREFS_NAME = "lumen_patrum_prefs"
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_RECENTS = "recents"
        private const val KEY_DEEPEST_REACHED = "deepest_reached"
        private const val KEY_TOTAL_OPENS = "total_opens"
        private const val KEY_BUBBLE_SIZE = "bubble_size"
        private const val KEY_BUBBLE_OPACITY = "bubble_opacity"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_SHOW_DAILY_HINT = "show_daily_hint"
        private const val KEY_BUBBLE_X = "bubble_x"
        private const val KEY_BUBBLE_Y = "bubble_y"
        private const val KEY_BUBBLE_RIGHT = "bubble_right"
        private const val MAX_RECENTS = 20
    }
}
