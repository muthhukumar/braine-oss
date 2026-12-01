package com.braine.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.braine.app.data.Difficulty
import com.braine.app.data.GameId
import com.braine.app.games.DigitSpanGame
import com.braine.app.games.Feedback
import com.braine.app.games.GameFrame
import com.braine.app.games.GameSession
import com.braine.app.games.MentalMathGame
import com.braine.app.games.NBackGame
import com.braine.app.games.PairsGame
import com.braine.app.games.PatternGame
import com.braine.app.games.SequenceGame
import com.braine.app.games.StroopGame
import com.braine.app.games.WordRecallGame
import kotlinx.coroutines.delay

@Composable
fun PlayScreen(
    game: GameId,
    difficulty: Difficulty,
    startLevel: Int,
    haptics: Boolean,
    onFinished: (score: Int, level: Int, accuracy: Float) -> Unit,
    onAbandon: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val session = remember(game, difficulty, startLevel) {
        GameSession(game, difficulty, startLevel) { fb ->
            if (haptics) haptic.performHapticFeedback(
                if (fb == Feedback.WRONG) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
            )
        }
    }
    var confirmQuit by remember { mutableStateOf(false) }
    LaunchedEffect(confirmQuit) { session.paused = confirmQuit }
    val finish by rememberUpdatedState(onFinished)

    LaunchedEffect(session.isOver) {
        if (session.isOver) {
            delay(1200)
            val acc = if (session.attempts == 0) 0f else session.correctCount.toFloat() / session.attempts
            finish(session.score, session.highestLevel, acc)
        }
    }

    BackHandler { confirmQuit = true }

    GameFrame(session, onClose = { confirmQuit = true }) {
        when (game) {
            GameId.N_BACK -> NBackGame(session)
            GameId.DIGIT_SPAN -> DigitSpanGame(session, reverse = false)
            GameId.REVERSE_SPAN -> DigitSpanGame(session, reverse = true)
            GameId.SEQUENCE -> SequenceGame(session)
            GameId.PATTERN -> PatternGame(session)
            GameId.WORD_RECALL -> WordRecallGame(session)
            GameId.MENTAL_MATH -> MentalMathGame(session)
            GameId.STROOP -> StroopGame(session)
            GameId.PAIRS -> PairsGame(session)
        }
    }

    if (confirmQuit) {
        AlertDialog(
            onDismissRequest = { confirmQuit = false },
            title = { Text("End this session?") },
            text = {
                Text(
                    if (session.score > 0) "Your score of ${session.score} will be saved and counts toward your streak."
                    else "You haven't scored yet — nothing will be saved."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmQuit = false
                    if (session.score > 0) session.quit() else onAbandon()
                }) { Text("End") }
            },
            dismissButton = { TextButton(onClick = { confirmQuit = false }) { Text("Keep playing") } },
        )
    }
}
