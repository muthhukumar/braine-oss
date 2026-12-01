package com.braine.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class Settings(
    val haptics: Boolean = true,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val dailyGoal: Int = 3,
)

data class BrainState(
    val sessions: List<SessionRecord> = emptyList(),
    val stats: Map<GameId, GameStats> = emptyMap(),
    val lastPlayedDay: Long = -1,
    val streak: Int = 0,
    val longestStreak: Int = 0,
    val settings: Settings = Settings(),
) {
    /** Streak shown to the user: broken if the last play was before yesterday. */
    val currentStreak: Int
        get() {
            val today = LocalDate.now().toEpochDay()
            return if (lastPlayedDay >= today - 1) streak else 0
        }

    val playedToday: Boolean get() = lastPlayedDay == LocalDate.now().toEpochDay()

    val totalScore: Long get() = sessions.sumOf { it.score.toLong() }

    fun sessionsOn(day: Long) = sessions.filter { it.epochDay == day }

    fun statsFor(game: GameId) = stats[game] ?: GameStats()

    /** Three games picked for today, rotating through skills. Deterministic per date. */
    fun dailyWorkout(day: Long = LocalDate.now().toEpochDay()): List<GameId> {
        val rnd = java.util.Random(day * 7919)
        val bySkill = GameId.entries.groupBy { it.skill }.values.shuffled(rnd)
        val picks = bySkill.take(3).map { it.random(kotlin.random.Random(rnd.nextLong())) }.toMutableList()
        // Working memory is the priority: make sure one WM game is always in the set.
        if (picks.none { it.skill == Skill.WORKING_MEMORY }) {
            picks[0] = GameId.entries.filter { it.skill == Skill.WORKING_MEMORY }
                .random(kotlin.random.Random(day))
        }
        return picks
    }
}

class BrainRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("braine", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<BrainState> = _state.asStateFlow()

    /** Records a finished session. Returns true when this was a new best score for the game. */
    fun recordSession(game: GameId, difficulty: Difficulty, score: Int, level: Int): Boolean {
        val s = _state.value
        val today = LocalDate.now().toEpochDay()
        val record = SessionRecord(game, difficulty, score, level, today, System.currentTimeMillis())

        val newStreak = when (s.lastPlayedDay) {
            today -> s.streak.coerceAtLeast(1)
            today - 1 -> s.streak + 1
            else -> 1
        }
        val old = s.statsFor(game)
        val isBest = score > old.bestScore
        val newStats = s.stats + (game to GameStats(
            bestScore = maxOf(old.bestScore, score),
            bestLevel = maxOf(old.bestLevel, level),
            plays = old.plays + 1,
        ))
        val updated = s.copy(
            sessions = (s.sessions + record).takeLast(MAX_SESSIONS),
            stats = newStats,
            lastPlayedDay = today,
            streak = newStreak,
            longestStreak = maxOf(s.longestStreak, newStreak),
        )
        save(updated)
        return isBest
    }

    fun updateSettings(transform: (Settings) -> Settings) {
        save(_state.value.copy(settings = transform(_state.value.settings)))
    }

    fun resetProgress() {
        save(BrainState(settings = _state.value.settings))
    }

    private fun save(state: BrainState) {
        _state.value = state
        val root = JSONObject()
        root.put("lastPlayedDay", state.lastPlayedDay)
        root.put("streak", state.streak)
        root.put("longestStreak", state.longestStreak)
        root.put("sessions", JSONArray().apply {
            state.sessions.forEach {
                put(JSONObject().apply {
                    put("g", it.game.name); put("d", it.difficulty.name); put("s", it.score)
                    put("l", it.level); put("day", it.epochDay); put("t", it.timestamp)
                })
            }
        })
        root.put("stats", JSONObject().apply {
            state.stats.forEach { (g, st) ->
                put(g.name, JSONObject().apply {
                    put("best", st.bestScore); put("lvl", st.bestLevel); put("plays", st.plays)
                })
            }
        })
        root.put("settings", JSONObject().apply {
            put("haptics", state.settings.haptics)
            put("reminder", state.settings.reminderEnabled)
            put("hour", state.settings.reminderHour)
            put("goal", state.settings.dailyGoal)
        })
        prefs.edit().putString(KEY, root.toString()).apply()
    }

    private fun load(): BrainState {
        val raw = prefs.getString(KEY, null) ?: return BrainState()
        return try {
            val root = JSONObject(raw)
            val sessions = root.optJSONArray("sessions")?.let { arr ->
                (0 until arr.length()).mapNotNull { i ->
                    val o = arr.getJSONObject(i)
                    val game = enumOrNull<GameId>(o.optString("g")) ?: return@mapNotNull null
                    SessionRecord(
                        game = game,
                        difficulty = enumOrNull<Difficulty>(o.optString("d")) ?: Difficulty.NORMAL,
                        score = o.optInt("s"),
                        level = o.optInt("l"),
                        epochDay = o.optLong("day"),
                        timestamp = o.optLong("t"),
                    )
                }
            } ?: emptyList()
            val stats = mutableMapOf<GameId, GameStats>()
            root.optJSONObject("stats")?.let { obj ->
                obj.keys().forEach { k ->
                    val g = enumOrNull<GameId>(k) ?: return@forEach
                    val o = obj.getJSONObject(k)
                    stats[g] = GameStats(o.optInt("best"), o.optInt("lvl"), o.optInt("plays"))
                }
            }
            val so = root.optJSONObject("settings")
            BrainState(
                sessions = sessions,
                stats = stats,
                lastPlayedDay = root.optLong("lastPlayedDay", -1),
                streak = root.optInt("streak"),
                longestStreak = root.optInt("longestStreak"),
                settings = if (so == null) Settings() else Settings(
                    haptics = so.optBoolean("haptics", true),
                    reminderEnabled = so.optBoolean("reminder", false),
                    reminderHour = so.optInt("hour", 20),
                    dailyGoal = so.optInt("goal", 3),
                ),
            )
        } catch (e: Exception) {
            BrainState()
        }
    }

    private inline fun <reified T : Enum<T>> enumOrNull(name: String): T? =
        enumValues<T>().firstOrNull { it.name == name }

    companion object {
        private const val KEY = "state_v1"
        private const val MAX_SESSIONS = 2000

        @Volatile private var instance: BrainRepository? = null
        fun get(context: Context): BrainRepository =
            instance ?: synchronized(this) { instance ?: BrainRepository(context).also { instance = it } }
    }
}
