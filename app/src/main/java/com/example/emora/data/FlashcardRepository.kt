
package com.example.emora.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

data class FlashcardProgress(
    val wordId: String = "",
    val knownCount: Int = 0,
    val repeatCount: Int = 0,
    val status: String = "NEW",
    val updatedAt: Long = 0L,
    val nextReviewAt: Long = 0L,
    val streak: Int = 0
)

data class FlashcardStatistics(
    val totalWords: Int = 0,
    val knownWords: Int = 0,
    val wordsToRepeat: Int = 0,
    val newWords: Int = 0
)

object FlashcardRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private fun progressCollection() =
        auth.currentUser?.uid?.let { uid ->
            db.collection("users")
                .document(uid)
                .collection("flashcards")
        }

    private fun getIntervalDays(streak: Int): Long {
        return when (streak) {
            1 -> 1L
            2 -> 3L
            3 -> 7L
            else -> 14L
        }
    }

    fun saveAnswer(
        wordId: String,
        known: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = progressCollection()

        if (collection == null) {
            onError("Пользователь не авторизован")
            return
        }

        if (wordId.isBlank()) {
            onError("Не указан идентификатор слова")
            return
        }

        val document = collection.document(wordId)

        db.runTransaction { transaction ->

            val snapshot = transaction.get(document)

            val knownCount =
                snapshot.getLong("knownCount")?.toInt() ?: 0

            val repeatCount =
                snapshot.getLong("repeatCount")?.toInt() ?: 0

            val oldStreak =
                snapshot.getLong("streak")?.toInt() ?: 0

            val updatedKnown = if (known) knownCount + 1 else knownCount
            val updatedRepeat = if (known) repeatCount else repeatCount + 1

            val newStreak = if (known) oldStreak + 1 else 0

            val now = System.currentTimeMillis()

            val nextReviewAt = if (known) {
                now + getIntervalDays(newStreak) * 24L * 60L * 60L * 1000L
            } else {
                now + 10L * 60L * 1000L
            }

            val newStatus = when {
                !known -> "REPEAT"
                newStreak >= 3 -> "KNOWN"
                else -> "LEARNING"
            }

            val data = mapOf(
                "wordId" to wordId,
                "knownCount" to updatedKnown,
                "repeatCount" to updatedRepeat,
                "streak" to newStreak,
                "status" to newStatus,
                "updatedAt" to now,
                "nextReviewAt" to nextReviewAt
            )

            transaction.set(
                document,
                data,
                SetOptions.merge()
            )

            true

        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener { exception ->
            onError(
                exception.message ?: "Не удалось сохранить результат"
            )
        }
    }

    fun loadProgress(
        onSuccess: (List<FlashcardProgress>) -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = progressCollection()

        if (collection == null) {
            onError("Пользователь не авторизован")
            return
        }

        collection.get()
            .addOnSuccessListener { snapshot ->

                val progressList = snapshot.documents.map { document ->
                    FlashcardProgress(
                        wordId = document.getString("wordId") ?: document.id,
                        knownCount = document.getLong("knownCount")?.toInt() ?: 0,
                        repeatCount = document.getLong("repeatCount")?.toInt() ?: 0,
                        status = document.getString("status") ?: "NEW",
                        updatedAt = document.getLong("updatedAt") ?: 0L,
                        nextReviewAt = document.getLong("nextReviewAt") ?: 0L,
                        streak = document.getLong("streak")?.toInt() ?: 0
                    )
                }

                onSuccess(progressList)
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.message ?: "Не удалось загрузить прогресс"
                )
            }
    }

    fun loadStatistics(
        onSuccess: (FlashcardStatistics) -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = progressCollection()

        if (collection == null) {
            onError("Пользователь не авторизован")
            return
        }

        collection.get()
            .addOnSuccessListener { snapshot ->

                val records = snapshot.documents

                val known = records.count {
                    it.getString("status") == "KNOWN"
                }

                val repeat = records.count {
                    it.getString("status") == "REPEAT"
                }

                val learning = records.count {
                    it.getString("status") == "LEARNING"
                }

                onSuccess(
                    FlashcardStatistics(
                        totalWords = records.size,
                        knownWords = known,
                        wordsToRepeat = repeat,
                        newWords = learning
                    )
                )
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.message ?: "Не удалось загрузить статистику"
                )
            }
    }
}
