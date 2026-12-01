package com.braine.app.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.braine.app.ui.theme.BrainColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SYMBOLS = listOf("🍎", "🚀", "🎸", "🐙", "🌵", "⚽", "🎲", "🦊", "🍩", "🌙", "🔑", "🐢", "🎈", "🍄", "⚓")

/** Concentration with a short preview. Finish within the miss budget to pass. */
@Composable
fun PairsGame(session: GameSession) {
    var round by remember { mutableIntStateOf(0) }
    var cards by remember { mutableStateOf(listOf<String>()) }
    var matched by remember { mutableStateOf(setOf<Int>()) }
    var open by remember { mutableStateOf(listOf<Int>()) }
    var preview by remember { mutableStateOf(true) }
    var misses by remember { mutableIntStateOf(0) }
    var budget by remember { mutableIntStateOf(3) }
    var done by remember { mutableStateOf<Boolean?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(round) {
        val level = session.level
        val pairs = (level + 2).coerceAtMost(12)
        cards = SYMBOLS.shuffled().take(pairs).flatMap { listOf(it, it) }.shuffled()
        matched = emptySet()
        open = emptyList()
        misses = 0
        budget = maxOf(2, pairs - level / 3)
        done = null
        preview = true
        delay(session.t(900L + pairs * 300L))
        preview = false
    }

    LaunchedEffect(done) {
        if (done != null && !session.isOver) {
            delay(if (done == true) 800 else 1800)
            round++
        }
    }

    val cols = if (cards.size <= 16) 4 else 5

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        PhaseLabel(
            when {
                done == true -> "All pairs found!"
                done == false -> "Out of misses"
                preview -> "Memorise the cards…"
                else -> "Misses left: ${budget - misses}"
            },
            color = when {
                done == true -> BrainColors.Green
                done == false -> BrainColors.Red
                !preview && budget - misses <= 1 -> BrainColors.Amber
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        Column(
            Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        ) {
            cards.indices.chunked(cols).forEach { rowIdx ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowIdx.forEach { i ->
                        val faceUp = preview || i in matched || i in open || done == false
                        Card(
                            symbol = cards[i],
                            faceUp = faceUp,
                            matched = i in matched,
                            modifier = Modifier.weight(1f),
                            onClick = click@{
                                if (preview || busy || done != null || faceUp) return@click
                                open = open + i
                                if (open.size == 2) {
                                    val (a, b) = open
                                    if (cards[a] == cards[b]) {
                                        matched = matched + a + b
                                        open = emptyList()
                                        if (matched.size == cards.size) {
                                            done = true
                                            session.success(points = 10 + (budget - misses) * 3)
                                        }
                                    } else {
                                        busy = true
                                        misses++
                                        scope.launch {
                                            delay(650)
                                            open = emptyList()
                                            busy = false
                                            if (misses > budget && done == null) {
                                                done = false
                                                session.fail()
                                            }
                                        }
                                    }
                                }
                            },
                        )
                    }
                    repeat(cols - rowIdx.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun Card(symbol: String, faceUp: Boolean, matched: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val rotation by animateFloatAsState(if (faceUp) 180f else 0f, tween(250), label = "flip")
    Box(
        modifier
            .aspectRatio(0.8f)
            .graphicsLayer { rotationY = rotation; cameraDistance = 12 * density }
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    matched -> BrainColors.Green.copy(alpha = 0.22f)
                    rotation > 90f -> BrainColors.SurfaceHigh
                    else -> BrainColors.Violet.copy(alpha = 0.55f)
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (rotation > 90f) {
            Text(symbol, fontSize = 30.sp, modifier = Modifier.graphicsLayer { rotationY = 180f })
        } else {
            Box(Modifier.fillMaxSize(0.4f).clip(RoundedCornerShape(50)).background(BrainColors.Violet.copy(alpha = 0.5f)))
        }
    }
}
