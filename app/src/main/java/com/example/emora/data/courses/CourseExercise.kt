package com.example.emora.data.courses

enum class ExerciseType {
    SINGLE_CHOICE,
    MULTIPLE_CHOICE,
    TRANSLATION,
    WORD_ORDER,
    FILL_GAP,
    TRUE_FALSE,
    MATCHING,
    LISTENING,
    WRITING
}

data class CourseExercise(
    val id: String,
    val type: ExerciseType,
    val instruction: String,
    val question: String,
    val options: List<String> = emptyList(),
    val correctAnswers: List<String> = emptyList(),
    val explanation: String = "",
    val points: Int = 1
)