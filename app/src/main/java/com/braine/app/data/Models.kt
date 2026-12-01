package com.braine.app.data

import androidx.compose.ui.graphics.Color
import com.braine.app.ui.theme.BrainColors

enum class Skill(val label: String, val color: Color) {
    WORKING_MEMORY("Working Memory", BrainColors.Violet),
    SHORT_TERM("Short-term Memory", BrainColors.Teal),
    VISUAL("Visual Memory", BrainColors.Sky),
    ATTENTION("Attention", BrainColors.Amber),
    PROCESSING("Processing", BrainColors.Rose),
}

enum class GameId(
    val title: String,
    val tagline: String,
    val howTo: String,
    val skill: Skill,
    val emoji: String,
) {
    N_BACK(
        "N-Back",
        "The gold standard working-memory drill",
        "Squares light up one at a time. Tap MATCH when the current square is in the same spot as the one N steps back. Level up to raise N and speed.",
        Skill.WORKING_MEMORY, "🔁",
    ),
    DIGIT_SPAN(
        "Digit Span",
        "Hold a string of numbers in mind",
        "Digits appear one by one. When they're gone, type them back in the same order. Each success adds a digit.",
        Skill.SHORT_TERM, "🔢",
    ),
    REVERSE_SPAN(
        "Reverse Span",
        "Hold it AND flip it",
        "Digits appear one by one. Type them back in REVERSE order. This trains manipulating information, not just storing it.",
        Skill.WORKING_MEMORY, "🔃",
    ),
    SEQUENCE(
        "Sequence",
        "Remember the path of lights",
        "Tiles flash in a sequence. Repeat the sequence by tapping the tiles in the same order. It gets longer and the grid grows.",
        Skill.VISUAL, "✨",
    ),
    PATTERN(
        "Pattern Grid",
        "Snapshot memory for layouts",
        "A pattern of tiles lights up briefly. Tap all the tiles that were lit. More tiles and bigger grids as you progress.",
        Skill.VISUAL, "🟪",
    ),
    WORD_RECALL(
        "Word Recall",
        "Remember lists — like groceries",
        "Words appear one after another. Then pick every word you saw from a mixed list. Lists grow longer as you improve.",
        Skill.SHORT_TERM, "📝",
    ),
    MENTAL_MATH(
        "Mental Math",
        "Process numbers in your head",
        "Solve each problem before time runs out. Later levels hide the problem after a moment — you must hold it in mind.",
        Skill.PROCESSING, "➗",
    ),
    STROOP(
        "Color Clash",
        "Focus and ignore distractions",
        "Tap the INK colour of the word, not what it says. At higher levels the rule switches — watch the instruction!",
        Skill.ATTENTION, "🎨",
    ),
    PAIRS(
        "Pairs",
        "Classic card-matching memory",
        "Flip two cards at a time to find matching pairs. Finish within the allowed misses. More pairs every level.",
        Skill.VISUAL, "🃏",
    ),
}

enum class Difficulty(val label: String, val timeFactor: Float, val scoreMultiplier: Float, val blurb: String) {
    EASY("Easy", 1.35f, 1.0f, "More time to look and answer"),
    NORMAL("Normal", 1.0f, 1.5f, "Balanced challenge"),
    HARD("Hard", 0.7f, 2.0f, "Faster and less forgiving"),
}

data class SessionRecord(
    val game: GameId,
    val difficulty: Difficulty,
    val score: Int,
    val level: Int,
    val epochDay: Long,
    val timestamp: Long,
)

data class GameStats(
    val bestScore: Int = 0,
    val bestLevel: Int = 0,
    val plays: Int = 0,
)
