package com.northfield.shotdial.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class BrewMethod {
    ESPRESSO,
    POUR_OVER,
}

@Serializable
enum class RoastLevel(val label: String, val peakStartDay: Int, val peakEndDay: Int) {
    LIGHT("Light", 10, 28),
    MEDIUM_LIGHT("Medium-Light", 8, 24),
    MEDIUM("Medium", 6, 21),
    MEDIUM_DARK("Medium-Dark", 4, 16),
    DARK("Dark", 3, 14),
}

enum class TimerPhase(val isRunning: Boolean) {
    IDLE(false),
    PRE_INFUSION(true),
    RAMP(true),
    FIRST_DROP(true),
    PULL(true),
    BLOOM(true),
    POUR_PULSE_1(true),
    POUR_PULSE_2(true),
    DRAWDOWN(true),
    COMPLETE(false),
}

@Serializable
data class CoffeeBean(
    val id: String,
    val name: String,
    val roaster: String,
    val origin: String,
    val process: String,
    val roastDateEpochDays: Long,
    val altitudeMeters: Int = 1800,
    val tastingNotes: String = "",
    val roastLevel: RoastLevel = RoastLevel.MEDIUM_LIGHT,
    val recommendedMicrons: Int = 270,
    val isActive: Boolean = false,
    val isArchived: Boolean = false,
    val updatedAtMillis: Long = 0L,
)

@Serializable
data class GrinderProfile(
    val id: String,
    val name: String,
    val burrType: String,
    val minClick: Float,
    val maxClick: Float,
    val micronsPerClick: Float,
    val zeroOffsetMicrons: Int,
    val currentClick: Float,
    val isStepless: Boolean = false,
    val isActive: Boolean = false,
    val updatedAtMillis: Long = 0L,
)

@Serializable
data class ShotLog(
    val id: String,
    val beanId: String,
    val grinderId: String,
    val method: BrewMethod,
    val doseGrams: Double,
    val yieldGrams: Double,
    val brewTimeSeconds: Double,
    val preInfusionSeconds: Double = 0.0,
    val firstDropSeconds: Double = 0.0,
    val tdsPercent: Double? = null,
    val extractionYieldPercent: Double? = null,
    val brewRatio: Double,
    val compassX: Float = 0f,
    val compassY: Float = 0f,
    val grinderClick: Float,
    val grinderMicrons: Int,
    val waterTempCelsius: Int = 93,
    val rating: Int = 4,
    val notes: String = "",
    val timestampMillis: Long = 0L,
)

@Serializable
data class BagScanResult(
    val roaster: String,
    val beanName: String,
    val origin: String,
    val process: String,
    val roastDateIso: String,
    val altitudeMeters: Int,
    val tastingNotes: String,
    val roastLevel: String,
    val recommendedMicrons: Int,
    val confidenceNote: String = "",
    val isOfflineFallback: Boolean = false,
)

@Serializable
data class ShotDialBackup(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long,
    val beans: List<CoffeeBean>,
    val grinders: List<GrinderProfile>,
    val shots: List<ShotLog>,
)

enum class AppTier {
    FREE,
    PRO,
}

enum class BillingPlan(
    val productId: String,
    val fallbackPrice: String,
    val isSubscription: Boolean,
) {
    MONTHLY("shotdial_pro_monthly", "$3.99 / mo", true),
    YEARLY("shotdial_pro_yearly", "$24.99 / yr", true),
    LIFETIME("shotdial_pro_lifetime", "$49.99", false),
}

enum class BillingMessage {
    NONE,
    PLAY_UNAVAILABLE,
    PENDING_PURCHASE,
    PURCHASE_CANCELED,
    RESTORE_COMPLETED,
    NO_PURCHASES_FOUND,
    BILLING_ERROR,
}

data class EntitlementState(
    val tier: AppTier = AppTier.FREE,
    val hasPurchasedPro: Boolean = false,
    val isPreviewProEnabled: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val isBillingLive: Boolean = false,
    val isLoading: Boolean = false,
    val activePlanId: String? = null,
    val productPrices: Map<String, String> = BillingPlan.entries.associate { it.productId to it.fallbackPrice },
    val message: BillingMessage = BillingMessage.NONE,
) {
    val isProUnlocked: Boolean
        get() = tier == AppTier.PRO
}
