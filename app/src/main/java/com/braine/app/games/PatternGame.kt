package com.braine.app.games

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.braine.app.ui.theme.BrainColors
import kotlinx.coroutines.delay

/** Flash a pattern of tiles, then the player recreates it. */
@Composable
fun PatternGame(session: GameSession) {
    var round by remember { mutableIntStateOf(0) }
    var gridSize by remember { mutableIntStateOf(3) }
    var pattern by remember { mutableStateOf(setOf<Int>()) }
    var picked by remember { mutableStateOf(setOf<Int>()) }
    var wrongTile by remember { mutableStateOf<Int?>(null) }
    var phase by remember { mutableStateOf(PatPhase.SHOW) }

    LaunchedEffect(round) {
        val level = session.level
        gridSize = when {
            level <= 2 -> 3
            level <= 5 -> 4
            level <= 9 -> 5
            level <= 14 -> 6
            else -> 7
        }
        val count = (level + 2).coerceAtMost(gridSize * gridSize * 45 / 100)
        pattern = (0 until gridSize * gridSize).shuffled().take(count).toSet()
        picked = emptySet()
        wrongTile = null
        phase = PatPhase.READY
        delay(600)
        phase = PatPhase.SHOW
        delay(session.t(900L + count * 110L))
        phase = PatPhase.RECALL
    }

    LaunchedEffect(phase) {
        if (phase == PatPhase.DONE && !session.isOver) {
            delay(if (wrongTile == null) 700 else 1700)
            round++
        }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        PhaseLabel(
            when (phase) {
                PatPhase.READY -> "Get ready…"
                PatPhase.SHOW -> "Memorise ${pattern.size} tiles"
                PatPhase.RECALL -> "Tap the tiles: ${picked.size}/${pattern.size}"
                PatPhase.DONE -> if (wrongTile == null) "Perfect!" else "Missed — here's the pattern"
            },
            color = when {
                phase == PatPhase.DONE && wrongTile != null -> BrainColors.Red
                phase == PatPhase.DONE -> BrainColors.Green
                phase == PatPhase.RECALL -> BrainColors.Teal
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            TileGrid(
                size = gridSize,
                enabled = phase == PatPhase.RECALL,
                litColor = BrainColors.Sky,
                stateOf = { idx ->
                    when (phase) {
                        PatPhase.SHOW -> if (idx in pattern) TileState.LIT else TileState.IDLE
                        PatPhase.RECALL -> if (idx in picked) TileState.CORRECT else TileState.IDLE
                        PatPhase.DONE -> when {
                            idx == wrongTile -> TileState.WRONG
                            idx in picked -> TileState.CORRECT
                            idx in pattern -> TileState.MISSED
                            else -> TileState.IDLE
                        }
                        PatPhase.READY -> TileState.IDLE
                    }
                },
                onTap = { idx ->
                    if (idx in picked) return@TileGrid
                    if (idx in pattern) {
                        picked = picked + idx
                        if (picked.size == pattern.size) {
                            phase = PatPhase.DONE
                            session.success(points = 10)
                        }
                    } else {
                        wrongTile = idx
                        phase = PatPhase.DONE
                        session.fail()
                    }
                },
            )
        }
    }
}

private enum class PatPhase { READY, SHOW, RECALL, DONE }
