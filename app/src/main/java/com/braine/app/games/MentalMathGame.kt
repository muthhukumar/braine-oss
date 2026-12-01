package com.braine.app.games

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.braine.app.ui.theme.BrainColors
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Timed arithmetic. Problems grow from single-digit sums to multi-step expressions.
 * From level 6 the problem vanishes after a moment, so it must be held in working memory.
 */
@Composable
fun MentalMathGame(session: GameSession) {
    var round by remember { mutableIntStateOf(0) }
    var problem by remember { mutableStateOf(Problem("", 0)) }
    var input by remember { mutableStateOf("") }
    var hidden by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableFloatStateOf(1f) }
    var result by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(round) {
        val level = session.level
        problem = makeProblem(level)
        input = ""
        hidden = false
        result = null
        val limit = session.t((12000 - level * 450L).coerceAtLeast(5500))
        val hideAfter = if (level >= 6) session.t((3200 - (level - 6) * 150L).coerceAtLeast(1500)) else Long.MAX_VALUE
        var elapsed = 0L
        var last = System.currentTimeMillis()
        while (result == null) {
            val now = System.currentTimeMillis()
            if (!session.paused) elapsed += now - last
            last = now
            timeLeft = 1f - elapsed.toFloat() / limit
            if (elapsed >= hideAfter) hidden = true
            if (elapsed >= limit) {
                result = false
                session.fail()
                break
            }
            delay(50)
        }
    }

    LaunchedEffect(result) {
        if (result != null && !session.isOver) {
            delay(if (result == true) 450 else 1500)
            round++
        }
    }

    fun submit() {
        if (result != null || input.isEmpty()) return
        val ok = input.toIntOrNull() == problem.answer
        result = ok
        if (ok) session.success(points = 6, advanceAfter = 2) else session.fail()
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(8.dp))
        TimerBar(timeLeft)
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    when {
                        result == false -> "${problem.text} = ${problem.answer}"
                        hidden -> "? ? ?"
                        else -> problem.text
                    },
                    fontSize = if (problem.text.length > 12) 34.sp else 46.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (result) {
                        true -> BrainColors.Green
                        false -> BrainColors.Red
                        null -> if (hidden) BrainColors.Outline else MaterialTheme.colorScheme.onSurface
                    },
                )
                if (hidden && result == null) {
                    Text("Hold it in mind!", color = BrainColors.Amber, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    input.ifEmpty { " " },
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrainColors.Teal,
                )
            }
        }
        NumberPad(
            enabled = result == null,
            onDigit = { if (input.length < 5) input += it },
            onBackspace = { input = input.dropLast(1) },
        )
        Spacer(Modifier.height(10.dp))
        BigButton("Submit", onClick = { submit() }, enabled = result == null && input.isNotEmpty(), color = BrainColors.Teal)
        Spacer(Modifier.height(20.dp))
    }
}

private data class Problem(val text: String, val answer: Int)

private fun r(a: Int, b: Int) = Random.nextInt(a, b + 1)

private fun makeProblem(level: Int): Problem {
    val tier = level.coerceAtMost(10)
    return when (tier) {
        1 -> { val a = r(1, 9); val b = r(1, 9); Problem("$a + $b", a + b) }
        2 -> if (Random.nextBoolean()) { val a = r(10, 30); val b = r(2, 9); Problem("$a + $b", a + b) }
             else { val a = r(10, 30); val b = r(2, 9); Problem("$a − $b", a - b) }
        3 -> { val a = r(12, 60); val b = r(11, 39); if (Random.nextBoolean()) Problem("$a + $b", a + b) else Problem("${a + b} − $b", a) }
        4 -> if (Random.nextBoolean()) { val a = r(2, 9); val b = r(3, 9); Problem("$a × $b", a * b) }
             else { val a = r(25, 99); val b = r(12, 49); Problem("$a + $b", a + b) }
        5 -> { val a = r(5, 25); val b = r(3, 15); val c = r(2, a + b - 1); Problem("$a + $b − $c", a + b - c) }
        6 -> { val a = r(3, 9); val b = r(3, 9); val c = r(2, 20); Problem("$a × $b + $c", a * b + c) }
        7 -> { val a = r(12, 25); val b = r(3, 9); Problem("$a × $b", a * b) }
        8 -> { val a = r(20, 70); val b = r(15, 45); val c = r(5, 30); Problem("$a + $b − $c", a + b - c) }
        9 -> { val a = r(4, 12); val b = r(4, 12); val c = r(3, 9); Problem("$a × $b − $c", a * b - c) }
        else -> {
            val a = r(12, 30); val b = r(3, 9); val c = r(10, 60); val d = r(2, 20)
            Problem("$a × $b + $c − $d", a * b + c - d)
        }
    }
}
