package com.braine.app.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.braine.app.ui.theme.BrainColors

/** Top HUD + feedback flash that wraps every game. */
@Composable
fun GameFrame(
    session: GameSession,
    onClose: () -> Unit,
    content: @Composable () -> Unit,
) {
    val flash = remember { Animatable(0f) }
    LaunchedEffect(session.feedbackId) {
        if (session.feedbackId > 0) {
            flash.snapTo(1f)
            flash.animateTo(0f, tween(450))
        }
    }
    val flashColor = when (session.feedback) {
        Feedback.WRONG -> BrainColors.Red
        Feedback.LEVEL_UP -> BrainColors.Violet
        else -> BrainColors.Green
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Quit") }
                Column(Modifier.weight(1f)) {
                    Text(session.game.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Level ${session.level} · ${session.difficulty.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(session.maxLives) { i ->
                        Icon(
                            if (i < session.lives) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            null,
                            tint = if (i < session.lives) BrainColors.Rose else BrainColors.Outline,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "${session.score}",
                        style = MaterialTheme.typography.titleLarge,
                        color = BrainColors.Amber,
                    )
                    Spacer(Modifier.width(8.dp))
                }
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) { content() }
        }
        if (flash.value > 0f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .border(6.dp, flashColor.copy(alpha = flash.value))
            )
            if (session.feedback == Feedback.LEVEL_UP) {
                Text(
                    "LEVEL ${session.level}",
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 72.dp)
                        .clip(RoundedCornerShape(50))
                        .background(BrainColors.Violet.copy(alpha = flash.value))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    color = Color.White.copy(alpha = flash.value),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/** Prompt text shown above the play area ("Watch…", "Your turn"). */
@Composable
fun PhaseLabel(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Text(
        text,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium,
        color = color,
    )
}

enum class TileState { IDLE, LIT, SELECTED, CORRECT, WRONG, MISSED }

@Composable
fun TileGrid(
    size: Int,
    stateOf: (Int) -> TileState,
    enabled: Boolean,
    onTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
    litColor: Color = BrainColors.Violet,
) {
    val gap = if (size >= 6) 6.dp else 10.dp
    Column(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        for (r in 0 until size) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(gap)) {
                for (c in 0 until size) {
                    val idx = r * size + c
                    val state = stateOf(idx)
                    val target = when (state) {
                        TileState.IDLE -> BrainColors.SurfaceHigh
                        TileState.LIT -> litColor
                        TileState.SELECTED -> BrainColors.Sky
                        TileState.CORRECT -> BrainColors.Green
                        TileState.WRONG -> BrainColors.Red
                        TileState.MISSED -> BrainColors.Amber.copy(alpha = 0.6f)
                    }
                    val color by animateColorAsState(target, tween(120), label = "tile")
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(if (size >= 6) 8.dp else 14.dp))
                            .background(color)
                            .clickable(
                                enabled = enabled,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { onTap(idx) }
                    )
                }
            }
        }
    }
}

/** Numeric keypad. [allowMinus] adds a ± key for negative math answers. */
@Composable
fun NumberPad(
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    enabled: Boolean = true,
    allowMinus: Boolean = false,
    onMinus: () -> Unit = {},
) {
    val rows = listOf("123", "456", "789")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { ch -> PadKey(Modifier.weight(1f), enabled, { onDigit(ch) }) { Text("$ch", fontSize = 26.sp) } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (allowMinus) {
                PadKey(Modifier.weight(1f), enabled, onMinus) { Text("±", fontSize = 26.sp) }
            } else {
                Spacer(Modifier.weight(1f))
            }
            PadKey(Modifier.weight(1f), enabled, { onDigit('0') }) { Text("0", fontSize = 26.sp) }
            PadKey(Modifier.weight(1f), enabled, onBackspace) {
                Icon(Icons.AutoMirrored.Filled.Backspace, "Delete")
            }
        }
    }
}

@Composable
private fun PadKey(modifier: Modifier, enabled: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier
            .height(60.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(BrainColors.SurfaceHigh.copy(alpha = if (enabled) 1f else 0.4f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
fun TimerBar(progress: Float, modifier: Modifier = Modifier) {
    val color = when {
        progress > 0.5f -> BrainColors.Teal
        progress > 0.25f -> BrainColors.Amber
        else -> BrainColors.Red
    }
    LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp)),
        color = color,
        trackColor = BrainColors.SurfaceHigh,
        strokeCap = StrokeCap.Round,
        drawStopIndicator = {},
    )
}

@Composable
fun BigButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = BrainColors.Violet, enabled: Boolean = true) {
    Box(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (enabled) color else BrainColors.SurfaceHigh)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) Color(0xFF0E1016) else BrainColors.TextDim,
        )
    }
}
