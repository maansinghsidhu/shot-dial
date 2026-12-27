package com.northfield.shotdial.data.repository

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.northfield.shotdial.data.local.ShotDialDao
import com.northfield.shotdial.data.local.toDomain
import com.northfield.shotdial.data.local.toEntity
import com.northfield.shotdial.data.prefs.UserPreferencesStore
import com.northfield.shotdial.data.prefs.WidgetSnapshot
import com.northfield.shotdial.domain.engine.GrinderEngine
import com.northfield.shotdial.domain.model.BrewMethod
import com.northfield.shotdial.domain.model.CoffeeBean
import com.northfield.shotdial.domain.model.GrinderProfile
import com.northfield.shotdial.domain.model.RoastLevel
import com.northfield.shotdial.domain.model.ShotDialBackup
import com.northfield.shotdial.domain.model.ShotLog
import com.northfield.shotdial.widget.ActiveBeanGlanceWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate

class ShotDialRepository(
    private val context: Context,
    private val dao: ShotDialDao,
    private val prefsStore: UserPreferencesStore,
) {

    val beansFlow: Flow<List<CoffeeBean>> = dao.observeBeans().map { list -> list.map { it.toDomain() } }
    val grindersFlow: Flow<List<GrinderProfile>> = dao.observeGrinders().map { list -> list.map { it.toDomain() } }
    val shotsFlow: Flow<List<ShotLog>> = dao.observeShots().map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val todayEpoch = LocalDate.now().toEpochDay()
        if (dao.countGrinders() == 0) {
            dao.upsertGrinders(GrinderEngine.defaultCatalog(now).map { it.toEntity() })
        }
        if (dao.countBeans() == 0) {
            val starterBeans = listOf(
                CoffeeBean(
                    id = "bean_guji_natural",
                    name = "Ethiopia Guji Hambela",
                    roaster = "Darkroom Roasters",
                    origin = "Guji, Ethiopia",
                    process = "Natural",
                    roastDateEpochDays = todayEpoch - 12L,
                    altitudeMeters = 2100,
                    tastingNotes = "Blueberry compote, bergamot, cocoa nib",
                    roastLevel = RoastLevel.MEDIUM_LIGHT,
                    recommendedMicrons = 272,
                    isActive = true,
                    updatedAtMillis = now,
                ),
                CoffeeBean(
                    id = "bean_huila_washed",
                    name = "Colombia Huila Caturra",
                    roaster = "Copper Alembic",
                    origin = "Huila, Colombia",
                    process = "Washed",
                    roastDateEpochDays = todayEpoch - 7L,
                    altitudeMeters = 1850,
                    tastingNotes = "Caramel apple, toasted almond, citrus",
                    roastLevel = RoastLevel.MEDIUM,
                    recommendedMicrons = 264,
                    isActive = false,
                    updatedAtMillis = now - 1000L,
                ),
                CoffeeBean(
                    id = "bean_nyeri_aa",
                    name = "Kenya Nyeri AA",
                    roaster = "Northfield Micro-Lot",
                    origin = "Nyeri, Kenya",
                    process = "Double Washed",
                    roastDateEpochDays = todayEpoch - 16L,
                    altitudeMeters = 1900,
                    tastingNotes = "Blackcurrant, ruby grapefruit, brown sugar",
                    roastLevel = RoastLevel.LIGHT,
                    recommendedMicrons = 620,
                    isActive = false,
                    updatedAtMillis = now - 2000L,
                ),
            )
            dao.upsertBeans(starterBeans.map { it.toEntity() })

            val starterShots = listOf(
                ShotLog(
                    id = "shot_seed_1",
                    beanId = "bean_guji_natural",
                    grinderId = "grinder_1zpresso_j_ultra",
                    method = BrewMethod.ESPRESSO,
                    doseGrams = 18.0,
                    yieldGrams = 38.0,
                    brewTimeSeconds = 29.4,
                    preInfusionSeconds = 6.0,
                    firstDropSeconds = 7.8,
                    tdsPercent = 9.4,
                    extractionYieldPercent = 19.84,
                    brewRatio = 2.11,
                    compassX = -0.05f,
                    compassY = -0.04f,
                    grinderClick = 24f,
                    grinderMicrons = 272,
                    waterTempCelsius = 93,
                    rating = 5,
                    notes = "Syrupy berry sweetness, clean dark chocolate finish.",
                    timestampMillis = now - 3_600_000L,
                ),
                ShotLog(
                    id = "shot_seed_2",
                    beanId = "bean_guji_natural",
                    grinderId = "grinder_1zpresso_j_ultra",
                    method = BrewMethod.ESPRESSO,
                    doseGrams = 18.0,
                    yieldGrams = 34.0,
                    brewTimeSeconds = 25.0,
                    preInfusionSeconds = 5.0,
                    firstDropSeconds = 6.2,
                    tdsPercent = 9.6,
                    extractionYieldPercent = 18.13,
                    brewRatio = 1.89,
                    compassX = -0.53f,
                    compassY = 0.04f,
                    grinderClick = 26f,
                    grinderMicrons = 288,
                    waterTempCelsius = 93,
                    rating = 3,
                    notes = "Slightly fast pull, bright sour edge.",
                    timestampMillis = now - 7_200_000L,
                ),
            )
            dao.upsertShots(starterShots.map { it.toEntity() })
        }
        syncWidgetFromDb()
    }

    suspend fun saveBean(bean: CoffeeBean) = withContext(Dispatchers.IO) {
        dao.upsertBean(bean.toEntity())
        if (bean.isActive) {
            dao.setActiveBean(bean.id)
        }
        syncWidgetFromDb()
    }

    suspend fun selectActiveBean(beanId: String) = withContext(Dispatchers.IO) {
        dao.setActiveBean(beanId)
        syncWidgetFromDb()
    }

    suspend fun deleteBean(beanId: String) = withContext(Dispatchers.IO) {
        dao.deleteBean(beanId)
        val remaining = dao.getAllBeans()
        if (remaining.isNotEmpty() && remaining.none { it.isActive }) {
            dao.setActiveBean(remaining.first().id)
        }
        syncWidgetFromDb()
    }

    suspend fun selectActiveGrinder(grinderId: String) = withContext(Dispatchers.IO) {
        dao.setActiveGrinder(grinderId)
        syncWidgetFromDb()
    }

    suspend fun updateGrinderClick(grinderId: String, click: Float) = withContext(Dispatchers.IO) {
        dao.updateGrinderClick(grinderId, click, System.currentTimeMillis())
        syncWidgetFromDb()
    }

    suspend fun saveGrinder(grinder: GrinderProfile) = withContext(Dispatchers.IO) {
        dao.upsertGrinder(grinder.toEntity())
        if (grinder.isActive) {
            dao.setActiveGrinder(grinder.id)
        }
        syncWidgetFromDb()
    }

    suspend fun saveShot(shot: ShotLog) = withContext(Dispatchers.IO) {
        dao.upsertShot(shot.toEntity())
    }

    suspend fun deleteShot(shotId: String) = withContext(Dispatchers.IO) {
        dao.deleteShot(shotId)
    }

    suspend fun importBackup(backup: ShotDialBackup) = withContext(Dispatchers.IO) {
        dao.replaceBackupData(
            beans = backup.beans.map { it.toEntity() },
            grinders = backup.grinders.map { it.toEntity() },
            shots = backup.shots.map { it.toEntity() },
        )
        syncWidgetFromDb()
    }

    private suspend fun syncWidgetFromDb() {
        val beans = dao.getAllBeans().map { it.toDomain() }
        val grinders = dao.getAllGrinders().map { it.toDomain() }
        val activeBean = beans.firstOrNull { it.isActive } ?: beans.firstOrNull()
        val activeGrinder = grinders.firstOrNull { it.isActive } ?: grinders.firstOrNull()
        if (activeBean != null && activeGrinder != null) {
            val todayEpoch = LocalDate.now().toEpochDay()
            val age = (todayEpoch - activeBean.roastDateEpochDays).toInt().coerceAtLeast(0)
            val microns = GrinderEngine.clicksToMicrons(activeGrinder, activeGrinder.currentClick)
            prefsStore.updateWidgetSnapshot(
                WidgetSnapshot(
                    beanName = activeBean.name,
                    roaster = activeBean.roaster,
                    daysOffRoast = age,
                    grinderName = activeGrinder.name,
                    clickValue = activeGrinder.currentClick,
                    microns = microns,
                ),
            )
            runCatching {
                ActiveBeanGlanceWidget().updateAll(context)
            }
        }
    }
}
