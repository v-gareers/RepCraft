package com.example.data.repository

import com.example.data.local.ExerciseEntity
import com.example.data.local.PersonalRecordEntity
import com.example.data.local.RepCraftDao
import com.example.data.local.StreakDayEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WeightEntryEntity
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object WeightUnitHelper {
    private const val KG_TO_LBS = 2.20462

    fun toDisplayValue(weightKg: Double, unit: String): Double {
        return if (unit == "lbs") {
            ((weightKg * KG_TO_LBS) * 2.0).roundToInt() / 2.0
        } else {
            (weightKg * 10.0).roundToInt() / 10.0
        }
    }

    fun fromDisplayValue(displayWeight: Double, unit: String): Double {
        return if (unit == "lbs") {
            ((displayWeight / KG_TO_LBS) * 10.0).roundToInt() / 10.0
        } else {
            (displayWeight * 10.0).roundToInt() / 10.0
        }
    }

    fun formatWeight(weightKg: Double, unit: String, includeUnit: Boolean = true, isPlusPrefix: Boolean = false): String {
        val display = if (unit == "lbs") {
            val lbs = ((weightKg * KG_TO_LBS) * 2.0).roundToInt() / 2.0
            String.format(Locale.US, "%.1f", lbs)
        } else {
            String.format(Locale.US, "%.1f", weightKg)
        }
        val prefix = if (isPlusPrefix) "+" else ""
        return if (includeUnit) "$prefix$display $unit" else "$prefix$display"
    }

    fun formatCompactWeight(weightKg: Double, unit: String): String {
        val value = if (unit == "lbs") {
            ((weightKg * KG_TO_LBS) * 2.0).roundToInt() / 2.0
        } else {
            weightKg
        }
        return if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", value)
        }
    }

    fun stepWeightKg(currentKg: Double, stepDisplay: Double, unit: String): Double {
        val stepKg = if (unit == "lbs") stepDisplay / KG_TO_LBS else stepDisplay
        return (currentKg + stepKg).coerceAtLeast(0.0)
    }
}

class RepCraftRepository(private val dao: RepCraftDao) {

    val profileFlow: Flow<UserProfileEntity?> = dao.observeProfile()
    val streakDaysFlow: Flow<List<StreakDayEntity>> = dao.observeStreakDays()
    val exercisesFlow: Flow<List<ExerciseEntity>> = dao.observeExercises()
    val personalRecordsFlow: Flow<List<PersonalRecordEntity>> = dao.observePersonalRecords()
    val weightEntriesFlow: Flow<List<WeightEntryEntity>> = dao.observeWeightEntries()

    suspend fun ensureSeeded() {
        val existing = dao.getExercisesOnce()
        if (existing.isEmpty()) {
            dao.insertExercises(defaultExercises())
        } else {
            dao.deleteExercisesByCategory("Abs")
            val remaining = existing.filterNot { it.category == "Abs" }
            // Migrate any legacy "Arms" category exercises to Biceps / Triceps and add missing muscle groups
            val nextSort = (remaining.maxOfOrNull { it.sortOrder } ?: remaining.size) + 1
            val migrated = remaining.map { ex ->
                when {
                    ex.category == "Arms" && ex.name.contains("Curl", ignoreCase = true) ->
                        ex.copy(category = "Biceps", splitGroup = "Pull")
                    ex.category == "Arms" ->
                        ex.copy(category = "Triceps", splitGroup = "Push")
                    else -> ex
                }
            }
            if (migrated != remaining) {
                dao.insertExercises(migrated)
            }
            val existingNames = migrated.map { it.name.lowercase() }.toSet()
            val missing = defaultExercises().filter { it.name.lowercase() !in existingNames }
                .mapIndexed { idx, ex -> ex.copy(sortOrder = nextSort + idx) }
            if (missing.isNotEmpty()) {
                dao.insertExercises(missing)
            }
        }
    }

    private fun defaultExercises(): List<ExerciseEntity> = listOf(
        // Chest
        ExerciseEntity(0, "Barbell Bench Press", "Chest", "Push", "Compound", 120, true, 4, 40.0, 8, 1),
        ExerciseEntity(0, "Incline Dumbbell Press", "Chest", "Push", "Compound", 90, true, 3, 15.0, 10, 2),
        ExerciseEntity(0, "Pec Deck Fly", "Chest", "Push", "Isolation", 60, true, 3, 25.0, 12, 3),
        ExerciseEntity(0, "Cable Crossover", "Chest", "Push", "Isolation", 60, false, 3, 15.0, 12, 4),
        ExerciseEntity(0, "Weighted Chest Dips", "Chest", "Push", "Compound", 90, false, 3, 0.0, 8, 5),
        // Back
        ExerciseEntity(0, "Weighted Pull-Ups", "Back", "Pull", "Compound", 120, false, 4, 0.0, 8, 6),
        ExerciseEntity(0, "Barbell Bent-Over Row", "Back", "Pull", "Compound", 120, false, 4, 40.0, 8, 7),
        ExerciseEntity(0, "Lat Pulldown", "Back", "Pull", "Hypertrophy", 90, false, 3, 35.0, 10, 8),
        ExerciseEntity(0, "Seated Cable Row", "Back", "Pull", "Compound", 90, false, 3, 35.0, 10, 9),
        // Shoulders
        ExerciseEntity(0, "Overhead Barbell Press", "Shoulders", "Push", "Compound", 120, true, 3, 30.0, 8, 10),
        ExerciseEntity(0, "Cable Lateral Raises", "Shoulders", "Push", "Isolation", 60, false, 3, 7.5, 15, 11),
        ExerciseEntity(0, "Face Pulls", "Shoulders", "Pull", "Isolation", 60, false, 3, 15.0, 15, 12),
        // Biceps
        ExerciseEntity(0, "EZ-Bar Bicep Curl", "Biceps", "Pull", "Isolation", 60, false, 3, 20.0, 10, 13),
        ExerciseEntity(0, "Incline Dumbbell Curl", "Biceps", "Pull", "Isolation", 60, false, 3, 10.0, 12, 14),
        ExerciseEntity(0, "Hammer Curl", "Biceps", "Pull", "Isolation", 60, false, 3, 12.5, 12, 15),
        // Triceps
        ExerciseEntity(0, "Rope Tricep Pushdown", "Triceps", "Push", "Isolation", 60, false, 3, 20.0, 12, 16),
        ExerciseEntity(0, "Overhead Cable Extension", "Triceps", "Push", "Isolation", 60, false, 3, 17.5, 12, 17),
        ExerciseEntity(0, "Close-Grip Bench Press", "Triceps", "Push", "Compound", 90, false, 3, 35.0, 8, 18),
        // Legs
        ExerciseEntity(0, "Back Squat", "Legs", "Legs", "Compound", 150, false, 4, 50.0, 5, 19),
        ExerciseEntity(0, "Romanian Deadlift", "Legs", "Legs", "Compound", 120, false, 3, 50.0, 6, 20),
        ExerciseEntity(0, "Leg Press", "Legs", "Legs", "Compound", 120, false, 3, 80.0, 10, 21)
    )

    suspend fun completeOnboarding(
        name: String,
        age: Int,
        heightCm: Int,
        initialWeightKg: Double,
        targetDaysPerWeek: Int,
        weightUnit: String,
        restEndHaptic: Boolean
    ) {
        val cleanName = name.trim().ifEmpty { "Athlete" }
        dao.upsertProfile(
            UserProfileEntity(
                id = 1,
                name = cleanName,
                age = age.coerceIn(12, 100),
                heightCm = heightCm.coerceIn(100, 240),
                targetDaysPerWeek = targetDaysPerWeek.coerceIn(3, 6),
                weightUnit = weightUnit,
                restEndHaptic = restEndHaptic,
                streakDays = 0,
                activePlanType = "Push",
                todayCompleted = false,
                onboardingCompleted = true
            )
        )

        val todayIdx = currentMondayBasedDayIndex()
        val letters = listOf("M", "T", "W", "T", "F", "S", "S")
        dao.insertStreakDays(
            letters.mapIndexed { idx, letter ->
                val status = if (idx == todayIdx) "TODAY_ACTIVE" else "UPCOMING"
                StreakDayEntity(idx, letter, status)
            }
        )

        val dateStr = SimpleDateFormat("MMM dd", Locale.US).format(Date())
        dao.insertWeightEntries(
            listOf(
                WeightEntryEntity(
                    id = 0,
                    weekNumber = 1,
                    weekLabel = "W1",
                    weightKg = (initialWeightKg * 10.0).roundToInt() / 10.0,
                    dateLabel = dateStr,
                    note = "Starting Weight"
                )
            )
        )
    }

    private fun currentMondayBasedDayIndex(): Int {
        val cal = Calendar.getInstance()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
    }

    suspend fun updateProfileDetails(name: String, age: Int, heightCm: Int) {
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(
            current.copy(
                name = name.trim().ifBlank { current.name },
                age = age.coerceIn(12, 100),
                heightCm = heightCm.coerceIn(100, 240)
            )
        )
    }

    suspend fun updateTargetDaysPerWeek(days: Int) {
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(current.copy(targetDaysPerWeek = days.coerceIn(3, 6)))
    }

    suspend fun updateWeightUnit(unit: String) {
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(current.copy(weightUnit = unit))
    }

    suspend fun updateRestEndHaptic(enabled: Boolean) {
        val current = dao.getProfileOnce() ?: return
        dao.upsertProfile(current.copy(restEndHaptic = enabled))
    }

    suspend fun swapWorkoutPlan() {
        val current = dao.getProfileOnce() ?: return
        val exercises = dao.getExercisesOnce()
        val selected = exercises.filter { it.isSelected }
        val pullCats = setOf("Back", "Biceps")
        val pushCats = setOf("Chest", "Shoulders", "Triceps")
        val isCurrentlyPull = when {
            selected.isNotEmpty() && selected.all { it.category in pullCats } -> true
            selected.isNotEmpty() && selected.all { it.category in pushCats } -> false
            else -> current.activePlanType == "Pull"
        }
        val nextPlan = if (isCurrentlyPull) "Push" else "Pull"
        dao.upsertProfile(current.copy(activePlanType = nextPlan))

        val updated = if (nextPlan == "Pull") {
            exercises.map {
                val shouldSelect = it.name in setOf(
                    "Weighted Pull-Ups",
                    "Barbell Bent-Over Row",
                    "Lat Pulldown",
                    "EZ-Bar Bicep Curl"
                )
                it.copy(isSelected = shouldSelect)
            }
        } else {
            exercises.map {
                val shouldSelect = it.name in setOf(
                    "Barbell Bench Press",
                    "Incline Dumbbell Press",
                    "Pec Deck Fly",
                    "Overhead Barbell Press"
                )
                it.copy(isSelected = shouldSelect)
            }
        }
        dao.insertExercises(updated)
    }

    suspend fun toggleExerciseSelection(exerciseId: Long) {
        val exercises = dao.getExercisesOnce()
        val target = exercises.find { it.id == exerciseId } ?: return
        dao.setExerciseSelected(exerciseId, !target.isSelected)
    }

    suspend fun addCustomExercise(name: String, category: String, restSeconds: Int) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val split = when (category) {
            "Back", "Biceps" -> "Pull"
            "Legs" -> "Legs"
            else -> "Push"
        }
        val existingCount = dao.getExercisesOnce().size
        dao.insertExercise(
            ExerciseEntity(
                name = cleanName,
                category = category,
                splitGroup = split,
                type = "Custom",
                restSeconds = restSeconds,
                isSelected = true,
                defaultSets = 3,
                defaultWeightKg = 20.0,
                defaultReps = 10,
                sortOrder = existingCount + 1
            )
        )
    }

    suspend fun checkAndUpdatePersonalRecord(
        exerciseName: String,
        category: String,
        weightKg: Double,
        reps: Int
    ) {
        if (weightKg <= 0.0) return
        val records = dao.getPersonalRecordsOnce()
        val existing = records.find { it.exerciseName.equals(exerciseName, ignoreCase = true) }
        val dateStr = SimpleDateFormat("MMM dd", Locale.US).format(Date())
        if (existing == null || weightKg > existing.bestWeightKg) {
            dao.upsertPersonalRecord(
                PersonalRecordEntity(
                    id = existing?.id ?: 0,
                    exerciseName = exerciseName,
                    category = category,
                    bestWeightKg = weightKg,
                    reps = reps,
                    dateLabel = "$dateStr · $reps reps",
                    isHighlighted = true,
                    isBodyweightPlus = existing?.isBodyweightPlus ?: false
                )
            )
        }
    }

    suspend fun markWorkoutCompleted() {
        val current = dao.getProfileOnce() ?: return
        val nextStreak = if (current.todayCompleted) current.streakDays else current.streakDays + 1
        dao.upsertProfile(
            current.copy(
                streakDays = nextStreak,
                todayCompleted = true
            )
        )
        dao.updateStreakDayStatus(dayIndex = currentMondayBasedDayIndex(), status = "COMPLETED")
    }

    suspend fun saveLatestWeeklyWeight(weightKg: Double) {
        val entries = dao.getWeightEntriesOnce()
        val rounded = (weightKg * 10.0).roundToInt() / 10.0
        val dateStr = SimpleDateFormat("MMM dd", Locale.US).format(Date())
        val latest = entries.maxByOrNull { it.weekNumber }
        if (latest == null) {
            dao.upsertWeightEntry(
                WeightEntryEntity(
                    id = 0,
                    weekNumber = 1,
                    weekLabel = "W1",
                    weightKg = rounded,
                    dateLabel = dateStr,
                    note = "Morning Fasted"
                )
            )
        } else if (latest.note == "Starting Weight" && entries.size == 1 && rounded != latest.weightKg) {
            dao.upsertWeightEntry(
                WeightEntryEntity(
                    id = 0,
                    weekNumber = 2,
                    weekLabel = "W2",
                    weightKg = rounded,
                    dateLabel = dateStr,
                    note = "Morning Fasted"
                )
            )
        } else {
            dao.upsertWeightEntry(
                latest.copy(
                    weightKg = rounded,
                    dateLabel = dateStr
                )
            )
        }
    }
}
