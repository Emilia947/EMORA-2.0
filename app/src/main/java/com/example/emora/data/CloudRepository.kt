
package com.example.emora.data

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage

object CloudRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private fun profileDocument() =
        auth.currentUser?.let { user ->
            db.collection("users")
                .document(user.uid)
                .collection("profile")
                .document("main")
        }

    // Сохранение основных данных профиля
    fun saveProfile(
        name: String,
        email: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val document = profileDocument()

        if (document == null) {
            onError("Пользователь не авторизован")
            return
        }

        val data = mapOf(
            "name" to name,
            "email" to email,
            "updatedAt" to System.currentTimeMillis()
        )

        document.set(data, SetOptions.merge())
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.localizedMessage
                        ?: "Не удалось сохранить профиль"
                )
            }
    }

    // Загрузка фотографии в Firebase Storage
    fun uploadProfilePhoto(
        imageUri: Uri,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = auth.currentUser

        if (user == null) {
            onError("Пользователь не авторизован")
            return
        }

        val photoRef = storage.reference
            .child("users/${user.uid}/profile/profile.jpg")

        photoRef.putFile(imageUri)
            .addOnSuccessListener {
                photoRef.downloadUrl
                    .addOnSuccessListener { downloadUri ->

                        val photoUrl = downloadUri.toString()

                        savePhotoUrl(
                            photoUrl = photoUrl,
                            onSuccess = {
                                onSuccess(photoUrl)
                            },
                            onError = { error ->
                                onError(error)
                            }
                        )
                    }
                    .addOnFailureListener { exception ->
                        onError(
                            exception.localizedMessage
                                ?: "Не удалось получить ссылку на фотографию"
                        )
                    }
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.localizedMessage
                        ?: "Не удалось загрузить фотографию в Firebase Storage"
                )
            }
    }

    // Сохранение ссылки на фотографию в Firestore
    fun savePhotoUrl(
        photoUrl: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val document = profileDocument()

        if (document == null) {
            onError("Пользователь не авторизован")
            return
        }

        document.set(
            mapOf(
                "photoUrl" to photoUrl,
                "updatedAt" to System.currentTimeMillis()
            ),
            SetOptions.merge()
        )
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.localizedMessage
                        ?: "Не удалось сохранить фотографию"
                )
            }
    }

    // Получение ссылки на фотографию
    fun loadPhotoUrl(
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val document = profileDocument()

        if (document == null) {
            onError("Пользователь не авторизован")
            return
        }

        document.get()
            .addOnSuccessListener { snapshot ->
                onSuccess(
                    snapshot.getString("photoUrl").orEmpty()
                )
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.localizedMessage
                        ?: "Не удалось загрузить фотографию"
                )
            }
    }

    // Загрузка имени и почты пользователя
    fun loadProfile(
        onSuccess: (String, String) -> Unit,
        onError: (String) -> Unit
    ) {
        val document = profileDocument()

        if (document == null) {
            onError("Пользователь не авторизован")
            return
        }

        document.get()
            .addOnSuccessListener { snapshot ->
                onSuccess(
                    snapshot.getString("name") ?: "",
                    snapshot.getString("email") ?: ""
                )
            }
            .addOnFailureListener { exception ->
                onError(
                    exception.localizedMessage
                        ?: "Не удалось загрузить профиль"
                )
            }
    }
}
