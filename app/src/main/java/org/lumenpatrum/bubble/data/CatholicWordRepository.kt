package org.lumenpatrum.bubble.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlin.random.Random

object CatholicWordRepository {

    @Volatile
    private var cachedEntries: List<CatholicWordEntry>? = null

    fun getAll(context: Context): List<CatholicWordEntry> {
        cachedEntries?.let { return it }
        synchronized(this) {
            cachedEntries?.let { return it }
            val loaded = loadFromAssets(context.applicationContext)
            cachedEntries = loaded
            return loaded
        }
    }

    fun getById(context: Context, id: String?): CatholicWordEntry? {
        if (id.isNullOrBlank()) return null
        return getAll(context).firstOrNull { it.id == id }
    }

    fun getDailyEntry(context: Context): CatholicWordEntry {
        val entries = getAll(context)
        val today = LocalDate.now()
        val index = Math.floorMod(today.dayOfYear + today.year * 7, entries.size)
        return entries[index]
    }

    fun getRandomEntry(
        context: Context,
        excludingId: String? = null,
        mood: MoodCategory = MoodCategory.ALL
    ): CatholicWordEntry {
        val all = getAll(context)
        val filtered = if (mood == MoodCategory.ALL) all else all.filter { it.mood == mood }
        val pool = filtered.ifEmpty { all }
        val candidates = if (excludingId != null && pool.size > 1) {
            pool.filterNot { it.id == excludingId }
        } else {
            pool
        }
        return candidates[Random.nextInt(candidates.size)]
    }

    fun getRelated(context: Context, entry: CatholicWordEntry): List<CatholicWordEntry> {
        val byId = getAll(context).associateBy { it.id }
        val explicit = entry.relatedIds.mapNotNull { byId[it] }
        if (explicit.size >= 2) return explicit
        val fallback = getAll(context)
            .filter { it.id != entry.id && it.mood == entry.mood && it !in explicit }
            .take(3 - explicit.size)
        return explicit + fallback
    }

    private fun loadFromAssets(context: Context): List<CatholicWordEntry> {
        val rawJson = context.assets.open("catholic_scripture_words.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val array = JSONArray(rawJson)
        val result = ArrayList<CatholicWordEntry>(array.length())
        for (i in 0 until array.length()) {
            result.add(parseEntry(array.getJSONObject(i)))
        }
        return result
    }

    private fun JSONObject.optNullableString(key: String): String? =
        if (isNull(key)) null else optString(key, "").trim().ifBlank { null }

    private fun parseEntry(obj: JSONObject): CatholicWordEntry {
        val mood = MoodCategory.fromId(obj.getString("mood"))
        val testament = Testament.fromId(obj.getString("testament"))

        val cccObj = obj.getJSONObject("catechism")
        val catechism = CatechismExplanation(
            reference = cccObj.getString("reference"),
            heading = cccObj.getString("heading"),
            summary = cccObj.getString("summary"),
            excerpt = cccObj.optNullableString("excerpt")
        )

        val fObj = obj.getJSONObject("fatherWitness")
        val fatherWitness = ChurchFatherWitness(
            name = fObj.getString("name"),
            title = fObj.getString("title"),
            era = fObj.getString("era"),
            seeOrCity = fObj.getString("seeOrCity"),
            tradition = fObj.getString("tradition"),
            feastDay = fObj.getString("feastDay"),
            quote = fObj.getString("quote"),
            workTitle = fObj.getString("workTitle"),
            citation = fObj.getString("citation"),
            translationNote = fObj.getString("translationNote"),
            howHeIlluminates = fObj.getString("howHeIlluminates")
        )

        val gemObj = obj.getJSONObject("languageGem")
        val languageGem = LanguageGem(
            language = gemObj.getString("language"),
            original = gemObj.getString("original"),
            transliteration = gemObj.getString("transliteration"),
            literalMeaning = gemObj.getString("literalMeaning")
        )

        val phrasesArray = obj.getJSONArray("phraseInsights")
        val phraseInsights = ArrayList<PhraseInsight>(phrasesArray.length())
        for (i in 0 until phrasesArray.length()) {
            val p = phrasesArray.getJSONObject(i)
            phraseInsights.add(
                PhraseInsight(
                    phrase = p.getString("phrase"),
                    reflection = p.getString("reflection")
                )
            )
        }

        val refsArray = obj.getJSONArray("crossReferences")
        val crossReferences = ArrayList<ScriptureRef>(refsArray.length())
        for (i in 0 until refsArray.length()) {
            val r = refsArray.getJSONObject(i)
            crossReferences.add(
                ScriptureRef(
                    reference = r.getString("reference"),
                    text = r.getString("text")
                )
            )
        }

        val relatedArray = obj.getJSONArray("relatedIds")
        val relatedIds = ArrayList<String>(relatedArray.length())
        for (i in 0 until relatedArray.length()) {
            relatedIds.add(relatedArray.getString(i))
        }

        return CatholicWordEntry(
            id = obj.getString("id"),
            reference = obj.getString("reference"),
            shortReference = obj.getString("shortReference"),
            altReference = obj.optNullableString("altReference"),
            book = obj.getString("book"),
            testament = testament,
            translation = obj.getString("translation"),
            verseText = obj.getString("verseText"),
            verseNote = obj.optNullableString("verseNote"),
            mood = mood,
            moodLabel = obj.optString("moodLabel", mood.label),
            catechism = catechism,
            fatherWitness = fatherWitness,
            biblicalContext = obj.getString("biblicalContext"),
            languageGem = languageGem,
            phraseInsights = phraseInsights,
            crossReferences = crossReferences,
            meditation = obj.getString("meditation"),
            prayer = obj.getString("prayer"),
            practiceStep = obj.getString("practiceStep"),
            relatedIds = relatedIds
        )
    }
}
