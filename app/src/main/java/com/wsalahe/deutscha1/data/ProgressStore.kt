package com.wsalahe.deutscha1.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Calendar

class ProgressStore(context: Context) {

    private val prefs = context.getSharedPreferences("deutsch_a1", Context.MODE_PRIVATE)

    var darkMode by mutableStateOf(prefs.getBoolean("dark", true))
        private set
    var learned by mutableStateOf(stringSet("learned"))
        private set
    var favourites by mutableStateOf(stringSet("favourites"))
        private set
    var pinned by mutableStateOf(stringSet("pinned"))
        private set
    var activity by mutableStateOf(stringSet("activity"))
        private set
    var completedDays by mutableStateOf(stringSet("completed_days"))
        private set
    var srs by mutableStateOf(loadSrs())
        private set
    var examBest by mutableStateOf(prefs.getInt("exam_best", 0))
        private set
    var examSections by mutableStateOf(loadSectionScores())
        private set
    var examSpeaking by mutableStateOf(prefs.getInt("exam_speaking", -1))
        private set
    var planStart by mutableStateOf(prefs.getLong("plan_start", 0L))
        private set

    private fun stringSet(key: String): Set<String> =
        prefs.getStringSet(key, emptySet())?.toSet() ?: emptySet()

    private fun loadSectionScores(): Map<Int, Int> {
        val out = HashMap<Int, Int>()
        for (row in stringSet("exam_sections")) {
            val p = row.split("#")
            if (p.size == 2) {
                val i = p[0].toIntOrNull() ?: -1
                val v = p[1].toIntOrNull() ?: -1
                if (i >= 0 && v >= 0) out[i] = v
            }
        }
        return out
    }

    private fun loadSrs(): Map<String, SrsState> {
        val out = HashMap<String, SrsState>()
        for (row in stringSet("srs")) {
            val p = row.split("#")
            if (p.size == 3) {
                out[p[0]] = SrsState(p[1].toLongOrNull() ?: 0L, p[2].toIntOrNull() ?: 0)
            }
        }
        return out
    }

    fun toggleDark() {
        darkMode = !darkMode
        prefs.edit().putBoolean("dark", darkMode).apply()
    }

    fun toggleFavourite(id: String) {
        favourites = flip("favourites", favourites, id)
    }

    fun togglePinned(id: String) {
        pinned = flip("pinned", pinned, id)
    }

    private fun flip(key: String, current: Set<String>, id: String): Set<String> {
        val next = if (current.contains(id)) current - id else current + id
        prefs.edit().putStringSet(key, next).apply()
        return next
    }

    fun markLearned(id: String) {
        if (!learned.contains(id)) {
            learned = learned + id
            prefs.edit().putStringSet("learned", learned).apply()
        }
        touchToday()
    }

    fun touchToday() {
        val key = todayKey()
        if (!activity.contains(key)) {
            activity = activity + key
            prefs.edit().putStringSet("activity", activity).apply()
        }
    }

    fun completeDay(day: Int) {
        if (!completedDays.contains(day.toString())) {
            completedDays = completedDays + day.toString()
            prefs.edit().putStringSet("completed_days", completedDays).apply()
        }
        touchToday()
    }

    fun isDayComplete(day: Int): Boolean = completedDays.contains(day.toString())

    fun rate(id: String, rating: Int) {
        val today = dayNumber(todayKey())
        val days = when (rating) {
            0 -> 0L
            1 -> 1L
            2 -> 1L
            else -> 3L
        }
        val box = ((srs[id]?.box ?: 0) + 1).coerceAtMost(5)
        val next = HashMap(srs)
        next[id] = SrsState(today + days, box)
        srs = next
        prefs.edit().putStringSet("srs", next.map { it.key + "#" + it.value.due + "#" + it.value.box }.toSet()).apply()
        if (rating >= 2) markLearned(id) else touchToday()
    }

    fun dueIds(): Set<String> {
        val today = dayNumber(todayKey())
        val out = HashSet<String>()
        for ((id, state) in srs) {
            if (state.due <= today) out.add(id)
        }
        return out
    }

    fun isNew(id: String): Boolean = !srs.containsKey(id)

    fun dueCount(): Int = dueIds().size

    fun recordSection(index: Int, points: Int) {
        val best = examSections[index] ?: -1
        if (points > best) {
            examSections = examSections + (index to points)
            prefs.edit().putStringSet("exam_sections",
                examSections.map { it.key.toString() + "#" + it.value }.toSet()).apply()
        }
        recordExam(examTotal())
    }

    fun setSpeakingSelf(points: Int) {
        examSpeaking = points
        prefs.edit().putInt("exam_speaking", points).apply()
        recordExam(examTotal())
    }

    fun examTotal(): Int {
        var sum = 0
        for (i in 0..2) sum += examSections[i] ?: 0
        if (examSpeaking >= 0) sum += examSpeaking
        return sum
    }

    fun recordExam(score: Int) {
        if (score > examBest) {
            examBest = score
            prefs.edit().putInt("exam_best", score).apply()
        }
    }

    fun planDayNumber(): Int {
        if (planStart == 0L) {
            planStart = dayNumber(todayKey())
            prefs.edit().putLong("plan_start", planStart).apply()
        }
        val day = (dayNumber(todayKey()) - planStart).toInt() + 1
        return when {
            day < 1 -> 1
            day > 28 -> 28
            else -> day
        }
    }

    fun currentStreak(): Int {
        val c = Calendar.getInstance()
        if (!activity.contains(keyOf(c))) c.add(Calendar.DAY_OF_MONTH, -1)
        var streak = 0
        while (activity.contains(keyOf(c))) {
            streak++
            c.add(Calendar.DAY_OF_MONTH, -1)
        }
        return streak
    }

    fun longestStreak(): Int {
        val days = activity.map { dayNumber(it) }.sorted()
        var best = 0
        var run = 0
        var prev = Long.MIN_VALUE
        for (d in days) {
            run = if (d == prev + 1) run + 1 else 1
            if (run > best) best = run
            prev = d
        }
        return best
    }

    fun compliance(): Int {
        val c = Calendar.getInstance()
        var done = 0
        for (i in 0 until 28) {
            if (activity.contains(keyOf(c))) done++
            c.add(Calendar.DAY_OF_MONTH, -1)
        }
        return done * 100 / 28
    }

    fun lastDays(count: Int): List<Boolean> {
        val out = ArrayList<Boolean>(count)
        val c = Calendar.getInstance()
        for (i in 0 until count) {
            out.add(activity.contains(keyOf(c)))
            c.add(Calendar.DAY_OF_MONTH, -1)
        }
        out.reverse()
        return out
    }

    fun todayKey(): String = keyOf(Calendar.getInstance())

    private fun keyOf(c: Calendar): String {
        val m = c.get(Calendar.MONTH) + 1
        val d = c.get(Calendar.DAY_OF_MONTH)
        return c.get(Calendar.YEAR).toString() + "-" + pad(m) + "-" + pad(d)
    }

    private fun pad(v: Int): String = if (v < 10) "0" + v else v.toString()

    fun dayNumber(key: String): Long {
        val p = key.split("-")
        if (p.size != 3) return 0L
        val c = Calendar.getInstance()
        c.clear()
        c.set(p[0].toInt(), p[1].toInt() - 1, p[2].toInt(), 12, 0, 0)
        return c.timeInMillis / 86400000L
    }
}
