
package com.example.emora.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

data class TranslationRecord(
    val id: String = "",
    val originalText: String = "",
    val translatedText: String = "",
    val sourceLanguage: String = "",
    val targetLanguage: String = "",
    val createdAt: Long = 0L
)

object TranslationRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private fun translationsCollection() =
        auth.currentUser?.uid?.let { uid ->
            db.collection("users")
                .document(uid)
                .collection("translations")
        }

    fun saveTranslation(
        originalText: String,
        translatedText: String,
        sourceLanguage: String,
        targetLanguage: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = translationsCollection()

        if (collection == null) {
            onError("Пользователь не авторизован")
            return
        }

        val data = hashMapOf(
            "originalText" to originalText,
            "translatedText" to translatedText,
            "sourceLanguage" to sourceLanguage,
            "targetLanguage" to targetLanguage,
            "createdAt" to System.currentTimeMillis()
        )

        collection.document()
            .set(data)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.message ?: "Не удалось сохранить перевод"
                )
            }
    }

    fun loadTranslations(
        onSuccess: (List<TranslationRecord>) -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = translationsCollection()

        if (collection == null) {
            onError("Пользователь не авторизован")
            return
        }

        collection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .get()
            .addOnSuccessListener { snapshot ->

                val records = snapshot.documents.map { document ->
                    TranslationRecord(
                        id = document.id,
                        originalText = document.getString("originalText") ?: "",
                        translatedText = document.getString("translatedText") ?: "",
                        sourceLanguage = document.getString("sourceLanguage") ?: "",
                        targetLanguage = document.getString("targetLanguage") ?: "",
                        createdAt = document.getLong("createdAt") ?: 0L
                    )
                }

                onSuccess(records)
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.message ?: "Не удалось загрузить историю"
                )
            }
    }

    fun deleteTranslation(
        translationId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = translationsCollection()

        if (collection == null) {
            onError("Пользователь не авторизован")
            return
        }

        collection.document(translationId)
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.message ?: "Не удалось удалить перевод"
                )
            }
    }

    fun clearHistory(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = translationsCollection()

        if (collection == null) {
            onError("Пользователь не авторизован")
            return
        }

        collection.get()
            .addOnSuccessListener { snapshot ->

                val batch = db.batch()

                snapshot.documents.forEach { document ->
                    batch.delete(document.reference)
                }

                batch.commit()
                    .addOnSuccessListener {
                        onSuccess()
                    }
                    .addOnFailureListener { exception ->
                        onError(
                            exception.message ?: "Не удалось очистить историю"
                        )
                    }
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.message ?: "Не удалось получить историю"
                )
            }
    }
}
