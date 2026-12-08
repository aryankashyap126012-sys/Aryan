package com.example.wallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import com.example.model.WallpaperItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class WallpaperTarget {
    HOME,
    LOCK,
    BOTH
}

object WallpaperApplier {

    suspend fun applyStaticWallpaper(
        context: Context,
        item: WallpaperItem,
        target: WallpaperTarget
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val wallpaperManager = WallpaperManager.getInstance(context)
            val bitmap: Bitmap = if (item.imageRes != null) {
                LiveSceneRenderer.decodeScaledBitmap(context, item.imageRes, maxDim = 2160)
                    ?: return@withContext false
            } else {
                // Render a crisp 1080x1920 snapshot of the procedural live scene
                val snapshot = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(snapshot)
                LiveSceneRenderer(seed = 99).draw(
                    canvas = canvas,
                    width = 1080f,
                    height = 1920f,
                    item = item,
                    bitmap = null,
                    timeSeconds = 2.4f,
                    intensity = 1.0f,
                    parallaxX = 0.5f
                )
                snapshot
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val flags = when (target) {
                    WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                    WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                    WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                }
                wallpaperManager.setBitmap(bitmap, null, true, flags)
            } else {
                wallpaperManager.setBitmap(bitmap)
            }
            true
        }.getOrDefault(false)
    }

    fun launchLiveWallpaperChooser(context: Context): Boolean {
        val component = ComponentName(context, AuraLiveWallpaperService::class.java)
        val directIntent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(directIntent)
            true
        }.getOrElse {
            val fallback = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching {
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }
}
