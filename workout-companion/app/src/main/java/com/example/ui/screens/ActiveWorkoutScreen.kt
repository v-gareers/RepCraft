package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.repository.WeightUnitHelper
import com.example.ui.ActiveWorkoutSessionState
import com.example.ui.components.RepCraftCard
import com.example.ui.components.RepCraftPrimaryButton
import com.example.ui.components.RepCraftTopToolbar
import com.example.ui.theme.MonoLargeStyle
import com.example.ui.theme.MonoMediumStyle
import com.example.ui.theme.MonoTimerDisplayStyle
import com.example.ui.theme.RepCraftTheme
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ActiveWorkoutScreen(
    session: ActiveWorkoutSessionState,
    streakDays: Int,
    weightUnit: String,
    onBackHome: () -> Unit,
    onSelectSet: (Int) -> Unit,
    onAdjustWeight: (Double) -> Unit,
    onAdjustReps: (Int) -> Unit,
    onLogSet: () -> Unit,
    onAdjustRestTimer: (Int) -> Unit,
    onSkipRestTimer: () -> Unit,
    onDismissRestTimeUp: () -> Unit,
    onWorkoutFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(session.isWorkoutFinished) {
        if (session.isWorkoutFinished) {
            onWorkoutFinished()
        }
    }

    BackHandler {
        when {
            session.isRestTimeUp -> onDismissRestTimeUp()
            session.isResting -> onSkipRestTimer()
            else -> onBackHome()
        }
    }

    when {
        session.isRestTimeUp -> {
            RestTimeUpFullScreen(
                session = session,
                weightUnit = weightUnit,
                onContinue = onDismissRestTimeUp,
                modifier = modifier
            )
        }
        session.isResting -> {
            RestTimerFullScreen(
                session = session,
                onAdjustRestTimer = onAdjustRestTimer,
                onSkipRestTimer = onSkipRestTimer,
                modifier = modifier
            )
        }
        else -> {
            ActiveExerciseLoggerView(
                session = session,
                streakDays = streakDays,
                weightUnit = weightUnit,
                onBackHome = onBackHome,
                onSelectSet = onSelectSet,
                onAdjustWeight = onAdjustWeight,
                onAdjustReps = onAdjustReps,
                onLogSet = onLogSet,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun ActiveExerciseLoggerView(
    session: ActiveWorkoutSessionState,
    streakDays: Int,
    weightUnit: String,
    onBackHome: () -> Unit,
    onSelectSet: (Int) -> Unit,
    onAdjustWeight: (Double) -> Unit,
    onAdjustReps: (Int) -> Unit,
    onLogSet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extColors = RepCraftTheme.colors
    val currentExercise = session.currentExercise ?: return
    val progressPct = (session.progressFraction * 100).roundToInt()
    val animatedProgress by animateFloatAsState(
        targetValue = session.progressFraction,
        animationSpec = tween(300),
        label = "workoutProgress"
    )
    val weightStep = if (weightUnit == "lbs") 5.0 else 2.5

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        RepCraftTopToolbar(
            backLabel = "Home",
            title = session.workoutShortTitle,
            onBackClick = onBackHome,
            backTestTag = "active_workout_back_home"
        ) {
            Surface(
                shape = CircleShape,
                color = extColors.accent,
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text(
                    text = "${streakDays}d",
                    style = MonoMediumStyle,
                    color = extColors.onAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Progress Bar Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${session.completedSets} of ${session.totalSets} sets · ${session.remainingSets} left",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$progressPct%",
                            style = MonoMediumStyle,
                            color = extColors.accentText
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = extColors.surfaceHigh,
                        strokeCap = StrokeCap.Round
                    )
                }

                // Exercise Card
                RepCraftCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Exercise ${session.currentExerciseIndex + 1} of ${session.exercises.size}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = extColors.accentText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = currentExercise.name,
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = if (currentExercise.personalRecordKg > 0.0) {
                                extColors.accent
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Text(
                                text = if (currentExercise.personalRecordKg > 0.0) {
                                    "PR ${WeightUnitHelper.formatWeight(currentExercise.personalRecordKg, weightUnit)}"
                                } else {
                                    "No PR Yet"
                                },
                                style = MonoMediumStyle,
                                color = if (currentExercise.personalRecordKg > 0.0) {
                                    extColors.onAccent
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Set Pills Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currentExercise.sets.forEachIndexed { idx, setItem ->
                            val isActive = idx == session.currentSetIndex
                            val bgColor = when {
                                setItem.isCompleted -> extColors.success
                                isActive -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.background
                            }
                            val fgColor = when {
                                setItem.isCompleted -> extColors.onSuccess
                                isActive -> MaterialTheme.colorScheme.onPrimary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            val weightCompact = WeightUnitHelper.formatCompactWeight(setItem.weightKg, weightUnit)

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(bgColor)
                                    .clickable { onSelectSet(idx) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                                    .testTag("set_pill_${setItem.setNumber}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (setItem.isCompleted) "S${setItem.setNumber} ✓" else "S${setItem.setNumber}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = fgColor
                                )
                                Text(
                                    text = "${weightCompact}×${setItem.reps}",
                                    style = MonoMediumStyle,
                                    color = fgColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Weight and Reps Steppers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StepperBox(
                            label = "Weight ($weightUnit)",
                            valueText = WeightUnitHelper.formatWeight(session.inputWeightKg, weightUnit, includeUnit = false),
                            onMinus = { onAdjustWeight(-weightStep) },
                            onPlus = { onAdjustWeight(weightStep) },
                            minusContentDescription = "Decrease weight",
                            plusContentDescription = "Increase weight",
                            testTagPrefix = "weight",
                            modifier = Modifier.weight(1f)
                        )
                        StepperBox(
                            label = "Reps",
                            valueText = session.inputReps.toString(),
                            onMinus = { onAdjustReps(-1) },
                            onPlus = { onAdjustReps(1) },
                            minusContentDescription = "Decrease reps",
                            plusContentDescription = "Increase reps",
                            testTagPrefix = "reps",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val setNum = currentExercise.sets.getOrNull(session.currentSetIndex)?.setNumber ?: 1
                    val restFormatted = formatSecondsMmSs(currentExercise.restSeconds, compactMinutes = true)
                    val buttonText = if (session.isLastSetOfWorkout) {
                        "Finish Workout"
                    } else {
                        "Log Set $setNum & Rest $restFormatted"
                    }

                    RepCraftPrimaryButton(
                        onClick = onLogSet,
                        modifier = Modifier.testTag("log_set_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = buttonText,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepperBox(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    minusContentDescription: String,
    plusContentDescription: String,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.background)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(MaterialTheme.shapes.small)
                    .clickable(onClick = onMinus)
                    .testTag("${testTagPrefix}_minus"),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = minusContentDescription,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = valueText,
                style = MonoLargeStyle,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(MaterialTheme.shapes.small)
                    .clickable(onClick = onPlus)
                    .testTag("${testTagPrefix}_plus"),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = plusContentDescription,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RestTimerFullScreen(
    session: ActiveWorkoutSessionState,
    onAdjustRestTimer: (Int) -> Unit,
    onSkipRestTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extColors = RepCraftTheme.colors
    val target = session.restTargetSeconds.coerceAtLeast(1)
    val progress = (1f - (session.restRemainingSeconds.toFloat() / target.toFloat())).coerceIn(0f, 1f)
    val targetBgColor = lerp(extColors.timerStartBlue, extColors.timerEndEmerald, progress)
    val animatedBgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = tween(durationMillis = 650),
        label = "restTimerBg"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(animatedBgColor)
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (progress >= 0.75f) {
                    "Ready · Next Set Soon"
                } else {
                    "Deep Recovery · Set ${session.lastCompletedSetNumber} Done"
                },
                style = MaterialTheme.typography.labelMedium,
                color = Color.White
            )
            Text(
                text = formatSecondsMmSs(session.restTargetSeconds, compactMinutes = false),
                style = MonoMediumStyle,
                color = Color.White
            )
        }

        // Center Countdown
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "${session.lastCompletedExerciseName} · Rest",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.92f)
            )
            Text(
                text = formatSecondsMmSs(session.restRemainingSeconds, compactMinutes = false),
                style = MonoTimerDisplayStyle,
                color = Color.White,
                modifier = Modifier.testTag("rest_countdown_text")
            )
            Text(
                text = "Fading from system blue to deep green as your ATP-PCr stores recover.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.92f),
                textAlign = TextAlign.Center
            )
        }

        // Bottom Controls
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onAdjustRestTimer(-15) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("rest_minus_15"),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text(
                        text = "-15s",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = { onAdjustRestTimer(15) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("rest_plus_15"),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text(
                        text = "+15s",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Button(
                onClick = onSkipRestTimer,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("skip_rest_button"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                )
            ) {
                Text(
                    text = "Skip Rest & ${session.nextSetLabel}",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun RestTimeUpFullScreen(
    session: ActiveWorkoutSessionState,
    weightUnit: String,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extColors = RepCraftTheme.colors

    val flashyGradient = Brush.verticalGradient(
        colors = listOf(
            extColors.timeUpCoral,
            extColors.timeUpOrange,
            extColors.timeUpAmber
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(flashyGradient)
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp)
            .testTag("rest_times_up_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Status Pill
        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.22f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.NotificationsActive,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "00:00 · REST COMPLETE",
                    style = MonoMediumStyle,
                    color = Color.White
                )
            }
        }

        // Center Hero Artwork + Flashy Headline
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.times_up_title),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 52.sp,
                            lineHeight = 56.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("times_up_headline")
                    )
                    Text(
                        text = stringResource(R.string.times_up_subtitle),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = Color.White.copy(alpha = 0.95f),
                        textAlign = TextAlign.Center
                    )
                }

                val nextExercise = session.currentExercise
                if (nextExercise != null) {
                    val targetWeight = WeightUnitHelper.formatWeight(session.inputWeightKg, weightUnit)
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = Color.White.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "UP NEXT",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Text(
                                text = nextExercise.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Set ${session.currentSetIndex + 1} · $targetWeight × ${session.inputReps} reps",
                                style = MonoMediumStyle,
                                color = Color.White.copy(alpha = 0.95f)
                            )
                        }
                    }
                }
            }
        }

        // Flashy High-Contrast Continue Button
        Button(
            onClick = onContinue,
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .testTag("times_up_continue_button"),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = extColors.timeUpCoral
            )
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = session.nextSetLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

private fun formatSecondsMmSs(seconds: Int, compactMinutes: Boolean): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return if (compactMinutes) {
        String.format(Locale.US, "%d:%02d", mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}
