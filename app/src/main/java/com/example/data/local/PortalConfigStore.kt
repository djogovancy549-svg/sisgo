package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.PortalConnectionConfig
import kotlinx.coroutines.flow.Flow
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
    }

    val configFlow: Flow<PortalConnectionConfig> = context.portalDataStore.data.map { prefs ->
        PortalConnectionConfig(
            gasWebAppUrl = prefs[Keys.GAS_WEB_APP_URL]?.takeIf { it.isNotBlank() }
                ?: PortalConnectionConfig.DEFAULT_GAS_WEB_APP_URL,
            workerUrl = prefs[Keys.WORKER_URL]?.takeIf { it.isNotBlank() }
                ?: PortalConnectionConfig.DEFAULT_WORKER_URL,
            projectId = prefs[Keys.PROJECT_ID]?.takeIf { it.isNotBlank() }
                ?: PortalConnectionConfig.DEFAULT_PROJECT_ID,
            publicApiKey = prefs[Keys.PUBLIC_API_KEY].orEmpty(),
            welcomeImageUrl = prefs[Keys.WELCOME_IMAGE_URL].orEmpty(),
            heroImageUrl = prefs[Keys.HERO_IMAGE_URL].orEmpty(),
            isPreviewMode = prefs[Keys.PREVIEW_MODE] ?: false
        )
    }

    suspend fun saveConfig(config: PortalConnectionConfig) {
        context.portalDataStore.edit { prefs ->
            prefs[Keys.GAS_WEB_APP_URL] = config.gasWebAppUrl.trim()
                .ifEmpty { PortalConnectionConfig.DEFAULT_GAS_WEB_APP_URL }
            prefs[Keys.WORKER_URL] = config.workerUrl.trim()
                .ifEmpty { PortalConnectionConfig.DEFAULT_WORKER_URL }
            prefs[Keys.PROJECT_ID] = config.projectId.trim()
                .ifEmpty { PortalConnectionConfig.DEFAULT_PROJECT_ID }
            prefs[Keys.PUBLIC_API_KEY] = config.publicApiKey.trim()
            prefs[Keys.WELCOME_IMAGE_URL] = config.welcomeImageUrl.trim()
            prefs[Keys.HERO_IMAGE_URL] = config.heroImageUrl.trim()
            prefs[Keys.PREVIEW_MODE] = config.isPreviewMode
        }
    }
}
