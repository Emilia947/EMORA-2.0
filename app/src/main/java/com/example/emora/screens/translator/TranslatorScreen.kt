
package com.example.emora.screens.translator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emora.data.DictionaryRepository
import com.example.emora.data.DictionaryWord
import com.example.emora.data.TranslationRecord
import com.example.emora.data.TranslationRepository
import com.example.emora.ui.theme.*
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions

private fun getLanguageCode(language: String): String? {
    return when (language) {
        "Русский" -> TranslateLanguage.RUSSIAN
        "English" -> TranslateLanguage.ENGLISH
        "Deutsch" -> TranslateLanguage.GERMAN
        "Français" -> TranslateLanguage.FRENCH
        "Español" -> TranslateLanguage.SPANISH
        "Italiano" -> TranslateLanguage.ITALIAN
        "中文" -> TranslateLanguage.CHINESE
        "日本語" -> TranslateLanguage.JAPANESE
        else -> null
    }
}

@Composable
fun TranslatorScreen() {

    var sourceLanguage by remember { mutableStateOf("Русский") }
    var targetLanguage by remember { mutableStateOf("English") }

    var inputText by remember { mutableStateOf("") }
    var inputFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    var translatedText by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var isHistoryLoading by remember { mutableStateOf(true) }
    var isSavingWord by remember { mutableStateOf(false) }

    var statusMessage by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var historyError by remember { mutableStateOf("") }
    var dictionaryMessage by remember { mutableStateOf("") }

    var history by remember {
        mutableStateOf(listOf<TranslationRecord>())
    }

    var showAddWordDialog by remember { mutableStateOf(false) }
    var newWord by remember { mutableStateOf("") }
    var newWordTranslation by remember { mutableStateOf("") }

    val clipboard = LocalClipboardManager.current

    val sourceCode = getLanguageCode(sourceLanguage)
    val targetCode = getLanguageCode(targetLanguage)

    val translator: Translator? = remember(sourceLanguage, targetLanguage) {
        if (sourceCode != null && targetCode != null) {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(sourceCode)
                .setTargetLanguage(targetCode)
                .build()

            Translation.getClient(options)
        } else {
            null
        }
    }

    DisposableEffect(translator) {
        onDispose {
            translator?.close()
        }
    }

    // Загрузка истории переводов из Firebase.
    LaunchedEffect(Unit) {
        TranslationRepository.loadTranslations(
            onSuccess = { records ->
                history = records
                isHistoryLoading = false
                historyError = ""
            },
            onError = { message ->
                isHistoryLoading = false
                historyError = message
            }
        )
    }

    // Выполнение перевода.
    fun translateText() {
        val text = inputText.trim()

        if (text.isEmpty()) {
            errorMessage = "Введите текст для перевода"
            return
        }

        val currentTranslator = translator
        val currentSourceCode = sourceCode
        val currentTargetCode = targetCode

        if (
            currentTranslator == null ||
            currentSourceCode == null ||
            currentTargetCode == null
        ) {
            errorMessage = "Выбранный язык пока не поддерживается"
            return
        }

        if (currentSourceCode == currentTargetCode) {
            errorMessage = "Выберите разные языки"
            return
        }

        val originalLanguage = sourceLanguage
        val destinationLanguage = targetLanguage

        isLoading = true
        translatedText = ""
        errorMessage = ""
        dictionaryMessage = ""
        statusMessage = "Проверяем языковую модель..."

        val conditions = DownloadConditions.Builder().build()

        currentTranslator.downloadModelIfNeeded(conditions)
            .addOnSuccessListener {
                statusMessage = "Выполняется перевод..."

                currentTranslator.translate(text)
                    .addOnSuccessListener { result ->

                        translatedText = result
                        isLoading = false
                        statusMessage = "Перевод выполнен"

                        // Сохраняем перевод в Firebase.
                        TranslationRepository.saveTranslation(
                            originalText = text,
                            translatedText = result,
                            sourceLanguage = originalLanguage,
                            targetLanguage = destinationLanguage,
                            onSuccess = {
                                TranslationRepository.loadTranslations(
                                    onSuccess = { records ->
                                        history = records
                                        historyError = ""
                                    },
                                    onError = { message ->
                                        historyError = message
                                    }
                                )
                            },
                            onError = { message ->
                                historyError =
                                    "Перевод выполнен, но не сохранён: $message"
                            }
                        )
                    }
                    .addOnFailureListener { exception ->
                        isLoading = false
                        statusMessage = ""
                        errorMessage = exception.localizedMessage
                            ?: "Не удалось выполнить перевод"
                    }
            }
            .addOnFailureListener { exception ->
                isLoading = false
                statusMessage = ""
                errorMessage = exception.localizedMessage
                    ?: "Не удалось загрузить языковую модель"
            }
    }

    // Основной экран.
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
                text = "ИИ-переводчик",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Переводи и изучай новые слова",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Карточка переводчика.
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LanguageDropdown(
                            language = sourceLanguage,
                            onSelect = {
                                sourceLanguage = it
                                translatedText = ""
                                statusMessage = ""
                                errorMessage = ""
                                dictionaryMessage = ""
                            },
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = {
                                val tempLanguage = sourceLanguage
                                sourceLanguage = targetLanguage
                                targetLanguage = tempLanguage

                                val tempText = inputText
                                inputText = translatedText
                                translatedText = tempText

                                statusMessage = ""
                                errorMessage = ""
                                dictionaryMessage = ""
                            }
                        ) {
                            Text(
                                text = "⇄",
                                fontSize = 25.sp,
                                color = EmoraPurple
                            )
                        }

                        LanguageDropdown(
                            language = targetLanguage,
                            onSelect = {
                                targetLanguage = it
                                translatedText = ""
                                statusMessage = ""
                                errorMessage = ""
                                dictionaryMessage = ""
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = inputFieldValue,
                        onValueChange = {
                            inputFieldValue = it
                            inputText = it.text
                            translatedText = ""
                            statusMessage = ""
                            errorMessage = ""
                            dictionaryMessage = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Введите текст для перевода...")
                        },
                        shape = RoundedCornerShape(18.dp),
                        minLines = 4,
                        maxLines = 8,
                        enabled = !isLoading
                    )

                    val selectedWord = inputFieldValue.selection
                        .takeIf { !it.collapsed }
                        ?.let { range ->
                            inputFieldValue.text.substring(range.min, range.max).trim()
                        }
                        ?.takeIf { it.isNotBlank() && it.none { ch -> ch.isWhitespace() } }

                    if (selectedWord != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                val activeTranslator = translator
                                if (activeTranslator == null) {
                                    dictionaryMessage = "Для этой языковой пары перевод недоступен"
                                } else {
                                    isSavingWord = true
                                    dictionaryMessage = "Переводим слово «$selectedWord»…"
                                    activeTranslator.downloadModelIfNeeded(DownloadConditions.Builder().build())
                                        .addOnSuccessListener {
                                            activeTranslator.translate(selectedWord)
                                                .addOnSuccessListener { translated ->
                                                    DictionaryRepository.addWord(
                                                        word = DictionaryWord(
                                                            word = selectedWord,
                                                            translation = translated,
                                                            example = inputText
                                                        ),
                                                        onSuccess = {
                                                            isSavingWord = false
                                                            dictionaryMessage = "«$selectedWord» → «$translated» добавлено в словарь"
                                                            inputFieldValue = inputFieldValue.copy(selection = androidx.compose.ui.text.TextRange.Zero)
                                                        },
                                                        onError = { error ->
                                                            isSavingWord = false
                                                            dictionaryMessage = "Перевод: $translated. Не удалось сохранить: $error"
                                                        }
                                                    )
                                                }
                                                .addOnFailureListener { error ->
                                                    isSavingWord = false
                                                    dictionaryMessage = error.localizedMessage ?: "Не удалось перевести слово"
                                                }
                                        }
                                        .addOnFailureListener { error ->
                                            isSavingWord = false
                                            dictionaryMessage = error.localizedMessage ?: "Не удалось загрузить модель перевода"
                                        }
                                }
                            },
                            enabled = !isSavingWord,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isSavingWord) "Добавление…" else "Добавить выделенное слово в словарь")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                inputText = ""
                                inputFieldValue = TextFieldValue("")
                                translatedText = ""
                                errorMessage = ""
                                statusMessage = ""
                                dictionaryMessage = ""
                            },
                            enabled = !isLoading
                        ) {
                            Text("Очистить")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { translateText() },
                        enabled = inputText.isNotBlank() && !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmoraPurple
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                strokeWidth = 2.dp
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Text("Переводим...")
                        } else {
                            Text(
                                text = "Перевести ✦",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (statusMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = statusMessage,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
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

            Spacer(modifier = Modifier.height(20.dp))

            // Результат перевода.
            if (translatedText.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = EmoraPurpleLight
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {

                        Text(
                            text = "ПЕРЕВОД",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmoraPurple,
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = translatedText,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(
                            onClick = {
                                clipboard.setText(
                                    AnnotatedString(translatedText)
                                )
                            }
                        ) {
                            Text("Копировать")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Добавление слова в словарь.
                        Button(
                            onClick = {
                                newWord = ""
                                newWordTranslation = ""
                                dictionaryMessage = ""
                                showAddWordDialog = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmoraPurple
                            )
                        ) {
                            Text(
                                text = "Добавить слово в словарь",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (dictionaryMessage.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = dictionaryMessage,
                                color = EmoraPurple,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // История переводов.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "ИСТОРИЯ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (history.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            TranslationRepository.clearHistory(
                                onSuccess = {
                                    history = emptyList()
                                    historyError = ""
                                },
                                onError = { message ->
                                    historyError = message
                                }
                            )
                        }
                    ) {
                        Text("Очистить историю")
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (historyError.isNotEmpty()) {
                Text(
                    text = historyError,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            if (isHistoryLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = EmoraPurple)
                }
            } else if (history.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "✦",
                            fontSize = 38.sp,
                            color = EmoraPurple
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "История пока пуста",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Здесь будут отображаться ваши переводы",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                history.forEach { item ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "${item.sourceLanguage} → ${item.targetLanguage}",
                                fontSize = 12.sp,
                                color = EmoraPurple,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = item.originalText,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = item.translatedText,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        sourceLanguage = item.sourceLanguage
                                        targetLanguage = item.targetLanguage
                                        inputText = item.originalText
                                        translatedText = item.translatedText
                                        errorMessage = ""
                                        statusMessage = ""
                                    }
                                ) {
                                    Text("Открыть")
                                }

                                TextButton(
                                    onClick = {
                                        clipboard.setText(
                                            AnnotatedString(item.translatedText)
                                        )
                                    }
                                ) {
                                    Text("Копировать")
                                }

                                TextButton(
                                    onClick = {
                                        TranslationRepository.deleteTranslation(
                                            translationId = item.id,
                                            onSuccess = {
                                                history = history.filter {
                                                    it.id != item.id
                                                }
                                                historyError = ""
                                            },
                                            onError = { message ->
                                                historyError = message
                                            }
                                        )
                                    }
                                ) {
                                    Text(
                                        "Удалить",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Диалог добавления слова в личный словарь.
    if (showAddWordDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isSavingWord) {
                    showAddWordDialog = false
                }
            },
            title = {
                Text(
                    text = "Новое слово",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Добавь слово и его перевод в личный словарь.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = newWord,
                        onValueChange = {
                            newWord = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Слово")
                        },
                        singleLine = true,
                        enabled = !isSavingWord
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = newWordTranslation,
                        onValueChange = {
                            newWordTranslation = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Перевод")
                        },
                        singleLine = true,
                        enabled = !isSavingWord
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Пример: $inputText",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = newWord.isNotBlank() &&
                            newWordTranslation.isNotBlank() &&
                            !isSavingWord,
                    onClick = {
                        isSavingWord = true

                        DictionaryRepository.addWord(
                            word = DictionaryWord(
                                word = newWord.trim(),
                                translation = newWordTranslation.trim(),
                                example = inputText.trim()
                            ),
                            onSuccess = {
                                isSavingWord = false
                                showAddWordDialog = false

                                dictionaryMessage =
                                    "Слово добавлено в словарь!"

                                newWord = ""
                                newWordTranslation = ""
                            },
                            onError = { message ->
                                isSavingWord = false
                                dictionaryMessage = "Ошибка: $message"
                            }
                        )
                    }
                ) {
                    if (isSavingWord) {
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
                    enabled = !isSavingWord,
                    onClick = {
                        showAddWordDialog = false
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun LanguageDropdown(
    language: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    val languages = listOf(
        "Русский",
        "English",
        "Deutsch",
        "Français",
        "Español",
        "Italiano",
        "中文",
        "日本語"
    )

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = {
                expanded = true
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = language,
                maxLines = 1
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            languages.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(item)
                    },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    }
                )
            }
        }
    }
}
