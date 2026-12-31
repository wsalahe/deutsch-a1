package com.wsalahe.deutscha1.data

data class Word(
    val id: String,
    val article: String,
    val word: String,
    val plural: String,
    val ar: String,
    val en: String,
    val pron: String,
    val category: String,
    val exDe: String,
    val exAr: String,
    val exEn: String,
    val lesson: String,
    val level: String,
    val planDay: Int
) {
    val full: String get() = if (article.isEmpty()) word else article + " " + word
    val audioId: String get() = id
    val exampleAudioId: String get() = id + "_x"
    val genderAr: String get() = when (article) {
        "der" -> "مذكر"
        "die" -> "مؤنث"
        "das" -> "محايد"
        else -> ""
    }
}

data class Verb(
    val id: String,
    val inf: String,
    val ar: String,
    val en: String,
    val present: List<String>,
    val praet: String,
    val perfekt: String,
    val prep: String,
    val exDe: String,
    val exAr: String,
    val exEn: String,
    val lesson: String,
    val level: String,
    val pronInf: String = "",
    val pronPresent: List<String> = emptyList(),
    val pronPraet: String = "",
    val pronPf: String = "",
    val pronEx: String = ""
) {
    val audioId: String get() = id + "_inf"
    val exampleAudioId: String get() = id + "_ex"
    val auxiliary: String get() = if (perfekt.startsWith("ist")) "ist" else "hat"
    val participle: String get() = perfekt.substringAfter(' ')
}

data class Phrase(
    val id: String,
    val de: String,
    val ar: String,
    val en: String,
    val category: String,
    val reply: String,
    val replyAr: String,
    val structure: String,
    val lesson: String,
    val level: String,
    val pron: String = ""
) {
    val audioId: String get() = id
}

data class Sentence(
    val id: String,
    val de: String,
    val ar: String,
    val en: String,
    val lesson: String,
    val level: String,
    val planDay: Int,
    val pron: String = ""
) {
    val audioId: String get() = id
}

data class Lesson(
    val id: String,
    val title: String,
    val subtitle: String,
    val grammar: String,
    val icon: String
)

data class SrsState(val due: Long, val box: Int)

data class ExamQuestion(
    val text: String,
    val audio: String,
    val q: String,
    val options: List<String>,
    val answer: Int,
    val pron: String,
    val part: Int = 0,
    val partTitle: String = ""
)

data class WritingElement(val label: String, val keywords: List<String>)

data class WritingField(val label: String, val answer: String, val keywords: List<String>)

data class WritingTask(
    val task: String,
    val elements: List<WritingElement>,
    val model: String,
    val source: String = "",
    val fields: List<WritingField> = emptyList(),
    val partTitle: String = "",
    val minWords: Int = 0
)

data class SpeakingTask(val prompt: String, val model: String, val audio: String,
                        val part: Int = 0, val partTitle: String = "")

data class ExamData(
    val reading: List<ExamQuestion>,
    val listening: List<ExamQuestion>,
    val writing: List<WritingTask>,
    val speaking: List<SpeakingTask>
)

data class GrammarRow(val item: String, val meaning: String, val note: String)

data class LessonExample(val de: String, val ar: String, val pron: String, val audio: String)

data class DialogueLine(
    val speaker: String,
    val gender: String,
    val de: String,
    val ar: String,
    val pron: String,
    val audio: String
)

data class CourseLesson(
    val words: List<String>,
    val id: String,
    val day: Int,
    val title: String,
    val subtitle: String,
    val explain: String,
    val note: String,
    val explainAudio: String,
    val grammar: List<GrammarRow>,
    val examples: List<LessonExample>,
    val dialogue: List<DialogueLine>
)

data class ReadingExample(
    val de: String,
    val pron: String,
    val ar: String,
    val audio: String
)

data class ReadingItem(
    val id: String,
    val kind: String,
    val title: String,
    val sound: String,
    val note: String,
    val examples: List<ReadingExample>
) {
    val audioId: String get() = if (kind == "letter") id else ""
}
