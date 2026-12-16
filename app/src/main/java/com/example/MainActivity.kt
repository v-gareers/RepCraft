package com.example

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.RepCraftViewModel
import com.example.ui.components.RepCraftFloatingTabBar
import com.example.ui.components.RepCraftNavigationRail
import com.example.ui.navigation.RepCraftRoutes
import com.example.ui.screens.ActiveWorkoutScreen
import com.example.ui.screens.DailyPlanScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PersonalRecordsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SelectExercisesScreen
import com.example.ui.screens.WeeklyWeightCheckInScreen
import com.example.ui.screens.WorkoutCompletedScreen
import com.example.ui.theme.RepCraftTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RepCraftTheme {
                RepCraftAppRoot()
            }
        }
    }
}

@Composable
fun RepCraftAppRoot(
    viewModel: RepCraftViewModel = viewModel()
) {
    val dataState by viewModel.dataState.collectAsStateWithLifecycle()
    val activeWorkout by viewModel.activeWorkout.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: RepCraftRoutes.ROUTE_DAILY_PLAN

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        launch {
            viewModel.restCompletedHapticEvent.collect {
                triggerRestEndHaptic(context)
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
        launch {
            viewModel.restCompletedSoundEvent.collect {
                playRestEndChime()
                delay(450L)
            }
        }
    }

    if (dataState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }

    if (dataState.needsOnboarding) {
        OnboardingScreen(
            onCompleteOnboarding = viewModel::completeOnboarding
        )
        return
    }

    val topLevelRoutes = setOf(
        RepCraftRoutes.ROUTE_DAILY_PLAN,
        RepCraftRoutes.ROUTE_PERSONAL_RECORDS,
        RepCraftRoutes.ROUTE_PROFILE
    )
    val showTopLevelNav = currentRoute in topLevelRoutes

    val navigateTab: (String) -> Unit = { targetRoute ->
        if (targetRoute != currentRoute) {
            navController.navigate(targetRoute) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp
        val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val tabBarReservedBottom = if (showTopLevelNav && !useNavigationRail) {
            navBarBottomPadding + 92.dp
        } else {
            navBarBottomPadding + 16.dp
        }
        val bottomPadding = PaddingValues(bottom = tabBarReservedBottom)

        Row(modifier = Modifier.fillMaxSize()) {
            if (showTopLevelNav && useNavigationRail) {
                RepCraftNavigationRail(
                    currentRoute = currentRoute,
                    onNavigate = navigateTab
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                NavHost(
                    navController = navController,
                    startDestination = RepCraftRoutes.ROUTE_DAILY_PLAN
                ) {
                    composable(RepCraftRoutes.ROUTE_DAILY_PLAN) {
                        DailyPlanScreen(
                            state = dataState,
                            onOpenSelectExercises = {
                                navController.navigate(RepCraftRoutes.ROUTE_SELECT_EXERCISES)
                            },
                            onStartWorkout = {
                                viewModel.startWorkoutSession()
                                navController.navigate(RepCraftRoutes.ROUTE_ACTIVE_WORKOUT)
                            },
                            onSwapWorkoutPlan = viewModel::swapWorkoutPlan,
                            onUpdateDaysPerWeek = viewModel::updateTargetDaysPerWeek,
                            bottomContentPadding = bottomPadding
                        )
                    }

                    composable(RepCraftRoutes.ROUTE_SELECT_EXERCISES) {
                        SelectExercisesScreen(
                            state = dataState,
                            onBack = { navController.popBackStack() },
                            onToggleExercise = viewModel::toggleExerciseSelection,
                            onAddCustomExercise = viewModel::addCustomExercise
                        )
                    }

                    composable(RepCraftRoutes.ROUTE_ACTIVE_WORKOUT) {
                        val session = activeWorkout
                        if (session != null) {
                            ActiveWorkoutScreen(
                                session = session,
                                streakDays = dataState.profile.streakDays,
                                weightUnit = dataState.profile.weightUnit,
                                onBackHome = {
                                    viewModel.clearActiveSession()
                                    navController.popBackStack(RepCraftRoutes.ROUTE_DAILY_PLAN, inclusive = false)
                                },
                                onSelectSet = viewModel::selectSet,
                                onAdjustWeight = viewModel::adjustActiveWeight,
                                onAdjustReps = viewModel::adjustActiveReps,
                                onLogSet = viewModel::logCurrentSet,
                                onAdjustRestTimer = viewModel::adjustRestTimer,
                                onSkipRestTimer = viewModel::skipRestTimer,
                                onDismissRestTimeUp = viewModel::dismissRestTimeUp,
                                onWorkoutFinished = {
                                    navController.navigate(RepCraftRoutes.ROUTE_WORKOUT_COMPLETED) {
                                        popUpTo(RepCraftRoutes.ROUTE_ACTIVE_WORKOUT) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }

                    composable(RepCraftRoutes.ROUTE_WORKOUT_COMPLETED) {
                        val session = activeWorkout
                        WorkoutCompletedScreen(
                            streakDays = dataState.profile.streakDays,
                            completedSets = session?.completedSets ?: dataState.totalPlannedSets,
                            totalSets = session?.totalSets ?: dataState.totalPlannedSets,
                            workoutTitle = session?.workoutFullTitle ?: dataState.workoutTitle,
                            onBackToHome = {
                                viewModel.clearActiveSession()
                                navController.navigate(RepCraftRoutes.ROUTE_DAILY_PLAN) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(RepCraftRoutes.ROUTE_PERSONAL_RECORDS) {
                        PersonalRecordsScreen(
                            state = dataState,
                            bottomContentPadding = bottomPadding
                        )
                    }

                    composable(RepCraftRoutes.ROUTE_PROFILE) {
                        ProfileScreen(
                            state = dataState,
                            onOpenWeeklyWeightCheckIn = {
                                navController.navigate(RepCraftRoutes.ROUTE_WEEKLY_WEIGHT)
                            },
                            onUpdateDaysPerWeek = viewModel::updateTargetDaysPerWeek,
                            onUpdateWeightUnit = viewModel::updateWeightUnit,
                            onToggleRestEndHaptic = viewModel::updateRestEndHaptic,
                            onSaveProfileDetails = viewModel::updateProfileDetails,
                            bottomContentPadding = bottomPadding
                        )
                    }

                    composable(RepCraftRoutes.ROUTE_WEEKLY_WEIGHT) {
                        WeeklyWeightCheckInScreen(
                            state = dataState,
                            onBack = { navController.popBackStack() },
                            onSaveWeight = viewModel::saveWeeklyWeight
                        )
                    }
                }

                if (showTopLevelNav && !useNavigationRail) {
                    RepCraftFloatingTabBar(
                        currentRoute = currentRoute,
                        onNavigate = navigateTab,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}

private fun triggerRestEndHaptic(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator?.vibrate(
                VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(250)
            }
        }
    } catch (_: SecurityException) {
        // Fallback gracefully if vibrator unavailable
    }
}

private suspend fun playRestEndChime() {
    var toneGen: ToneGenerator? = null
    try {
        toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 92)
        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 220)
        delay(270L)
        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 340)
        delay(420L)
    } catch (_: RuntimeException) {
        // Audio hardware may be unavailable on some devices
    } finally {
        try {
            toneGen?.release()
        } catch (_: RuntimeException) {
        }
    }
}
