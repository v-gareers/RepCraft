package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.StreakDayEntity
import com.example.ui.RepCraftDataState
import com.example.ui.components.RepCraftCard
import com.example.ui.components.RepCraftHairlineDivider
import com.example.ui.components.RepCraftPrimaryButton
import com.example.ui.components.RepCraftSegmentedControl
import com.example.ui.components.RepCraftTintedButton
import com.example.ui.theme.MonoMediumStyle
import com.example.ui.theme.RepCraftTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyPlanScreen(
    state: RepCraftDataState,
    onOpenSelectExercises: () -> Unit,
    onStartWorkout: () -> Unit,
    onSwapWorkoutPlan: () -> Unit,
    onUpdateDaysPerWeek: (Int) -> Unit,
    bottomContentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val extColors = RepCraftTheme.colors
    var showScheduleSheet by remember { mutableStateOf(false) }
    var currentDateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var scheduleHint by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            currentDateMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val dateFormatter = remember { SimpleDateFormat("EEEE · MMM dd, yyyy", Locale.US) }
    val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.US) }
    val dateString = remember(currentDateMillis) {
        dateFormatter.format(Date(currentDateMillis)).uppercase(Locale.US)
    }
    val timeString = remember(currentDateMillis) {
        timeFormatter.format(Date(currentDateMillis)).uppercase(Locale.US)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = bottomContentPadding.calculateBottomPadding()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Full-width iOS System-Blue Rounded Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .heightIn(min = 128.dp)
                        .padding(horizontal = 16.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    val greetingPrefix = if (state.profile.name.isNotBlank()) {
                        "${state.profile.name.uppercase(Locale.US)} · "
                    } else {
                        ""
                    }
                    Text(
                        text = "$greetingPrefix$dateString",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        // Main Centered Cards
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Compact Streak Card
            RepCraftCard(contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(extColors.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = extColors.onAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        val streakText = if (state.profile.streakDays == 1) {
                            "1 Day Streak"
                        } else {
                            stringResource(R.string.streak_days_format, state.profile.streakDays)
                        }
                        Text(
                            text = streakText,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    TextButton(
                        onClick = { showScheduleSheet = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("adjust_schedule_button")
                    ) {
                        Text(
                            text = stringResource(R.string.adjust),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = extColors.accentText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 7-Day Streak Circle Row
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = extColors.surfaceLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val days = state.streakDays.ifEmpty { defaultStreakPlaceholders() }
                        days.forEach { day ->
                            StreakDayBadge(day = day)
                        }
                    }
                }
            }

            // Today's Workout Card
            RepCraftCard(contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.todays_workout),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = extColors.accentText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = state.workoutTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("today_workout_title")
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = stringResource(R.string.days_per_week_badge, state.profile.targetDaysPerWeek),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val selectedList = state.selectedExercises
                    val exCount = selectedList.size
                    val setCount = state.totalPlannedSets
                    val subtitle = scheduleHint
                        ?: when {
                            exCount == 0 ->
                                "0 exercises · Tap Edit to choose exercises."
                            state.profile.todayCompleted ->
                                "$exCount exercise${if (exCount == 1) "" else "s"} · $setCount sets · Completed today."
                            state.profile.streakDays == 0 ->
                                "$exCount exercise${if (exCount == 1) "" else "s"} · $setCount sets · Ready for Day 1."
                            else ->
                                "$exCount exercise${if (exCount == 1) "" else "s"} · $setCount sets · Stay on track today."
                        }

                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = stringResource(R.string.edit),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = extColors.accentText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenSelectExercises)
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                            .testTag("edit_exercises_button")
                    )
                }

                if (state.selectedExercises.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("selected_exercises_preview_list"),
                        shape = MaterialTheme.shapes.medium,
                        color = extColors.surfaceLow
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            state.selectedExercises.forEachIndexed { index, exercise ->
                                if (index > 0) {
                                    RepCraftHairlineDivider(startIndent = true)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = exercise.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = exercise.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${exercise.defaultSets} sets",
                                        style = MonoMediumStyle,
                                        color = extColors.accentText
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                RepCraftPrimaryButton(
                    onClick = {
                        if (state.selectedExercises.isNotEmpty()) {
                            onStartWorkout()
                        } else {
                            onOpenSelectExercises()
                        }
                    },
                    modifier = Modifier.testTag("start_workout_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.start),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                RepCraftTintedButton(
                    onClick = {
                        scheduleHint = null
                        onSwapWorkoutPlan()
                    },
                    modifier = Modifier.testTag("swap_workout_button")
                ) {
                    val isCurrentlyPull = state.workoutSplitPrefix == "Pull" ||
                        (state.workoutSplitPrefix == "Custom" && state.profile.activePlanType == "Pull")
                    Text(
                        text = if (isCurrentlyPull) {
                            stringResource(R.string.swap_to_push)
                        } else {
                            stringResource(R.string.swap_to_pull)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }

    if (showScheduleSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var pendingDays by remember(state.profile.targetDaysPerWeek) {
            mutableIntStateOf(state.profile.targetDaysPerWeek)
        }

        ModalBottomSheet(
            onDismissRequest = { showScheduleSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.workout_days_per_week),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(
                        onClick = { showScheduleSheet = false },
                        modifier = Modifier.testTag("schedule_cancel_button")
                    ) {
                        Text(
                            text = stringResource(R.string.cancel),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = extColors.accentText
                        )
                    }
                }

                RepCraftSegmentedControl(
                    options = listOf(3, 4, 5, 6),
                    selectedOption = pendingDays,
                    labelProvider = { "${it}d" },
                    onOptionSelected = { pendingDays = it },
                    modifier = Modifier.fillMaxWidth(),
                    testTagPrefix = "schedule_days"
                )

                RepCraftPrimaryButton(
                    onClick = {
                        onUpdateDaysPerWeek(pendingDays)
                        val exCount = state.selectedExercises.size.coerceAtLeast(1)
                        val setCount = state.totalPlannedSets.coerceAtLeast(3)
                        scheduleHint = "$exCount exercises · $setCount sets · Week updated to $pendingDays days."
                        showScheduleSheet = false
                    },
                    modifier = Modifier.testTag("apply_schedule_button")
                ) {
                    Text(
                        text = stringResource(R.string.apply_schedule),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun StreakDayBadge(day: StreakDayEntity) {
    val extColors = RepCraftTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        when (day.status) {
            "COMPLETED" -> {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(extColors.success),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "${day.dayLetter} completed",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            "TODAY_ACTIVE" -> {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(extColors.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = "${day.dayLetter} active today",
                        tint = extColors.onAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            "UPCOMING" -> {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(extColors.surfaceHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                    )
                }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(extColors.surfaceHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = "${day.dayLetter} rescheduled",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
        Text(
            text = day.dayLetter,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun defaultStreakPlaceholders() = listOf(
    StreakDayEntity(0, "M", "UPCOMING"),
    StreakDayEntity(1, "T", "UPCOMING"),
    StreakDayEntity(2, "W", "UPCOMING"),
    StreakDayEntity(3, "T", "UPCOMING"),
    StreakDayEntity(4, "F", "UPCOMING"),
    StreakDayEntity(5, "S", "UPCOMING"),
    StreakDayEntity(6, "S", "TODAY_ACTIVE")
)
