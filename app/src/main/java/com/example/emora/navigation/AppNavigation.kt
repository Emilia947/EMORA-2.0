
package com.example.emora.navigation

import androidx.compose.material3.MaterialTheme
import androidx.activity.compose.BackHandler

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emora.screens.auth.AuthScreen
import com.example.emora.screens.home.HomeScreen
import com.example.emora.screens.courses.CoursesScreen
import com.example.emora.screens.lesson.LessonScreen
import com.example.emora.screens.dictionary.DictionaryScreen
import com.example.emora.screens.translator.TranslatorScreen
import com.example.emora.screens.flashcards.FlashcardsScreen
import com.example.emora.screens.profile.ProfileScreen
import com.example.emora.ui.theme.EmoraPurple
import com.example.emora.ui.theme.EmoraPurpleLight
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.firestore.FirebaseFirestore

private data class NavItem(
    val title: String,
    val icon: String
)

private data class ActiveLesson(
    val id: String,
    val title: String,
    val level: String
)

@Composable
fun AppNavigation(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit
) {
    val auth = remember {
        FirebaseAuth.getInstance()
    }

    var isAuthenticated by remember {
        mutableStateOf(auth.currentUser != null)
    }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            isAuthenticated = user != null

            if (user != null) {
                FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                    FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(user.uid)
                        .collection("deviceTokens")
                        .document(token)
                        .set(
                            mapOf(
                                "token" to token,
                                "updatedAt" to System.currentTimeMillis()
                            )
                        )
                }
            }
        }

        auth.addAuthStateListener(listener)

        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    if (!isAuthenticated) {
        AuthScreen(
            onAuthSuccess = {
                isAuthenticated = true
            }
        )
    } else {
        MainAppNavigation(
            darkTheme = darkTheme,
            onDarkThemeChange = onDarkThemeChange
        )
    }
}

@Composable
private fun MainAppNavigation(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit
) {
    val items = listOf(
        NavItem("Главная", "⌂"),
        NavItem("Курсы", "📚"),
        NavItem("Словарь", "🗂"),
        NavItem("Карточки", "🃏"),
        NavItem("ИИ", "✦"),
        NavItem("Профиль", "👤")
    )

    var selectedItem by remember {
        mutableIntStateOf(0)
    }

    var activeLesson by remember {
        mutableStateOf<ActiveLesson?>(null)
    }

    BackHandler(enabled = activeLesson != null) {
        activeLesson = null
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (activeLesson == null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp
                ) {
                    items.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedItem == index,
                            onClick = {
                                selectedItem = index
                            },
                            icon = {
                                Text(
                                    text = item.icon,
                                    fontSize = 22.sp
                                )
                            },
                            label = {
                                Text(
                                    text = item.title,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmoraPurple,
                                selectedTextColor = EmoraPurple,
                                indicatorColor = EmoraPurpleLight,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val lesson = activeLesson

            if (lesson != null) {
                LessonScreen(
                    courseTitle = lesson.title,
                    lessonId = lesson.id,
                    currentLevel = lesson.level,
                    onExit = {
                        activeLesson = null
                    }
                )
            } else {
                when (selectedItem) {
                    0 -> HomeScreen(
                        onOpenProfile = { selectedItem = 5 },
                        onOpenCourses = { selectedItem = 1 },
                        onOpenDictionary = { selectedItem = 2 },
                        onOpenTranslator = { selectedItem = 4 }
                    )

                    1 -> CoursesScreen(
                        onStartLesson = { lessonId, lessonTitle, level ->
                            activeLesson = ActiveLesson(
                                id = lessonId,
                                title = lessonTitle,
                                level = level
                            )
                        }
                    )

                    2 -> DictionaryScreen()

                    3 -> FlashcardsScreen()

                    4 -> TranslatorScreen()

                    5 -> ProfileScreen(
                        darkTheme = darkTheme,
                        onDarkThemeChange = onDarkThemeChange
                    )
                }
            }
        }
    }
}
