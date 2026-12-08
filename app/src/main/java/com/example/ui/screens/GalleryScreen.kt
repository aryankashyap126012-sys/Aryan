package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MotionPhotosOn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MotionPhotosOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.WallpaperCategory
import com.example.model.WallpaperItem
import com.example.ui.MainTab
import com.example.ui.WallpaperUiState
import com.example.ui.components.WallpaperVisualCanvas
import com.example.ui.theme.AnimeViolet
import com.example.ui.theme.CrimsonNitro
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SubtleBorder

@Composable
fun GalleryScreen(
    uiState: WallpaperUiState,
    useNavigationRail: Boolean,
    onSelectTab: (MainTab) -> Unit,
    onSelectCategory: (WallpaperCategory) -> Unit,
    onToggleLiveOnly: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenWallpaper: (WallpaperItem) -> Unit,
    onActivateLiveWallpaper: (WallpaperItem) -> Unit,
    onMotionIntensityChange: (Float) -> Unit,
    onConsumeStatus: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onConsumeStatus()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (!useNavigationRail) {
                AuraBottomNavBar(
                    selectedTab = uiState.selectedTab,
                    onSelectTab = onSelectTab
                )
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (useNavigationRail) {
                AuraSideNavRail(
                    selectedTab = uiState.selectedTab,
                    onSelectTab = onSelectTab
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0E1120),
                                ObsidianBackground,
                                Color(0xFF07080D)
                            )
                        )
                    ),
                contentAlignment = Alignment.TopCenter
            ) {
                when (uiState.selectedTab) {
                    MainTab.EXPLORE -> ExploreTabContent(
                        uiState = uiState,
                        onSelectCategory = onSelectCategory,
                        onToggleLiveOnly = onToggleLiveOnly,
                        onSearchQueryChange = onSearchQueryChange,
                        onToggleFavorite = onToggleFavorite,
                        onOpenWallpaper = onOpenWallpaper
                    )

                    MainTab.LIVE -> LiveStudioTabContent(
                        uiState = uiState,
                        onToggleFavorite = onToggleFavorite,
                        onOpenWallpaper = onOpenWallpaper,
                        onActivateLiveWallpaper = onActivateLiveWallpaper,
                        onMotionIntensityChange = onMotionIntensityChange
                    )

                    MainTab.SAVED -> SavedTabContent(
                        uiState = uiState,
                        onToggleFavorite = onToggleFavorite,
                        onOpenWallpaper = onOpenWallpaper,
                        onExploreClick = { onSelectTab(MainTab.EXPLORE) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ExploreTabContent(
    uiState: WallpaperUiState,
    onSelectCategory: (WallpaperCategory) -> Unit,
    onToggleLiveOnly: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenWallpaper: (WallpaperItem) -> Unit
) {
    val featuredLive = uiState.liveWallpapers.take(4)

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 960.dp)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            AuraBrandHeader(
                title = "AuraWalls",
                subtitle = "Supercars • Anime • 60fps Live Art",
                badgeText = "${uiState.allWallpapers.size} Curated"
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search wallpapers",
                        tint = ElectricCyan
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = SubtleBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )
        }

        if (uiState.searchQuery.isBlank() && uiState.selectedCategory == WallpaperCategory.ALL && !uiState.liveOnlyFilter) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = CrimsonNitro,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Live Motion Spotlight",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Text(
                            text = "60 FPS",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        items(featuredLive, key = { "hero_${it.id}" }) { item ->
                            FeaturedHeroCard(
                                item = item,
                                intensity = uiState.motionIntensity,
                                onClick = { onOpenWallpaper(item) }
                            )
                        }
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            CategoryFilterRow(
                selectedCategory = uiState.selectedCategory,
                liveOnlyFilter = uiState.liveOnlyFilter,
                onSelectCategory = onSelectCategory,
                onToggleLiveOnly = onToggleLiveOnly
            )
        }

        if (uiState.filteredWallpapers.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyStateBlock(
                    icon = Icons.Rounded.Search,
                    title = stringResource(R.string.empty_search_title),
                    subtitle = stringResource(R.string.empty_search_subtitle)
                )
            }
        } else {
            items(uiState.filteredWallpapers, key = { it.id }) { item ->
                WallpaperGridCard(
                    item = item,
                    isFavorite = item.id in uiState.favoriteIds,
                    isActiveLive = item.id == uiState.activeLiveWallpaperId,
                    intensity = uiState.motionIntensity,
                    onToggleFavorite = { onToggleFavorite(item.id) },
                    onClick = { onOpenWallpaper(item) }
                )
            }
        }
    }
}

@Composable
private fun LiveStudioTabContent(
    uiState: WallpaperUiState,
    onToggleFavorite: (String) -> Unit,
    onOpenWallpaper: (WallpaperItem) -> Unit,
    onActivateLiveWallpaper: (WallpaperItem) -> Unit,
    onMotionIntensityChange: (Float) -> Unit
) {
    val activeItem = uiState.allWallpapers.firstOrNull { it.id == uiState.activeLiveWallpaperId }
        ?: uiState.liveWallpapers.first()

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 960.dp)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            AuraBrandHeader(
                title = "Live Studio",
                subtitle = "Interactive 60fps animated wallpapers",
                badgeText = "Engine Ready"
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ACTIVE LIVE ENGINE",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
                            )
                            Text(
                                text = activeItem.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeItem.motionStyle.effectSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onActivateLiveWallpaper(activeItem) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = ObsidianBackground
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("activate_live_engine_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Activate", fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Animation speed",
                            tint = CrimsonNitro,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Motion Speed",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Slider(
                            value = uiState.motionIntensity,
                            onValueChange = onMotionIntensityChange,
                            valueRange = 0.4f..1.6f,
                            colors = SliderDefaults.colors(
                                thumbColor = ElectricCyan,
                                activeTrackColor = ElectricCyan,
                                inactiveTrackColor = SubtleBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("motion_intensity_slider")
                        )
                        Text(
                            text = "${(uiState.motionIntensity * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                    }
                }
            }
        }

        items(uiState.liveWallpapers, key = { "live_${it.id}" }) { item ->
            WallpaperGridCard(
                item = item,
                isFavorite = item.id in uiState.favoriteIds,
                isActiveLive = item.id == uiState.activeLiveWallpaperId,
                intensity = uiState.motionIntensity,
                onToggleFavorite = { onToggleFavorite(item.id) },
                onClick = { onOpenWallpaper(item) }
            )
        }
    }
}

@Composable
private fun SavedTabContent(
    uiState: WallpaperUiState,
    onToggleFavorite: (String) -> Unit,
    onOpenWallpaper: (WallpaperItem) -> Unit,
    onExploreClick: () -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 960.dp)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            AuraBrandHeader(
                title = "Saved Collection",
                subtitle = "Your personal garage & anime vault",
                badgeText = "${uiState.favoriteWallpapers.size} Saved"
            )
        }

        if (uiState.favoriteWallpapers.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    EmptyStateBlock(
                        icon = Icons.Rounded.FavoriteBorder,
                        title = stringResource(R.string.empty_favorites_title),
                        subtitle = stringResource(R.string.empty_favorites_subtitle)
                    )
                    Button(
                        onClick = onExploreClick,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = ObsidianBackground
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("explore_from_saved_button")
                    ) {
                        Text("Explore Wallpapers", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            items(uiState.favoriteWallpapers, key = { "fav_${it.id}" }) { item ->
                WallpaperGridCard(
                    item = item,
                    isFavorite = true,
                    isActiveLive = item.id == uiState.activeLiveWallpaperId,
                    intensity = uiState.motionIntensity,
                    onToggleFavorite = { onToggleFavorite(item.id) },
                    onClick = { onOpenWallpaper(item) }
                )
            }
        }
    }
}

@Composable
private fun AuraBrandHeader(
    title: String,
    subtitle: String,
    badgeText: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelMedium,
                color = ElectricCyan,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun FeaturedHeroCard(
    item: WallpaperItem,
    intensity: Float,
    onClick: () -> Unit
) {
    val accent = Color(item.accentHex)
    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .width(248.dp)
            .height(152.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("hero_card_${item.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            WallpaperVisualCanvas(
                item = item,
                animateLive = true,
                intensity = intensity,
                maxDecodeDim = 720,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0x99090A0F),
                                Color(0xEE090A0F)
                            )
                        )
                    )
            )
            LivePulseBadge(
                label = item.motionStyle.badgeLabel,
                accentColor = accent,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CategoryFilterRow(
    selectedCategory: WallpaperCategory,
    liveOnlyFilter: Boolean,
    onSelectCategory: (WallpaperCategory) -> Unit,
    onToggleLiveOnly: () -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        items(WallpaperCategory.entries) { category ->
            val selected = selectedCategory == category
            val icon = when (category) {
                WallpaperCategory.ALL -> Icons.Rounded.GridView
                WallpaperCategory.CARS -> Icons.Rounded.DirectionsCar
                WallpaperCategory.ANIME -> Icons.Rounded.AutoAwesome
            }
            FilterChip(
                selected = selected,
                onClick = { onSelectCategory(category) },
                label = { Text(category.label) },
                leadingIcon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ElectricCyan,
                    selectedLabelColor = ObsidianBackground,
                    selectedLeadingIconColor = ObsidianBackground,
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurface
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = SubtleBorder,
                    selectedBorderColor = ElectricCyan
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("filter_${category.name.lowercase()}")
            )
        }

        item {
            FilterChip(
                selected = liveOnlyFilter,
                onClick = onToggleLiveOnly,
                label = { Text(stringResource(R.string.filter_live)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.MotionPhotosOn,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CrimsonNitro,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White,
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurface
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = liveOnlyFilter,
                    borderColor = SubtleBorder,
                    selectedBorderColor = CrimsonNitro
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("filter_live_only")
            )
        }
    }
}

@Composable
private fun WallpaperGridCard(
    item: WallpaperItem,
    isFavorite: Boolean,
    isActiveLive: Boolean,
    intensity: Float,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    val accent = Color(item.accentHex)
    val borderColor = if (isActiveLive) ElectricCyan else accent.copy(alpha = 0.28f)

    Card(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(if (isActiveLive) 2.dp else 1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(9f / 15f)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("wallpaper_card_${item.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            WallpaperVisualCanvas(
                item = item,
                animateLive = item.isLive,
                intensity = intensity,
                maxDecodeDim = 720,
                modifier = Modifier.fillMaxSize()
            )

            // Bottom atmospheric scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.18f),
                            0.45f to Color.Transparent,
                            0.72f to Color(0xAA090A0F),
                            1.0f to Color(0xF0090A0F)
                        )
                    )
            )

            // Top row: Live / Category badge + Favorite button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                if (item.isLive) {
                    LivePulseBadge(
                        label = item.motionStyle.badgeLabel,
                        accentColor = accent
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xB3090A0F),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (item.category == WallpaperCategory.CARS) {
                                    Icons.Rounded.DirectionsCar
                                } else {
                                    Icons.Rounded.AutoAwesome
                                },
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = item.resolutionLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0x99090A0F),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("fav_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = stringResource(
                                if (isFavorite) R.string.action_unfavorite else R.string.action_favorite
                            ),
                            tint = if (isFavorite) CrimsonNitro else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Bottom title & category tag
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                AnimatedVisibility(visible = isActiveLive) {
                    Text(
                        text = "ACTIVE LIVE WALLPAPER",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.category.label} • ${item.motionStyle.badgeLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun LivePulseBadge(
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Surface(
        shape = RoundedCornerShape(50),
        color = Color(0xCC090A0F),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = alpha))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
            )
        }
    }
}

@Composable
private fun EmptyStateBlock(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 24.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.size(68.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AnimeViolet,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AuraBottomNavBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = ObsidianSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = selectedTab == MainTab.EXPLORE,
            onClick = { onSelectTab(MainTab.EXPLORE) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MainTab.EXPLORE) Icons.Rounded.Explore else Icons.Outlined.Explore,
                    contentDescription = stringResource(R.string.nav_explore)
                )
            },
            label = { Text(stringResource(R.string.nav_explore)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ObsidianBackground,
                selectedTextColor = ElectricCyan,
                indicatorColor = ElectricCyan
            ),
            modifier = Modifier.testTag("nav_explore")
        )
        NavigationBarItem(
            selected = selectedTab == MainTab.LIVE,
            onClick = { onSelectTab(MainTab.LIVE) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MainTab.LIVE) Icons.Rounded.MotionPhotosOn else Icons.Outlined.MotionPhotosOn,
                    contentDescription = stringResource(R.string.nav_live)
                )
            },
            label = { Text(stringResource(R.string.nav_live)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = CrimsonNitro,
                indicatorColor = CrimsonNitro
            ),
            modifier = Modifier.testTag("nav_live")
        )
        NavigationBarItem(
            selected = selectedTab == MainTab.SAVED,
            onClick = { onSelectTab(MainTab.SAVED) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MainTab.SAVED) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = stringResource(R.string.nav_favorites)
                )
            },
            label = { Text(stringResource(R.string.nav_favorites)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = AnimeViolet,
                indicatorColor = AnimeViolet
            ),
            modifier = Modifier.testTag("nav_favorites")
        )
    }
}

@Composable
private fun AuraSideNavRail(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationRail(
        containerColor = ObsidianSurface,
        modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Icon(
            imageVector = Icons.Rounded.Wallpaper,
            contentDescription = null,
            tint = ElectricCyan,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        NavigationRailItem(
            selected = selectedTab == MainTab.EXPLORE,
            onClick = { onSelectTab(MainTab.EXPLORE) },
            icon = { Icon(Icons.Rounded.Explore, contentDescription = stringResource(R.string.nav_explore)) },
            label = { Text(stringResource(R.string.nav_explore)) }
        )
        NavigationRailItem(
            selected = selectedTab == MainTab.LIVE,
            onClick = { onSelectTab(MainTab.LIVE) },
            icon = { Icon(Icons.Rounded.MotionPhotosOn, contentDescription = stringResource(R.string.nav_live)) },
            label = { Text(stringResource(R.string.nav_live)) }
        )
        NavigationRailItem(
            selected = selectedTab == MainTab.SAVED,
            onClick = { onSelectTab(MainTab.SAVED) },
            icon = { Icon(Icons.Rounded.Favorite, contentDescription = stringResource(R.string.nav_favorites)) },
            label = { Text(stringResource(R.string.nav_favorites)) }
        )
    }
}
