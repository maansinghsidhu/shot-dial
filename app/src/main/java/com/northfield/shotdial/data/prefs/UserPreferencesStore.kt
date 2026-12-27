package com.northfield.shotdial.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.northfield.shotdial.domain.model.BrewMethod
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val useDynamicColor: Boolean = false,
    val autoHapticsEnabled: Boolean = true,
    val activeMethod: BrewMethod = BrewMethod.ESPRESSO,
    val proPreviewOverride: Boolean = false,
    val cachedProPurchased: Boolean = false,
    val activePlanId: String = "",
    val lastSyncMillis: Long = 0L,
)

data class WidgetSnapshot(
    val beanName: String = "Ethiopia Guji Natural",
    val roaster: String = "Darkroom Roasters",
    val daysOffRoast: Int = 12,
    val grinderName: String = "1Zpresso J-Ultra",
    val clickValue: Float = 24f,
    val microns: Int = 272,
)

class UserPreferencesStore(context: Context) {

    private val dataStore: DataStore<Preferences> = getSharedStore(context)

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val AUTO_HAPTICS = booleanPreferencesKey("auto_haptics")
        val ACTIVE_METHOD = stringPreferencesKey("active_method")
        val PRO_PREVIEW = booleanPreferencesKey("pro_preview_override")
        val CACHED_PRO = booleanPreferencesKey("cached_pro_purchased")
        val ACTIVE_PLAN_ID = stringPreferencesKey("active_plan_id")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")

        val WIDGET_BEAN_NAME = stringPreferencesKey("widget_bean_name")
        val WIDGET_ROASTER = stringPreferencesKey("widget_roaster")
        val WIDGET_DAYS_OFF_ROAST = intPreferencesKey("widget_days_off_roast")
        val WIDGET_GRINDER_NAME = stringPreferencesKey("widget_grinder_name")
        val WIDGET_CLICK_VALUE = floatPreferencesKey("widget_click_value")
        val WIDGET_MICRONS = intPreferencesKey("widget_microns")
    }

    val preferencesFlow: Flow<UserPreferences> = dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = ThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] } ?: ThemeMode.DARK,
            useDynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            autoHapticsEnabled = prefs[Keys.AUTO_HAPTICS] ?: true,
            activeMethod = BrewMethod.entries.firstOrNull { it.name == prefs[Keys.ACTIVE_METHOD] } ?: BrewMethod.ESPRESSO,
            proPreviewOverride = prefs[Keys.PRO_PREVIEW] ?: false,
            cachedProPurchased = prefs[Keys.CACHED_PRO] ?: false,
            activePlanId = prefs[Keys.ACTIVE_PLAN_ID].orEmpty(),
            lastSyncMillis = prefs[Keys.LAST_SYNC_MILLIS] ?: 0L,
        )
    }

    suspend fun getPreferences(): UserPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun getWidgetSnapshot(): WidgetSnapshot = withContext(Dispatchers.IO) {
        val prefs = dataStore.data.first()
        WidgetSnapshot(
            beanName = prefs[Keys.WIDGET_BEAN_NAME] ?: "Ethiopia Guji Natural",
            roaster = prefs[Keys.WIDGET_ROASTER] ?: "Darkroom Roasters",
            daysOffRoast = prefs[Keys.WIDGET_DAYS_OFF_ROAST] ?: 12,
            grinderName = prefs[Keys.WIDGET_GRINDER_NAME] ?: "1Zpresso J-Ultra",
            clickValue = prefs[Keys.WIDGET_CLICK_VALUE] ?: 24f,
            microns = prefs[Keys.WIDGET_MICRONS] ?: 272,
        )
    }

    suspend fun updateWidgetSnapshot(snapshot: WidgetSnapshot) {
        withContext(Dispatchers.IO) {
            dataStore.edit { prefs ->
                prefs[Keys.WIDGET_BEAN_NAME] = snapshot.beanName
                prefs[Keys.WIDGET_ROASTER] = snapshot.roaster
                prefs[Keys.WIDGET_DAYS_OFF_ROAST] = snapshot.daysOffRoast
                prefs[Keys.WIDGET_GRINDER_NAME] = snapshot.grinderName
                prefs[Keys.WIDGET_CLICK_VALUE] = snapshot.clickValue
                prefs[Keys.WIDGET_MICRONS] = snapshot.microns
            }
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.THEME_MODE] = mode.name }
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setAutoHaptics(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.AUTO_HAPTICS] = enabled }
        }
    }

    suspend fun setActiveMethod(method: BrewMethod) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.ACTIVE_METHOD] = method.name }
        }
    }

    suspend fun setProPreviewOverride(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setCachedPurchase(purchased: Boolean, planId: String?) {
        withContext(Dispatchers.IO) {
            dataStore.edit { prefs ->
                prefs[Keys.CACHED_PRO] = purchased
                prefs[Keys.ACTIVE_PLAN_ID] = planId.orEmpty()
            }
        }
    }

    suspend fun setLastSyncMillis(timestampMillis: Long) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.LAST_SYNC_MILLIS] = timestampMillis }
        }
    }

    companion object {
        private val stores = ConcurrentHashMap<String, DataStore<Preferences>>()

        private fun getSharedStore(context: Context): DataStore<Preferences> {
            val file = context.applicationContext.preferencesDataStoreFile("shotdial_prefs")
            return stores.getOrPut(file.absolutePath) {
                PreferenceDataStoreFactory.create(produceFile = { file })
            }
        }
    }
}
