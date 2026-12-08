
package com.example.emora.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class DictionaryWord(
    val id: String = "",
    val word: String = "",
    val translation: String = "",
    val example: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

object DictionaryRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private fun wordsCollection() =
        auth.currentUser?.uid?.let { uid ->
            db.collection("users")
                .document(uid)
                .collection("dictionary")
        }

    fun addWord(
        word: DictionaryWord,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = wordsCollection()

        if (collection == null) {
            onError("Пользователь не авторизован")
            return
        }

        val document = collection.document()

        val newWord = word.copy(
            id = document.id,
            createdAt = System.currentTimeMillis()
        )

        document.set(newWord)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onError(exception.message ?: "Не удалось добавить слово")
            }
    }

    fun loadWords(
        onSuccess: (List<DictionaryWord>) -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = wordsCollection()

        if (collection == null) {
            onError("Пользователь не авторизован")
            return
        }

        collection
            .orderBy("createdAt")
            .get()
            .addOnSuccessListener { result ->
                val words = result.documents.mapNotNull { document ->
                    document.toObject(DictionaryWord::class.java)
                }

                onSuccess(words)
            }
            .addOnFailureListener { exception ->
                onError(exception.message ?: "Не удалось загрузить словарь")
            }
    }

    fun deleteWord(
        wordId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = wordsCollection()

        if (collection == null) {
            onError("Пользователь не авторизован")
            return
        }

        collection.document(wordId)
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onError(exception.message ?: "Не удалось удалить слово")
            }
    }
}
