package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.WeightUnitHelper
import com.example.ui.components.RepCraftCard
import com.example.ui.components.RepCraftHairlineDivider
import com.example.ui.components.RepCraftPrimaryButton
import com.example.ui.components.RepCraftSegmentedControl
import com.example.ui.components.RepCraftSwitch
import com.example.ui.theme.RepCraftTheme

@Composable
fun OnboardingScreen(
    onCompleteOnboarding: (
        name: String,
        age: Int,
        heightCm: Int,
        initialWeightKg: Double,
        targetDaysPerWeek: Int,
        weightUnit: String,
        restEndHaptic: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val extColors = RepCraftTheme.colors

    var nameInput by remember { mutableStateOf("") }
    var ageInput by remember { mutableStateOf("") }
    var heightInput by remember { mutableStateOf("") }
    var weightInput by remember { mutableStateOf("") }
    var targetDays by remember { mutableIntStateOf(4) }
    var weightUnit by remember { mutableStateOf("kg") }
    var restEndHaptic by remember { mutableStateOf(true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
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
                                val trimmedName = nameInput.trim()
                                val parsedAge = ageInput.toIntOrNull()
                                val parsedHeight = heightInput.toIntOrNull()
                                val parsedWeight = weightInput.toDoubleOrNull()

                                when {
                                    trimmedName.isEmpty() -> {
                                        validationError = "Please enter your name."
                                    }
                                    parsedWeight == null || parsedWeight < 25.0 || parsedWeight > 600.0 -> {
                                        validationError = "Please enter a valid starting weight ($weightUnit)."
                                    }
                                    parsedAge == null || parsedAge !in 12..100 -> {
                                        validationError = "Please enter a valid age (12–100)."
                                    }
                                    parsedHeight == null || parsedHeight !in 100..240 -> {
                                        validationError = "Please enter a valid height in cm (100–240)."
                                    }
                                    else -> {
                                        validationError = null
                                        val weightKg = WeightUnitHelper.fromDisplayValue(parsedWeight, weightUnit)
                                        onCompleteOnboarding(
                                            trimmedName,
                                            parsedAge,
                                            parsedHeight,
                                            weightKg,
                                            targetDays,
                                            weightUnit,
                                            restEndHaptic
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .testTag("onboarding_get_started_button")
                        ) {
                            Text(
                                text = "Get Started",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = innerPadding.calculateBottomPadding()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // System-Blue Hero Header matching Daily Plan aesthetic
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
                            .padding(horizontal = 16.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "NEW ATHLETE SETUP",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "Welcome to RepCraft",
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Set your profile details and initial preferences. Your streak starts at Day 0.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "ABOUT YOU",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                RepCraftCard(contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = {
                                nameInput = it
                                validationError = null
                            },
                            label = { Text(stringResource(R.string.name)) },
                            placeholder = { Text("Enter your name") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            ),
                            shape = MaterialTheme.shapes.medium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = extColors.tintedButtonBg,
                                unfocusedContainerColor = extColors.tintedButtonBg,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_name_input")
                        )

                        OutlinedTextField(
                            value = weightInput,
                            onValueChange = { raw ->
                                val filtered = raw.filter { it.isDigit() || it == '.' }
                                if (filtered.count { it == '.' } <= 1) {
                                    weightInput = filtered
                                    validationError = null
                                }
                            },
                            label = { Text("Starting Weight ($weightUnit)") },
                            placeholder = { Text(if (weightUnit == "lbs") "e.g. 165.0" else "e.g. 74.5") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next
                            ),
                            shape = MaterialTheme.shapes.medium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = extColors.tintedButtonBg,
                                unfocusedContainerColor = extColors.tintedButtonBg,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_weight_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = ageInput,
                                onValueChange = {
                                    ageInput = it.filter { ch -> ch.isDigit() }
                                    validationError = null
                                },
                                label = { Text(stringResource(R.string.age)) },
                                placeholder = { Text("26") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next
                                ),
                                shape = MaterialTheme.shapes.medium,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = extColors.tintedButtonBg,
                                    unfocusedContainerColor = extColors.tintedButtonBg,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("onboarding_age_input")
                            )

                            OutlinedTextField(
                                value = heightInput,
                                onValueChange = {
                                    heightInput = it.filter { ch -> ch.isDigit() }
                                    validationError = null
                                },
                                label = { Text("Height (cm)") },
                                placeholder = { Text("176") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                shape = MaterialTheme.shapes.medium,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = extColors.tintedButtonBg,
                                    unfocusedContainerColor = extColors.tintedButtonBg,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("onboarding_height_input")
                            )
                        }
                    }
                }

                Text(
                    text = "INITIAL PROFILE SETTINGS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.days_week),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            RepCraftSegmentedControl(
                                options = listOf(3, 4, 5, 6),
                                selectedOption = targetDays,
                                labelProvider = { it.toString() },
                                onOptionSelected = { targetDays = it },
                                modifier = Modifier.width(176.dp),
                                testTagPrefix = "onboarding_days"
                            )
                        }

                        RepCraftHairlineDivider()

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.weight_unit),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            RepCraftSegmentedControl(
                                options = listOf("kg", "lbs"),
                                selectedOption = weightUnit,
                                labelProvider = { it },
                                onOptionSelected = { nextUnit ->
                                    weightUnit = nextUnit
                                    validationError = null
                                },
                                modifier = Modifier.width(116.dp),
                                testTagPrefix = "onboarding_unit"
                            )
                        }

                        RepCraftHairlineDivider()

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.rest_end_haptic),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            RepCraftSwitch(
                                checked = restEndHaptic,
                                onCheckedChange = { restEndHaptic = it },
                                contentDescription = stringResource(R.string.rest_end_haptic),
                                modifier = Modifier.testTag("onboarding_haptic_switch")
                            )
                        }
                    }
                }

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.privacy_note),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
