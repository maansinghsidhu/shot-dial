package com.northfield.shotdial.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.shotdial.data.prefs.UserPreferencesStore
import com.northfield.shotdial.domain.model.AppTier
import com.northfield.shotdial.domain.model.BillingMessage
import com.northfield.shotdial.domain.model.BillingPlan
import com.northfield.shotdial.domain.model.EntitlementState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlayBillingEntitlementRepository(
    private val context: Context,
    private val prefsStore: UserPreferencesStore,
) : EntitlementRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(EntitlementState())
    override val state: StateFlow<EntitlementState> = _state.asStateFlow()

    private val cachedProducts = mutableMapOf<String, ProductDetails>()
    private var billingClient: BillingClient? = null
    private var started = false

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchasesList(purchases.orEmpty(), fromRestore = false)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(isLoading = false, message = BillingMessage.PURCHASE_CANCELED) }
            }
            else -> {
                _state.update { it.copy(isLoading = false, message = BillingMessage.BILLING_ERROR) }
            }
        }
    }

    override fun start() {
        if (started) return
        started = true
        scope.launch {
            prefsStore.preferencesFlow.collect { prefs ->
                _state.update { current ->
                    val unlocked = prefs.cachedProPurchased || prefs.proPreviewOverride
                    current.copy(
                        tier = if (unlocked) AppTier.PRO else AppTier.FREE,
                        hasPurchasedPro = prefs.cachedProPurchased,
                        isPreviewProEnabled = prefs.proPreviewOverride,
                        activePlanId = prefs.activePlanId.ifBlank { null },
                    )
                }
            }
        }
        connectBillingClient()
    }

    private fun connectBillingClient() {
        val pendingParams = PendingPurchasesParams.newBuilder()
            .enableOneTimeProducts()
            .enablePrepaidPlans()
            .build()

        val client = BillingClient.newBuilder(context.applicationContext)
            .setListener(purchasesUpdatedListener)
            .enablePendingPurchases(pendingParams)
            .enableAutoServiceReconnection()
            .build()

        billingClient = client
        client.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    val live = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                    _state.update { it.copy(isBillingLive = live) }
                    if (live) {
                        queryCatalog()
                        queryExistingPurchases(fromRestore = false)
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _state.update { it.copy(isBillingLive = false) }
                }
            },
        )
    }

    override fun refreshPurchases() {
        val client = billingClient ?: return
        if (!client.isReady) {
            connectBillingClient()
            return
        }
        queryExistingPurchases(fromRestore = false)
    }

    override fun restorePurchases() {
        val client = billingClient
        if (client == null || !client.isReady) {
            _state.update { it.copy(message = BillingMessage.PLAY_UNAVAILABLE) }
            return
        }
        _state.update { it.copy(isLoading = true) }
        queryExistingPurchases(fromRestore = true)
    }

    override fun launchPurchase(activity: Activity, plan: BillingPlan) {
        val client = billingClient
        val details = cachedProducts[plan.productId]
        if (client == null || !client.isReady || details == null) {
            _state.update { it.copy(message = BillingMessage.PLAY_UNAVAILABLE) }
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (plan.isSubscription) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _state.update { it.copy(message = BillingMessage.BILLING_ERROR) }
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val launchResult = client.launchBillingFlow(activity, flowParams)
        if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
            _state.update { it.copy(message = BillingMessage.PLAY_UNAVAILABLE) }
        }
    }

    override suspend fun setPreviewProEnabled(enabled: Boolean) {
        _state.update { current ->
            val unlocked = current.hasPurchasedPro || enabled
            current.copy(
                tier = if (unlocked) AppTier.PRO else AppTier.FREE,
                isPreviewProEnabled = enabled,
            )
        }
        prefsStore.setProPreviewOverride(enabled)
    }

    override fun clearMessage() {
        _state.update { it.copy(message = BillingMessage.NONE) }
    }

    override fun destroy() {
        billingClient?.endConnection()
        billingClient = null
        started = false
    }

    private fun queryCatalog() {
        val client = billingClient ?: return
        val subProducts = BillingPlan.entries
            .filter { it.isSubscription }
            .map { plan ->
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(plan.productId)
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()
            }
        val inAppProducts = BillingPlan.entries
            .filter { !it.isSubscription }
            .map { plan ->
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(plan.productId)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            }

        queryProductBatch(client, subProducts)
        queryProductBatch(client, inAppProducts)
    }

    private fun queryProductBatch(
        client: BillingClient,
        products: List<QueryProductDetailsParams.Product>,
    ) {
        if (products.isEmpty()) return
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        client.queryProductDetailsAsync(params) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val updatedPrices = _state.value.productPrices.toMutableMap()
                queryResult.productDetailsList.forEach { details ->
                    cachedProducts[details.productId] = details
                    val formattedPrice = details.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                        ?: details.oneTimePurchaseOfferDetails?.formattedPrice
                    if (!formattedPrice.isNullOrBlank()) {
                        updatedPrices[details.productId] = formattedPrice
                    }
                }
                _state.update { it.copy(productPrices = updatedPrices) }
            }
        }
    }

    private fun queryExistingPurchases(fromRestore: Boolean) {
        val client = billingClient ?: return
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        client.queryPurchasesAsync(subsParams) { subsResult, subsPurchases ->
            client.queryPurchasesAsync(inAppParams) { inAppResult, inAppPurchases ->
                val subsOk = subsResult.responseCode == BillingClient.BillingResponseCode.OK
                val inAppOk = inAppResult.responseCode == BillingClient.BillingResponseCode.OK
                val allPurchases = buildList {
                    if (subsOk) addAll(subsPurchases)
                    if (inAppOk) addAll(inAppPurchases)
                }
                handlePurchasesList(
                    purchases = allPurchases,
                    fromRestore = fromRestore,
                    verifiedEmpty = subsOk && inAppOk,
                )
            }
        }
    }

    private fun handlePurchasesList(
        purchases: List<Purchase>,
        fromRestore: Boolean,
        verifiedEmpty: Boolean = true,
    ) {
        val targetIds = BillingPlan.entries.map { it.productId }.toSet()
        val matching = purchases.filter { p -> p.products.any { it in targetIds } }
        val purchased = matching.firstOrNull { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        val pending = matching.any { it.purchaseState == Purchase.PurchaseState.PENDING }

        if (purchased != null) {
            acknowledgeIfNeeded(purchased)
            val planId = purchased.products.firstOrNull { it in targetIds }
            scope.launch {
                prefsStore.setCachedPurchase(purchased = true, planId = planId)
            }
            _state.update {
                it.copy(
                    isLoading = false,
                    isPendingPurchase = false,
                    message = if (fromRestore) BillingMessage.RESTORE_COMPLETED else BillingMessage.NONE,
                )
            }
        } else {
            if (verifiedEmpty) {
                scope.launch {
                    prefsStore.setCachedPurchase(purchased = false, planId = null)
                }
            }
            val nextMsg = when {
                pending -> BillingMessage.PENDING_PURCHASE
                fromRestore && verifiedEmpty -> BillingMessage.NO_PURCHASES_FOUND
                fromRestore -> BillingMessage.PLAY_UNAVAILABLE
                else -> BillingMessage.NONE
            }
            _state.update {
                it.copy(
                    isLoading = false,
                    isPendingPurchase = pending,
                    message = nextMsg,
                )
            }
        }
    }

    private fun acknowledgeIfNeeded(purchase: Purchase) {
        val client = billingClient ?: return
        if (purchase.isAcknowledged) return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        client.acknowledgePurchase(params) { /* Acknowledged asynchronously */ }
    }
}
