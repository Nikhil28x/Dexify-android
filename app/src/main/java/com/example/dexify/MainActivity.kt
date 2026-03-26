package com.example.dexify

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.dexify.data.PrefsManager
import com.example.dexify.notifications.NotificationHelper
import com.example.dexify.ui.screens.*
import com.example.dexify.ui.theme.DexifyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NotificationHelper.createChannel(this)

        // Request notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                registerForActivityResult(ActivityResultContracts.RequestPermission()) {}.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }

        setContent {
            DexifyTheme {
                DexifyApp()
            }
        }
    }
}

@Composable
fun DexifyApp() {
    val context = LocalContext.current
    val prefs = remember { PrefsManager(context) }

    var selectedModule by remember { mutableStateOf(prefs.lastModule ?: "") }
    var userName by remember { mutableStateOf(prefs.userName ?: "") }
    var hasEnteredName by remember { mutableStateOf(prefs.userName != null) }

    // Gym tracker sub-state
    var showNutritionTracker by remember { mutableStateOf(false) }
    var carbGoal by remember { mutableStateOf(prefs.carbGoal) }
    var proteinGoal by remember { mutableStateOf(prefs.proteinGoal) }
    var fatGoal by remember { mutableStateOf(prefs.fatGoal) }
    var waterGoal by remember { mutableStateOf(prefs.waterGoal) }

    fun goHome() {
        selectedModule = ""
        prefs.lastModule = null
    }

    when {
        selectedModule == "todo" -> {
            ChecklistScreen(onBack = { goHome() })
        }

        selectedModule == "gym" && showNutritionTracker -> {
            NutritionTrackerScreen(
                carbGoal = carbGoal,
                proteinGoal = proteinGoal,
                fatGoal = fatGoal,
                waterGoal = waterGoal,
                onBack = { goHome(); showNutritionTracker = false },
                onEditGoals = { showNutritionTracker = false }
            )
        }

        selectedModule == "gym" && !showNutritionTracker -> {
            GoalInputScreen(
                carbGoal = carbGoal,
                proteinGoal = proteinGoal,
                fatGoal = fatGoal,
                waterGoal = waterGoal,
                onGoalsSet = { c, p, f, w ->
                    carbGoal = c; proteinGoal = p; fatGoal = f; waterGoal = w
                    prefs.carbGoal = c; prefs.proteinGoal = p; prefs.fatGoal = f; prefs.waterGoal = w
                    showNutritionTracker = true
                },
                onBack = { goHome() }
            )
        }

        selectedModule == "progressLog" -> {
            ProgressLogScreen(onBack = { goHome() })
        }

        selectedModule == "notifications" -> {
            NotificationsScreen(onBack = { goHome() })
        }

        !hasEnteredName -> {
            LaunchScreen { name ->
                userName = name
                hasEnteredName = true
                prefs.userName = name
            }
        }

        else -> {
            val pendingTasks = remember {
                prefs.loadTasks().count { !it.isCompleted && it.category == "Daily" }
            }
            val streakDays = remember { prefs.currentStreakCount }

            ModuleSelectionScreen(
                userName = userName,
                streakDays = streakDays,
                pendingTasks = pendingTasks,
                onModuleSelected = { module ->
                    selectedModule = module
                    prefs.lastModule = module
                    // Reload gym goals when entering gym module
                    if (module == "gym") {
                        carbGoal = prefs.carbGoal
                        proteinGoal = prefs.proteinGoal
                        fatGoal = prefs.fatGoal
                        waterGoal = prefs.waterGoal
                        showNutritionTracker = false
                    }
                }
            )
        }
    }
}
