package org.lumenpatrum.bubble.data

enum class MoodCategory(val id: String, val label: String) {
    ALL("all", "All"),
    PEACE("peace", "Peace & Rest"),
    GRIEF("grief", "Grief & Loss"),
    MERCY("mercy", "Mercy & Healing"),
    HOPE("hope", "Hope & Light"),
    STRENGTH("strength", "Strength & Trial"),
    TRUST("trust", "Prayer & Trust");

    companion object {
        fun fromId(id: String): MoodCategory =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: PEACE
    }
}

enum class Testament(val id: String, val label: String) {
    ALL("all", "All Books"),
    OLD("old", "Old Testament"),
    DEUTEROCANONICAL("deuterocanonical", "Deuterocanonical"),
    NEW("new", "New Testament");

    companion object {
        fun fromId(id: String): Testament =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: NEW
    }
}

enum class ThemeMode(val id: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Parchment"),
    DARK("dark", "Vigil Night");

    companion object {
        fun fromId(id: String): ThemeMode =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SYSTEM
    }
}

enum class BubbleSize(val id: String, val label: String, val dp: Int) {
    SMALL("small", "Delicate", 54),
    MEDIUM("medium", "Balanced", 64),
    LARGE("large", "Generous", 76);

    companion object {
        fun fromId(id: String): BubbleSize =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: MEDIUM
    }
}

/**
 * Five concentric layers inside the floating bubble:
 *   1. Catholic Bible (priority word shown immediately on touch)
 *   2. Catechism of the Catholic Church (CCC explanation, if the user wants more)
 *   3. Church Father (patristic explanation illuminating the verse)
 *   4. Deeper Study (original word, biblical context, phrase unpacking, cross-references)
 *   5. Prayer & Sources (meditation, breathing halo, prayer, citations, kindred verses)
 */
enum class DepthLayer(
    val level: Int,
    val title: String,
    val whisperCue: String
) {
    SCRIPTURE(1, "Word of God", "Touch for CCC explanation"),
    CATECHISM(2, "Catechism (CCC)", "Touch for the Church Fathers"),
    FATHERS(3, "Church Fathers", "Touch deeper into the word"),
    STUDY(4, "Deeper Study", "Touch to rest in prayer"),
    PRAYER_SOURCES(5, "Prayer & Sources", "Return to the Word of God");

    fun next(): DepthLayer? = entries.firstOrNull { it.level == level + 1 }
    fun previous(): DepthLayer? = entries.firstOrNull { it.level == level - 1 }

    companion object {
        const val TOTAL = 5
    }
}

data class CatechismExplanation(
    val reference: String,
    val heading: String,
    val summary: String,
    val excerpt: String?
)

data class ChurchFatherWitness(
    val name: String,
    val title: String,
    val era: String,
    val seeOrCity: String,
    val tradition: String,
    val feastDay: String,
    val quote: String,
    val workTitle: String,
    val citation: String,
    val translationNote: String,
    val howHeIlluminates: String
)

data class LanguageGem(
    val language: String,
    val original: String,
    val transliteration: String,
    val literalMeaning: String
)

data class PhraseInsight(
    val phrase: String,
    val reflection: String
)

data class ScriptureRef(
    val reference: String,
    val text: String
)

data class CatholicWordEntry(
    val id: String,
    val reference: String,
    val shortReference: String,
    val altReference: String?,
    val book: String,
    val testament: Testament,
    val translation: String,
    val verseText: String,
    val verseNote: String?,
    val mood: MoodCategory,
    val moodLabel: String,
    val catechism: CatechismExplanation,
    val fatherWitness: ChurchFatherWitness,
    val biblicalContext: String,
    val languageGem: LanguageGem,
    val phraseInsights: List<PhraseInsight>,
    val crossReferences: List<ScriptureRef>,
    val meditation: String,
    val prayer: String,
    val practiceStep: String,
    val relatedIds: List<String>
) {
    val displayReference: String
        get() = if (altReference.isNullOrBlank()) reference else "$reference ($altReference)"
}

data class BubblePrefsState(
    val favoriteIds: Set<String> = emptySet(),
    val recentIds: List<String> = emptyList(),
    val deepestReached: Int = 1,
    val totalOpens: Int = 0,
    val bubbleSize: BubbleSize = BubbleSize.MEDIUM,
    val bubbleOpacity: Float = 0.92f,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showDailyHint: Boolean = true
)
