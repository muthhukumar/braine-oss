package com.braine.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.braine.app.data.BrainState
import com.braine.app.data.Difficulty
import com.braine.app.data.GameId
import com.braine.app.games.BigButton
import com.braine.app.ui.theme.BrainColors

@Composable
fun GameIntroScreen(
    game: GameId,
    state: BrainState,
    difficulty: Difficulty,
    onDifficulty: (Difficulty) -> Unit,
    onStart: (startLevel: Int) -> Unit,
    onBack: () -> Unit,
) {
    val st = state.statsFor(game)
    val skipLevel = (st.bestLevel - 2).coerceAtLeast(1)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            EmojiBadge(game.emoji, game.skill.color, size = 88.dp)
            Spacer(Modifier.height(14.dp))
            Text(game.title, style = MaterialTheme.typography.headlineMedium)
            Text(game.skill.label, color = game.skill.color, style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(20.dp))
        Panel(Modifier.fillMaxWidth()) {
            Text("How to play", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(game.howTo, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Text(
                "Starts easy and gets harder every time you succeed. 3 lives per session.",
                style = MaterialTheme.typography.bodySmall,
                color = BrainColors.Teal,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MiniStat("Best score", st.bestScore.toString(), Modifier.weight(1f))
            MiniStat("Best level", if (st.bestLevel == 0) "–" else st.bestLevel.toString(), Modifier.weight(1f))
            MiniStat("Played", st.plays.toString(), Modifier.weight(1f))
        }
        SectionTitle("Difficulty")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Difficulty.entries.forEach { d ->
                val sel = d == difficulty
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (sel) BrainColors.Violet.copy(alpha = 0.18f) else BrainColors.Surface)
                        .border(1.5.dp, if (sel) BrainColors.Violet else BrainColors.Outline, RoundedCornerShape(16.dp))
                        .clickable { onDifficulty(d) }
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(d.label, fontWeight = FontWeight.Bold, color = if (sel) BrainColors.Violet else MaterialTheme.colorScheme.onSurface)
                    Text("×${d.scoreMultiplier} pts", style = MaterialTheme.typography.bodySmall, color = BrainColors.Amber)
                    Text(
                        d.blurb,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        BigButton("Start at Level 1", onClick = { onStart(1) })
        if (skipLevel > 1) {
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = { onStart(skipLevel) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
            ) { Text("Skip ahead to Level $skipLevel") }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier) {
    Panel(modifier, padding = 12.dp) {
        Text(value, style = MaterialTheme.typography.titleLarge, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
    }
}
