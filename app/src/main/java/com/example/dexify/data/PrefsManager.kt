package com.example.dexify.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PrefsManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("dexify_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // User
    var userName: String?
        get() = prefs.getString("userName", null)
        set(value) = prefs.edit().putString("userName", value).apply()

    var lastModule: String?
        get() = prefs.getString("lastModule", null)
        set(value) = prefs.edit().putString("lastModule", value).apply()

    // Tasks
    fun saveTasks(tasks: List<Task>) {
        prefs.edit().putString("tasks", gson.toJson(tasks)).apply()
    }

    fun loadTasks(): List<Task> {
        val json = prefs.getString("tasks", null) ?: return emptyList()
        return gson.fromJson(json, object : TypeToken<List<Task>>() {}.type)
    }

    var lastResetDate: Long
        get() = prefs.getLong("lastResetDate", 0)
        set(value) = prefs.edit().putLong("lastResetDate", value).apply()

    // Task streaks
    fun saveTaskStreaks(streaks: Map<String, Boolean>) {
        prefs.edit().putString("taskStreaks", gson.toJson(streaks)).apply()
    }

    fun loadTaskStreaks(): MutableMap<String, Boolean> {
        val json = prefs.getString("taskStreaks", null) ?: return mutableMapOf(
            "Mon" to false, "Tue" to false, "Wed" to false,
            "Thu" to false, "Fri" to false, "Sat" to false, "Sun" to false
        )
        return gson.fromJson(json, object : TypeToken<MutableMap<String, Boolean>>() {}.type)
    }

    // Nutrition goals
    var carbGoal: Double
        get() = prefs.getFloat("carbGoal", 0f).toDouble()
        set(value) = prefs.edit().putFloat("carbGoal", value.toFloat()).apply()

    var proteinGoal: Double
        get() = prefs.getFloat("proteinGoal", 0f).toDouble()
        set(value) = prefs.edit().putFloat("proteinGoal", value.toFloat()).apply()

    var fatGoal: Double
        get() = prefs.getFloat("fatGoal", 0f).toDouble()
        set(value) = prefs.edit().putFloat("fatGoal", value.toFloat()).apply()

    var waterGoal: Double
        get() = prefs.getFloat("waterGoal", 0f).toDouble()
        set(value) = prefs.edit().putFloat("waterGoal", value.toFloat()).apply()

    // Current nutrition intake
    var carbs: Double
        get() = prefs.getFloat("carbs", 0f).toDouble()
        set(value) = prefs.edit().putFloat("carbs", value.toFloat()).apply()

    var protein: Double
        get() = prefs.getFloat("protein", 0f).toDouble()
        set(value) = prefs.edit().putFloat("protein", value.toFloat()).apply()

    var fat: Double
        get() = prefs.getFloat("fat", 0f).toDouble()
        set(value) = prefs.edit().putFloat("fat", value.toFloat()).apply()

    var water: Double
        get() = prefs.getFloat("water", 0f).toDouble()
        set(value) = prefs.edit().putFloat("water", value.toFloat()).apply()

    var mealNote: String
        get() = prefs.getString("mealNote", "") ?: ""
        set(value) = prefs.edit().putString("mealNote", value).apply()

    // Progress log
    fun saveProgressLog(logs: Map<String, ProgressLogEntry>) {
        prefs.edit().putString("progressLog", gson.toJson(logs)).apply()
    }

    fun loadProgressLog(): MutableMap<String, ProgressLogEntry> {
        val json = prefs.getString("progressLog", null) ?: return mutableMapOf()
        return gson.fromJson(json, object : TypeToken<MutableMap<String, ProgressLogEntry>>() {}.type)
    }

    // Goals
    fun saveGoals(goals: List<GoalItem>) {
        prefs.edit().putString("userGoals", gson.toJson(goals)).apply()
        val maxStreak = goals.maxOfOrNull { it.currentStreak } ?: 0
        prefs.edit().putInt("currentStreakCount", maxStreak).apply()
    }

    fun loadGoals(): List<GoalItem> {
        val json = prefs.getString("userGoals", null) ?: return emptyList()
        return gson.fromJson(json, object : TypeToken<List<GoalItem>>() {}.type)
    }

    var currentStreakCount: Int
        get() = prefs.getInt("currentStreakCount", 0)
        set(value) = prefs.edit().putInt("currentStreakCount", value).apply()

    // Notification settings
    var taskReminderEnabled: Boolean
        get() = prefs.getBoolean("taskReminderEnabled", false)
        set(value) = prefs.edit().putBoolean("taskReminderEnabled", value).apply()

    var taskReminderHour: Int
        get() = prefs.getInt("taskReminderHour", 9)
        set(value) = prefs.edit().putInt("taskReminderHour", value).apply()

    var waterReminderEnabled: Boolean
        get() = prefs.getBoolean("waterReminderEnabled", false)
        set(value) = prefs.edit().putBoolean("waterReminderEnabled", value).apply()

    var nutritionReminderEnabled: Boolean
        get() = prefs.getBoolean("nutritionReminderEnabled", false)
        set(value) = prefs.edit().putBoolean("nutritionReminderEnabled", value).apply()

    var consistencyReminderEnabled: Boolean
        get() = prefs.getBoolean("consistencyReminderEnabled", false)
        set(value) = prefs.edit().putBoolean("consistencyReminderEnabled", value).apply()

    var consistencyReminderHour: Int
        get() = prefs.getInt("consistencyReminderHour", 20)
        set(value) = prefs.edit().putInt("consistencyReminderHour", value).apply()
}
