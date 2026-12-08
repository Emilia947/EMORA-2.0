
package com.example.emora.screens.lesson

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emora.data.ProgressRepository
import com.example.emora.data.courses.CourseExercise
import com.example.emora.data.courses.CourseRepository
import com.example.emora.ui.theme.EmoraPurple
import com.example.emora.ui.theme.EmoraPurpleLight

@Composable
fun LessonScreen(
    courseTitle: String,
    lessonId: String,
    currentLevel: String,
    onExit: () -> Unit
) {
    val lesson = remember(lessonId) {
        CourseRepository.getLesson(lessonId)
    }

    var questionIndex by remember(lessonId) {
        mutableIntStateOf(0)
    }

    var selectedAnswer by remember(lessonId) {
        mutableStateOf("")
    }

    var answerChecked by remember(lessonId) {
        mutableStateOf(false)
    }

    var correctCount by remember(lessonId) {
        mutableIntStateOf(0)
    }

    var lessonFinished by remember(lessonId) {
        mutableStateOf(false)
    }

    var isSaving by remember(lessonId) {
        mutableStateOf(false)
    }

    var resultSaved by remember(lessonId) {
        mutableStateOf(false)
    }

    var saveError by remember(lessonId) {
        mutableStateOf<String?>(null)
    }

    val exercises = lesson?.exercises.orEmpty()

    val currentExercise = exercises.getOrNull(questionIndex)

    fun checkAnswer(exercise: CourseExercise): Boolean {
        val normalizedAnswer = selectedAnswer.trim()
            .lowercase()
            .replace(Regex("\\s+"), " ")

        return exercise.correctAnswers.any { correct ->
            correct.trim()
                .lowercase()
                .replace(Regex("\\s+"), " ") == normalizedAnswer
        }
    }

    fun saveResult() {
        if (isSaving || resultSaved) return

        isSaving = true
        saveError = null

        ProgressRepository.completeLesson(
            lessonId = lessonId,
            correctAnswers = correctCount,
            currentLevel = currentLevel,
            onSuccess = {
                isSaving = false
                resultSaved = true
                lessonFinished = true
            },
            onError = { error ->
                isSaving = false
                saveError = error
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onExit) {
                Text(
                    text = "← Назад",
                    color = EmoraPurple,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = currentLevel,
                color = EmoraPurple,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = courseTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (lesson == null) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Не удалось найти урок. Проверь его ID в CourseRepository.",
                color = MaterialTheme.colorScheme.error
            )

            return@Column
        }

        Text(
            text = lesson.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (lessonFinished) {
            LessonResult(
                correctCount = correctCount,
                total = exercises.size,
                onExit = onExit
            )
        } else {
            // ТЕОРИЯ

            SectionTitle("Теория")

            lesson.theory.forEach { block ->
                ContentCard {
                    Text(
                        text = block.heading,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = EmoraPurple
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = block.text,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    block.examples.forEach { example ->
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "• $example",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // СЛОВАРЬ

            if (lesson.vocabulary.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))

                SectionTitle("Новые слова")

                lesson.vocabulary.forEach { word ->
                    ContentCard {
                        Text(
                            text = word.word,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = EmoraPurple
                        )

                        if (word.transcription.isNotBlank()) {
                            Text(
                                text = word.transcription,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = word.translation,
                            fontWeight = FontWeight.Medium
                        )

                        if (word.example.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))

                            Text(text = word.example)

                            if (word.exampleTranslation.isNotBlank()) {
                                Text(
                                    text = word.exampleTranslation,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // ГРАММАТИКА

            if (lesson.grammar.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))

                SectionTitle("Грамматика")

                lesson.grammar.forEach { rule ->
                    ContentCard {
                        Text(
                            text = rule.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmoraPurple
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(text = rule.explanation)

                        rule.examples.forEachIndexed { index, example ->
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = example,
                                fontWeight = FontWeight.Medium
                            )

                            rule.translations.getOrNull(index)?.let { translation ->
                                Text(
                                    text = translation,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // УПРАЖНЕНИЯ

            Spacer(modifier = Modifier.height(24.dp))

            SectionTitle("Практика")

            if (exercises.isEmpty()) {
                ContentCard {
                    Text(
                        text = "Для этого урока упражнения пока не добавлены.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (currentExercise != null) {
                Text(
                    text = "Задание ${questionIndex + 1} из ${exercises.size}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = {
                        (questionIndex + 1).toFloat() / exercises.size
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = EmoraPurple,
                    trackColor = EmoraPurpleLight
                )

                Spacer(modifier = Modifier.height(18.dp))

                ContentCard {
                    Text(
                        text = currentExercise.instruction,
                        fontWeight = FontWeight.SemiBold,
                        color = EmoraPurple
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = currentExercise.question,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (currentExercise.options.isNotEmpty()) {
                    currentExercise.options.forEach { option ->
                        val isSelected = selectedAnswer == option

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable(enabled = !answerChecked) {
                                    selectedAnswer = option
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    EmoraPurpleLight
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = option,
                                modifier = Modifier.padding(16.dp),
                                fontSize = 16.sp
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = selectedAnswer,
                        onValueChange = {
                            if (!answerChecked) {
                                selectedAnswer = it
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !answerChecked,
                        label = {
                            Text("Твой ответ")
                        },
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                if (answerChecked) {
                    val isCorrect = checkAnswer(currentExercise)

                    Spacer(modifier = Modifier.height(12.dp))

                    ContentCard {
                        Text(
                            text = if (isCorrect) {
                                "Правильно!"
                            } else {
                                "Неверно"
                            },
                            fontWeight = FontWeight.Bold,
                            color = if (isCorrect) {
                                Color(0xFF168B62)
                            } else {
                                Color(0xFFC44C4C)
                            }
                        )

                        if (currentExercise.explanation.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))

                            Text(currentExercise.explanation)
                        }

                        if (!isCorrect) {
                            Text(
                                text = "Правильный ответ: ${
                                    currentExercise.correctAnswers.joinToString(", ")
                                }",
                                color = EmoraPurple
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (!answerChecked) {
                            answerChecked = true

                            if (checkAnswer(currentExercise)) {
                                correctCount++
                            }
                        } else {
                            if (questionIndex < exercises.lastIndex) {
                                questionIndex++
                                selectedAnswer = ""
                                answerChecked = false
                            } else {
                                saveResult()
                            }
                        }
                    },
                    enabled = selectedAnswer.isNotBlank() && !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmoraPurple
                    )
                ) {
                    Text(
                        text = if (!answerChecked) {
                            "Проверить ответ"
                        } else if (questionIndex == exercises.lastIndex) {
                            "Завершить урок"
                        } else {
                            "Следующее задание →"
                        }
                    )
                }

                if (isSaving) {
                    Spacer(modifier = Modifier.height(12.dp))

                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = EmoraPurple
                    )

                    Text(
                        text = "Сохраняем результат...",
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                saveError?.let { error ->
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Ошибка сохранения: $error",
                        color = MaterialTheme.colorScheme.error
                    )

                    OutlinedButton(
                        onClick = { saveResult() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Повторить сохранение")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )

    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun ContentCard(
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun LessonResult(
    correctCount: Int,
    total: Int,
    onExit: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Урок завершён!",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            color = EmoraPurpleLight,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$correctCount / $total",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmoraPurple
                )

                Text(
                    text = "правильных ответов",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Результат сохранён в Firebase.",
            color = Color(0xFF168B62)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onExit,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = EmoraPurple
            )
        ) {
            Text("Вернуться к курсам")
        }
    }
}
