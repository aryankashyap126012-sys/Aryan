package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.auraDataStore: DataStore<Preferences> by preferencesDataStore(name = "aurawalls_prefs")

class WallpaperPreferencesRepository(private val context: Context) {

    private object Keys {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_wallpaper_ids")
        val ACTIVE_LIVE_ID = stringPreferencesKey("active_live_wallpaper_id")
        val MOTION_INTENSITY = floatPreferencesKey("live_motion_intensity")
    }

    val favoriteIds: Flow<Set<String>> = context.auraDataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_IDS] ?: setOf("live_tokyo_gtr_rain", "live_anime_ronin_aura")
    }

    val activeLiveWallpaperId: Flow<String> = context.auraDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_LIVE_ID] ?: WallpaperCatalog.defaultLiveWallpaperId
    }

    val motionIntensity: Flow<Float> = context.auraDataStore.data.map { prefs ->
        (prefs[Keys.MOTION_INTENSITY] ?: 1.0f).coerceIn(0.4f, 1.6f)
    }

    suspend fun toggleFavorite(id: String) {
        context.auraDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS] ?: setOf("live_tokyo_gtr_rain", "live_anime_ronin_aura")
            prefs[Keys.FAVORITE_IDS] = if (id in current) current - id else current + id
        }
    }

    suspend fun setActiveLiveWallpaper(id: String) {
        context.auraDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_LIVE_ID] = id
        }
    }

    suspend fun setMotionIntensity(intensity: Float) {
        context.auraDataStore.edit { prefs ->
            prefs[Keys.MOTION_INTENSITY] = intensity.coerceIn(0.4f, 1.6f)
        }
    }
}
