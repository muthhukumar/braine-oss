package com.braine.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.sp
import com.braine.app.data.BrainState
import com.braine.app.data.GameId
import com.braine.app.games.BigButton
import com.braine.app.ui.theme.BrainColors
import java.time.LocalDate

@Composable
fun ResultScreen(
    game: GameId,
    score: Int,
    level: Int,
    accuracy: Float,
    newBest: Boolean,
    state: BrainState,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit,
) {
    val todayCount = state.sessionsOn(LocalDate.now().toEpochDay()).size
    val goal = state.settings.dailyGoal

    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))
        EmojiBadge(game.emoji, game.skill.color, size = 72.dp)
        Spacer(Modifier.height(12.dp))
        Text("${game.title} complete", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(20.dp))
        if (newBest) {
            Text(
                "★ NEW BEST",
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(BrainColors.Amber.copy(alpha = 0.2f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                color = BrainColors.Amber,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
        }
        Text("$score", fontSize = 72.sp, fontWeight = FontWeight.Black, color = BrainColors.Amber)
        Text("points", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ResultTile("Level reached", "$level", Modifier.weight(1f))
            ResultTile("Accuracy", "${(accuracy * 100).toInt()}%", Modifier.weight(1f))
            ResultTile("Streak", "🔥 ${state.currentStreak}", Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        Text(
            if (todayCount >= goal) "Daily goal complete ($todayCount/$goal) — nice!"
            else "Daily goal: $todayCount/$goal games",
            color = if (todayCount >= goal) BrainColors.Green else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.weight(1f))
        BigButton("Play again", onClick = onPlayAgain)
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onHome,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
        ) { Text("Back to home") }
    }
}

@Composable
private fun ResultTile(label: String, value: String, modifier: Modifier) {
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
