package com.example.dexify.data

import androidx.compose.ui.graphics.Color
import com.example.dexify.ui.theme.DS
import java.text.SimpleDateFormat
import java.util.*

data class Task(
    val id: String = UUID.randomUUID().toString(),
    var title: String,
    var isCompleted: Boolean = false,
    var category: String = "Daily",
    var status: String = "Ongoing" // Completed, Ongoing, Not Today
)

enum class GoalCategory(val label: String, val icon: String) {
    HEALTH("Health", "heart"),
    FITNESS("Fitness", "fitness"),
    NUTRITION("Nutrition", "nutrition"),
    MINDFULNESS("Mindfulness", "brain"),
    PRODUCTIVITY("Productivity", "check"),
    CUSTOM("Custom", "star");

    val color: Color
        get() = when (this) {
            HEALTH -> DS.Colors.danger
            FITNESS -> DS.Colors.success
            NUTRITION -> DS.Colors.warning
            MINDFULNESS -> DS.Colors.accent
            PRODUCTIVITY -> DS.Colors.info
            CUSTOM -> DS.Colors.pink
        }
}

data class GoalItem(
    val id: String = UUID.randomUUID().toString(),
    var title: String,
    var description: String = "",
    var targetCount: Int = 30,
    var currentStreak: Int = 0,
    var longestStreak: Int = 0,
    var lastCheckedIn: Long? = null,
    var completedDates: MutableList<String> = mutableListOf(),
    var category: GoalCategory = GoalCategory.FITNESS,
    var reminderEnabled: Boolean = false,
    var reminderHour: Int = 20,
    var reminderMinute: Int = 0,
    var createdAt: Long = System.currentTimeMillis()
) {
    val isCheckedInToday: Boolean
        get() = completedDates.contains(dateKey(Date()))

    val completionRate: Double
        get() = if (targetCount > 0) (completedDates.size.toDouble() / targetCount).coerceAtMost(1.0) else 0.0

    val last30DaysDates: List<String>
        get() {
            val cal = Calendar.getInstance()
            return (29 downTo 0).map { offset ->
                val c = Calendar.getInstance()
                c.add(Calendar.DAY_OF_YEAR, -offset)
                dateKey(c.time)
            }
        }

    fun checkIn(): GoalItem {
        val today = dateKey(Date())
        if (completedDates.contains(today)) return this

        val newDates = completedDates.toMutableList().apply { add(today) }

        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = dateKey(cal.time)

        val newStreak = if (completedDates.contains(yesterday)) currentStreak + 1 else 1
        val newLongest = maxOf(longestStreak, newStreak)

        return copy(
            completedDates = newDates,
            currentStreak = newStreak,
            longestStreak = newLongest,
            lastCheckedIn = System.currentTimeMillis()
        )
    }

    companion object {
        private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        fun dateKey(date: Date): String = dateFormat.format(date)
    }
}

data class ProgressLogEntry(
    val carbs: Double = 0.0,
    val protein: Double = 0.0,
    val fat: Double = 0.0,
    val water: Double = 0.0,
    val note: String = ""
) {
    val calories: Int get() = ((carbs * 4) + (protein * 4) + (fat * 9)).toInt()
}
