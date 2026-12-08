
package com.example.emora.screens.courses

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.emora.data.courses.CourseLevel
import com.example.emora.data.courses.CourseModule
import com.example.emora.data.courses.CourseRepository
import com.example.emora.data.ProgressRepository

@Composable
fun CoursesScreen(
    onStartLesson: (String, String, String) -> Unit
) {
    val courses = remember {
        CourseRepository.getAllCourses()
    }

    var selectedLevel by remember {
        mutableStateOf(CourseLevel.A1)
    }

    var expandedModuleId by remember {
        mutableStateOf<String?>(null)
    }

    var completedLessonIds by remember {
        mutableStateOf<Set<String>>(emptySet())
    }
    var progressLoading by remember {
        mutableStateOf(true)
    }
    var progressError by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {
        ProgressRepository.loadProgress(
            onSuccess = { progress ->
                completedLessonIds = progress.completedLessonIds.toSet()
                progressLoading = false
                progressError = null
            },
            onError = { error ->
                progressError = error
                progressLoading = false
            }
        )
    }

    val selectedCourse = courses.firstOrNull {
        it.level == selectedLevel
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "Изучение английского",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Выбери уровень и продолжай обучение",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        val completedInSelectedCourse = selectedCourse?.modules
            ?.flatMap { it.lessons }
            ?.count { it.id in completedLessonIds } ?: 0
        val selectedCourseLessonCount = selectedCourse?.modules
            ?.sumOf { it.lessons.size } ?: 0

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Прогресс курса: $completedInSelectedCourse из $selectedCourseLessonCount уроков",
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.LinearProgressIndicator(
                    progress = {
                        if (selectedCourseLessonCount == 0) 0f
                        else completedInSelectedCourse.toFloat() / selectedCourseLessonCount
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (progressLoading) {
                    Text(
                        text = "Загружаем твой прогресс…",
                        style = MaterialTheme.typography.labelSmall
                    )
                } else if (progressError != null) {
                    Text(
                        text = "Не удалось загрузить прогресс",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Уровень языка",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CourseLevel.entries.forEach { level ->
                        LevelCard(
                            level = level,
                            selected = selectedLevel == level,
                            onClick = {
                                selectedLevel = level
                                expandedModuleId = null
                            }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = selectedCourse?.title ?: "Курс недоступен",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = selectedCourse?.description.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (selectedCourse != null) {
                items(
                    items = selectedCourse.modules,
                    key = { it.id }
                ) { module ->
                    ModuleCard(
                        module = module,
                        levelCode = selectedLevel.code,
                        expanded = expandedModuleId == module.id,
                        completedLessonIds = completedLessonIds,
                        onClick = {
                            expandedModuleId =
                                if (expandedModuleId == module.id) {
                                    null
                                } else {
                                    module.id
                                }
                        },
                        onStartLesson = onStartLesson
                    )
                }
            } else {
                item {
                    Text(
                        text = "Для этого уровня пока нет курса.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelCard(
    level: CourseLevel,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    val textColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = level.code,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = textColor
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Text(
                    text = level.title,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor
                )

                Text(
                    text = level.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor
                )
            }

            if (selected) {
                Text(
                    text = "✓",
                    style = MaterialTheme.typography.titleLarge,
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun ModuleCard(
    module: CourseModule,
    levelCode: String,
    expanded: Boolean,
    completedLessonIds: Set<String>,
    onClick: () -> Unit,
    onStartLesson: (String, String, String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Модуль ${module.order}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = module.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = module.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = if (expanded) "▲" else "▼",
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val completedInModule = module.lessons.count { it.id in completedLessonIds }
            Text(
                text = "Пройдено: $completedInModule из ${module.lessons.size} уроков",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))

                if (module.lessons.isEmpty()) {
                    Text(
                        text = "Уроки этого модуля пока разрабатываются.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    module.lessons.forEach { lesson ->
                        LessonRow(
                            title = lesson.title,
                            description = lesson.description,
                            minutes = lesson.estimatedMinutes,
                            isCompleted = lesson.id in completedLessonIds,
                            onClick = {
                                onStartLesson(
                                    lesson.id,
                                    lesson.title,
                                    levelCode
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonRow(
    title: String,
    description: String,
    minutes: Int,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Примерно $minutes мин.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.weight(1f))
                if (isCompleted) {
                    Text(
                        text = "✓ Пройдено",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.ui.graphics.Color(0xFF168B62)
                    )
                } else {
                    Text(
                        text = "Не пройден",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
