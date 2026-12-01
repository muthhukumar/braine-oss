package com.braine.app.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.braine.app.ui.theme.BrainColors
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Position N-back. Each round is a block of trials; pass the block (few errors) to level up.
 * Levels 1-3 are 1-back, 4-6 are 2-back, etc. Within each N the pace gets faster.
 */
@Composable
fun NBackGame(session: GameSession) {
    var round by remember { mutableIntStateOf(0) }
    var phase by remember { mutableStateOf(NbPhase.INTRO) }
    var n by remember { mutableIntStateOf(1) }
    var positions by remember { mutableStateOf(listOf<Int>()) }
    var trial by remember { mutableIntStateOf(-1) }
    var lit by remember { mutableStateOf<Int?>(null) }
    var responded by remember { mutableStateOf(setOf<Int>()) }
    var buttonState by remember { mutableStateOf(BtnState.IDLE) }
    var hits by remember { mutableIntStateOf(0) }
    var misses by remember { mutableIntStateOf(0) }
    var falseAlarms by remember { mutableIntStateOf(0) }
    var passed by remember { mutableStateOf(false) }

    fun isTarget(i: Int) = i >= n && positions[i] == positions[i - n]

    LaunchedEffect(round) {
        val level = session.level
        n = 1 + (level - 1) / 3
        val tier = (level - 1) % 3
        val interval = session.t(longArrayOf(3000, 2500, 2100)[tier])
        val total = 14 + n * 3
        positions = buildSequence(total, n)
        responded = emptySet()
        hits = 0; misses = 0; falseAlarms = 0
        trial = -1
        phase = NbPhase.INTRO
        delay(2400)
        phase = NbPhase.RUN
        for (i in 0 until total) {
            while (session.paused) delay(100)
            trial = i
            buttonState = BtnState.IDLE
            lit = positions[i]
            delay(minOf(600, interval / 2))
            lit = null
            delay(interval - minOf(600, interval / 2))
            if (isTarget(i) && i !in responded) {
                misses++
                buttonState = BtnState.MISSED
                delay(150)
            }
        }
        val errors = misses + falseAlarms
        passed = errors <= maxOf(2, total / 8)
        phase = NbPhase.SUMMARY
        if (passed) session.success(points = 10 + hits * 2) else session.fail()
        if (!session.isOver) {
            delay(2600)
            round++
        }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        when (phase) {
            NbPhase.INTRO -> {
                Spacer(Modifier.weight(1f))
                Text("$n-BACK", fontSize = 56.sp, fontWeight = FontWeight.Bold, color = BrainColors.Violet)
                Spacer(Modifier.height(12.dp))
                Text(
                    if (n == 1) "Tap MATCH when the square is in the\nSAME spot as the one just before it."
                    else "Tap MATCH when the square is in the\nsame spot as $n steps ago.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
            }
            NbPhase.RUN, NbPhase.SUMMARY -> {
                PhaseLabel(
                    if (phase == NbPhase.RUN) "$n-back · ${trial + 1}/${positions.size}"
                    else if (passed) "Block passed!" else "Too many errors — try again",
                    color = when {
                        phase == NbPhase.SUMMARY && passed -> BrainColors.Green
                        phase == NbPhase.SUMMARY -> BrainColors.Red
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (phase == NbPhase.RUN) {
                        TileGrid(
                            size = 3,
                            enabled = false,
                            onTap = {},
                            stateOf = { if (it == lit) TileState.LIT else TileState.IDLE },
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Stat("Hits", hits, BrainColors.Green, Modifier.weight(1f))
                            Stat("Missed", misses, BrainColors.Amber, Modifier.weight(1f))
                            Stat("False taps", falseAlarms, BrainColors.Red, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        val btnColor by animateColorAsState(
            when (buttonState) {
                BtnState.IDLE -> BrainColors.Violet
                BtnState.HIT -> BrainColors.Green
                BtnState.FALSE -> BrainColors.Red
                BtnState.MISSED -> BrainColors.Amber
            }, label = "btn",
        )
        Box(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
                .height(88.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(if (phase == NbPhase.RUN) btnColor else BrainColors.SurfaceHigh)
                .clickable(enabled = phase == NbPhase.RUN && trial >= 0 && trial !in responded) {
                    responded = responded + trial
                    if (isTarget(trial)) {
                        hits++; buttonState = BtnState.HIT
                    } else {
                        falseAlarms++; buttonState = BtnState.FALSE
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "MATCH",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = if (phase == NbPhase.RUN) Color(0xFF0E1016) else BrainColors.TextDim,
            )
        }
    }
}

@Composable
private fun Stat(label: String, value: Int, color: Color, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(BrainColors.Surface)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("$value", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private enum class NbPhase { INTRO, RUN, SUMMARY }
private enum class BtnState { IDLE, HIT, FALSE, MISSED }

/** ~30% targets; non-targets are forced to differ from the n-back position. */
private fun buildSequence(total: Int, n: Int): List<Int> {
    val out = mutableListOf<Int>()
    for (i in 0 until total) {
        if (i >= n && Random.nextFloat() < 0.3f) {
            out += out[i - n]
        } else {
            var p: Int
            do {
                p = Random.nextInt(9)
            } while ((i >= n && p == out[i - n]) || p == out.lastOrNull())
            out += p
        }
    }
    return out
}
