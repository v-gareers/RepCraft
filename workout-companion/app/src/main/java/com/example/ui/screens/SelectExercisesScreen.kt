package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ExerciseEntity
import com.example.ui.RepCraftDataState
import com.example.ui.components.RepCraftHairlineDivider
import com.example.ui.components.RepCraftPrimaryButton
import com.example.ui.components.RepCraftSegmentedControl
import com.example.ui.components.RepCraftTopToolbar
import com.example.ui.theme.MonoMediumStyle
import com.example.ui.theme.RepCraftTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectExercisesScreen(
    state: RepCraftDataState,
    onBack: () -> Unit,
    onToggleExercise: (Long) -> Unit,
    onAddCustomExercise: (name: String, category: String, restSeconds: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val extColors = RepCraftTheme.colors
    val categories = remember {
        listOf("Chest", "Back", "Shoulders", "Biceps", "Triceps", "Legs")
    }
    val expandedState = remember {
        mutableStateMapOf(
            "Chest" to true,
            "Back" to false,
            "Shoulders" to false,
            "Biceps" to false,
            "Triceps" to false,
            "Legs" to false
        )
    }
    var activeCategory by remember { mutableStateOf("Chest") }
    var showAddModal by remember { mutableStateOf(false) }

    val selectedCount = state.selectedExercises.size
    val groupedExercises = remember(state.exercises) {
        categories.associateWith { cat -> state.exercises.filter { it.category == cat } }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            RepCraftTopToolbar(
                backLabel = stringResource(R.string.back),
                title = stringResource(R.string.select_exercises),
                onBackClick = onBack,
                backTestTag = "select_exercises_back_button"
            ) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showAddModal = true }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("new_exercise_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.new_exercise),
                        tint = extColors.accentText,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = stringResource(R.string.new_label),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = extColors.accentText
                    )
                }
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
                            onClick = onBack,
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .testTag("confirm_exercises_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (selectedCount == 1) "Add 1 Exercise" else "Add $selectedCount Exercises",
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
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.categories_tap_to_expand).uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$selectedCount selected",
                            style = MonoMediumStyle,
                            color = extColors.accentText
                        )
                    }
                }

                categories.forEach { category ->
                    val items = groupedExercises[category].orEmpty()
                    val isOpen = expandedState[category] == true
                    val selectedInCategory = items.count { it.isSelected }

                    item(key = "cat_$category") {
                        CategoryAccordionCard(
                            category = category,
                            items = items,
                            isOpen = isOpen,
                            selectedInCategory = selectedInCategory,
                            onHeaderClick = {
                                val nextOpen = !isOpen
                                expandedState[category] = nextOpen
                                if (nextOpen) activeCategory = category
                            },
                            onToggleExercise = onToggleExercise
                        )
                    }
                }
            }
        }
    }

    if (showAddModal) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var newName by remember { mutableStateOf("") }
        var selectedModalCategory by remember(activeCategory) { mutableStateOf(activeCategory) }
        var restSeconds by remember { mutableIntStateOf(90) }

        ModalBottomSheet(
            onDismissRequest = { showAddModal = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.new_exercise),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = { showAddModal = false }) {
                        Text(
                            text = stringResource(R.string.cancel),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = extColors.accentText
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.exercise_name),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.exercise_name_placeholder),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = extColors.tintedButtonBg,
                            unfocusedContainerColor = extColors.tintedButtonBg,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_exercise_name_input")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.category_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(categories) { category ->
                            val isSelected = category == selectedModalCategory
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else extColors.tintedButtonBg,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { selectedModalCategory = category }
                                    .testTag("new_exercise_category_$category")
                            ) {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else extColors.accentText,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.rest_timer_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    RepCraftSegmentedControl(
                        options = listOf(60, 90, 120),
                        selectedOption = restSeconds,
                        labelProvider = { "${it}s" },
                        onOptionSelected = { restSeconds = it },
                        modifier = Modifier.fillMaxWidth(),
                        testTagPrefix = "rest_preset"
                    )
                }

                RepCraftPrimaryButton(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onAddCustomExercise(newName, selectedModalCategory, restSeconds)
                            expandedState[selectedModalCategory] = true
                        }
                        showAddModal = false
                    },
                    modifier = Modifier.testTag("save_new_exercise_button")
                ) {
                    Text(
                        text = stringResource(R.string.save_and_select),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryAccordionCard(
    category: String,
    items: List<ExerciseEntity>,
    isOpen: Boolean,
    selectedInCategory: Int,
    onHeaderClick: () -> Unit,
    onToggleExercise: (Long) -> Unit
) {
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
                    .clickable(onClick = onHeaderClick)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("category_header_$category"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (selectedInCategory > 0) "$selectedInCategory/${items.size}" else "${items.size}",
                        style = MonoMediumStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (isOpen) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (isOpen) "Collapse $category" else "Expand $category",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = isOpen) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    items.forEach { exercise ->
                        RepCraftHairlineDivider(startIndent = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clickable { onToggleExercise(exercise.id) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("exercise_row_${exercise.id}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = exercise.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${exercise.type} · ${exercise.restSeconds}s rest",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (exercise.isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.background
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (exercise.isSelected) Icons.Filled.Check else Icons.Filled.Add,
                                    contentDescription = if (exercise.isSelected) "Selected" else "Not selected",
                                    tint = if (exercise.isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
