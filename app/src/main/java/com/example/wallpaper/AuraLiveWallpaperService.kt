package com.example.wallpaper

import android.graphics.Bitmap
import android.os.Build
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import com.example.data.WallpaperCatalog
import com.example.data.WallpaperPreferencesRepository
import com.example.model.WallpaperItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AuraLiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = AuraEngine()

    inner class AuraEngine : Engine() {

        private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        private val renderer = LiveSceneRenderer(seed = 777)
        private val repository by lazy { WallpaperPreferencesRepository(applicationContext) }

        @Volatile
        private var currentItem: WallpaperItem = WallpaperCatalog.findById(WallpaperCatalog.defaultLiveWallpaperId)

        @Volatile
        private var currentBitmap: Bitmap? = null

        @Volatile
        private var motionIntensity: Float = 1.0f

        @Volatile
        private var parallaxX: Float = 0.5f

        @Volatile
        private var visible: Boolean = false

        private var renderJob: Job? = null
        private val startNanoTime = System.nanoTime()

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            loadBitmapFor(currentItem)

            engineScope.launch {
                repository.activeLiveWallpaperId.collect { id ->
                    val next = WallpaperCatalog.findById(id)
                    if (next.id != currentItem.id) {
                        currentItem = next
                        loadBitmapFor(next)
                    }
                }
            }
            engineScope.launch {
                repository.motionIntensity.collect { intensity ->
                    motionIntensity = intensity
                }
            }
        }

        private fun loadBitmapFor(item: WallpaperItem) {
            val resId = item.imageRes
            currentBitmap = if (resId != null) {
                LiveSceneRenderer.decodeScaledBitmap(applicationContext, resId, maxDim = 1440)
            } else {
                null
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            if (visible) {
                startRenderLoop()
            } else {
                stopRenderLoop()
            }
        }

        override fun onOffsetsChanged(
            xOffset: Float,
            yOffset: Float,
            xOffsetStep: Float,
            yOffsetStep: Float,
            xPixelOffset: Int,
            yPixelOffset: Int
        ) {
            parallaxX = xOffset.coerceIn(0f, 1f)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder?) {
            super.onSurfaceDestroyed(holder)
            visible = false
            stopRenderLoop()
        }

        override fun onDestroy() {
            stopRenderLoop()
            engineScope.cancel()
            currentBitmap?.recycle()
            currentBitmap = null
            super.onDestroy()
        }

        private fun startRenderLoop() {
            if (renderJob?.isActive == true) return
            renderJob = engineScope.launch {
                while (isActive && visible) {
                    drawFrame()
                    delay(16L)
                }
            }
        }

        private fun stopRenderLoop() {
            renderJob?.cancel()
            renderJob = null
        }

        private fun drawFrame() {
            val holder = surfaceHolder ?: return
            if (!holder.surface.isValid) return

            val canvas = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    holder.lockHardwareCanvas()
                } else {
                    holder.lockCanvas()
                }
            } catch (_: Throwable) {
                null
            } ?: return

            try {
                val elapsed = (System.nanoTime() - startNanoTime) / 1_000_000_000f
                renderer.draw(
                    canvas = canvas,
                    width = canvas.width.toFloat(),
                    height = canvas.height.toFloat(),
                    item = currentItem,
                    bitmap = currentBitmap,
                    timeSeconds = elapsed,
                    intensity = motionIntensity,
                    parallaxX = parallaxX
                )
            } finally {
                try {
                    holder.unlockCanvasAndPost(canvas)
                } catch (_: Throwable) {
                    // Surface destroyed concurrently
                }
            }
        }
    }
}
