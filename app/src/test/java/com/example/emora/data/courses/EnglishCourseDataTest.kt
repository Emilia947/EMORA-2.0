package com.example.emora.data.courses

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EnglishCourseDataTest {
    @Test
    fun allSixLevelsHaveTenFilledModules() {
        val courses = CourseRepository.getAllCourses()
        assertEquals(6, courses.size)
        courses.forEach { course ->
            assertEquals("${course.level.code} must contain ten modules", 10, course.modules.size)
            course.modules.forEach { module ->
                assertFalse("${module.id} has no lessons", module.lessons.isEmpty())
            }
        }
    }

    @Test
    fun everyLessonHasLearningContentAndPractice() {
        val lessons = CourseRepository.getAllCourses()
            .flatMap { it.modules }
            .flatMap { it.lessons }

        assertEquals(182, lessons.size)
        lessons.forEach { lesson ->
            assertTrue("${lesson.id}: theory missing", lesson.theory.isNotEmpty())
            assertTrue("${lesson.id}: vocabulary missing", lesson.vocabulary.size >= 5)
            assertTrue("${lesson.id}: grammar missing", lesson.grammar.isNotEmpty())
            assertTrue("${lesson.id}: exercises missing", lesson.exercises.size >= 4)
            assertTrue("${lesson.id}: invalid pass score", lesson.passingScore in 1..100)
        }
    }

    @Test
    fun lessonIdsAreUniqueAndRepositoryCanFindEveryLesson() {
        val lessons = CourseRepository.getAllCourses()
            .flatMap { it.modules }
            .flatMap { it.lessons }

        assertEquals(lessons.size, lessons.map { it.id }.toSet().size)
        lessons.forEach { lesson ->
            assertEquals(lesson.id, CourseRepository.getLesson(lesson.id)?.id)
        }
    }
}
