package com.example.emora.data.courses

enum class CourseLevel(
    val code: String,
    val title: String,
    val description: String,
    val order: Int
) {
    A1("A1", "Начальный", "Понимание простых фраз и базовое общение", 1),
    A2("A2", "Элементарный", "Общение в повседневных ситуациях", 2),
    B1("B1", "Средний", "Самостоятельное общение и выражение мнения", 3),
    B2("B2", "Выше среднего", "Уверенное общение на сложные темы", 4),
    C1("C1", "Продвинутый", "Свободное академическое и профессиональное общение", 5),
    C2("C2", "Совершенный", "Точное и гибкое владение языком", 6)
}

data class LearningCourse(
    val id: String,
    val languageCode: String = "en",
    val languageName: String = "Английский",
    val level: CourseLevel,
    val title: String,
    val description: String,
    val icon: String,
    val modules: List<CourseModule> = emptyList()
)