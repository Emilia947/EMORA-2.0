
package com.example.emora.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import coil.compose.AsyncImage
import com.example.emora.data.CloudRepository
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emora.ui.components.EmoraCard
import com.example.emora.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun HomeScreen(
    onOpenProfile: () -> Unit,
    onOpenCourses: () -> Unit,
    onOpenDictionary: () -> Unit,
    onOpenTranslator: () -> Unit
) {

    var completedLessons by remember { mutableIntStateOf(0) }
    var correctAnswers by remember { mutableIntStateOf(0) }
    var dictionaryWords by remember { mutableIntStateOf(0) }
    var currentLevel by remember { mutableStateOf("A1") }
    var photoUrl by remember { mutableStateOf("") }
    var levelMenuExpanded by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }

    fun loadStatistics() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId == null) {
            loadError = "Не удалось определить пользователя"
            isLoading = false
            return
        }

        val db = FirebaseFirestore.getInstance()

        db.collection("users")
            .document(userId)
            .collection("progress")
            .document("main")
            .get()
            .addOnSuccessListener { document ->

                completedLessons =
                    document.getLong("completedLessons")?.toInt() ?: 0

                correctAnswers =
                    document.getLong("correctAnswers")?.toInt() ?: 0

                currentLevel =
                    document.getString("currentLevel") ?: "A1"
            }
            .addOnFailureListener { exception ->
                loadError = exception.message
            }
            .addOnCompleteListener {

                db.collection("users")
                    .document(userId)
                    .collection("dictionary")
                    .get()
                    .addOnSuccessListener { snapshot ->
                        dictionaryWords = snapshot.size()
                    }
                    .addOnFailureListener { exception ->
                        loadError = exception.message
                    }
                    .addOnCompleteListener {
                        isLoading = false
                    }
            }
    }

    LaunchedEffect(Unit) {
        loadStatistics()
        CloudRepository.loadPhotoUrl(
            onSuccess = { photoUrl = it },
            onError = { /* Фото профиля необязательно для главного экрана. */ }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {

        Spacer(modifier = Modifier.height(16.dp))

        // Шапка приложения
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column {
                Text(
                    text = "EMORA",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = EmoraPurple
                )

                Text(
                    text = "Learn. Explore. Grow.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                modifier = Modifier
                    .size(52.dp)
                    .clickable(onClick = onOpenProfile),
                shape = CircleShape,
                color = EmoraPurpleLight
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (photoUrl.isNotBlank()) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Открыть профиль",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text("👤", fontSize = 25.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Приветствие
        Text(
            text = "Привет! ✨",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Время сделать ещё один шаг вперёд",
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Информация о занятиях
        EmoraCard(
            modifier = Modifier.clickable(onClick = onOpenCourses),
            backgroundColor = EmoraApricot
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            Color.White.copy(alpha = 0.45f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("📅", fontSize = 28.sp)
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "Твой учебный путь",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Каждый урок приближает к цели!",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Реальная статистика
        EmoraCard {

            Text(
                text = "Твой прогресс",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(18.dp))

            if (isLoading) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = EmoraPurple
                    )
                }

            } else {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Surface(
                        modifier = Modifier.size(126.dp),
                        shape = CircleShape,
                        color = EmoraPurpleLight
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = completedLessons.toString(),
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmoraPurple
                            )

                            Text(
                                text = "уроков",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        StatisticItem(
                            icon = "📚",
                            value = completedLessons.toString(),
                            label = "завершено"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        StatisticItem(
                            icon = "📖",
                            value = dictionaryWords.toString(),
                            label = "слов в словаре"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        StatisticItem(
                            icon = "⭐",
                            value = correctAnswers.toString(),
                            label = "верных ответов"
                        )
                    }
                }
            }

            if (loadError != null) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Не удалось загрузить часть статистики",
                    fontSize = 13.sp,
                    color = Color(0xFFC44C4C)
                )

                TextButton(
                    onClick = {
                        isLoading = true
                        loadError = null
                        loadStatistics()
                    }
                ) {
                    Text(
                        text = "Повторить загрузку",
                        color = EmoraPurple
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Изучаемый язык
        SectionTitle("ИЗУЧАЕМЫЙ ЯЗЫК")

        Spacer(modifier = Modifier.height(10.dp))

        Box {
            EmoraCard(
                modifier = Modifier.clickable { levelMenuExpanded = true },
                backgroundColor = EmoraPurpleLight
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                Text(
                    text = "🇬🇧",
                    fontSize = 32.sp
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Английский",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Текущий уровень · $currentLevel",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                    Text(
                        text = "⌄",
                        fontSize = 24.sp,
                        color = EmoraPurple
                    )
                }
            }

            DropdownMenu(
                expanded = levelMenuExpanded,
                onDismissRequest = { levelMenuExpanded = false }
            ) {
                listOf("A1", "A2", "B1", "B2", "C1", "C2").forEach { level ->
                    DropdownMenuItem(
                        text = { Text("Уровень $level") },
                        onClick = {
                            currentLevel = level
                            levelMenuExpanded = false
                            val uid = FirebaseAuth.getInstance().currentUser?.uid
                            if (uid != null) {
                                FirebaseFirestore.getInstance()
                                    .collection("users")
                                    .document(uid)
                                    .collection("progress")
                                    .document("main")
                                    .set(
                                        mapOf("currentLevel" to level),
                                        com.google.firebase.firestore.SetOptions.merge()
                                    )
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Текущий урок
        SectionTitle("ПРОДОЛЖИТЬ ОБУЧЕНИЕ")

        Spacer(modifier = Modifier.height(10.dp))

        EmoraCard(
            modifier = Modifier.clickable(onClick = onOpenCourses),
            backgroundColor = MaterialTheme.colorScheme.surface
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            EmoraMint,
                            RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("👋", fontSize = 30.sp)
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "Знакомство",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Практика английского · A1",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Нажми, чтобы открыть курсы и продолжить обучение.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Быстрые действия
        SectionTitle("БЫСТРЫЙ ДОСТУП")

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            QuickActionCard(
                modifier = Modifier.weight(1f),
                icon = "🗂",
                title = "Словарь",
                subtitle = "Мои слова",
                color = EmoraPurpleLight,
                onClick = onOpenDictionary
            )

            QuickActionCard(
                modifier = Modifier.weight(1f),
                icon = "✦",
                title = "ИИ",
                subtitle = "Переводчик",
                color = EmoraMint,
                onClick = onOpenTranslator
            )
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
private fun StatisticItem(
    icon: String,
    value: String,
    label: String
) {

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = icon,
            fontSize = 19.sp
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.width(4.dp))

        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SectionTitle(
    text: String
) {

    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 1.sp
    )
}

@Composable
private fun QuickActionCard(
    modifier: Modifier = Modifier,
    icon: String,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {

    EmoraCard(
        modifier = modifier.clickable(onClick = onClick),
        backgroundColor = color
    ) {

        Text(
            text = icon,
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
