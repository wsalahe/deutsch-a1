package com.wsalahe.deutscha1.data

object Translit {

    private val letters = mapOf(
        'a' to "ا", 'b' to "ب", 'c' to "ك", 'd' to "د", 'e' to "ي", 'f' to "ف",
        'g' to "غ", 'h' to "ه", 'i' to "ي", 'j' to "ي", 'k' to "ك", 'l' to "ل",
        'm' to "م", 'n' to "ن", 'o' to "و", 'p' to "ب", 'q' to "ك", 'r' to "ر",
        's' to "س", 't' to "ت", 'u' to "و", 'v' to "ف", 'w' to "ف", 'x' to "كس",
        'y' to "ي", 'z' to "تس", 'ä' to "ي", 'ö' to "و", 'ü' to "و"
    )

    private const val VOWELS = "aeiouäöü"
    private const val DOUBLES = "nmltpfgdbkrsz"

    private fun startsWith(s: String, i: Int, pat: String): Boolean =
        s.length >= i + pat.length && s.regionMatches(i, pat, 0, pat.length)

    fun word(input: String): String {
        val w = input.lowercase()
        val n = w.length
        val out = StringBuilder()
        var i = 0
        while (i < n) {
            val c = w[i]
            if (i == 0) {
                val initial = when (c) {
                    'e', 'i', 'ä' -> "إ"
                    'a' -> "أ"
                    'o', 'u', 'ö', 'ü' -> "أو"
                    else -> ""
                }
                if (initial.isNotEmpty()) {
                    out.append(initial)
                    i++
                    continue
                }
            }
            if (i + 1 < n && w[i] == w[i + 1] && DOUBLES.indexOf(w[i]) >= 0) {
                out.append(letters[w[i]] ?: "")
                i += 2
                continue
            }
            if (startsWith(w, i, "ss")) {
                out.append("س"); i += 2; continue
            }
            if (startsWith(w, i, "tsch")) {
                out.append("تش"); i += 4; continue
            }
            if (startsWith(w, i, "sch")) {
                out.append("ش"); i += 3; continue
            }
            if (i == 0 && startsWith(w, i, "sp")) {
                out.append("شپ"); i += 2; continue
            }
            if (i == 0 && startsWith(w, i, "st")) {
                out.append("شت"); i += 2; continue
            }
            if (startsWith(w, i, "ch")) {
                val prev = if (i > 0) w[i - 1] else ' '
                out.append(if (prev == 'i' || prev == 'e') "ش" else "خ")
                i += 2; continue
            }
            if (startsWith(w, i, "ck")) {
                out.append("ك"); i += 2; continue
            }
            if (startsWith(w, i, "ph")) {
                out.append("ف"); i += 2; continue
            }
            if (startsWith(w, i, "th")) {
                out.append("ت"); i += 2; continue
            }
            if (startsWith(w, i, "qu")) {
                out.append("كف"); i += 2; continue
            }
            if (startsWith(w, i, "ei") || startsWith(w, i, "ai")) {
                out.append("اي"); i += 2; continue
            }
            if (startsWith(w, i, "eu") || startsWith(w, i, "äu")) {
                out.append("وي"); i += 2; continue
            }
            if (startsWith(w, i, "ie")) {
                out.append("ي"); i += 2; continue
            }
            if (startsWith(w, i, "au")) {
                out.append("او"); i += 2; continue
            }
            if (c == 'ß') {
                out.append("س"); i++; continue
            }
            if (i == n - 2 && w.substring(i) == "er" && n > 3) {
                out.append("ر"); i += 2; continue
            }
            if (i == n - 2 && w.substring(i) == "en") {
                out.append("ن"); i += 2; continue
            }
            if (i == n - 1 && c == 'e' && n > 2) {
                out.append("ه"); i++; continue
            }
            if (c == 'h') {
                if (i > 0 && VOWELS.indexOf(w[i - 1]) >= 0) {
                    i++
                    continue
                }
                out.append("ه"); i++; continue
            }
            if (c == 's') {
                val voiced = i + 1 < n && VOWELS.indexOf(w[i + 1]) >= 0
                out.append(if (voiced) "ز" else "س")
                i++; continue
            }
            out.append(letters[c] ?: "")
            i++
        }
        return out.toString()
    }

    fun text(input: String): String {
        val out = StringBuilder()
        val token = StringBuilder()
        for (ch in input) {
            if (ch.isLetter() || ch == 'ß') {
                token.append(ch)
            } else {
                if (token.isNotEmpty()) {
                    out.append(word(token.toString()))
                    token.clear()
                }
                when (ch) {
                    ',', ';', ':' -> out.append('،')
                    '?' -> out.append('؟')
                    '!', '.' -> out.append(ch)
                    else -> out.append(' ')
                }
            }
        }
        if (token.isNotEmpty()) out.append(word(token.toString()))
        return out.toString().split(" ").filter { it.isNotBlank() }.joinToString(" ")
    }
}
