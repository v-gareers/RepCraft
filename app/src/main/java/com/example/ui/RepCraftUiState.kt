package com.example.ui

import com.example.data.local.ExerciseEntity
import com.example.data.local.PersonalRecordEntity
import com.example.data.local.StreakDayEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WeightEntryEntity

data class RepCraftDataState(
    val isLoading: Boolean = true,
    val needsOnboarding: Boolean = false,
    val profile: UserProfileEntity = UserProfileEntity(
        id = 1,
        name = "",
        age = 25,
        heightCm = 175,
        targetDaysPerWeek = 4,
        weightUnit = "kg",
        restEndHaptic = true,
        streakDays = 0,
        activePlanType = "Push",
        todayCompleted = false,
        onboardingCompleted = false
    ),
    val streakDays: List<StreakDayEntity> = emptyList(),
    val exercises: List<ExerciseEntity> = emptyList(),
    val personalRecords: List<PersonalRecordEntity> = emptyList(),
    val weightEntries: List<WeightEntryEntity> = emptyList()
) {
    val selectedExercises: List<ExerciseEntity>
        get() = exercises.filter { it.isSelected }

    val totalPlannedSets: Int
        get() = selectedExercises.sumOf { it.defaultSets }

    val selectedCategoriesOrdered: List<String>
        get() {
            val order = listOf("Chest", "Back", "Shoulders", "Biceps", "Triceps", "Legs")
            val present = selectedExercises.map { it.category }.toSet()
            val ordered = order.filter { it in present }
            val extra = present.filter { it !in order }
            return ordered + extra
        }

    val workoutShortTitle: String
        get() {
            val cats = selectedCategoriesOrdered
            return when (cats.size) {
                0 -> "No Exercises Selected"
                1 -> cats.first()
                2 -> "${cats[0]} & ${cats[1]}"
                else -> cats.dropLast(1).joinToString(", ") + " & " + cats.last()
            }
        }

    val workoutSplitPrefix: String
        get() {
            val cats = selectedCategoriesOrdered.toSet()
            if (cats.isEmpty()) return "Custom"
            val pushSet = setOf("Chest", "Shoulders", "Triceps")
            val pullSet = setOf("Back", "Biceps")
            return when {
                cats.all { it in pushSet } -> "Push"
                cats.all { it in pullSet } -> "Pull"
                cats == setOf("Legs") -> "Legs"
                else -> "Custom"
            }
        }

    val workoutTitle: String
        get() = "$workoutSplitPrefix · $workoutShortTitle"
}

data class ActiveSetState(
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val isCompleted: Boolean = false
)

data class ActiveExerciseSession(
    val exerciseId: Long,
    val name: String,
    val category: String,
    val splitGroup: String,
    val restSeconds: Int,
    val personalRecordKg: Double,
    val sets: List<ActiveSetState>
)

data class ActiveWorkoutSessionState(
    val workoutFullTitle: String,
    val workoutShortTitle: String,
    val exercises: List<ActiveExerciseSession>,
    val currentExerciseIndex: Int = 0,
    val currentSetIndex: Int = 0,
    val inputWeightKg: Double = 40.0,
    val inputReps: Int = 8,
    val isResting: Boolean = false,
    val isRestTimeUp: Boolean = false,
    val restRemainingSeconds: Int = 0,
    val restTargetSeconds: Int = 120,
    val lastCompletedExerciseName: String = "",
    val lastCompletedSetNumber: Int = 1,
    val nextSetLabel: String = "Start Set 2",
    val isWorkoutFinished: Boolean = false
) {
    val currentExercise: ActiveExerciseSession?
        get() = exercises.getOrNull(currentExerciseIndex)

    val totalSets: Int
        get() = exercises.sumOf { it.sets.size }

    val completedSets: Int
        get() = exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }

    val remainingSets: Int
        get() = (totalSets - completedSets).coerceAtLeast(0)

    val progressFraction: Float
        get() = if (totalSets == 0) 0f else completedSets.toFloat() / totalSets.toFloat()

    val isLastSetOfWorkout: Boolean
        get() = remainingSets <= 1 && currentExercise != null
}
