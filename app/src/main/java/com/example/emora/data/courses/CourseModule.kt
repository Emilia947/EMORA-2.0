package com.example.emora.data.courses

data class CourseModule(
    val id: String,
    val courseId: String,
    val title: String,
    val description: String,
    val order: Int,
    val lessons: List<CourseLesson> = emptyList()
)