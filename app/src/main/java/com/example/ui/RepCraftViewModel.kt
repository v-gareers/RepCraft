package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.RepCraftDatabase
import com.example.data.repository.RepCraftRepository
import com.example.data.repository.WeightUnitHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class RepCraftViewModel(application: Application) : AndroidViewModel(application) {

    private val database = RepCraftDatabase.getInstance(application)
    private val repository = RepCraftRepository(database.repCraftDao())

    private val isSeedReady = MutableStateFlow(false)

    val dataState: StateFlow<RepCraftDataState> = combine(
        isSeedReady,
        repository.profileFlow,
        repository.streakDaysFlow,
        repository.exercisesFlow,
        repository.personalRecordsFlow,
        repository.weightEntriesFlow
    ) { values ->
        val ready = values[0] as Boolean
        @Suppress("UNCHECKED_CAST")
        val profile = values[1] as com.example.data.local.UserProfileEntity?
        @Suppress("UNCHECKED_CAST")
        val streakDays = values[2] as List<com.example.data.local.StreakDayEntity>
        @Suppress("UNCHECKED_CAST")
        val exercises = values[3] as List<com.example.data.local.ExerciseEntity>
        @Suppress("UNCHECKED_CAST")
        val prs = values[4] as List<com.example.data.local.PersonalRecordEntity>
        @Suppress("UNCHECKED_CAST")
        val weights = values[5] as List<com.example.data.local.WeightEntryEntity>

        if (!ready) {
            RepCraftDataState(isLoading = true)
        } else if (profile == null || !profile.onboardingCompleted) {
            RepCraftDataState(
                isLoading = false,
                needsOnboarding = true,
                exercises = exercises
            )
        } else {
            RepCraftDataState(
                isLoading = false,
                needsOnboarding = false,
                profile = profile,
                streakDays = streakDays,
                exercises = exercises,
                personalRecords = prs,
                weightEntries = weights
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RepCraftDataState(isLoading = true)
    )

    private val _activeWorkout = MutableStateFlow<ActiveWorkoutSessionState?>(null)
    val activeWorkout: StateFlow<ActiveWorkoutSessionState?> = _activeWorkout.asStateFlow()

    private val _restCompletedHapticEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val restCompletedHapticEvent: SharedFlow<Unit> = _restCompletedHapticEvent.asSharedFlow()

    private val _restCompletedSoundEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val restCompletedSoundEvent: SharedFlow<Unit> = _restCompletedSoundEvent.asSharedFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isSeedReady.value = true
        }
    }

    fun completeOnboarding(
        name: String,
        age: Int,
        heightCm: Int,
        initialWeightKg: Double,
        targetDaysPerWeek: Int,
        weightUnit: String,
        restEndHaptic: Boolean
    ) {
        viewModelScope.launch {
            repository.completeOnboarding(
                name = name,
                age = age,
                heightCm = heightCm,
                initialWeightKg = initialWeightKg,
                targetDaysPerWeek = targetDaysPerWeek,
                weightUnit = weightUnit,
                restEndHaptic = restEndHaptic
            )
        }
    }

    fun swapWorkoutPlan() {
        viewModelScope.launch {
            repository.swapWorkoutPlan()
        }
    }

    fun updateTargetDaysPerWeek(days: Int) {
        viewModelScope.launch {
            repository.updateTargetDaysPerWeek(days)
        }
    }

    fun updateWeightUnit(unit: String) {
        viewModelScope.launch {
            repository.updateWeightUnit(unit)
        }
    }

    fun updateRestEndHaptic(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateRestEndHaptic(enabled)
        }
    }

    fun updateProfileDetails(name: String, age: Int, heightCm: Int) {
        viewModelScope.launch {
            repository.updateProfileDetails(name, age, heightCm)
        }
    }

    fun toggleExerciseSelection(exerciseId: Long) {
        viewModelScope.launch {
            repository.toggleExerciseSelection(exerciseId)
        }
    }

    fun addCustomExercise(name: String, category: String, restSeconds: Int) {
        viewModelScope.launch {
            repository.addCustomExercise(name, category, restSeconds)
        }
    }

    fun saveWeeklyWeight(weightKg: Double) {
        viewModelScope.launch {
            repository.saveLatestWeeklyWeight(weightKg)
        }
    }

    fun startWorkoutSession() {
        timerJob?.cancel()
        val state = dataState.value
        val selected = state.selectedExercises.ifEmpty {
            state.exercises.take(4)
        }
        val prMap = state.personalRecords.associateBy { it.exerciseName.lowercase() }

        val sessionExercises = selected.map { ex ->
            val prKg = prMap[ex.name.lowercase()]?.bestWeightKg ?: 0.0
            val sets = (1..ex.defaultSets).map { setNum ->
                ActiveSetState(
                    setNumber = setNum,
                    weightKg = ex.defaultWeightKg,
                    reps = ex.defaultReps,
                    isCompleted = false
                )
            }
            ActiveExerciseSession(
                exerciseId = ex.id,
                name = ex.name,
                category = ex.category,
                splitGroup = ex.splitGroup,
                restSeconds = ex.restSeconds,
                personalRecordKg = prKg,
                sets = sets
            )
        }

        val firstEx = sessionExercises.firstOrNull()
        val firstSet = firstEx?.sets?.firstOrNull()
        _activeWorkout.value = ActiveWorkoutSessionState(
            workoutFullTitle = state.workoutTitle,
            workoutShortTitle = state.workoutShortTitle,
            exercises = sessionExercises,
            currentExerciseIndex = 0,
            currentSetIndex = 0,
            inputWeightKg = firstSet?.weightKg ?: 40.0,
            inputReps = firstSet?.reps ?: 8,
            isResting = false,
            restRemainingSeconds = 0,
            restTargetSeconds = firstEx?.restSeconds ?: 90
        )
    }

    fun selectSet(setIndex: Int) {
        _activeWorkout.update { session ->
            if (session == null) return@update null
            val ex = session.currentExercise ?: return@update session
            val targetSet = ex.sets.getOrNull(setIndex) ?: return@update session
            session.copy(
                currentSetIndex = setIndex,
                inputWeightKg = targetSet.weightKg,
                inputReps = targetSet.reps
            )
        }
    }

    fun adjustActiveWeight(stepDisplay: Double) {
        val unit = dataState.value.profile.weightUnit
        _activeWorkout.update { session ->
            if (session == null) return@update null
            val nextKg = WeightUnitHelper.stepWeightKg(session.inputWeightKg, stepDisplay, unit)
            val roundedKg = (nextKg * 10.0).roundToInt() / 10.0
            session.copy(inputWeightKg = roundedKg)
        }
    }

    fun adjustActiveReps(delta: Int) {
        _activeWorkout.update { session ->
            if (session == null) return@update null
            session.copy(inputReps = (session.inputReps + delta).coerceIn(1, 50))
        }
    }

    fun logCurrentSet() {
        val session = _activeWorkout.value ?: return
        val exIdx = session.currentExerciseIndex
        val setIdx = session.currentSetIndex
        val currentEx = session.exercises.getOrNull(exIdx) ?: return

        val updatedExercises = session.exercises.mapIndexed { idx, ex ->
            if (idx != exIdx) ex
            else {
                val updatedSets = ex.sets.mapIndexed { sIdx, s ->
                    if (sIdx == setIdx) {
                        s.copy(
                            weightKg = session.inputWeightKg,
                            reps = session.inputReps,
                            isCompleted = true
                        )
                    } else s
                }
                val newPr = maxOf(ex.personalRecordKg, session.inputWeightKg)
                ex.copy(sets = updatedSets, personalRecordKg = newPr)
            }
        }

        viewModelScope.launch {
            repository.checkAndUpdatePersonalRecord(
                exerciseName = currentEx.name,
                category = currentEx.category,
                weightKg = session.inputWeightKg,
                reps = session.inputReps
            )
        }

        val curExUpdated = updatedExercises[exIdx]
        val nextSetInSameEx = curExUpdated.sets.indexOfFirst { !it.isCompleted }

        if (nextSetInSameEx != -1) {
            val nextSet = curExUpdated.sets[nextSetInSameEx]
            _activeWorkout.value = session.copy(
                exercises = updatedExercises,
                currentSetIndex = nextSetInSameEx,
                inputWeightKg = nextSet.weightKg,
                inputReps = nextSet.reps,
                isResting = true,
                restRemainingSeconds = currentEx.restSeconds,
                restTargetSeconds = currentEx.restSeconds,
                lastCompletedExerciseName = currentEx.name,
                lastCompletedSetNumber = setIdx + 1,
                nextSetLabel = "Start Set ${nextSet.setNumber}"
            )
            startRestTicker()
            return
        }

        val nextExIdx = updatedExercises.indexOfFirst { ex -> ex.sets.any { !it.isCompleted } }
        if (nextExIdx != -1) {
            val nextEx = updatedExercises[nextExIdx]
            val firstIncomplete = nextEx.sets.indexOfFirst { !it.isCompleted }.coerceAtLeast(0)
            val nextSet = nextEx.sets[firstIncomplete]
            _activeWorkout.value = session.copy(
                exercises = updatedExercises,
                currentExerciseIndex = nextExIdx,
                currentSetIndex = firstIncomplete,
                inputWeightKg = nextSet.weightKg,
                inputReps = nextSet.reps,
                isResting = true,
                restRemainingSeconds = currentEx.restSeconds,
                restTargetSeconds = currentEx.restSeconds,
                lastCompletedExerciseName = currentEx.name,
                lastCompletedSetNumber = setIdx + 1,
                nextSetLabel = "Start ${nextEx.name}"
            )
            startRestTicker()
        } else {
            timerJob?.cancel()
            _activeWorkout.value = session.copy(
                exercises = updatedExercises,
                isResting = false,
                isWorkoutFinished = true
            )
            viewModelScope.launch {
                repository.markWorkoutCompleted()
            }
        }
    }

    private fun startRestTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _activeWorkout.value ?: break
                if (!current.isResting) break
                val next = current.restRemainingSeconds - 1
                if (next <= 0) {
                    _activeWorkout.update {
                        it?.copy(
                            restRemainingSeconds = 0,
                            isResting = false,
                            isRestTimeUp = true
                        )
                    }
                    _restCompletedSoundEvent.tryEmit(Unit)
                    if (dataState.value.profile.restEndHaptic) {
                        _restCompletedHapticEvent.tryEmit(Unit)
                    }
                    break
                } else {
                    _activeWorkout.update {
                        it?.copy(restRemainingSeconds = next)
                    }
                }
            }
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        var reachedZero = false
        _activeWorkout.update { session ->
            if (session == null) return@update null
            val next = (session.restRemainingSeconds + deltaSeconds).coerceAtLeast(0)
            if (next == 0) {
                timerJob?.cancel()
                reachedZero = true
                session.copy(restRemainingSeconds = 0, isResting = false, isRestTimeUp = true)
            } else {
                session.copy(
                    restRemainingSeconds = next,
                    restTargetSeconds = maxOf(session.restTargetSeconds, next)
                )
            }
        }
        if (reachedZero) {
            _restCompletedSoundEvent.tryEmit(Unit)
            if (dataState.value.profile.restEndHaptic) {
                _restCompletedHapticEvent.tryEmit(Unit)
            }
        }
    }

    fun skipRestTimer() {
        timerJob?.cancel()
        _activeWorkout.update { session ->
            session?.copy(restRemainingSeconds = 0, isResting = false, isRestTimeUp = false)
        }
    }

    fun dismissRestTimeUp() {
        _activeWorkout.update { session ->
            session?.copy(isRestTimeUp = false)
        }
    }

    fun clearActiveSession() {
        timerJob?.cancel()
        _activeWorkout.value = null
    }
}
