package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.WeightUnitHelper
import com.example.ui.RepCraftDataState
import com.example.ui.components.RepCraftCard
import com.example.ui.components.RepCraftPrimaryButton
import com.example.ui.components.RepCraftTopToolbar
import com.example.ui.theme.MonoMediumStyle
import com.example.ui.theme.RepCraftTheme
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WeeklyWeightCheckInScreen(
    state: RepCraftDataState,
    onBack: () -> Unit,
    onSaveWeight: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val extColors = RepCraftTheme.colors
    val unit = state.profile.weightUnit
    val entries = state.weightEntries
    val latestEntry = entries.lastOrNull()
    val previousEntry = entries.dropLast(1).lastOrNull() ?: latestEntry
    val earliestEntry = entries.firstOrNull() ?: latestEntry

    val initialKg = latestEntry?.weightKg ?: 74.2
    val lastWeekKg = previousEntry?.weightKg ?: 74.6
    val firstWeekKg = earliestEntry?.weightKg ?: 75.3

    var currentWeightKg by remember(initialKg) { mutableDoubleStateOf(initialKg) }

    val weekDeltaDisplay = WeightUnitHelper.toDisplayValue(currentWeightKg, unit) -
        WeightUnitHelper.toDisplayValue(lastWeekKg, unit)
    val fourWeekDeltaDisplay = WeightUnitHelper.toDisplayValue(currentWeightKg, unit) -
        WeightUnitHelper.toDisplayValue(firstWeekKg, unit)

    val stepsDisplay = remember(unit) {
        if (unit == "lbs") listOf(-1.0, -0.2, 0.2, 1.0) else listOf(-0.5, -0.1, 0.1, 0.5)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            RepCraftTopToolbar(
                backLabel = stringResource(R.string.profile),
                title = stringResource(R.string.weekly_checkin_title),
                onBackClick = onBack,
                backTestTag = "weight_checkin_back_button"
            ) {
                Text(
                    text = latestEntry?.weekLabel ?: "W14",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = extColors.glassSurface
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(thickness = 0.5.dp, color = extColors.separator)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        RepCraftPrimaryButton(
                            onClick = {
                                onSaveWeight(currentWeightKg)
                                onBack()
                            },
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .testTag("save_weekly_weight_button")
                        ) {
                            Text(
                                text = stringResource(R.string.save_weekly_weight),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Weight Stepper Card
                RepCraftCard(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.end_of_week_weight),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = extColors.accentText
                            )
                            Text(
                                text = if (entries.size <= 1) {
                                    "Starting: ${WeightUnitHelper.formatWeight(lastWeekKg, unit)}"
                                } else {
                                    "Last week: ${WeightUnitHelper.formatWeight(lastWeekKg, unit)}"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        val isLossOrFlat = weekDeltaDisplay <= 0.0
                        Surface(
                            shape = CircleShape,
                            color = if (isLossOrFlat) extColors.success else extColors.accent
                        ) {
                            val sign = if (weekDeltaDisplay > 0) "+" else ""
                            Text(
                                text = "$sign${String.format(Locale.US, "%.1f", weekDeltaDisplay)} $unit",
                                style = MonoMediumStyle,
                                color = if (isLossOrFlat) extColors.onSuccess else extColors.onAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.padding(top = 14.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = extColors.surfaceLow
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = WeightUnitHelper.formatWeight(currentWeightKg, unit, includeUnit = false),
                                    style = MaterialTheme.typography.displayLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("weekly_weight_value")
                                )
                                Text(
                                    text = unit,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                            Text(
                                text = "${latestEntry?.note ?: "Morning Fasted"} · ${latestEntry?.dateLabel ?: "Dec 14"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.padding(top = 14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        stepsDisplay.forEach { step ->
                            val label = if (step > 0) "+${String.format(Locale.US, "%.1f", step)}" else String.format(Locale.US, "%.1f", step)
                            Button(
                                onClick = {
                                    val next = WeightUnitHelper.stepWeightKg(currentWeightKg, step, unit)
                                    currentWeightKg = ((next * 10.0).roundToInt() / 10.0).coerceIn(30.0, 250.0)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("weight_step_$label"),
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extColors.tintedButtonBg,
                                    contentColor = extColors.accentText
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MonoMediumStyle,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // 4-Week Trend Strip
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (entries.size <= 1) {
                                "WEIGHT TREND"
                            } else {
                                stringResource(R.string.four_week_trend).uppercase()
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val trendSign = if (fourWeekDeltaDisplay > 0) "+" else ""
                        Text(
                            text = "$trendSign${String.format(Locale.US, "%.1f", fourWeekDeltaDisplay)} $unit",
                            style = MonoMediumStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val displayEntries = entries.takeLast(4)
                        displayEntries.forEachIndexed { idx, entry ->
                            val isCurrent = idx == displayEntries.lastIndex
                            val displayWeight = if (isCurrent) {
                                WeightUnitHelper.formatWeight(currentWeightKg, unit, includeUnit = false)
                            } else {
                                WeightUnitHelper.formatWeight(entry.weightKg, unit, includeUnit = false)
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.large,
                                color = if (isCurrent) extColors.accent else MaterialTheme.colorScheme.surface
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = entry.weekLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCurrent) extColors.onAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = displayWeight,
                                        style = MonoMediumStyle,
                                        color = if (isCurrent) extColors.onAccent else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
