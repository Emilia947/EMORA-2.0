
package com.example.emora.screens.dictionary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emora.data.DictionaryRepository
import com.example.emora.data.DictionaryWord
import com.example.emora.ui.theme.*

@Composable
fun DictionaryScreen() {

    var words by remember {
        mutableStateOf<List<DictionaryWord>>(emptyList())
    }

    var wordInput by remember { mutableStateOf("") }
    var translationInput by remember { mutableStateOf("") }
    var exampleInput by remember { mutableStateOf("") }
    var searchInput by remember { mutableStateOf("") }

    var showAddForm by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    // Загрузка слов из Firestore
    fun refreshWords() {
        isLoading = true

        DictionaryRepository.loadWords(
            onSuccess = { loadedWords ->
                words = loadedWords
                isLoading = false
            },
            onError = { error ->
                message = error
                isLoading = false
            }
        )
    }

    LaunchedEffect(Unit) {
        refreshWords()
    }

    val filteredWords = words.filter {
        it.word.contains(searchInput, ignoreCase = true) ||
                it.translation.contains(searchInput, ignoreCase = true)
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
                text = "Мой словарь",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Собирай слова, которые хочешь запомнить",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Статистика словаря
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = EmoraPurpleLight
            ) {

                Row(
                    modifier = Modifier.padding(22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Всего слов",
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = words.size.toString(),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmoraPurple
                        )
                    }

                    Text(
                        text = "📚",
                        fontSize = 45.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Кнопка добавления
            Button(
                onClick = {
                    showAddForm = !showAddForm
                    message = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmoraPurple
                )
            ) {

                Text(
                    text = if (showAddForm)
                        "Закрыть форму"
                    else
                        "+ Добавить слово",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Форма добавления
            if (showAddForm) {

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 2.dp
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {

                        Text(
                            text = "Новое слово",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = wordInput,
                            onValueChange = { wordInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Слово на английском") },
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            enabled = !isSaving
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = translationInput,
                            onValueChange = { translationInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Перевод") },
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            enabled = !isSaving
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = exampleInput,
                            onValueChange = { exampleInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Пример использования") },
                            shape = RoundedCornerShape(16.dp),
                            enabled = !isSaving
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {

                                val newWord = DictionaryWord(
                                    word = wordInput.trim(),
                                    translation = translationInput.trim(),
                                    example = exampleInput.trim()
                                )

                                isSaving = true
                                message = null

                                DictionaryRepository.addWord(
                                    word = newWord,

                                    onSuccess = {
                                        isSaving = false

                                        wordInput = ""
                                        translationInput = ""
                                        exampleInput = ""

                                        showAddForm = false

                                        refreshWords()
                                        message = "Слово успешно добавлено!"
                                    },

                                    onError = { error ->
                                        isSaving = false
                                        message = error
                                    }
                                )
                            },
                            enabled = wordInput.isNotBlank() &&
                                    translationInput.isNotBlank() &&
                                    !isSaving,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {

                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.surface
                                )
                            } else {
                                Text("Сохранить слово")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Поиск
            OutlinedTextField(
                value = searchInput,
                onValueChange = { searchInput = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Поиск по словарю") },
                placeholder = { Text("Слово или перевод") },
                shape = RoundedCornerShape(18.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "МОИ СЛОВА",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Загрузка
            if (isLoading) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(30.dp),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = EmoraPurple
                    )
                }
            }

            // Пустой словарь
            if (!isLoading && filteredWords.isEmpty()) {

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(24.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "📖",
                            fontSize = 42.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = if (words.isEmpty())
                                "Твой словарь пока пуст"
                            else
                                "Ничего не найдено",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (words.isEmpty())
                                "Добавь первое слово и начни собирать свою коллекцию"
                            else
                                "Попробуй изменить поисковый запрос",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Карточки слов
            if (!isLoading) {

                filteredWords.forEach { item ->

                    DictionaryWordCard(
                        item = item,
                        onDelete = {

                            DictionaryRepository.deleteWord(
                                wordId = item.id,

                                onSuccess = {
                                    words = words.filterNot {
                                        it.id == item.id
                                    }
                                    message = "Слово удалено."
                                },

                                onError = { error ->
                                    message = error
                                }
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Сообщения
    message?.let { text ->

        AlertDialog(
            onDismissRequest = {
                message = null
            },
            title = {
                Text("EMORA")
            },
            text = {
                Text(text)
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
}

@Composable
private fun DictionaryWordCard(
    item: DictionaryWord,
    onDelete: () -> Unit
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Row(
                verticalAlignment = Alignment.Top
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = item.word,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmoraPurple
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = item.translation,
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                TextButton(
                    onClick = onDelete
                ) {

                    Text(
                        text = "Удалить",
                        color = Color(0xFFC44C4C)
                    )
                }
            }

            if (item.example.isNotBlank()) {

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background
                ) {

                    Text(
                        text = item.example,
                        modifier = Modifier.padding(12.dp),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
