package com.braine.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.braine.app.data.BrainState
import com.braine.app.data.GameId
import com.braine.app.ui.theme.BrainColors
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun HomeScreen(state: BrainState, onOpenGame: (GameId) -> Unit) {
    val today = LocalDate.now().toEpochDay()
    val todaySessions = state.sessionsOn(today)
    val playedToday = todaySessions.map { it.game }.toSet()
    val workout = state.dailyWorkout(today)

    LazyColumn(
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(greeting(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Braine", style = MaterialTheme.typography.headlineMedium)
                }
                StreakChip(state.currentStreak, state.playedToday)
            }
            Spacer(Modifier.height(8.dp))
        }
        item { TodayCard(state, todaySessions.size) }
        item { SectionTitle("Today's workout") }
        items(workout) { g ->
            GameRow(g, state, done = g in playedToday, highlight = true, onClick = { onOpenGame(g) })
        }
        item { SectionTitle("All games") }
        items(GameId.entries.filter { it !in workout }) { g ->
            GameRow(g, state, done = false, highlight = false, onClick = { onOpenGame(g) })
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

private fun greeting(): String {
    val h = LocalTime.now().hour
    return when {
        h < 5 -> "Late night training"
        h < 12 -> "Good morning"
        h < 17 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Composable
private fun StreakChip(streak: Int, playedToday: Boolean) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(if (playedToday) BrainColors.Flame.copy(alpha = 0.18f) else BrainColors.SurfaceHigh)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Default.LocalFireDepartment, null,
            tint = if (playedToday) BrainColors.Flame else BrainColors.TextDim,
        )
        Spacer(Modifier.width(4.dp))
        Text("$streak", fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}

@Composable
private fun TodayCard(state: BrainState, playedCount: Int) {
    val goal = state.settings.dailyGoal
    val progress = (playedCount.toFloat() / goal).coerceAtMost(1f)
    Panel(Modifier.fillMaxWidth(), padding = 20.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(84.dp)) {
                    val stroke = 9.dp.toPx()
                    val inset = stroke / 2
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(BrainColors.SurfaceHigh, -90f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                    drawArc(
                        if (progress >= 1f) BrainColors.Green else BrainColors.Violet,
                        -90f, 360f * progress, false, Offset(inset, inset), arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                }
                Text("$playedCount/$goal", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    when {
                        progress >= 1f -> "Daily goal complete!"
                        playedCount > 0 -> "Keep going"
                        else -> "Daily goal"
                    },
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    when {
                        progress >= 1f -> "Great work. Extra sessions still add to your score."
                        state.playedToday -> "Streak secured for today. ${goal - playedCount} more to hit your goal."
                        state.currentStreak > 0 -> "Play one game to keep your ${state.currentStreak}-day streak alive."
                        else -> "Play $goal games today. Short, daily practice works best."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun GameRow(game: GameId, state: BrainState, done: Boolean, highlight: Boolean, onClick: () -> Unit) {
    val st = state.statsFor(game)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (highlight) BrainColors.SurfaceHigh else BrainColors.Surface)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EmojiBadge(game.emoji, game.skill.color)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(game.title, style = MaterialTheme.typography.titleMedium)
            Text(
                game.skill.label + if (st.plays > 0) " · Best Lv ${st.bestLevel}" else "",
                style = MaterialTheme.typography.bodySmall,
                color = game.skill.color,
            )
            Text(
                game.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (done) {
            Icon(Icons.Default.CheckCircle, "Done today", tint = BrainColors.Green)
        } else {
            Icon(Icons.Default.PlayArrow, "Play", tint = BrainColors.TextDim)
        }
    }
}
