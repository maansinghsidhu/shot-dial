package com.northfield.shotdial.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.northfield.shotdial.domain.model.BrewMethod
import com.northfield.shotdial.domain.model.CoffeeBean
import com.northfield.shotdial.domain.model.GrinderProfile
import com.northfield.shotdial.domain.model.RoastLevel
import com.northfield.shotdial.domain.model.ShotLog

@Entity(tableName = "coffee_beans")
data class CoffeeBeanEntity(
    @PrimaryKey val id: String,
    val name: String,
    val roaster: String,
    val origin: String,
    val process: String,
    val roastDateEpochDays: Long,
    val altitudeMeters: Int,
    val tastingNotes: String,
    val roastLevel: String,
    val recommendedMicrons: Int,
    val isActive: Boolean,
    val isArchived: Boolean,
    val updatedAtMillis: Long,
)

@Entity(tableName = "grinder_profiles")
data class GrinderProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val burrType: String,
    val minClick: Float,
    val maxClick: Float,
    val micronsPerClick: Float,
    val zeroOffsetMicrons: Int,
    val currentClick: Float,
    val isStepless: Boolean,
    val isActive: Boolean,
    val updatedAtMillis: Long,
)

@Entity(tableName = "shot_logs")
data class ShotLogEntity(
    @PrimaryKey val id: String,
    val beanId: String,
    val grinderId: String,
    val method: String,
    val doseGrams: Double,
    val yieldGrams: Double,
    val brewTimeSeconds: Double,
    val preInfusionSeconds: Double,
    val firstDropSeconds: Double,
    val tdsPercent: Double?,
    val extractionYieldPercent: Double?,
    val brewRatio: Double,
    val compassX: Float,
    val compassY: Float,
    val grinderClick: Float,
    val grinderMicrons: Int,
    val waterTempCelsius: Int,
    val rating: Int,
    val notes: String,
    val timestampMillis: Long,
)

fun CoffeeBeanEntity.toDomain(): CoffeeBean = CoffeeBean(
    id = id,
    name = name,
    roaster = roaster,
    origin = origin,
    process = process,
    roastDateEpochDays = roastDateEpochDays,
    altitudeMeters = altitudeMeters,
    tastingNotes = tastingNotes,
    roastLevel = RoastLevel.entries.firstOrNull { it.name == roastLevel } ?: RoastLevel.MEDIUM_LIGHT,
    recommendedMicrons = recommendedMicrons,
    isActive = isActive,
    isArchived = isArchived,
    updatedAtMillis = updatedAtMillis,
)

fun CoffeeBean.toEntity(): CoffeeBeanEntity = CoffeeBeanEntity(
    id = id,
    name = name,
    roaster = roaster,
    origin = origin,
    process = process,
    roastDateEpochDays = roastDateEpochDays,
    altitudeMeters = altitudeMeters,
    tastingNotes = tastingNotes,
    roastLevel = roastLevel.name,
    recommendedMicrons = recommendedMicrons,
    isActive = isActive,
    isArchived = isArchived,
    updatedAtMillis = updatedAtMillis,
)

fun GrinderProfileEntity.toDomain(): GrinderProfile = GrinderProfile(
    id = id,
    name = name,
    burrType = burrType,
    minClick = minClick,
    maxClick = maxClick,
    micronsPerClick = micronsPerClick,
    zeroOffsetMicrons = zeroOffsetMicrons,
    currentClick = currentClick,
    isStepless = isStepless,
    isActive = isActive,
    updatedAtMillis = updatedAtMillis,
)

fun GrinderProfile.toEntity(): GrinderProfileEntity = GrinderProfileEntity(
    id = id,
    name = name,
    burrType = burrType,
    minClick = minClick,
    maxClick = maxClick,
    micronsPerClick = micronsPerClick,
    zeroOffsetMicrons = zeroOffsetMicrons,
    currentClick = currentClick,
    isStepless = isStepless,
    isActive = isActive,
    updatedAtMillis = updatedAtMillis,
)

fun ShotLogEntity.toDomain(): ShotLog = ShotLog(
    id = id,
    beanId = beanId,
    grinderId = grinderId,
    method = BrewMethod.entries.firstOrNull { it.name == method } ?: BrewMethod.ESPRESSO,
    doseGrams = doseGrams,
    yieldGrams = yieldGrams,
    brewTimeSeconds = brewTimeSeconds,
    preInfusionSeconds = preInfusionSeconds,
    firstDropSeconds = firstDropSeconds,
    tdsPercent = tdsPercent,
    extractionYieldPercent = extractionYieldPercent,
    brewRatio = brewRatio,
    compassX = compassX,
    compassY = compassY,
    grinderClick = grinderClick,
    grinderMicrons = grinderMicrons,
    waterTempCelsius = waterTempCelsius,
    rating = rating,
    notes = notes,
    timestampMillis = timestampMillis,
)

fun ShotLog.toEntity(): ShotLogEntity = ShotLogEntity(
    id = id,
    beanId = beanId,
    grinderId = grinderId,
    method = method.name,
    doseGrams = doseGrams,
    yieldGrams = yieldGrams,
    brewTimeSeconds = brewTimeSeconds,
    preInfusionSeconds = preInfusionSeconds,
    firstDropSeconds = firstDropSeconds,
    tdsPercent = tdsPercent,
    extractionYieldPercent = extractionYieldPercent,
    brewRatio = brewRatio,
    compassX = compassX,
    compassY = compassY,
    grinderClick = grinderClick,
    grinderMicrons = grinderMicrons,
    waterTempCelsius = waterTempCelsius,
    rating = rating,
    notes = notes,
    timestampMillis = timestampMillis,
)
