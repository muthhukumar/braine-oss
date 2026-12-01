package com.braine.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.braine.app.data.BrainRepository
import com.braine.app.data.Difficulty
import com.braine.app.data.GameId
import com.braine.app.reminder.Reminder
import com.braine.app.ui.GameIntroScreen
import com.braine.app.ui.HomeScreen
import com.braine.app.ui.PlayScreen
import com.braine.app.ui.ResultScreen
import com.braine.app.ui.SettingsScreen
import com.braine.app.ui.StatsScreen
import com.braine.app.ui.theme.BrainColors
import com.braine.app.ui.theme.BraineTheme

sealed interface Screen {
    data object Tabs : Screen
    data class Intro(val game: GameId) : Screen
    data class Play(val game: GameId, val difficulty: Difficulty, val startLevel: Int, val nonce: Long = System.nanoTime()) : Screen
    data class Result(
        val game: GameId, val difficulty: Difficulty, val startLevel: Int,
        val score: Int, val level: Int, val accuracy: Float, val newBest: Boolean,
    ) : Screen
}

enum class Tab { HOME, STATS, SETTINGS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            BraineTheme { BraineApp() }
        }
    }
}

@Composable
fun BraineApp() {
    val context = LocalContext.current
    val repo = remember { BrainRepository.get(context) }
    val state by repo.state.collectAsStateWithLifecycle()
    val stack = remember { mutableStateListOf<Screen>(Screen.Tabs) }
    var tab by remember { mutableStateOf(Tab.HOME) }
    var difficulty by remember { mutableStateOf(Difficulty.NORMAL) }
    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""
    }

    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        repo.updateSettings { it.copy(reminderEnabled = granted) }
        Reminder.sync(context)
    }

    fun push(s: Screen) = stack.add(s)
    fun pop() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    fun replaceTop(s: Screen) { stack[stack.lastIndex] = s }

    val current = stack.last()
    BackHandler(enabled = stack.size > 1 && current !is Screen.Play) {
        if (current is Screen.Result) {
            while (stack.size > 1) stack.removeAt(stack.lastIndex)
        } else pop()
    }
    BackHandler(enabled = stack.size == 1 && tab != Tab.HOME) { tab = Tab.HOME }

    Surface(Modifier.fillMaxSize(), color = BrainColors.Bg, contentColor = BrainColors.Text) {
        AnimatedContent(
            targetState = current,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            contentKey = { it::class to (it as? Screen.Play)?.nonce },
            label = "nav",
        ) { screen ->
            when (screen) {
                Screen.Tabs -> Scaffold(
                    containerColor = BrainColors.Bg,
                    bottomBar = {
                        NavigationBar(containerColor = BrainColors.Surface) {
                            listOf(
                                Triple(Tab.HOME, Icons.Default.Home, "Train"),
                                Triple(Tab.STATS, Icons.Default.Insights, "Progress"),
                                Triple(Tab.SETTINGS, Icons.Default.Settings, "Settings"),
                            ).forEach { (t, icon, label) ->
                                NavigationBarItem(
                                    selected = tab == t,
                                    onClick = { tab = t },
                                    icon = { Icon(icon, label) },
                                    label = { Text(label) },
                                    colors = NavigationBarItemDefaults.colors(indicatorColor = BrainColors.Violet.copy(alpha = 0.25f)),
                                )
                            }
                        }
                    },
                ) { pad ->
                    Box(Modifier.padding(pad)) {
                        when (tab) {
                            Tab.HOME -> HomeScreen(state, onOpenGame = { push(Screen.Intro(it)) })
                            Tab.STATS -> StatsScreen(state)
                            Tab.SETTINGS -> SettingsScreen(
                                settings = state.settings,
                                versionName = versionName,
                                onChange = { f -> repo.updateSettings(f); Reminder.sync(context) },
                                onReminderToggle = { on ->
                                    if (on && Build.VERSION.SDK_INT >= 33) {
                                        notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        repo.updateSettings { it.copy(reminderEnabled = on) }
                                        Reminder.sync(context)
                                    }
                                },
                                onReset = { repo.resetProgress() },
                            )
                        }
                    }
                }

                is Screen.Intro -> Box(Modifier.safeDrawingPadding()) {
                    GameIntroScreen(
                        game = screen.game,
                        state = state,
                        difficulty = difficulty,
                        onDifficulty = { difficulty = it },
                        onStart = { lvl -> push(Screen.Play(screen.game, difficulty, lvl)) },
                        onBack = { pop() },
                    )
                }

                is Screen.Play -> Box(Modifier.safeDrawingPadding()) {
                    PlayScreen(
                        game = screen.game,
                        difficulty = screen.difficulty,
                        startLevel = screen.startLevel,
                        haptics = state.settings.haptics,
                        onFinished = { score, level, acc ->
                            val best = repo.recordSession(screen.game, screen.difficulty, score, level)
                            replaceTop(
                                Screen.Result(screen.game, screen.difficulty, screen.startLevel, score, level, acc, best)
                            )
                        },
                        onAbandon = { pop() },
                    )
                }

                is Screen.Result -> Box(Modifier.safeDrawingPadding()) {
                    ResultScreen(
                        game = screen.game,
                        score = screen.score,
                        level = screen.level,
                        accuracy = screen.accuracy,
                        newBest = screen.newBest,
                        state = state,
                        onPlayAgain = { replaceTop(Screen.Play(screen.game, screen.difficulty, screen.startLevel)) },
                        onHome = { while (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    )
                }
            }
        }
    }
}
