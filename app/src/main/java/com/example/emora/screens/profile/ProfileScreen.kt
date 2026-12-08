
package com.example.emora.screens.profile

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import java.io.ByteArrayOutputStream
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import com.google.firebase.storage.FirebaseStorage
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emora.data.AchievementData
import com.example.emora.data.AchievementRepository
import com.example.emora.data.CloudRepository
import com.example.emora.data.DictionaryRepository
import com.example.emora.data.FlashcardRepository
import com.example.emora.data.ProgressRepository
import com.example.emora.ui.theme.*
import com.example.emora.notifications.ReminderScheduler
import com.google.firebase.auth.FirebaseAuth

private const val TAG = "EMORA_PROFILE"

private data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val current: Int,
    val target: Int
) {
    val unlocked: Boolean
        get() = current >= target

    val progress: Float
        get() = (current.toFloat() / target).coerceIn(0f, 1f)
}

@Composable
fun ProfileScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit
) {

    val context = LocalContext.current

    val prefs = remember {
        context.getSharedPreferences(
            "emora_profile",
            Context.MODE_PRIVATE
        )
    }

    var name by remember {
        mutableStateOf(
            prefs.getString("name", "Эмилия") ?: "Эмилия"
        )
    }

    var email by remember {
        mutableStateOf(
            FirebaseAuth.getInstance().currentUser?.email
                ?: prefs.getString("email", "emora@example.com")
                ?: "emora@example.com"
        )
    }

    var showEditDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    var message by remember { mutableStateOf<String?>(null) }
    var photoUrl by remember { mutableStateOf("") }
    var photoBusy by remember { mutableStateOf(false) }
    var remindersEnabled by remember { mutableStateOf(prefs.getBoolean("reminders_enabled", false)) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showPremiumDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }


    fun uploadPhotoBytes(bytes: ByteArray) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            message = "Необходимо войти в аккаунт"
            return
        }
        photoBusy = true
        FirebaseStorage.getInstance().reference
            .child("users/$uid/profile/avatar.jpg")
            .putBytes(bytes)
            .continueWithTask { task ->
                if (!task.isSuccessful) throw (task.exception ?: Exception("Ошибка загрузки"))
                task.result.storage.downloadUrl
            }
            .addOnSuccessListener { uri ->
                CloudRepository.savePhotoUrl(
                    photoUrl = uri.toString(),
                    onSuccess = {
                        photoUrl = uri.toString()
                        photoBusy = false
                        message = "Фотография профиля обновлена"
                    },
                    onError = { error ->
                        photoBusy = false
                        message = "Фото загружено, но ссылка не сохранена: $error"
                    }
                )
            }
            .addOnFailureListener { error ->
                photoBusy = false
                message = "Не удалось загрузить фото: ${error.localizedMessage ?: "ошибка"}"
            }
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) uploadPhotoBytes(bytes)
                else message = "Не удалось прочитать выбранное изображение"
            } catch (error: Exception) {
                message = "Ошибка чтения изображения: ${error.localizedMessage}"
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val output = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)
            uploadPhotoBytes(output.toByteArray())
        }
    }

    // Статистика
    var completedLessons by remember { mutableIntStateOf(0) }
    var dictionaryWords by remember { mutableIntStateOf(0) }
    var knownWords by remember { mutableIntStateOf(0) }
    var wordsToRepeat by remember { mutableIntStateOf(0) }
    var correctAnswers by remember { mutableIntStateOf(0) }

    var statisticsLoading by remember { mutableStateOf(true) }
    var statisticsError by remember { mutableStateOf("") }

    var progressLoaded by remember { mutableStateOf(false) }
    var dictionaryLoaded by remember { mutableStateOf(false) }
    var flashcardsLoaded by remember { mutableStateOf(false) }

    // Загрузка профиля и статистики
    LaunchedEffect(Unit) {

        CloudRepository.loadPhotoUrl(
            onSuccess = { photoUrl = it },
            onError = { /* Фото необязательно: профиль продолжает работать без него. */ }
        )

        CloudRepository.loadProfile(
            onSuccess = { cloudName, cloudEmail ->

                if (cloudName.isNotBlank()) {
                    name = cloudName
                }

                if (cloudEmail.isNotBlank()) {
                    email = cloudEmail
                }

                prefs.edit()
                    .putString("name", name)
                    .putString("email", email)
                    .apply()

                isLoading = false
            },
            onError = { error ->
                isLoading = false
                message = "Не удалось загрузить профиль: $error"
            }
        )

        ProgressRepository.loadProgress(
            onSuccess = { progress ->

                completedLessons = progress.completedLessons
                correctAnswers = progress.correctAnswers

                progressLoaded = true
                statisticsLoading =
                    !(progressLoaded && dictionaryLoaded && flashcardsLoaded)
            },
            onError = { error ->

                statisticsError = error
                progressLoaded = true
                statisticsLoading =
                    !(progressLoaded && dictionaryLoaded && flashcardsLoaded)
            }
        )

        DictionaryRepository.loadWords(
            onSuccess = { words ->

                dictionaryWords = words.size

                dictionaryLoaded = true
                statisticsLoading =
                    !(progressLoaded && dictionaryLoaded && flashcardsLoaded)
            },
            onError = { error ->

                statisticsError = error
                dictionaryLoaded = true
                statisticsLoading =
                    !(progressLoaded && dictionaryLoaded && flashcardsLoaded)
            }
        )

        FlashcardRepository.loadProgress(
            onSuccess = { records ->

                knownWords = records.count {
                    it.status == "KNOWN"
                }

                wordsToRepeat = records.count {
                    it.status == "REPEAT"
                }

                flashcardsLoaded = true
                statisticsLoading =
                    !(progressLoaded && dictionaryLoaded && flashcardsLoaded)
            },
            onError = { error ->

                statisticsError = error
                flashcardsLoaded = true
                statisticsLoading =
                    !(progressLoaded && dictionaryLoaded && flashcardsLoaded)
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "EMORA",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = EmoraPurple
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Мой профиль",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(18.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Настройки приложения",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Тёмная тема", fontWeight = FontWeight.Medium)
                            Text(
                                "Изменить оформление EMORA",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = darkTheme,
                            onCheckedChange = onDarkThemeChange
                        )
                    }
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ежедневные напоминания", fontWeight = FontWeight.Medium)
                            Text(
                                "Напоминать о занятиях раз в день",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = remindersEnabled,
                            onCheckedChange = { enabled ->
                                remindersEnabled = enabled
                                prefs.edit().putBoolean("reminders_enabled", enabled).apply()
                                if (enabled) ReminderScheduler.enable(context)
                                else ReminderScheduler.disable(context)
                                message = if (enabled) {
                                    "Ежедневные напоминания включены"
                                } else {
                                    "Ежедневные напоминания выключены"
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Карточка профиля
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Surface(
                        modifier = Modifier.size(110.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (photoUrl.isNotBlank()) {
                                AsyncImage(
                                    model = photoUrl,
                                    contentDescription = "Фотография профиля",
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(text = "👤", fontSize = 55.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { galleryPicker.launch("image/*") },
                            enabled = !photoBusy
                        ) { Text("Из галереи") }
                        OutlinedButton(
                            onClick = { cameraLauncher.launch(null) },
                            enabled = !photoBusy
                        ) { Text("Камера") }
                    }

                    if (photoBusy) {
                        Spacer(modifier = Modifier.height(8.dp))
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = EmoraPurple
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = email,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            message = null
                            showEditDialog = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmoraPurple
                        )
                    ) {
                        Text("Редактировать профиль")
                    }

                    if (isLoading) {
                        Spacer(modifier = Modifier.height(12.dp))

                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = EmoraPurple
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Статистика
            SectionHeader("МОИ РЕЗУЛЬТАТЫ")

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfileStat(
                        emoji = "📚",
                        value = if (statisticsLoading) "..." else completedLessons.toString(),
                        title = "Уроков",
                        modifier = Modifier.weight(1f)
                    )

                    ProfileStat(
                        emoji = "📝",
                        value = if (statisticsLoading) "..." else dictionaryWords.toString(),
                        title = "Слов",
                        modifier = Modifier.weight(1f)
                    )

                    ProfileStat(
                        emoji = "🏆",
                        value = if (statisticsLoading) "..." else knownWords.toString(),
                        title = "Выучено",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfileStat(
                        emoji = "🔄",
                        value = if (statisticsLoading) "..." else wordsToRepeat.toString(),
                        title = "Повторить",
                        modifier = Modifier.weight(1f)
                    )

                    ProfileStat(
                        emoji = "✓",
                        value = if (statisticsLoading) "..." else correctAnswers.toString(),
                        title = "Правильных ответов",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (statisticsError.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Не удалось загрузить часть статистики: $statisticsError",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Достижения
            AchievementsSection(
                completedLessons = completedLessons,
                dictionaryWords = dictionaryWords,
                knownWords = knownWords,
                correctAnswers = correctAnswers,
                statisticsLoading = statisticsLoading
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Настройки
            SectionHeader("НАСТРОЙКИ")

            Spacer(modifier = Modifier.height(14.dp))

            ProfileMenuItem(
                emoji = "🌐",
                title = "Язык интерфейса",
                subtitle = "Русский",
                onClick = { showLanguageDialog = true }
            )

            Spacer(modifier = Modifier.height(12.dp))

            ProfileMenuItem(
                emoji = "🔔",
                title = "Уведомления",
                subtitle = if (remindersEnabled) "Напоминания включены" else "Настроить напоминания",
                onClick = { showNotificationsDialog = true }
            )

            Spacer(modifier = Modifier.height(12.dp))

            ProfileMenuItem(
                emoji = "💎",
                title = "EMORA Premium",
                subtitle = "Расширенные возможности",
                onClick = { showPremiumDialog = true }
            )

            Spacer(modifier = Modifier.height(12.dp))

            ProfileMenuItem(
                emoji = "ℹ️",
                title = "О приложении",
                subtitle = "EMORA · Версия 2.0",
                onClick = { showAboutDialog = true }
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedButton(
                onClick = {
                    showLogoutDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFFC44C4C)
                )
            ) {
                Text(
                    text = "Выйти из аккаунта",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // Информационное сообщение
    if (showLanguageDialog) AlertDialog(
        onDismissRequest = { showLanguageDialog = false },
        title = { Text("Язык интерфейса") },
        text = { Text("Сейчас доступен русский интерфейс. Поддержка других языков будет добавлена отдельно.") },
        confirmButton = { TextButton(onClick = { showLanguageDialog = false }) { Text("Понятно") } }
    )

    if (showNotificationsDialog) AlertDialog(
        onDismissRequest = { showNotificationsDialog = false },
        title = { Text("Уведомления") },
        text = {
            Column {
                Text("Ежедневные напоминания об обучении")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Включить напоминания", modifier = Modifier.weight(1f))
                    Switch(
                        checked = remindersEnabled,
                        onCheckedChange = { enabled ->
                            remindersEnabled = enabled
                            prefs.edit().putBoolean("reminders_enabled", enabled).apply()
                            if (enabled) ReminderScheduler.enable(context)
                            else ReminderScheduler.disable(context)
                        }
                    )
                }
                Text("Android может ограничивать точное время доставки периодических напоминаний.", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { showNotificationsDialog = false }) { Text("Готово") } }
    )

    if (showPremiumDialog) AlertDialog(
        onDismissRequest = { showPremiumDialog = false },
        title = { Text("EMORA Premium 💎") },
        text = { Text("Раздел Premium пока информационный. Покупка подписки и оплата через Google Play Billing ещё не подключены.") },
        confirmButton = { TextButton(onClick = { showPremiumDialog = false }) { Text("Понятно") } }
    )

    if (showAboutDialog) AlertDialog(
        onDismissRequest = { showAboutDialog = false },
        title = { Text("О приложении EMORA") },
        text = { Text("EMORA 2.0\nУчись. Общайся. Развивайся.\n\nПриложение для изучения языков: курсы, личный словарь, карточки, переводчик и отслеживание прогресса.") },
        confirmButton = { TextButton(onClick = { showAboutDialog = false }) { Text("Закрыть") } }
    )

    message?.let { dialogMessage ->

        AlertDialog(
            onDismissRequest = {
                message = null
            },
            title = {
                Text("Сообщение EMORA")
            },
            text = {
                Text(dialogMessage)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        message = null
                    }
                ) {
                    Text("Понятно")
                }
            }
        )
    }

    // Редактирование профиля
    if (showEditDialog) {

        var editedName by remember {
            mutableStateOf(name)
        }

        var editedEmail by remember {
            mutableStateOf(email)
        }

        AlertDialog(
            onDismissRequest = {
                if (!isSaving) {
                    showEditDialog = false
                }
            },
            title = {
                Text("Редактирование профиля")
            },
            text = {
                Column {

                    OutlinedTextField(
                        value = editedName,
                        onValueChange = {
                            editedName = it
                        },
                        label = {
                            Text("Имя")
                        },
                        singleLine = true,
                        enabled = !isSaving
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = editedEmail,
                        onValueChange = {
                            editedEmail = it
                        },
                        label = {
                            Text("Электронная почта профиля")
                        },
                        singleLine = true,
                        enabled = !isSaving
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Изменение этого адреса не меняет email для входа в аккаунт.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {

                TextButton(
                    enabled = !isSaving,
                    onClick = {

                        val newName = editedName.trim()
                        val newEmail = editedEmail.trim()

                        if (newName.isBlank() || newEmail.isBlank()) {

                            message = "Заполни оба поля."

                        } else {

                            isSaving = true

                            CloudRepository.saveProfile(
                                name = newName,
                                email = newEmail,
                                onSuccess = {

                                    name = newName
                                    email = newEmail

                                    prefs.edit()
                                        .putString("name", name)
                                        .putString("email", email)
                                        .apply()

                                    isSaving = false
                                    showEditDialog = false
                                    message = "Профиль успешно сохранён в облаке!"
                                },
                                onError = { error ->

                                    isSaving = false
                                    message = "Не удалось сохранить профиль: $error"
                                }
                            )
                        }
                    }
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Сохранить")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSaving,
                    onClick = {
                        showEditDialog = false
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
    }

    // Выход из аккаунта
    if (showLogoutDialog) {

        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            title = {
                Text("Выход из аккаунта")
            },
            text = {
                Text("Вы действительно хотите выйти?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        FirebaseAuth.getInstance().signOut()
                        showLogoutDialog = false
                    }
                ) {
                    Text("Выйти")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun ProfileStat(
    emoji: String,
    value: String,
    title: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier.padding(
                vertical = 18.dp,
                horizontal = 8.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = emoji,
                fontSize = 25.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = EmoraPurple
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = title,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AchievementsSection(
    completedLessons: Int,
    dictionaryWords: Int,
    knownWords: Int,
    correctAnswers: Int,
    statisticsLoading: Boolean
) {
    var savedAchievementIds by remember {
        mutableStateOf<Set<String>>(emptySet())
    }

    var achievementsError by remember {
        mutableStateOf<String?>(null)
    }

    var achievementsLoaded by remember {
        mutableStateOf(false)
    }

    val achievements = listOf(
        Achievement(
            "first_lesson",
            "Первые шаги",
            "Заверши первый урок",
            "🌱",
            completedLessons,
            1
        ),
        Achievement(
            "five_lessons",
            "Начинающий ученик",
            "Заверши 5 уроков",
            "📚",
            completedLessons,
            5
        ),
        Achievement(
            "ten_lessons",
            "Настойчивость",
            "Заверши 10 уроков",
            "🎓",
            completedLessons,
            10
        ),
        Achievement(
            "first_words",
            "Первое слово",
            "Добавь 10 слов в словарь",
            "📝",
            dictionaryWords,
            10
        ),
        Achievement(
            "vocabulary_50",
            "Словарный запас",
            "Добавь 50 слов в словарь",
            "📖",
            dictionaryWords,
            50
        ),
        Achievement(
            "vocabulary_100",
            "Мастер слов",
            "Добавь 100 слов в словарь",
            "🏆",
            dictionaryWords,
            100
        ),
        Achievement(
            "known_10",
            "Память отличника",
            "Выучи 10 слов",
            "🧠",
            knownWords,
            10
        ),
        Achievement(
            "known_50",
            "Полиглот",
            "Выучи 50 слов",
            "🌍",
            knownWords,
            50
        ),
        Achievement(
            "correct_50",
            "Точный ответ",
            "Дай 50 правильных ответов",
            "✨",
            correctAnswers,
            50
        ),
        Achievement(
            "correct_100",
            "Знаток языка",
            "Дай 100 правильных ответов",
            "💎",
            correctAnswers,
            100
        )
    )

    // Загружаем уже полученные достижения.
    LaunchedEffect(Unit) {
        AchievementRepository.loadUnlockedAchievements(
            onSuccess = { ids ->
                savedAchievementIds = ids
                achievementsLoaded = true
                achievementsError = null
            },
            onError = { error ->
                achievementsError = error
                achievementsLoaded = true

                Log.e(TAG, "Ошибка загрузки достижений: $error")
            }
        )
    }

    // Сохраняем награды только после загрузки статистики
    // и получения списка ранее открытых достижений.
    LaunchedEffect(
        achievements,
        achievementsLoaded,
        statisticsLoading
    ) {
        if (!achievementsLoaded || statisticsLoading) {
            return@LaunchedEffect
        }

        val unlockedAchievements = achievements
            .filter { it.unlocked }
            .map { achievement ->
                AchievementData(
                    id = achievement.id,
                    title = achievement.title,
                    description = achievement.description,
                    target = achievement.target,
                    current = achievement.current
                )
            }

        if (unlockedAchievements.isNotEmpty()) {
            AchievementRepository.saveUnlockedAchievements(
                achievements = unlockedAchievements,
                onSuccess = { ids ->
                    savedAchievementIds = savedAchievementIds + ids
                    achievementsError = null
                },
                onError = { error ->
                    achievementsError = error
                    Log.e(TAG, "Ошибка сохранения достижений: $error")
                }
            )
        }
    }

    // Объединяем текущий прогресс с сохранёнными наградами.
    val displayAchievements = achievements.map { achievement ->
        if (achievement.id in savedAchievementIds) {
            achievement.copy(
                current = achievement.target
            )
        } else {
            achievement
        }
    }

    val unlockedCount = displayAchievements.count {
        it.unlocked
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        SectionHeader("ДОСТИЖЕНИЯ")

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🏆",
                        fontSize = 30.sp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Твои награды",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "$unlockedCount из ${displayAchievements.size} открыто",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                LinearProgressIndicator(
                    progress = unlockedCount.toFloat() /
                            displayAchievements.size,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp),
                    color = EmoraPurple,
                    trackColor = MaterialTheme.colorScheme.outlineVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        displayAchievements.forEach { achievement ->
            AchievementCard(achievement)

            Spacer(modifier = Modifier.height(10.dp))
        }

        achievementsError?.let { error ->
            Text(
                text = "Ошибка достижений: $error",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun AchievementCard(
    achievement: Achievement
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        if (achievement.unlocked) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        RoundedCornerShape(17.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (achievement.unlocked) {
                        achievement.emoji
                    } else {
                        "🔒"
                    },
                    fontSize = 25.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = achievement.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = achievement.description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(9.dp))

                LinearProgressIndicator(
                    progress = achievement.progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = if (achievement.unlocked) {
                        EmoraMint
                    } else {
                        EmoraPurple
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${achievement.current.coerceAtMost(achievement.target)} / ${achievement.target}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (achievement.unlocked) {
                Text(
                    text = "✓",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF39A879)
                )
            }
        }
    }
}

@Composable
private fun ProfileMenuItem(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = emoji,
                fontSize = 27.sp
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
