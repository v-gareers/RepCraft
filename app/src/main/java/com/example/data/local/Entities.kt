package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val age: Int,
    val heightCm: Int,
    val targetDaysPerWeek: Int,
    val weightUnit: String, // "kg" or "lbs"
    val restEndHaptic: Boolean,
    val streakDays: Int,
    val activePlanType: String, // "Push" or "Pull"
    val todayCompleted: Boolean,
    val onboardingCompleted: Boolean = true
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // Chest, Back, Shoulders, Legs, Arms
    val splitGroup: String, // Push, Pull, Legs
    val type: String, // Compound, Isolation, Hypertrophy, Custom
    val restSeconds: Int,
    val isSelected: Boolean,
    val defaultSets: Int,
    val defaultWeightKg: Double,
    val defaultReps: Int,
    val sortOrder: Int
)

@Entity(tableName = "personal_records")
data class PersonalRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseName: String,
    val category: String, // Push, Pull, Legs
    val bestWeightKg: Double,
    val reps: Int,
    val dateLabel: String,
    val isHighlighted: Boolean,
    val isBodyweightPlus: Boolean = false
)

@Entity(tableName = "weight_entries")
data class WeightEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weekNumber: Int,
    val weekLabel: String,
    val weightKg: Double,
    val dateLabel: String,
    val note: String
)

@Entity(tableName = "streak_days")
data class StreakDayEntity(
    @PrimaryKey val dayIndex: Int, // 0=M .. 6=S
    val dayLetter: String,
    val status: String // "COMPLETED", "MISSED", "TODAY_ACTIVE"
)
