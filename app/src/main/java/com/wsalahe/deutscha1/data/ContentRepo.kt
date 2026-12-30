package com.wsalahe.deutscha1.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class ContentRepo(context: Context) {

    val words: List<Word>
    val verbs: List<Verb>
    val phrases: List<Phrase>
    val sentences: List<Sentence>
    val lessons: List<Lesson>
    val reading: List<ReadingItem>
    val course: List<CourseLesson>

    init {
        words = parse(context, "words.json") { o ->
            Word(
                id = o.getString("id"),
                article = o.optString("article"),
                word = o.getString("word"),
                plural = o.optString("plural"),
                ar = o.optString("ar"),
                en = o.optString("en"),
                pron = o.optString("pron"),
                category = o.optString("category"),
                exDe = o.optString("ex_de"),
                exAr = o.optString("ex_ar"),
                exEn = o.optString("ex_en"),
                lesson = o.optString("lesson"),
                level = o.optString("level", "A1"),
                planDay = o.optInt("plan_day", 1)
            )
        }
        verbs = parse(context, "verbs.json") { o ->
            val arr = o.optJSONArray("present") ?: JSONArray()
            val forms = ArrayList<String>()
            for (i in 0 until arr.length()) forms.add(arr.getString(i))
            val parr = o.optJSONArray("pron_present") ?: JSONArray()
            val pforms = ArrayList<String>()
            for (i in 0 until parr.length()) pforms.add(parr.getString(i))
            Verb(
                id = o.getString("id"),
                inf = o.getString("inf"),
                ar = o.optString("ar"),
                en = o.optString("en"),
                present = forms,
                praet = o.optString("praet"),
                perfekt = o.optString("perfekt"),
                prep = o.optString("prep"),
                exDe = o.optString("ex_de"),
                exAr = o.optString("ex_ar"),
                exEn = o.optString("ex_en"),
                lesson = o.optString("lesson"),
                level = o.optString("level", "A1"),
                pronInf = o.optString("pron_inf"),
                pronPresent = pforms,
                pronPraet = o.optString("pron_praet"),
                pronPf = o.optString("pron_pf"),
                pronEx = o.optString("pron_ex")
            )
        }
        phrases = parse(context, "phrases.json") { o ->
            Phrase(
                id = o.getString("id"),
                de = o.getString("de"),
                ar = o.optString("ar"),
                en = o.optString("en"),
                category = o.optString("category"),
                reply = o.optString("reply"),
                replyAr = o.optString("reply_ar"),
                structure = o.optString("structure"),
                lesson = o.optString("lesson"),
                level = o.optString("level", "A1"),
                pron = o.optString("pron")
            )
        }
        sentences = parse(context, "sentences.json") { o ->
            Sentence(
                id = o.getString("id"),
                de = o.getString("de"),
                ar = o.optString("ar"),
                en = o.optString("en"),
                lesson = o.optString("lesson"),
                level = o.optString("level", "A1"),
                planDay = o.optInt("plan_day", 1),
                pron = o.optString("pron")
            )
        }
        course = parse(context, "course.json") { o ->
            val gArr = o.optJSONArray("grammar") ?: JSONArray()
            val grammar = ArrayList<GrammarRow>()
            for (i in 0 until gArr.length()) {
                val g = gArr.getJSONObject(i)
                grammar.add(GrammarRow(g.optString("item"), g.optString("meaning"), g.optString("note")))
            }
            val eArr = o.optJSONArray("examples") ?: JSONArray()
            val examples = ArrayList<LessonExample>()
            for (i in 0 until eArr.length()) {
                val e = eArr.getJSONObject(i)
                examples.add(LessonExample(e.optString("de"), e.optString("ar"), e.optString("pron"), e.optString("audio")))
            }
            val dArr = o.optJSONArray("dialogue") ?: JSONArray()
            val dialogue = ArrayList<DialogueLine>()
            for (i in 0 until dArr.length()) {
                val d = dArr.getJSONObject(i)
                dialogue.add(
                    DialogueLine(
                        d.optString("speaker"), d.optString("gender"), d.optString("de"),
                        d.optString("ar"), d.optString("pron"), d.optString("audio")
                    )
                )
            }
            CourseLesson(
                id = o.getString("id"),
                day = o.optInt("day", 0),
                title = o.optString("title"),
                subtitle = o.optString("subtitle"),
                explain = o.optString("explain"),
                note = o.optString("note"),
                explainAudio = o.optString("explain_audio"),
                grammar = grammar,
                examples = examples,
                dialogue = dialogue
            )
        }
        reading = parse(context, "reading.json") { o ->
            val arr = o.optJSONArray("examples") ?: JSONArray()
            val ex = ArrayList<ReadingExample>()
            for (i in 0 until arr.length()) {
                val e = arr.getJSONObject(i)
                ex.add(
                    ReadingExample(
                        de = e.optString("de"),
                        pron = e.optString("pron"),
                        ar = e.optString("ar"),
                        audio = e.optString("audio")
                    )
                )
            }
            ReadingItem(
                id = o.getString("id"),
                kind = o.optString("kind"),
                title = o.optString("title"),
                sound = o.optString("sound"),
                note = o.optString("note"),
                examples = ex
            )
        }
        lessons = parse(context, "lessons.json") { o ->
            Lesson(
                id = o.getString("id"),
                title = o.optString("title"),
                subtitle = o.optString("subtitle"),
                grammar = o.optString("grammar"),
                icon = o.optString("icon")
            )
        }
    }

    fun wordsOfLesson(lessonId: String): List<Word> = words.filter { it.lesson == lessonId }

    fun verbsOfLesson(lessonId: String): List<Verb> = verbs.filter { it.lesson == lessonId }

    fun wordsForDay(day: Int): List<Word> = words.filter { it.planDay == day }

    fun sentencesForDay(day: Int): List<Sentence> = sentences.filter { it.planDay == day }

    fun word(id: String): Word? = words.firstOrNull { it.id == id }

    fun courseLesson(id: String): CourseLesson? = course.firstOrNull { it.id == id }

    fun search(query: String): List<Word> {
        val q = query.trim()
        if (q.isEmpty()) return words
        return words.filter {
            it.word.contains(q, true) || it.ar.contains(q) || it.en.contains(q, true)
        }
    }

    private fun <T> parse(context: Context, name: String, f: (JSONObject) -> T): List<T> {
        val raw = try {
            context.assets.open(name).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            return emptyList()
        }
        val arr = JSONArray(raw)
        val out = ArrayList<T>(arr.length())
        for (i in 0 until arr.length()) out.add(f(arr.getJSONObject(i)))
        return out
    }
}
