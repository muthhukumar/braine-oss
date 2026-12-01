package com.braine.app.games

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.braine.app.data.Difficulty
import com.braine.app.data.GameId
import kotlin.math.roundToInt

enum class Feedback { CORRECT, WRONG, LEVEL_UP }

/**
 * Shared state for one play-through. Every game starts easy (level 1 by default) and
 * the level climbs as the player succeeds. Mistakes cost a life; 3 lives per session.
 */
class GameSession(
    val game: GameId,
    val difficulty: Difficulty,
    startLevel: Int,
    val maxLives: Int = 3,
    private val onHaptic: (Feedback) -> Unit = {},
) {
    var level by mutableIntStateOf(startLevel)
        private set
    var lives by mutableIntStateOf(maxLives)
        private set
    var score by mutableIntStateOf(0)
        private set
    var highestLevel by mutableIntStateOf(startLevel)
        private set
    var isOver by mutableStateOf(false)
        private set

    /** Set while the quit dialog is open; timed games stop their clocks. */
    var paused by mutableStateOf(false)
    var feedback by mutableStateOf<Feedback?>(null)
        private set
    var feedbackId by mutableIntStateOf(0)
        private set
    var correctCount by mutableIntStateOf(0)
        private set
    var attempts by mutableIntStateOf(0)
        private set

    private var streakAtLevel = 0

    /** Scales a base duration by difficulty (Easy = slower, Hard = faster). */
    fun t(ms: Long): Long = (ms * difficulty.timeFactor).toLong()

    /**
     * Mark a correct round. [advanceAfter] consecutive successes are needed to level up,
     * so quick-fire games (math, colour) ramp up smoothly.
     */
    fun success(points: Int = 10, advanceAfter: Int = 1) {
        if (isOver) return
        attempts++
        correctCount++
        score += (points * (1 + level * 0.5f) * difficulty.scoreMultiplier).roundToInt()
        streakAtLevel++
        if (streakAtLevel >= advanceAfter) {
            streakAtLevel = 0
            level++
            highestLevel = maxOf(highestLevel, level)
            emit(Feedback.LEVEL_UP)
        } else {
            emit(Feedback.CORRECT)
        }
    }

    fun fail() {
        if (isOver) return
        attempts++
        streakAtLevel = 0
        lives--
        emit(Feedback.WRONG)
        if (lives <= 0) isOver = true
    }

    fun quit() {
        isOver = true
    }

    private fun emit(f: Feedback) {
        feedback = f
        feedbackId++
        onHaptic(f)
    }
}
