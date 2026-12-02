package eu.rafms.pondera.domain

/** Progress based on the first and most recent recorded weights. */
internal data class GoalProgress(val fraction: Float, val remainingKg: Double, val reached: Boolean)

/** Calculates BMI from kilograms and centimeters. */
internal fun bmi(weight: Double, height: Double) = weight / ((height / 100) * (height / 100))
