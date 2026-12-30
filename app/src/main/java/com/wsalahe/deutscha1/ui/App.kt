package com.wsalahe.deutscha1.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wsalahe.deutscha1.audio.AudioPlayer
import com.wsalahe.deutscha1.data.ContentRepo
import com.wsalahe.deutscha1.data.ProgressStore
import com.wsalahe.deutscha1.ui.components.Tag
import com.wsalahe.deutscha1.ui.screens.DictionaryScreen
import com.wsalahe.deutscha1.ui.screens.ExamScreen
import com.wsalahe.deutscha1.ui.screens.FlashcardScreen
import com.wsalahe.deutscha1.ui.screens.LessonScreen
import com.wsalahe.deutscha1.ui.screens.LessonsScreen
import com.wsalahe.deutscha1.ui.screens.MoreScreen
import com.wsalahe.deutscha1.ui.screens.ProgressScreen
import com.wsalahe.deutscha1.ui.screens.CoverageScreen
import com.wsalahe.deutscha1.ui.screens.ReadingScreen
import com.wsalahe.deutscha1.ui.screens.TodayScreen
import com.wsalahe.deutscha1.ui.screens.VerbsScreen
import com.wsalahe.deutscha1.ui.theme.LocalAppColors
import kotlinx.coroutines.launch

sealed class Screen {
    object Today : Screen()
    object Lessons : Screen()
    data class LessonDetail(val id: String) : Screen()
    object Dictionary : Screen()
    object Verbs : Screen()
    object Cards : Screen()
    data class Practice(val lessonId: String) : Screen()
    object Progress : Screen()
    object Reading : Screen()
    object Coverage : Screen()
    object Exam : Screen()
    object More : Screen()
}

private data class Tab(val label: String, val icon: ImageVector, val screen: Screen)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(repo: ContentRepo, store: ProgressStore, audio: AudioPlayer) {
    val colors = LocalAppColors.current
    var screen by remember { mutableStateOf<Screen>(Screen.Today) }
    val snackbarHost = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val play: (String, String, Boolean) -> Unit = { id, text, slow ->
        val ok = audio.play(id, text, slow)
        if (!ok) {
            scope.launch {
                snackbarHost.showSnackbar("التسجيل الصوتي لسه بيتجهّز — الصوت هيتضاف في تحديث قريب")
            }
        }
    }

    val tabs = listOf(
        Tab("اليوم", Icons.Filled.Home, Screen.Today),
        Tab("الدروس", Icons.Filled.School, Screen.Lessons),
        Tab("القاموس", Icons.Filled.Translate, Screen.Dictionary),
        Tab("الأفعال", Icons.Filled.MenuBook, Screen.Verbs),
        Tab("المزيد", Icons.Filled.MoreHoriz, Screen.More)
    )

    val title = when (screen) {
        Screen.Today -> "ألماني من الصفر"
        Screen.Lessons -> "الدروس"
        is Screen.LessonDetail -> "الدرس"
        is Screen.Practice -> "تمارين الدرس"
        Screen.Dictionary -> "القاموس"
        Screen.Verbs -> "الأفعال"
        Screen.Cards -> "مراجعة"
        Screen.Progress -> "تقدمي"
        Screen.Reading -> "إزاي تقرا"
        Screen.Coverage -> "التغطية"
        Screen.Exam -> "امتحان المستوى"
        Screen.More -> "المزيد"
    }

    val detail = screen is Screen.LessonDetail || screen is Screen.Practice ||
        screen == Screen.Cards || screen == Screen.Progress

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHost) },
            topBar = {
                TopAppBar(
                    title = {
                        androidx.compose.foundation.layout.Row {
                            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Tag(text = "A1", color = colors.der)
                        }
                    },
                    navigationIcon = {
                        if (detail) {
                            IconButton(onClick = { screen = Screen.Today }) {
                                Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع")
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { store.toggleDark() }) {
                            Icon(
                                imageVector = if (store.darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = "الوضع الليلي",
                                tint = colors.muted
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = colors.card) {
                    for (tab in tabs) {
                        NavigationBarItem(
                            selected = screen == tab.screen ||
                                (tab.screen == Screen.Lessons && screen is Screen.LessonDetail) ||
                                (tab.screen == Screen.Today && (screen == Screen.Cards || screen == Screen.Progress)),
                            onClick = { screen = tab.screen },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.der,
                                selectedTextColor = colors.der,
                                indicatorColor = colors.der.copy(alpha = 0.12f),
                                unselectedIconColor = colors.muted,
                                unselectedTextColor = colors.muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                when (val s = screen) {
                    Screen.Today -> TodayScreen(
                        repo = repo,
                        store = store,
                        play = play,
                        onReview = { screen = Screen.Cards },
                        onLesson = {
                            val today = store.planDayNumber()
                            val lesson = repo.course.firstOrNull { it.day == today } ?: repo.course.firstOrNull()
                            screen = if (lesson != null) Screen.LessonDetail(lesson.id) else Screen.Lessons
                        },
                        onProgress = { screen = Screen.Progress }
                    )
                    Screen.Lessons -> LessonsScreen(
                        repo = repo,
                        store = store,
                        onOpen = { screen = Screen.LessonDetail(it) }
                    )
                    is Screen.LessonDetail -> LessonScreen(
                        repo = repo,
                        store = store,
                        play = play,
                        lessonId = s.id,
                        onStartPractice = { screen = Screen.Practice(it) }
                    )
                    is Screen.Practice -> FlashcardScreen(
                        repo = repo,
                        store = store,
                        play = play,
                        lessonId = s.lessonId,
                        onDone = { screen = Screen.LessonDetail(s.lessonId) }
                    )
                    Screen.Dictionary -> DictionaryScreen(
                        repo = repo,
                        store = store,
                        play = play
                    )
                    Screen.Verbs -> VerbsScreen(
                        repo = repo,
                        store = store,
                        play = play
                    )
                    Screen.Cards -> FlashcardScreen(
                        repo = repo,
                        store = store,
                        play = play,
                        lessonId = null,
                        onDone = { screen = Screen.Today }
                    )
                    Screen.Progress -> ProgressScreen(
                        repo = repo,
                        store = store,
                        onBack = { screen = Screen.Today }
                    )
                    Screen.Reading -> ReadingScreen(repo = repo, play = play)
                    Screen.Coverage -> CoverageScreen(repo = repo, store = store, audio = audio)
                    Screen.Exam -> ExamScreen(repo = repo, store = store, play = play)
                    Screen.More -> MoreScreen(
                        repo = repo,
                        store = store,
                        onProgress = { screen = Screen.Progress },
                        onReview = { screen = Screen.Cards },
                        onReading = { screen = Screen.Reading },
                        onCoverage = { screen = Screen.Coverage },
                        onExam = { screen = Screen.Exam }
                    )
                }
            }
        }
    }
}
