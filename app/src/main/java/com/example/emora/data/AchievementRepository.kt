package com.example.emora.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class AchievementData(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val current: Int
) {
    val unlocked: Boolean
        get() = current >= target
}

object AchievementRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private fun achievementsCollection() =
        auth.currentUser?.uid?.let { uid ->
            db.collection("users")
                .document(uid)
                .collection("achievements")
        }

    // Загружает ID уже полученных достижений.
    fun loadUnlockedAchievements(
        onSuccess: (Set<String>) -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = achievementsCollection()

        if (collection == null) {
            onError("Пользователь не авторизован")
            return
        }

        collection.get()
            .addOnSuccessListener { result ->
                val ids = result.documents
                    .map { it.id }
                    .toSet()

                onSuccess(ids)
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.message
                        ?: "Не удалось загрузить достижения"
                )
            }
    }

    // Сохраняет новые достижения, не перезаписывая уже полученные.
    fun saveUnlockedAchievements(
        achievements: List<AchievementData>,
        onSuccess: (Set<String>) -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = achievementsCollection()

        if (collection == null) {
            onError("Пользователь не авторизован")
            return
        }

        val unlocked = achievements.filter { it.unlocked }

        if (unlocked.isEmpty()) {
            onSuccess(emptySet())
            return
        }

        collection.get()
            .addOnSuccessListener { result ->

                val existingIds = result.documents
                    .map { it.id }
                    .toSet()

                val newAchievements = unlocked.filter {
                    it.id !in existingIds
                }

                if (newAchievements.isEmpty()) {
                    onSuccess(existingIds)
                    return@addOnSuccessListener
                }

                val batch = db.batch()

                newAchievements.forEach { achievement ->
                    val document = collection.document(achievement.id)

                    val data = hashMapOf(
                        "id" to achievement.id,
                        "title" to achievement.title,
                        "description" to achievement.description,
                        "target" to achievement.target,
                        "current" to achievement.current,
                        "unlocked" to true,
                        "unlockedAt" to System.currentTimeMillis()
                    )

                    batch.set(document, data)
                }

                batch.commit()
                    .addOnSuccessListener {
                        onSuccess(
                            existingIds + newAchievements.map { it.id }
                        )
                    }
                    .addOnFailureListener { exception ->
                        onError(
                            exception.message
                                ?: "Не удалось сохранить достижения"
                        )
                    }
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.message
                        ?: "Не удалось проверить достижения"
                )
            }
    }
}