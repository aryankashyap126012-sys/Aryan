package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.example.model.WallpaperItem
import com.example.wallpaper.LiveSceneRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

@Composable
fun WallpaperVisualCanvas(
    item: WallpaperItem,
    modifier: Modifier = Modifier,
    animateLive: Boolean = true,
    intensity: Float = 1.0f,
    parallaxX: Float = 0.5f,
    maxDecodeDim: Int = 1080
) {
    val context = LocalContext.current

    if (!item.isLive && item.imageRes != null) {
        Image(
            painter = painterResource(id = item.imageRes),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        return
    }

    val renderer = remember(item.id) { LiveSceneRenderer(seed = item.id.hashCode()) }

    val decodedBitmap by produceState<Bitmap?>(initialValue = null, item.imageRes, maxDecodeDim) {
        value = if (item.imageRes != null) {
            withContext(Dispatchers.IO) {
                LiveSceneRenderer.decodeScaledBitmap(context, item.imageRes, maxDim = maxDecodeDim)
            }
        } else {
            null
        }
    }

    var elapsedSeconds by remember(item.id) { mutableFloatStateOf(0f) }

    LaunchedEffect(item.id, animateLive) {
        if (!animateLive) return@LaunchedEffect
        val startNanos = System.nanoTime()
        while (isActive) {
            withFrameNanos { frameNanos ->
                elapsedSeconds = (frameNanos - startNanos) / 1_000_000_000f
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawIntoCanvas { canvas ->
            renderer.draw(
                canvas = canvas.nativeCanvas,
                width = size.width,
                height = size.height,
                item = item,
                bitmap = decodedBitmap,
                timeSeconds = elapsedSeconds,
                intensity = intensity,
                parallaxX = parallaxX
            )
        }
    }
}
