
package com.example.emora.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

data class LearningProgress(
    val completedLessons: Int = 0,
    val correctAnswers: Int = 0,
    val currentLevel: String = "A1",
    val completedLessonIds: List<String> = emptyList()
)

object ProgressRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private fun progressDocument() =
        auth.currentUser?.uid?.let { uid ->
            db.collection("users")
                .document(uid)
                .collection("progress")
                .document("main")
        }

    // Загрузка прогресса
    fun loadProgress(
        onSuccess: (LearningProgress) -> Unit,
        onError: (String) -> Unit
    ) {
        val document = progressDocument()

        if (document == null) {
            onError("Пользователь не авторизован")
            return
        }

        document.get()
            .addOnSuccessListener { snapshot ->

                val progress = LearningProgress(
                    completedLessons = snapshot.getLong("completedLessons")?.toInt() ?: 0,
                    correctAnswers = snapshot.getLong("correctAnswers")?.toInt() ?: 0,
                    currentLevel = snapshot.getString("currentLevel") ?: "A1",
                    completedLessonIds = snapshot.get("completedLessonIds") as? List<String>
                        ?: emptyList()
                )

                onSuccess(progress)
            }
            .addOnFailureListener { exception ->
                onError(exception.message ?: "Не удалось загрузить прогресс")
            }
    }

    // Сохранение результата завершённого урока
    fun completeLesson(
        lessonId: String,
        correctAnswers: Int,
        currentLevel: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val document = progressDocument()

        if (document == null) {
            onError("Пользователь не авторизован")
            return
        }

        if (lessonId.isBlank()) {
            onError("Не указан идентификатор урока")
            return
        }

        if (correctAnswers < 0) {
            onError("Количество правильных ответов не может быть отрицательным")
            return
        }

        db.runTransaction { transaction ->

            val snapshot = transaction.get(document)

            val completedIds =
                snapshot.get("completedLessonIds") as? List<String>
                    ?: emptyList()

            // Повторное завершение того же урока
            // не увеличивает статистику повторно
            if (lessonId !in completedIds) {

                val updates = mapOf(
                    "completedLessons" to FieldValue.increment(1),
                    "correctAnswers" to FieldValue.increment(correctAnswers.toLong()),
                    "completedLessonIds" to FieldValue.arrayUnion(lessonId),
                    "currentLevel" to currentLevel,
                    "updatedAt" to System.currentTimeMillis()
                )

                transaction.set(
                    document,
                    updates,
                    com.google.firebase.firestore.SetOptions.merge()
                )
            }

            true

        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener { exception ->
            onError(exception.message ?: "Не удалось сохранить результат урока")
        }
    }

    // Изменение текущего уровня
    fun updateLevel(
        level: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val document = progressDocument()

        if (document == null) {
            onError("Пользователь не авторизован")
            return
        }

        document.set(
            mapOf(
                "currentLevel" to level,
                "updatedAt" to System.currentTimeMillis()
            ),
            com.google.firebase.firestore.SetOptions.merge()
        )
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onError(exception.message ?: "Не удалось изменить уровень")
            }
    }
}
