package com.northfield.shotdial.data.billing

import android.app.Activity
import com.northfield.shotdial.domain.model.BillingPlan
import com.northfield.shotdial.domain.model.EntitlementState
import kotlinx.coroutines.flow.StateFlow

interface EntitlementRepository {
    val state: StateFlow<EntitlementState>

    fun start()
    fun refreshPurchases()
    fun restorePurchases()
    fun launchPurchase(activity: Activity, plan: BillingPlan)
    suspend fun setPreviewProEnabled(enabled: Boolean)
    fun clearMessage()
    fun destroy()
}
