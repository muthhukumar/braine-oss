package com.braine.app.games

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.braine.app.ui.theme.BrainColors
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class InkColor(val name: String, val color: Color)

private val INKS = listOf(
    InkColor("RED", Color(0xFFFF5252)),
    InkColor("BLUE", Color(0xFF4F8CFF)),
    InkColor("GREEN", Color(0xFF3DDC84)),
    InkColor("YELLOW", Color(0xFFFFE14D)),
    InkColor("PURPLE", Color(0xFFB36BFF)),
    InkColor("ORANGE", Color(0xFFFF9B3D)),
)

/** Stroop test with a rule switch (ink vs. word) from level 5. */
@Composable
fun StroopGame(session: GameSession) {
    var round by remember { mutableIntStateOf(0) }
    var palette by remember { mutableStateOf(INKS.take(3)) }
    var word by remember { mutableStateOf(INKS[0]) }
    var ink by remember { mutableStateOf(INKS[1]) }
    var ruleWord by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableFloatStateOf(1f) }
    var result by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(round) {
        val level = session.level
        val count = when {
            level <= 2 -> 3
            level <= 5 -> 4
            level <= 8 -> 5
            else -> 6
        }
        palette = INKS.take(count)
        word = palette.random()
        ink = if (Random.nextFloat() < 0.75f) palette.filter { it != word }.random() else word
        ruleWord = level >= 5 && Random.nextFloat() < 0.3f
        result = null
        val limit = session.t((3600 - level * 140L).coerceAtLeast(1300))
        var elapsed = 0L
        var last = System.currentTimeMillis()
        while (result == null) {
            val now = System.currentTimeMillis()
            if (!session.paused) elapsed += now - last
            last = now
            timeLeft = 1f - elapsed.toFloat() / limit
            if (elapsed >= limit) {
                result = false
                session.fail()
                break
            }
            delay(30)
        }
    }

    LaunchedEffect(result) {
        if (result != null && !session.isOver) {
            delay(if (result == true) 250 else 900)
            round++
        }
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(8.dp))
        TimerBar(timeLeft)
        PhaseLabel(
            if (ruleWord) "Tap what the WORD says" else "Tap the INK colour",
            color = if (ruleWord) BrainColors.Amber else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                word.name,
                fontSize = 60.sp,
                fontWeight = FontWeight.Black,
                color = when (result) {
                    null -> ink.color
                    else -> ink.color.copy(alpha = 0.35f)
                },
            )
            if (result != null) {
                Text(
                    if (result == true) "✓" else "✗",
                    fontSize = 72.sp,
                    color = if (result == true) BrainColors.Green else BrainColors.Red,
                )
            }
        }
        palette.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { c ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(BrainColors.SurfaceHigh)
                            .clickable(enabled = result == null) {
                                val target = if (ruleWord) word else ink
                                val ok = c == target
                                result = ok
                                if (ok) session.success(points = 4, advanceAfter = 3) else session.fail()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.padding(end = 10.dp).size(14.dp).clip(RoundedCornerShape(7.dp)).background(c.color))
                            Text(c.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
