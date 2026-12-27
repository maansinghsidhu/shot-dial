package com.northfield.shotdial.ui

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.shotdial.data.ai.BagLabelScannerRepository
import com.northfield.shotdial.data.billing.EntitlementRepository
import com.northfield.shotdial.data.export.PdfSopExporter
import com.northfield.shotdial.data.local.ShotDialDatabase
import com.northfield.shotdial.data.prefs.UserPreferencesStore
import com.northfield.shotdial.data.repository.ShotDialRepository
import com.northfield.shotdial.data.sync.CloudSyncRepository
import com.northfield.shotdial.domain.model.AppTier
import com.northfield.shotdial.domain.model.BillingMessage
import com.northfield.shotdial.domain.model.BillingPlan
import com.northfield.shotdial.domain.model.BrewMethod
import com.northfield.shotdial.domain.model.EntitlementState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ShotDialViewModelAndRepoTest {

    private lateinit var context: Context
    private lateinit var db: ShotDialDatabase
    private lateinit var entitlementRepo: FakeEntitlementRepository
    private lateinit var viewModelStore: ViewModelStore
    private lateinit var viewModel: ShotDialViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(Dispatchers.Unconfined)
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, ShotDialDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = UserPreferencesStore(context)
        val repo = ShotDialRepository(context, db.shotDialDao(), prefs)
        entitlementRepo = FakeEntitlementRepository()
        val scanner = BagLabelScannerRepository(context)
        val sync = CloudSyncRepository(context, prefs)
        val pdf = PdfSopExporter(context)
        viewModelStore = ViewModelStore()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ShotDialViewModel(
                    repository = repo,
                    prefsStore = prefs,
                    entitlementRepository = entitlementRepo,
                    scannerRepository = scanner,
                    cloudSyncRepository = sync,
                    pdfSopExporter = pdf,
                    nowProvider = { 1_750_000_000_000L },
                ) as T
            }
        }
        viewModel = ViewModelProvider(viewModelStore, factory)[ShotDialViewModel::class.java]
    }

    @After
    fun tearDown() {
        viewModelStore.clear()
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `seed data populates beans and grinders and logging shot transitions to compass`() = runBlocking {
        val initial = withTimeout(10_000) {
            viewModel.uiState.first { it.beans.size == 3 && it.grinders.size == 6 }
        }
        assertEquals(3, initial.beans.size)
        assertEquals(6, initial.grinders.size)

        viewModel.setBrewMethod(BrewMethod.POUR_OVER)
        val afterMethod = withTimeout(10_000) {
            viewModel.uiState.first { it.preferences.activeMethod == BrewMethod.POUR_OVER }
        }
        assertEquals(BrewMethod.POUR_OVER, afterMethod.preferences.activeMethod)

        viewModel.logCurrentShotAndOpenCompass(tdsOverride = 1.40, rating = 5, notes = "Crisp floral")
        val afterLog = withTimeout(10_000) {
            viewModel.uiState.first { it.station == HudStation.COMPASS && it.shots.size == 3 }
        }
        assertEquals(HudStation.COMPASS, afterLog.station)
        assertEquals(3, afterLog.shots.size)
        assertTrue(afterLog.compass.eyPercent > 20.0)
    }

    @Test
    fun `pro gate blocks preview bag scan until pro preview enabled`() = runBlocking {
        withTimeout(10_000) {
            viewModel.uiState.first { it.beans.isNotEmpty() }
        }

        viewModel.runPreviewBagScan()
        val paywallShown = withTimeout(10_000) {
            viewModel.uiState.first { it.showPaywallSheet }
        }
        assertTrue(paywallShown.showPaywallSheet)

        viewModel.closePaywall()
        viewModel.setPreviewProEnabled(true)
        val unlocked = withTimeout(10_000) {
            viewModel.uiState.first { it.entitlement.isProUnlocked }
        }
        assertTrue(unlocked.entitlement.isProUnlocked)

        viewModel.runPreviewBagScan()
        val scanState = withTimeout(10_000) {
            viewModel.uiState.first { it.bagScanner.lastScan != null }
        }
        val scanned = scanState.bagScanner.lastScan
        assertNotNull(scanned)
        assertTrue(scanned!!.isOfflineFallback)

        viewModel.saveScannedBagToVault(scanned)
        val afterSave = withTimeout(10_000) {
            viewModel.uiState.first { it.beans.size == 4 }
        }
        assertEquals(4, afterSave.beans.size)
    }

    @Test
    fun `pending purchase does not unlock pro prematurely`() {
        entitlementRepo.emitPending()
        assertTrue(entitlementRepo.state.value.isPendingPurchase)
        assertFalse(entitlementRepo.state.value.isProUnlocked)
    }

    private class FakeEntitlementRepository : EntitlementRepository {
        private val _state = MutableStateFlow(EntitlementState())
        override val state: StateFlow<EntitlementState> = _state

        override fun start() = Unit
        override fun refreshPurchases() = Unit
        override fun restorePurchases() = Unit
        override fun launchPurchase(activity: Activity, plan: BillingPlan) = Unit
        override fun clearMessage() {
            _state.value = _state.value.copy(message = BillingMessage.NONE)
        }
        override fun destroy() = Unit

        override suspend fun setPreviewProEnabled(enabled: Boolean) {
            _state.value = _state.value.copy(
                tier = if (enabled) AppTier.PRO else AppTier.FREE,
                isPreviewProEnabled = enabled,
            )
        }

        fun emitPending() {
            _state.value = _state.value.copy(
                tier = AppTier.FREE,
                isPendingPurchase = true,
                message = BillingMessage.PENDING_PURCHASE,
            )
        }
    }
}
