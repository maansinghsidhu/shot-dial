package com.northfield.shotdial

import android.app.Application
import com.northfield.shotdial.data.ai.BagLabelScannerRepository
import com.northfield.shotdial.data.billing.EntitlementRepository
import com.northfield.shotdial.data.billing.PlayBillingEntitlementRepository
import com.northfield.shotdial.data.export.PdfSopExporter
import com.northfield.shotdial.data.local.ShotDialDatabase
import com.northfield.shotdial.data.prefs.UserPreferencesStore
import com.northfield.shotdial.data.repository.ShotDialRepository
import com.northfield.shotdial.data.sync.CloudSyncRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ShotDialApp : Application() {

    val preferencesStore: UserPreferencesStore by lazy {
        UserPreferencesStore(this)
    }

    val database: ShotDialDatabase by lazy {
        ShotDialDatabase.getInstance(this)
    }

    val repository: ShotDialRepository by lazy {
        ShotDialRepository(
            context = this,
            dao = database.shotDialDao(),
            prefsStore = preferencesStore,
        )
    }

    val entitlementRepository: EntitlementRepository by lazy {
        PlayBillingEntitlementRepository(
            context = this,
            prefsStore = preferencesStore,
        )
    }

    val scannerRepository: BagLabelScannerRepository by lazy {
        BagLabelScannerRepository(this)
    }

    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(
            context = this,
            prefsStore = preferencesStore,
        )
    }

    val pdfSopExporter: PdfSopExporter by lazy {
        PdfSopExporter(this)
    }

    override fun onCreate() {
        super.onCreate()
        entitlementRepository.start()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            cloudSyncRepository.refreshAuthState()
        }
    }
}
