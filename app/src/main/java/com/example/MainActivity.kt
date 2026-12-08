package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.WallpaperCatalog
import com.example.ui.WallpaperViewModel
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.WallpaperPreviewScreen
import com.example.ui.theme.AuraWallsTheme

private const val ROUTE_GALLERY = "gallery"
private const val ROUTE_PREVIEW = "preview/{wallpaperId}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AuraWallsTheme {
                val viewModel: WallpaperViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val navController = rememberNavController()

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavigationRail = maxWidth >= 600.dp

                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_GALLERY
                    ) {
                        composable(ROUTE_GALLERY) {
                            GalleryScreen(
                                uiState = uiState,
                                useNavigationRail = useNavigationRail,
                                onSelectTab = viewModel::selectTab,
                                onSelectCategory = viewModel::selectCategory,
                                onToggleLiveOnly = viewModel::toggleLiveOnly,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onOpenWallpaper = { item ->
                                    navController.navigate("preview/${item.id}")
                                },
                                onActivateLiveWallpaper = viewModel::activateLiveWallpaper,
                                onMotionIntensityChange = viewModel::setMotionIntensity,
                                onConsumeStatus = viewModel::clearStatusMessage
                            )
                        }

                        composable(
                            route = ROUTE_PREVIEW,
                            arguments = listOf(navArgument("wallpaperId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val wallpaperId = backStackEntry.arguments?.getString("wallpaperId")
                                ?: WallpaperCatalog.defaultLiveWallpaperId
                            val item = WallpaperCatalog.findById(wallpaperId)

                            WallpaperPreviewScreen(
                                item = item,
                                isFavorite = item.id in uiState.favoriteIds,
                                isActiveLive = item.id == uiState.activeLiveWallpaperId,
                                motionIntensity = uiState.motionIntensity,
                                isApplying = uiState.isApplying,
                                statusMessage = uiState.statusMessage,
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = { viewModel.toggleFavorite(item.id) },
                                onApplyStatic = { target -> viewModel.applyStaticWallpaper(item, target) },
                                onActivateLive = { viewModel.activateLiveWallpaper(item) },
                                onConsumeStatus = viewModel::clearStatusMessage
                            )
                        }
                    }
                }
            }
        }
    }
}
