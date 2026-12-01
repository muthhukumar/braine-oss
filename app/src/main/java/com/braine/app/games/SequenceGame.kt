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
import kotlin.random.Random

/** Corsi-style block tapping: repeat a growing sequence of flashed tiles. */
@Composable
fun SequenceGame(session: GameSession) {
    var round by remember { mutableIntStateOf(0) }
    var gridSize by remember { mutableIntStateOf(3) }
    var sequence by remember { mutableStateOf(listOf<Int>()) }
    var lit by remember { mutableStateOf<Int?>(null) }
    var progress by remember { mutableIntStateOf(0) }
    var wrongTile by remember { mutableStateOf<Int?>(null) }
    var phase by remember { mutableStateOf(SeqPhase.WATCH) }

    LaunchedEffect(round) {
        val level = session.level
        gridSize = when {
            level <= 4 -> 3
            level <= 9 -> 4
            else -> 5
        }
        val length = level + 2
        sequence = List(length) { Random.nextInt(gridSize * gridSize) }.let { seq ->
            // No tile twice in a row.
            seq.fold(mutableListOf<Int>()) { acc, v ->
                var x = v
                while (acc.lastOrNull() == x) x = Random.nextInt(gridSize * gridSize)
                acc.apply { add(x) }
            }
        }
        progress = 0
        wrongTile = null
        phase = SeqPhase.WATCH
        delay(800)
        val on = session.t((650 - level * 12L).coerceAtLeast(380))
        for (tile in sequence) {
            lit = tile
            delay(on)
            lit = null
            delay(session.t(220))
        }
        phase = SeqPhase.REPEAT
    }

    LaunchedEffect(phase) {
        if (phase == SeqPhase.DONE && !session.isOver) {
            delay(if (wrongTile == null) 600 else 1500)
            round++
        }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        PhaseLabel(
            when (phase) {
                SeqPhase.WATCH -> "Watch the sequence (${sequence.size})"
                SeqPhase.REPEAT -> "Repeat it: ${progress}/${sequence.size}"
                SeqPhase.DONE -> if (wrongTile == null) "Perfect!" else "Oops — that was the wrong tile"
            },
            color = when {
                phase == SeqPhase.DONE && wrongTile != null -> BrainColors.Red
                phase == SeqPhase.DONE -> BrainColors.Green
                phase == SeqPhase.REPEAT -> BrainColors.Teal
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            TileGrid(
                size = gridSize,
                enabled = phase == SeqPhase.REPEAT,
                stateOf = { idx ->
                    when {
                        idx == wrongTile -> TileState.WRONG
                        phase == SeqPhase.DONE && wrongTile != null && idx == sequence.getOrNull(progress) -> TileState.MISSED
                        idx == lit -> TileState.LIT
                        else -> TileState.IDLE
                    }
                },
                onTap = { idx ->
                    if (idx == sequence[progress]) {
                        progress++
                        // brief flash of the tapped tile
                        lit = idx
                        if (progress == sequence.size) {
                            phase = SeqPhase.DONE
                            session.success(points = 10)
                        }
                    } else {
                        wrongTile = idx
                        phase = SeqPhase.DONE
                        session.fail()
                    }
                },
            )
        }
        LaunchedEffect(lit, phase) {
            if (phase != SeqPhase.WATCH && lit != null) {
                delay(180)
                lit = null
            }
        }
    }
}

private enum class SeqPhase { WATCH, REPEAT, DONE }
