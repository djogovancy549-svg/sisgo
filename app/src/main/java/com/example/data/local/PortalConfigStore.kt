package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.PortalConnectionConfig
import com.example.security.CyberSecurityGuard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.portalDataStore: DataStore<Preferences> by preferencesDataStore(name = "sisekar_portal_prefs")

class PortalConfigStore(private val context: Context) {

    private object Keys {
        val GAS_WEB_APP_URL = stringPreferencesKey("gas_web_app_url")
        val WORKER_URL = stringPreferencesKey("worker_url")
        val PROJECT_ID = stringPreferencesKey("project_id")
        val PUBLIC_API_KEY = stringPreferencesKey("public_api_key")
        val WELCOME_IMAGE_URL = stringPreferencesKey("welcome_image_url")
        val HERO_IMAGE_URL = stringPreferencesKey("hero_image_url")
        val PREVIEW_MODE = booleanPreferencesKey("preview_mode")
        val ANDROID_VISIT_COUNT = intPreferencesKey("android_visit_count")
        val FLEXBOX_MENU_MODE = booleanPreferencesKey("flexbox_menu_mode")
    }

    val configFlow: Flow<PortalConnectionConfig> = context.portalDataStore.data.map { prefs ->
        val storedGas = prefs[Keys.GAS_WEB_APP_URL]?.trim().orEmpty()
        val resolvedGas = when {
            storedGas.isEmpty() || storedGas == PortalConnectionConfig.PREVIOUS_GAS_WEB_APP_URL ->
                PortalConnectionConfig.DEFAULT_GAS_WEB_APP_URL
            CyberSecurityGuard.isAllowedApiEndpoint(storedGas) -> storedGas
            else -> PortalConnectionConfig.DEFAULT_GAS_WEB_APP_URL
        }

        val storedWorker = prefs[Keys.WORKER_URL]?.trim().orEmpty()
        val resolvedWorker = if (storedWorker.isNotEmpty() && CyberSecurityGuard.isAllowedApiEndpoint(storedWorker)) {
            storedWorker
        } else {
            PortalConnectionConfig.DEFAULT_WORKER_URL
        }

        PortalConnectionConfig(
            gasWebAppUrl = resolvedGas,
            workerUrl = resolvedWorker,
            projectId = prefs[Keys.PROJECT_ID]?.takeIf { it.isNotBlank() }
                ?: PortalConnectionConfig.DEFAULT_PROJECT_ID,
            publicApiKey = prefs[Keys.PUBLIC_API_KEY].orEmpty(),
            welcomeImageUrl = CyberSecurityGuard.sanitizeDriveImageUrl(prefs[Keys.WELCOME_IMAGE_URL]),
            heroImageUrl = CyberSecurityGuard.sanitizeDriveImageUrl(prefs[Keys.HERO_IMAGE_URL]),
            isPreviewMode = prefs[Keys.PREVIEW_MODE] ?: false
        )
    }

    val flexBoxMenuModeFlow: Flow<Boolean> = context.portalDataStore.data.map { prefs ->
        prefs[Keys.FLEXBOX_MENU_MODE] ?: true
    }

    suspend fun setFlexBoxMenuMode(enabled: Boolean) {
        context.portalDataStore.edit { prefs ->
            prefs[Keys.FLEXBOX_MENU_MODE] = enabled
        }
    }

    suspend fun incrementAndroidVisitCount(): Int {
        var updated = 1
        context.portalDataStore.edit { prefs ->
            val current = prefs[Keys.ANDROID_VISIT_COUNT] ?: 0
            updated = (current + 1).coerceAtLeast(1)
            prefs[Keys.ANDROID_VISIT_COUNT] = updated
        }
        return updated
    }

    suspend fun getAndroidVisitCount(): Int {
        return context.portalDataStore.data.first()[Keys.ANDROID_VISIT_COUNT] ?: 0
    }

    suspend fun saveConfig(config: PortalConnectionConfig) {
        val candidateGas = config.gasWebAppUrl.trim()
        val safeGas = if (CyberSecurityGuard.isAllowedApiEndpoint(candidateGas)) {
            candidateGas
        } else {
            PortalConnectionConfig.DEFAULT_GAS_WEB_APP_URL
        }
        val candidateWorker = config.workerUrl.trim()
        val safeWorker = if (CyberSecurityGuard.isAllowedApiEndpoint(candidateWorker)) {
            candidateWorker
        } else {
            PortalConnectionConfig.DEFAULT_WORKER_URL
        }
        context.portalDataStore.edit { prefs ->
            prefs[Keys.GAS_WEB_APP_URL] = safeGas
            prefs[Keys.WORKER_URL] = safeWorker
            prefs[Keys.PROJECT_ID] = CyberSecurityGuard.sanitizeUserInput(config.projectId, 80)
                .ifEmpty { PortalConnectionConfig.DEFAULT_PROJECT_ID }
            prefs[Keys.PUBLIC_API_KEY] = config.publicApiKey.trim()
            prefs[Keys.WELCOME_IMAGE_URL] = CyberSecurityGuard.sanitizeDriveImageUrl(config.welcomeImageUrl)
            prefs[Keys.HERO_IMAGE_URL] = CyberSecurityGuard.sanitizeDriveImageUrl(config.heroImageUrl)
            prefs[Keys.PREVIEW_MODE] = config.isPreviewMode
        }
    }
}
