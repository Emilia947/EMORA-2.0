
package com.example.emora.screens.flashcards

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emora.data.DictionaryRepository
import com.example.emora.data.DictionaryWord
import com.example.emora.data.FlashcardProgress
import com.example.emora.data.FlashcardRepository
import com.example.emora.ui.theme.*

@Composable
fun FlashcardsScreen() {

    var sessionWords by remember {
        mutableStateOf<List<DictionaryWord>>(emptyList())
    }

    var progressData by remember {
        mutableStateOf<Map<String, FlashcardProgress>>(emptyMap())
    }

    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var isFlipped by remember { mutableStateOf(false) }
    var sessionFinished by remember { mutableStateOf(false) }
    var hasWords by remember { mutableStateOf(false) }

    var currentIndex by remember { mutableIntStateOf(0) }
    var knownCount by remember { mutableIntStateOf(0) }
    var repeatCount by remember { mutableIntStateOf(0) }
    var answeredCount by remember { mutableIntStateOf(0) }

    var errorMessage by remember { mutableStateOf("") }

    fun loadWords() {
        isLoading = true
        errorMessage = ""

        DictionaryRepository.loadWords(
            onSuccess = { loadedWords ->

                hasWords = loadedWords.isNotEmpty()

                FlashcardRepository.loadProgress(
                    onSuccess = { records ->

                        val now = System.currentTimeMillis()

                        progressData = records.associateBy {
                            it.wordId
                        }

                        // Оставляем новые слова и слова,
                        // у которых наступило время повторения.
                        val dueWords = loadedWords.filter { word ->
                            val progress = progressData[word.id]

                            progress == null ||
                                    progress.nextReviewAt <= now
                        }.shuffled()

                        sessionWords = dueWords

                        currentIndex = 0
                        knownCount = 0
                        repeatCount = 0
                        answeredCount = 0
                        isFlipped = false
                        sessionFinished = dueWords.isEmpty()
                        isLoading = false
                    },
                    onError = { message ->
                        errorMessage = message
                        isLoading = false
                    }
                )
            },
            onError = { message ->
                errorMessage = message
                isLoading = false
            }
        )
    }

    LaunchedEffect(Unit) {
        loadWords()
    }

    val currentWord = sessionWords.getOrNull(currentIndex)

    val progress = if (sessionWords.isEmpty()) {
        0f
    } else {
        answeredCount.toFloat() / sessionWords.size.toFloat()
    }

    fun answerCard(known: Boolean) {
        val word = currentWord ?: return

        if (isSaving) return

        isSaving = true
        errorMessage = ""

        FlashcardRepository.saveAnswer(
            wordId = word.id,
            known = known,
            onSuccess = {

                val oldProgress = progressData[word.id]
                    ?: FlashcardProgress(wordId = word.id)

                val updatedKnown = oldProgress.knownCount +
                        if (known) 1 else 0

                val updatedRepeat = oldProgress.repeatCount +
                        if (known) 0 else 1

                val updatedStreak = if (known) {
                    oldProgress.streak + 1
                } else {
                    0
                }

                val newStatus = when {
                    !known -> "REPEAT"
                    updatedStreak >= 3 -> "KNOWN"
                    else -> "LEARNING"
                }

                val nextReviewAt = if (known) {
                    val intervalDays = when (updatedStreak) {
                        1 -> 1L
                        2 -> 3L
                        3 -> 7L
                        else -> 14L
                    }

                    System.currentTimeMillis() +
                            intervalDays * 24L * 60L * 60L * 1000L
                } else {
                    System.currentTimeMillis() +
                            10L * 60L * 1000L
                }

                progressData = progressData + (
                        word.id to FlashcardProgress(
                            wordId = word.id,
                            knownCount = updatedKnown,
                            repeatCount = updatedRepeat,
                            status = newStatus,
                            updatedAt = System.currentTimeMillis(),
                            nextReviewAt = nextReviewAt,
                            streak = updatedStreak
                        )
                        )

                if (known) {
                    knownCount++
                } else {
                    repeatCount++
                }

                answeredCount++
                isFlipped = false
                isSaving = false

                if (currentIndex + 1 < sessionWords.size) {
                    currentIndex++
                } else {
                    sessionFinished = true
                }
            },
            onError = { message ->
                isSaving = false
                errorMessage = message
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 16.dp)
    ) {

        Text(
            text = "EMORA",
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = EmoraPurple
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Карточки слов",
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Повторяй слова в нужное время",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = EmoraPurple)
            }

        } else if (errorMessage.isNotEmpty() && sessionWords.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(onClick = { loadWords() }) {
                        Text("Повторить")
                    }
                }
            }

        } else if (!hasWords) {

            EmptyFlashcards(
                title = "Пока нет слов",
                message = "Добавь слова в личный словарь, и они появятся здесь."
            )

        } else if (sessionFinished || currentWord == null) {

            if (answeredCount > 0) {
                SessionResult(
                    total = answeredCount,
                    known = knownCount,
                    repeat = repeatCount,
                    onRestart = { loadWords() }
                )
            } else {
                EmptyFlashcards(
                    title = "На сегодня всё!",
                    message = "Сейчас нет слов для повторения. Новые карточки появятся, когда наступит время следующего занятия.",
                    buttonText = "Проверить снова",
                    onButtonClick = { loadWords() }
                )
            }

        } else {

            Text(
                text = "КАРТОЧКА ${currentIndex + 1} ИЗ ${sessionWords.size}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = EmoraPurple,
                trackColor = EmoraPurpleLight
            )

            Spacer(modifier = Modifier.height(28.dp))

            Flashcard(
                word = currentWord,
                isFlipped = isFlipped,
                onFlip = {
                    if (!isSaving) {
                        isFlipped = !isFlipped
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = if (isFlipped) {
                    "Ты вспомнил перевод?"
                } else {
                    "Нажми на карточку, чтобы увидеть перевод"
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isFlipped) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { answerCard(false) },
                        enabled = !isSaving,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Повторить", color = EmoraPurple)
                    }

                    Button(
                        onClick = { answerCard(true) },
                        enabled = !isSaving,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmoraPurple
                        )
                    ) {
                        Text("Знаю")
                    }
                }

                if (isSaving) {
                    Spacer(modifier = Modifier.height(12.dp))

                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = EmoraPurple
                    )
                }

            } else {

                OutlinedButton(
                    onClick = { isFlipped = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Показать перевод",
                        color = EmoraPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatisticItem("Знаю", knownCount.toString())
                StatisticItem("Повторить", repeatCount.toString())
                StatisticItem(
                    "Осталось",
                    (sessionWords.size - answeredCount).toString()
                )
            }

            if (errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun EmptyFlashcards(
    title: String,
    message: String,
    buttonText: String? = null,
    onButtonClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "✦",
                fontSize = 48.sp,
                color = EmoraPurple
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = message,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (buttonText != null && onButtonClick != null) {
                Spacer(modifier = Modifier.height(20.dp))

                Button(onClick = onButtonClick) {
                    Text(buttonText)
                }
            }
        }
    }
}

@Composable
private fun Flashcard(
    word: DictionaryWord,
    isFlipped: Boolean,
    onFlip: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        label = "cardRotation"
    )

    val frontVisible = rotation <= 90f

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12 * density
            }
            .clickable { onFlip() },
        shape = RoundedCornerShape(28.dp),
        color = if (frontVisible) MaterialTheme.colorScheme.surface else EmoraPurpleLight,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    if (!frontVisible) rotationY = 180f
                }
            ) {
                Text(
                    text = if (frontVisible) "СЛОВО" else "ПЕРЕВОД",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmoraPurple,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = if (frontVisible) word.word else word.translation,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                if (!frontVisible && word.example.isNotBlank()) {
                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = word.example,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Нажми, чтобы перевернуть",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StatisticItem(
    title: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = EmoraPurple
        )

        Text(
            text = title,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SessionResult(
    total: Int,
    known: Int,
    repeat: Int,
    onRestart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "✦",
            fontSize = 54.sp,
            color = EmoraPurple
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Занятие завершено!",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Ты повторил $total слов",
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatisticItem("Знаю", known.toString())
            StatisticItem("Повторить", repeat.toString())
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = onRestart,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = EmoraPurple
            )
        ) {
            Text(
                text = "Проверить снова",
                fontWeight = FontWeight.Bold
            )
        }
    }
}
