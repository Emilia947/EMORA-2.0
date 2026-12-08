package com.example.emora.screens.auth

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emora.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException

@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    val auth = remember { FirebaseAuth.getInstance() }
    var isLogin by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var repeatPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("EMORA", fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = EmoraPurple)
        Spacer(Modifier.height(12.dp))
        Text("Учись. Общайся. Развивайся.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp)
        Spacer(Modifier.height(35.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 3.dp
        ) {
            Column(Modifier.padding(24.dp)) {
                Text(
                    if (isLogin) "Добро пожаловать!" else "Создать аккаунт",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (isLogin) "Войдите в свой аккаунт EMORA" else "Начни своё изучение языков",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMessage = ""; successMessage = "" },
                    label = { Text("Электронная почта") },
                    placeholder = { Text("example@gmail.com") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    enabled = !loading
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMessage = "" },
                    label = { Text("Пароль") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !loading
                )

                if (!isLogin) {
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = repeatPassword,
                        onValueChange = { repeatPassword = it; errorMessage = "" },
                        label = { Text("Повторите пароль") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(16.dp),
                        enabled = !loading
                    )
                }

                if (isLogin) {
                    TextButton(
                        onClick = {
                            errorMessage = ""; successMessage = ""
                            val cleanEmail = email.trim()
                            if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                                errorMessage = "Введите корректный адрес электронной почты"
                                return@TextButton
                            }
                            loading = true
                            auth.sendPasswordResetEmail(cleanEmail).addOnCompleteListener { task ->
                                loading = false
                                if (task.isSuccessful) {
                                    successMessage = "Письмо для восстановления пароля отправлено на $cleanEmail"
                                } else {
                                    errorMessage = resetError(task.exception)
                                }
                            }
                        },
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Забыли пароль?", color = EmoraPurple, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (errorMessage.isNotEmpty()) {
                    Text(errorMessage, color = Color(0xFFC44C4C), fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                }
                if (successMessage.isNotEmpty()) {
                    Text(successMessage, color = Color(0xFF168B62), fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        errorMessage = ""; successMessage = ""
                        val cleanEmail = email.trim()
                        if (cleanEmail.isBlank() || password.isBlank()) {
                            errorMessage = "Заполните все обязательные поля"; return@Button
                        }
                        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                            errorMessage = "Введите корректный адрес электронной почты"; return@Button
                        }
                        if (password.length < 6) {
                            errorMessage = "Пароль должен содержать минимум 6 символов"; return@Button
                        }
                        if (!isLogin && repeatPassword.isBlank()) {
                            errorMessage = "Повторите пароль"; return@Button
                        }
                        if (!isLogin && password != repeatPassword) {
                            errorMessage = "Пароли не совпадают"; return@Button
                        }

                        loading = true
                        val request = if (isLogin) {
                            auth.signInWithEmailAndPassword(cleanEmail, password)
                        } else {
                            auth.createUserWithEmailAndPassword(cleanEmail, password)
                        }
                        request.addOnCompleteListener { task ->
                            loading = false
                            if (task.isSuccessful) onAuthSuccess()
                            else errorMessage = authError(task.exception, isLogin)
                        }
                    },
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmoraPurple)
                ) {
                    if (loading) {
                        CircularProgressIndicator(Modifier.size(24.dp), color = MaterialTheme.colorScheme.surface, strokeWidth = 2.dp)
                    } else {
                        Text(
                            if (isLogin) "Войти" else "Зарегистрироваться",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (isLogin) {
                    TextButton(
                        onClick = {
                            loading = true
                            errorMessage = ""
                            auth.signInAnonymously().addOnCompleteListener { task ->
                                loading = false
                                if (task.isSuccessful) onAuthSuccess()
                                else errorMessage = "Не удалось войти как гость. Включите анонимную авторизацию в Firebase"
                            }
                        },
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Продолжить как гость", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        isLogin = !isLogin
                        errorMessage = ""; successMessage = ""; repeatPassword = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !loading
                ) {
                    Text(
                        if (isLogin) "Нет аккаунта? Зарегистрироваться" else "Уже есть аккаунт? Войти",
                        color = EmoraPurple
                    )
                }
            }
        }
    }
}

private fun authError(exception: Exception?, isLogin: Boolean): String {
    val code = (exception as? FirebaseAuthException)?.errorCode
    return when (code) {
        "ERROR_INVALID_EMAIL" -> "Введите корректный адрес электронной почты"
        "ERROR_WEAK_PASSWORD" -> "Пароль слишком простой. Используйте минимум 6 символов"
        "ERROR_EMAIL_ALREADY_IN_USE" -> "Этот адрес электронной почты уже зарегистрирован"
        "ERROR_USER_NOT_FOUND" -> "Пользователь с таким адресом не найден"
        "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" -> "Неверная электронная почта или пароль"
        "ERROR_USER_DISABLED" -> "Этот аккаунт заблокирован"
        "ERROR_TOO_MANY_REQUESTS" -> "Слишком много попыток. Попробуйте позже"
        "ERROR_NETWORK_REQUEST_FAILED" -> "Проверьте подключение к интернету"
        "ERROR_OPERATION_NOT_ALLOWED" -> "Этот способ авторизации отключён в Firebase"
        else -> if (isLogin) "Не удалось выполнить вход. Проверьте данные и попробуйте ещё раз"
        else "Не удалось создать аккаунт. Попробуйте ещё раз"
    }
}

private fun resetError(exception: Exception?): String {
    val code = (exception as? FirebaseAuthException)?.errorCode
    return when (code) {
        "ERROR_INVALID_EMAIL" -> "Введите корректный адрес электронной почты"
        "ERROR_USER_NOT_FOUND" -> "Аккаунт с такой почтой не найден"
        "ERROR_TOO_MANY_REQUESTS" -> "Слишком много попыток. Попробуйте позже"
        "ERROR_NETWORK_REQUEST_FAILED" -> "Проверьте подключение к интернету"
        "ERROR_OPERATION_NOT_ALLOWED" -> "Восстановление пароля отключено в Firebase"
        else -> "Не удалось отправить письмо. Попробуйте ещё раз"
    }
}
