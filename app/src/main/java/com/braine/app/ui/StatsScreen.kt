package com.braine.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.braine.app.data.BrainState
import com.braine.app.data.GameId
import com.braine.app.data.Skill
import com.braine.app.ui.theme.BrainColors
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun StatsScreen(state: BrainState) {
    val today = LocalDate.now().toEpochDay()
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { Text("Progress", style = MaterialTheme.typography.headlineMedium) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigStat("🔥 ${state.currentStreak}", "Current streak", Modifier.weight(1f))
                BigStat("🏆 ${state.longestStreak}", "Longest streak", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigStat(formatScore(state.totalScore), "Total points", Modifier.weight(1f))
                BigStat("${state.sessions.size}", "Sessions", Modifier.weight(1f))
            }
        }
        item { SectionTitle("Last 14 days") }
        item { DailyChart(state, today) }
        item { SectionTitle("Activity · last 10 weeks") }
        item { ActivityCalendar(state, today) }
        item { SectionTitle("Skills") }
        item { SkillBars(state) }
        item { SectionTitle("Games") }
        items(GameId.entries) { g -> GameStatRow(g, state) }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun BigStat(value: String, label: String, modifier: Modifier) {
    Panel(modifier) {
        Text(value, style = MaterialTheme.typography.headlineSmall)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DailyChart(state: BrainState, today: Long) {
    val days = (13 downTo 0).map { today - it }
    val totals = days.map { d -> state.sessionsOn(d).sumOf { it.score } }
    val max = (totals.maxOrNull() ?: 0).coerceAtLeast(1)
    Panel(Modifier.fillMaxWidth()) {
        if (totals.all { it == 0 }) {
            Text("Play a game to start your chart.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
        }
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            val slot = size.width / days.size
            val barW = slot * 0.62f
            totals.forEachIndexed { i, v ->
                val h = if (v == 0) 3.dp.toPx() else (v.toFloat() / max) * size.height
                drawRoundRect(
                    color = if (i == days.lastIndex) BrainColors.Violet else BrainColors.Teal.copy(alpha = if (v == 0) 0.25f else 0.8f),
                    topLeft = Offset(i * slot + (slot - barW) / 2, size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            days.forEach { d ->
                Text(
                    LocalDate.ofEpochDay(d).dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ActivityCalendar(state: BrainState, today: Long) {
    val goal = state.settings.dailyGoal
    val counts = state.sessions.groupingBy { it.epochDay }.eachCount()
    // Align columns to weeks ending on today's weekday.
    val weeks = 10
    Panel(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (w in weeks - 1 downTo 0) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (d in 6 downTo 0) {
                        val day = today - w * 7 - d
                        val c = counts[day] ?: 0
                        val color = when {
                            c == 0 -> BrainColors.SurfaceHigh
                            c >= goal -> BrainColors.Green
                            else -> BrainColors.Green.copy(alpha = 0.4f)
                        }
                        Box(Modifier.size(18.dp).clip(RoundedCornerShape(4.dp)).background(color))
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Legend(BrainColors.SurfaceHigh, "None")
            Legend(BrainColors.Green.copy(alpha = 0.4f), "Played")
            Legend(BrainColors.Green, "Goal hit")
        }
    }
}

@Composable
private fun Legend(color: androidx.compose.ui.graphics.Color, label: String) {
    Box(Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(color))
    Spacer(Modifier.width(4.dp))
    Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.width(12.dp))
}

@Composable
private fun SkillBars(state: BrainState) {
    Panel(Modifier.fillMaxWidth()) {
        Skill.entries.forEach { skill ->
            val games = GameId.entries.filter { it.skill == skill }
            val level = games.maxOf { state.statsFor(it).bestLevel }
            Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(skill.label, Modifier.width(130.dp), style = MaterialTheme.typography.bodyMedium)
                Box(
                    Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(BrainColors.SurfaceHigh)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth((level / 15f).coerceIn(0.02f, 1f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(skill.color)
                    )
                }
                Text("Lv $level", Modifier.width(48.dp), textAlign = TextAlign.End, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun GameStatRow(game: GameId, state: BrainState) {
    val st = state.statsFor(game)
    val recent = state.sessions.filter { it.game == game }.takeLast(10).map { it.score }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(BrainColors.Surface)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EmojiBadge(game.emoji, game.skill.color, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(game.title, style = MaterialTheme.typography.titleMedium)
            Text(
                if (st.plays == 0) "Not played yet" else "Best ${st.bestScore} · Lv ${st.bestLevel} · ${st.plays} plays",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (recent.size >= 2) Sparkline(recent, game.skill.color)
    }
}

@Composable
private fun Sparkline(values: List<Int>, color: androidx.compose.ui.graphics.Color) {
    val max = values.max().coerceAtLeast(1)
    val min = values.min()
    Canvas(Modifier.width(72.dp).height(28.dp)) {
        val step = size.width / (values.size - 1)
        val range = (max - min).coerceAtLeast(1)
        val path = Path()
        values.forEachIndexed { i, v ->
            val x = i * step
            val y = size.height - ((v - min).toFloat() / range) * size.height
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = Stroke(2.dp.toPx()))
    }
}
