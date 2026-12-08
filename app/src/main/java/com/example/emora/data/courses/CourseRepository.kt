
package com.example.emora.data.courses

/**
 * Репозиторий учебных курсов EMORA.
 *
 * Отвечает за получение курсов, модулей,
 * уроков и упражнений.
 *
 * Учебные материалы хранятся локально,
 * прогресс пользователя будет храниться отдельно в Firebase.
 */

object CourseRepository {

    /**
     * Получить все доступные курсы.
     */
    fun getAllCourses(): List<LearningCourse> {
        return EnglishCourseData.courses
    }

    /**
     * Получить курс по идентификатору.
     */
    fun getCourse(courseId: String): LearningCourse? {
        return EnglishCourseData.getCourseById(courseId)
    }

    /**
     * Получить курс по уровню.
     */
    fun getCourseByLevel(level: CourseLevel): LearningCourse? {
        return EnglishCourseData.getCourse(level)
    }

    /**
     * Получить все модули выбранного курса.
     */
    fun getModules(courseId: String): List<CourseModule> {
        return getCourse(courseId)?.modules ?: emptyList()
    }

    /**
     * Получить модуль по идентификатору.
     */
    fun getModule(moduleId: String): CourseModule? {
        return EnglishCourseData.courses
            .flatMap { it.modules }
            .firstOrNull { it.id == moduleId }
    }

    /**
     * Получить все уроки выбранного модуля.
     */
    fun getLessons(moduleId: String): List<CourseLesson> {
        return getModule(moduleId)?.lessons ?: emptyList()
    }

    /**
     * Получить урок по идентификатору.
     */
    fun getLesson(lessonId: String): CourseLesson? {
        return EnglishCourseData.courses
            .flatMap { it.modules }
            .flatMap { it.lessons }
            .firstOrNull { it.id == lessonId }
    }

    /**
     * Получить задания конкретного урока.
     */
    fun getExercises(lessonId: String): List<CourseExercise> {
        return getLesson(lessonId)?.exercises ?: emptyList()
    }

    /**
     * Получить словарь конкретного урока.
     */
    fun getVocabulary(lessonId: String): List<VocabularyItem> {
        return getLesson(lessonId)?.vocabulary ?: emptyList()
    }

    /**
     * Получить грамматические правила урока.
     */
    fun getGrammar(lessonId: String): List<GrammarRule> {
        return getLesson(lessonId)?.grammar ?: emptyList()
    }

    /**
     * Получить теоретические материалы урока.
     */
    fun getTheory(lessonId: String): List<LessonContentBlock> {
        return getLesson(lessonId)?.theory ?: emptyList()
    }

    /**
     * Проверить существование курса.
     */
    fun courseExists(courseId: String): Boolean {
        return getCourse(courseId) != null
    }

    /**
     * Проверить существование урока.
     */
    fun lessonExists(lessonId: String): Boolean {
        return getLesson(lessonId) != null
    }
}
