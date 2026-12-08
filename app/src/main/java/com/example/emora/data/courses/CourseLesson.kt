package com.example.emora.data.courses

data class CourseLesson(
    val id: String,
    val moduleId: String,
    val title: String,
    val description: String,
    val order: Int,
    val estimatedMinutes: Int = 10,
    val theory: List<LessonContentBlock> = emptyList(),
    val vocabulary: List<VocabularyItem> = emptyList(),
    val grammar: List<GrammarRule> = emptyList(),
    val exercises: List<CourseExercise> = emptyList(),
    val passingScore: Int = 70
)

data class LessonContentBlock(
    val heading: String,
    val text: String,
    val examples: List<String> = emptyList()
)

data class VocabularyItem(
    val word: String,
    val transcription: String = "",
    val translation: String,
    val example: String = "",
    val exampleTranslation: String = ""
)

data class GrammarRule(
    val title: String,
    val explanation: String,
    val examples: List<String> = emptyList(),
    val translations: List<String> = emptyList()
)