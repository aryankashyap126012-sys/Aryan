package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.WallpaperCatalog
import com.example.data.WallpaperPreferencesRepository
import com.example.model.WallpaperCategory
import com.example.model.WallpaperItem
import com.example.wallpaper.WallpaperApplier
import com.example.wallpaper.WallpaperTarget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    EXPLORE,
    LIVE,
    SAVED
}

data class WallpaperUiState(
    val selectedTab: MainTab = MainTab.EXPLORE,
    val selectedCategory: WallpaperCategory = WallpaperCategory.ALL,
    val liveOnlyFilter: Boolean = false,
    val searchQuery: String = "",
    val allWallpapers: List<WallpaperItem> = WallpaperCatalog.allWallpapers,
    val filteredWallpapers: List<WallpaperItem> = WallpaperCatalog.allWallpapers,
    val liveWallpapers: List<WallpaperItem> = WallpaperCatalog.allWallpapers.filter { it.isLive },
    val favoriteWallpapers: List<WallpaperItem> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val activeLiveWallpaperId: String = WallpaperCatalog.defaultLiveWallpaperId,
    val motionIntensity: Float = 1.0f,
    val isApplying: Boolean = false,
    val statusMessage: String? = null
)

class WallpaperViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WallpaperPreferencesRepository(application.applicationContext)

    private val selectedTab = MutableStateFlow(MainTab.EXPLORE)
    private val selectedCategory = MutableStateFlow(WallpaperCategory.ALL)
    private val liveOnlyFilter = MutableStateFlow(false)
    private val searchQuery = MutableStateFlow("")
    private val isApplying = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)

    private data class FilterParams(
        val tab: MainTab,
        val category: WallpaperCategory,
        val liveOnly: Boolean,
        val query: String
    )

    private val filterParamsFlow = combine(
        selectedTab,
        selectedCategory,
        liveOnlyFilter,
        searchQuery
    ) { tab, category, liveOnly, query ->
        FilterParams(tab, category, liveOnly, query)
    }

    val uiState: StateFlow<WallpaperUiState> = combine(
        filterParamsFlow,
        repository.favoriteIds,
        repository.activeLiveWallpaperId,
        repository.motionIntensity,
        isApplying,
        statusMessage
    ) { values ->
        val filters = values[0] as FilterParams
        @Suppress("UNCHECKED_CAST")
        val favorites = values[1] as Set<String>
        val activeLiveId = values[2] as String
        val intensity = values[3] as Float
        val applying = values[4] as Boolean
        val message = values[5] as String?

        val queryTrimmed = filters.query.trim().lowercase()
        val filtered = WallpaperCatalog.allWallpapers.filter { item ->
            val matchesCat = filters.category == WallpaperCategory.ALL || item.category == filters.category
            val matchesLive = !filters.liveOnly || item.isLive
            val matchesSearch = queryTrimmed.isEmpty() ||
                item.title.lowercase().contains(queryTrimmed) ||
                item.subtitle.lowercase().contains(queryTrimmed) ||
                item.tags.any { it.contains(queryTrimmed) }
            matchesCat && matchesLive && matchesSearch
        }

        WallpaperUiState(
            selectedTab = filters.tab,
            selectedCategory = filters.category,
            liveOnlyFilter = filters.liveOnly,
            searchQuery = filters.query,
            allWallpapers = WallpaperCatalog.allWallpapers,
            filteredWallpapers = filtered,
            liveWallpapers = WallpaperCatalog.allWallpapers.filter { it.isLive },
            favoriteWallpapers = WallpaperCatalog.allWallpapers.filter { it.id in favorites },
            favoriteIds = favorites,
            activeLiveWallpaperId = activeLiveId,
            motionIntensity = intensity,
            isApplying = applying,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WallpaperUiState()
    )

    fun selectTab(tab: MainTab) {
        selectedTab.value = tab
    }

    fun selectCategory(category: WallpaperCategory) {
        selectedCategory.value = category
    }

    fun toggleLiveOnly() {
        liveOnlyFilter.value = !liveOnlyFilter.value
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            repository.toggleFavorite(id)
        }
    }

    fun setMotionIntensity(intensity: Float) {
        viewModelScope.launch {
            repository.setMotionIntensity(intensity)
        }
    }

    fun applyStaticWallpaper(item: WallpaperItem, target: WallpaperTarget) {
        if (isApplying.value) return
        viewModelScope.launch {
            isApplying.value = true
            val context = getApplication<Application>().applicationContext
            val ok = WallpaperApplier.applyStaticWallpaper(context, item, target)
            isApplying.value = false
            statusMessage.value = context.getString(
                if (ok) R.string.msg_wallpaper_applied else R.string.msg_wallpaper_error
            )
        }
    }

    fun activateLiveWallpaper(item: WallpaperItem) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            repository.setActiveLiveWallpaper(item.id)
            val launched = WallpaperApplier.launchLiveWallpaperChooser(context)
            statusMessage.value = context.getString(
                if (launched) R.string.msg_live_wallpaper_opened else R.string.msg_wallpaper_error
            )
        }
    }

    fun selectLivePresetOnly(item: WallpaperItem) {
        viewModelScope.launch {
            repository.setActiveLiveWallpaper(item.id)
        }
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }
}
