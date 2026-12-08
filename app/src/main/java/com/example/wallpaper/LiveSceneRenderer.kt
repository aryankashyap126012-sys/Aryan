package com.example.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.annotation.DrawableRes
import com.example.model.LiveMotionStyle
import com.example.model.WallpaperItem
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Canvas 60fps renderer shared between in-app Compose previews and AuraLiveWallpaperService.
 */
class LiveSceneRenderer(seed: Int = 42) {

    private data class Particle(
        val xNorm: Float,
        val yNorm: Float,
        val speed: Float,
        val size: Float,
        val phase: Float,
        val hueChoice: Int,
        val drift: Float
    )

    private val particles: List<Particle>
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val drawMatrix = Matrix()
    private val path = Path()
    private val rectF = RectF()

    init {
        val rng = Random(seed)
        particles = List(75) {
            Particle(
                xNorm = rng.nextFloat(),
                yNorm = rng.nextFloat(),
                speed = 0.25f + rng.nextFloat() * 0.95f,
                size = 0.5f + rng.nextFloat() * 1.4f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                hueChoice = rng.nextInt(3),
                drift = (rng.nextFloat() - 0.5f) * 0.25f
            )
        }
    }

    fun draw(
        canvas: Canvas,
        width: Float,
        height: Float,
        item: WallpaperItem,
        bitmap: Bitmap?,
        timeSeconds: Float,
        intensity: Float = 1.0f,
        parallaxX: Float = 0.5f
    ) {
        if (width <= 1f || height <= 1f) return

        if (bitmap != null && !bitmap.isRecycled) {
            drawParallaxBitmap(canvas, width, height, bitmap, item.isLive, timeSeconds, intensity, parallaxX)
        } else {
            // Fallback base background for procedural live wallpapers
            fillPaint.shader = LinearGradient(
                0f, 0f, 0f, height,
                intArrayOf(Color.rgb(8, 9, 18), Color.rgb(18, 12, 34), Color.rgb(7, 8, 14)),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, width, height, fillPaint)
            fillPaint.shader = null
        }

        when (item.motionStyle) {
            LiveMotionStyle.NONE -> Unit
            LiveMotionStyle.NEON_RAIN -> drawNeonRain(canvas, width, height, timeSeconds, intensity)
            LiveMotionStyle.TOUGE_SPEED -> drawTougeSpeed(canvas, width, height, timeSeconds, intensity)
            LiveMotionStyle.SAKURA_SPIRITS -> drawSakuraSpirits(canvas, width, height, timeSeconds, intensity)
            LiveMotionStyle.METEOR_SKY -> drawMeteorSky(canvas, width, height, timeSeconds, intensity)
            LiveMotionStyle.SYNTHWAVE_GRID -> drawSynthwaveGrid(canvas, width, height, timeSeconds, intensity, parallaxX)
            LiveMotionStyle.CYBER_SLASH -> drawCyberSlash(canvas, width, height, timeSeconds, intensity, parallaxX)
        }
    }

    private fun drawParallaxBitmap(
        canvas: Canvas,
        width: Float,
        height: Float,
        bitmap: Bitmap,
        animateMotion: Boolean,
        timeSeconds: Float,
        intensity: Float,
        parallaxX: Float
    ) {
        val bw = bitmap.width.toFloat()
        val bh = bitmap.height.toFloat()
        if (bw <= 0f || bh <= 0f) return

        val baseScale = max(width / bw, height / bh)
        val extraZoom = if (animateMotion) {
            1.05f + 0.018f * intensity * sin(timeSeconds * 0.55f)
        } else {
            1.0f
        }
        val scale = baseScale * extraZoom
        val scaledW = bw * scale
        val scaledH = bh * scale

        val swayX = if (animateMotion) {
            sin(timeSeconds * 0.42f) * (width * 0.015f * intensity) + (parallaxX - 0.5f) * (width * 0.04f)
        } else {
            0f
        }
        val swayY = if (animateMotion) {
            cos(timeSeconds * 0.35f) * (height * 0.01f * intensity)
        } else {
            0f
        }

        val dx = (width - scaledW) * 0.5f + swayX
        val dy = (height - scaledH) * 0.5f + swayY

        drawMatrix.reset()
        drawMatrix.setScale(scale, scale)
        drawMatrix.postTranslate(dx, dy)
        canvas.drawBitmap(bitmap, drawMatrix, bitmapPaint)
    }

    private fun drawNeonRain(
        canvas: Canvas,
        w: Float,
        h: Float,
        t: Float,
        intensity: Float
    ) {
        // Pulsing neon reflection glow at bottom asphalt
        val pulse = 0.55f + 0.45f * sin(t * 2.1f)
        fillPaint.shader = RadialGradient(
            w * 0.32f, h * 0.85f, w * 0.48f,
            Color.argb((60 * pulse * intensity).toInt().coerceIn(0, 140), 0, 229, 255),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, h * 0.45f, w, h, fillPaint)

        fillPaint.shader = RadialGradient(
            w * 0.72f, h * 0.80f, w * 0.42f,
            Color.argb((55 * (1.1f - pulse * 0.4f) * intensity).toInt().coerceIn(0, 130), 255, 61, 113),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, h * 0.45f, w, h, fillPaint)
        fillPaint.shader = null

        // Diagonal rain streaks
        val count = (particles.size * intensity.coerceAtMost(1.2f)).toInt().coerceAtMost(particles.size)
        for (i in 0 until count) {
            val p = particles[i]
            val progress = (p.yNorm + t * p.speed * 0.78f * intensity) % 1.15f
            val y = progress * h - h * 0.08f
            val x = ((p.xNorm + progress * 0.09f) % 1.0f) * w
            val len = (18f + p.size * 24f) * (w / 420f).coerceIn(0.6f, 2.5f)
            val color = when (p.hueChoice) {
                0 -> Color.argb(145, 0, 229, 255)
                1 -> Color.argb(120, 255, 61, 113)
                else -> Color.argb(110, 220, 240, 255)
            }
            strokePaint.color = color
            strokePaint.strokeWidth = (1.1f + p.size * 0.8f) * (w / 450f).coerceIn(0.7f, 2.2f)
            canvas.drawLine(x, y, x - len * 0.14f, y + len, strokePaint)
        }
    }

    private fun drawTougeSpeed(
        canvas: Canvas,
        w: Float,
        h: Float,
        t: Float,
        intensity: Float
    ) {
        // Warm brake rotor glow pulse
        val pulse = 0.5f + 0.5f * sin(t * 3.4f)
        fillPaint.shader = RadialGradient(
            w * 0.45f, h * 0.68f, w * 0.45f,
            Color.argb((65 * pulse * intensity).toInt().coerceIn(0, 140), 255, 110, 0),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, h * 0.35f, w, h, fillPaint)
        fillPaint.shader = null

        // Rising hot ember sparks & horizontal speed streaks
        val scale = (w / 420f).coerceIn(0.65f, 2.4f)
        for (i in particles.indices) {
            val p = particles[i]
            if (i % 3 == 0) {
                // Fast diagonal speed streak
                val prog = (p.xNorm + t * p.speed * 1.45f * intensity) % 1.2f
                val x = (1f - prog) * w * 1.1f
                val y = h * (0.45f + p.yNorm * 0.55f)
                val len = (30f + p.size * 42f) * scale
                strokePaint.strokeWidth = 1.6f * scale
                strokePaint.color = Color.argb(95, 255, 183, 3)
                canvas.drawLine(x, y, x + len, y - len * 0.16f, strokePaint)
            } else {
                // Glowing ember spark drifting upward & back
                val prog = (p.yNorm + t * p.speed * 0.45f * intensity) % 1.0f
                val y = h * (1.0f - prog * 0.65f)
                val x = ((p.xNorm + sin(t * 2f + p.phase) * 0.03f + prog * 0.25f) % 1.0f) * w
                val alpha = (sin(prog * PI.toFloat()) * 210).toInt().coerceIn(0, 230)
                fillPaint.color = if (p.hueChoice == 0) {
                    Color.argb(alpha, 255, 190, 40)
                } else {
                    Color.argb(alpha, 255, 75, 45)
                }
                canvas.drawCircle(x, y, (1.6f + p.size * 1.8f) * scale, fillPaint)
            }
        }
    }

    private fun drawSakuraSpirits(
        canvas: Canvas,
        w: Float,
        h: Float,
        t: Float,
        intensity: Float
    ) {
        // Subtle pulsing katana aura glow across center-bottom
        val aura = 0.5f + 0.5f * sin(t * 2.2f)
        fillPaint.shader = RadialGradient(
            w * 0.55f, h * 0.64f, w * 0.50f,
            Color.argb((60 * aura * intensity).toInt().coerceIn(0, 140), 175, 70, 255),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, fillPaint)
        fillPaint.shader = null

        val scale = (w / 420f).coerceIn(0.65f, 2.4f)
        for (i in particles.indices) {
            val p = particles[i]
            if (i % 2 == 0) {
                // Glowing sakura petal drifting diagonally
                val prog = (p.yNorm + t * p.speed * 0.22f * intensity) % 1.1f
                val y = prog * h - h * 0.05f
                val x = ((p.xNorm + prog * 0.22f + sin(t * 1.6f + p.phase) * 0.04f) % 1.0f) * w
                val angle = (t * 65f * p.speed + p.phase * 57f) % 360f
                val rW = (4.2f + p.size * 3.5f) * scale
                val rH = rW * 0.52f
                fillPaint.color = if (p.hueChoice == 0) {
                    Color.argb(175, 255, 150, 220)
                } else {
                    Color.argb(160, 210, 130, 255)
                }
                canvas.save()
                canvas.translate(x, y)
                canvas.rotate(angle)
                rectF.set(-rW, -rH, rW, rH)
                canvas.drawOval(rectF, fillPaint)
                canvas.restore()
            } else {
                // Rising spirit energy orbs
                val prog = (p.yNorm + t * p.speed * 0.28f * intensity) % 1.0f
                val y = h * (1.0f - prog)
                val x = ((p.xNorm + sin(t * 1.4f + p.phase) * 0.03f) % 1.0f) * w
                val alpha = (sin(prog * PI.toFloat()) * 195).toInt().coerceIn(0, 220)
                fillPaint.color = if (p.hueChoice == 1) {
                    Color.argb(alpha, 0, 229, 255)
                } else {
                    Color.argb(alpha, 190, 110, 255)
                }
                canvas.drawCircle(x, y, (1.8f + p.size * 1.7f) * scale, fillPaint)
            }
        }
    }

    private fun drawMeteorSky(
        canvas: Canvas,
        w: Float,
        h: Float,
        t: Float,
        intensity: Float
    ) {
        val scale = (w / 420f).coerceIn(0.65f, 2.4f)
        // Twinkling upper-sky stars
        for (i in 0 until 45) {
            val p = particles[i]
            val sx = p.xNorm * w
            val sy = p.yNorm * h * 0.56f
            val twinkle = 0.25f + 0.75f * (0.5f + 0.5f * sin(t * (1.8f + p.speed * 2f) + p.phase))
            fillPaint.color = Color.argb((twinkle * 210).toInt(), 235, 244, 255)
            canvas.drawCircle(sx, sy, (0.9f + p.size * 0.9f) * scale, fillPaint)
        }

        // Animated shooting meteors
        for (m in 0 until 4) {
            val cycle = (t * (0.32f + m * 0.08f) * intensity + m * 0.37f) % 1.6f
            if (cycle < 0.85f) {
                val p = cycle / 0.85f
                val startX = w * (0.85f - m * 0.16f)
                val startY = h * (0.04f + m * 0.07f)
                val headX = startX - p * w * 0.58f
                val headY = startY + p * h * 0.34f
                val tailX = headX + w * 0.14f
                val tailY = headY - h * 0.082f
                val alpha = (sin(p * PI.toFloat()) * 235).toInt().coerceIn(0, 245)

                strokePaint.shader = LinearGradient(
                    headX, headY, tailX, tailY,
                    Color.argb(alpha, 255, 245, 225),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
                strokePaint.strokeWidth = 2.6f * scale
                canvas.drawLine(headX, headY, tailX, tailY, strokePaint)
                strokePaint.shader = null

                fillPaint.color = Color.argb(alpha, 255, 255, 255)
                canvas.drawCircle(headX, headY, 2.6f * scale, fillPaint)
            }
        }

        // Shimmering water ripples in lower third
        for (r in 0 until 14) {
            val ry = h * (0.72f + r * 0.019f)
            val wave = sin(t * 2.2f + r * 0.8f)
            val rx = w * (0.5f + wave * 0.08f)
            val halfSpan = w * (0.10f + 0.06f * cos(t * 1.4f + r))
            strokePaint.strokeWidth = 1.2f * scale
            strokePaint.color = Color.argb(55, 255, 190, 140)
            canvas.drawLine(rx - halfSpan, ry, rx + halfSpan, ry, strokePaint)
        }
    }

    private fun drawSynthwaveGrid(
        canvas: Canvas,
        w: Float,
        h: Float,
        t: Float,
        intensity: Float,
        parallaxX: Float
    ) {
        val scale = (w / 420f).coerceIn(0.65f, 2.4f)
        val horizonY = h * 0.48f
        val vanishX = w * (0.5f + (parallaxX - 0.5f) * 0.12f)

        // Deep synth sky gradient
        fillPaint.shader = LinearGradient(
            0f, 0f, 0f, horizonY,
            intArrayOf(Color.rgb(8, 6, 24), Color.rgb(34, 12, 62), Color.rgb(115, 22, 85)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, horizonY, fillPaint)
        fillPaint.shader = null

        // Twinkling stars in upper sky
        for (i in 0 until 36) {
            val p = particles[i]
            val twinkle = 0.35f + 0.65f * sin(t * 2f + p.phase)
            fillPaint.color = Color.argb((twinkle * 210).toInt().coerceIn(30, 230), 210, 240, 255)
            canvas.drawCircle(p.xNorm * w, p.yNorm * horizonY * 0.78f, (0.9f + p.size * 0.7f) * scale, fillPaint)
        }

        // Giant glowing retro sun
        val sunRadius = w * 0.27f
        val sunCenterY = horizonY - sunRadius * 0.25f
        fillPaint.shader = LinearGradient(
            vanishX, sunCenterY - sunRadius, vanishX, sunCenterY + sunRadius,
            intArrayOf(Color.rgb(255, 225, 90), Color.rgb(255, 105, 65), Color.rgb(255, 40, 125)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(vanishX, sunCenterY, sunRadius, fillPaint)
        fillPaint.shader = null

        // Sun horizontal scanline cutouts
        fillPaint.color = Color.rgb(75, 15, 68)
        for (slice in 0 until 6) {
            val sy = sunCenterY + sunRadius * (0.12f + slice * 0.14f)
            val sh = (2.5f + slice * 1.4f) * scale
            if (sy < horizonY) {
                canvas.drawRect(vanishX - sunRadius, sy, vanishX + sunRadius, sy + sh, fillPaint)
            }
        }

        // Cyber mountain ridge along horizon
        path.reset()
        path.moveTo(0f, horizonY)
        val peaks = listOf(0.0f to 0f, 0.12f to 0.08f, 0.22f to 0.03f, 0.34f to 0.10f, 0.44f to 0.04f, 0.56f to 0.05f, 0.68f to 0.11f, 0.80f to 0.04f, 0.90f to 0.07f, 1.0f to 0f)
        for ((px, py) in peaks) {
            path.lineTo(px * w, horizonY - py * h)
        }
        path.lineTo(w, horizonY)
        path.close()
        fillPaint.color = Color.rgb(14, 10, 30)
        canvas.drawPath(path, fillPaint)

        // Ground dark base
        fillPaint.shader = LinearGradient(
            0f, horizonY, 0f, h,
            Color.rgb(18, 8, 36),
            Color.rgb(6, 7, 16),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, horizonY, w, h, fillPaint)
        fillPaint.shader = null

        // Horizon neon glow bar
        strokePaint.color = Color.rgb(0, 229, 255)
        strokePaint.strokeWidth = 2.6f * scale
        canvas.drawLine(0f, horizonY, w, horizonY, strokePaint)

        // Perspective radial lines
        strokePaint.strokeWidth = 1.4f * scale
        for (i in -8..8) {
            val bottomX = vanishX + i * (w * 0.14f)
            strokePaint.color = if (i % 2 == 0) Color.argb(175, 0, 229, 255) else Color.argb(135, 255, 61, 113)
            canvas.drawLine(vanishX, horizonY, bottomX, h, strokePaint)
        }

        // Scrolling horizontal perspective lines
        val gridSpeed = t * 0.65f * intensity
        for (j in 0 until 14) {
            val z = ((j / 14f) + gridSpeed) % 1.0f
            val y = horizonY + (z * z) * (h - horizonY)
            val alpha = (60 + z * 190).toInt().coerceIn(50, 245)
            strokePaint.color = Color.argb(alpha, 0, 229, 255)
            strokePaint.strokeWidth = (0.8f + z * 2.2f) * scale
            canvas.drawLine(0f, y, w, y, strokePaint)
        }

        // Sleek stylized supercar rear silhouette cruising near bottom-center
        val carW = w * 0.44f
        val carH = carW * 0.34f
        val carX = vanishX + sin(t * 1.1f) * (w * 0.04f)
        val carY = h * 0.77f

        // Neon underglow
        fillPaint.shader = RadialGradient(
            carX, carY + carH * 0.45f, carW * 0.65f,
            Color.argb(145, 0, 229, 255),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(carX, carY + carH * 0.3f, carW * 0.6f, fillPaint)
        fillPaint.shader = null

        // Supercar body polygon
        path.reset()
        path.moveTo(carX - carW * 0.50f, carY + carH * 0.20f)
        path.lineTo(carX - carW * 0.44f, carY - carH * 0.15f)
        path.lineTo(carX - carW * 0.24f, carY - carH * 0.42f)
        path.lineTo(carX + carW * 0.24f, carY - carH * 0.42f)
        path.lineTo(carX + carW * 0.44f, carY - carH * 0.15f)
        path.lineTo(carX + carW * 0.50f, carY + carH * 0.20f)
        path.lineTo(carX + carW * 0.42f, carY + carH * 0.36f)
        path.lineTo(carX - carW * 0.42f, carY + carH * 0.36f)
        path.close()
        fillPaint.color = Color.rgb(12, 13, 24)
        canvas.drawPath(path, fillPaint)
        strokePaint.color = Color.rgb(0, 229, 255)
        strokePaint.strokeWidth = 2f * scale
        canvas.drawPath(path, strokePaint)

        // Glowing crimson LED taillights
        fillPaint.color = Color.rgb(255, 45, 95)
        rectF.set(carX - carW * 0.40f, carY - carH * 0.05f, carX - carW * 0.16f, carY + carH * 0.07f)
        canvas.drawRoundRect(rectF, 6f, 6f, fillPaint)
        rectF.set(carX + carW * 0.16f, carY - carH * 0.05f, carX + carW * 0.40f, carY + carH * 0.07f)
        canvas.drawRoundRect(rectF, 6f, 6f, fillPaint)
    }

    private fun drawCyberSlash(
        canvas: Canvas,
        w: Float,
        h: Float,
        t: Float,
        intensity: Float,
        parallaxX: Float
    ) {
        val scale = (w / 420f).coerceIn(0.65f, 2.4f)
        // Deep crimson-indigo twilight backdrop
        fillPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(Color.rgb(12, 8, 24), Color.rgb(42, 10, 38), Color.rgb(14, 9, 22)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, fillPaint)
        fillPaint.shader = null

        // Luminous crimson-violet anime moon
        val moonX = w * (0.5f + (parallaxX - 0.5f) * 0.10f)
        val moonY = h * 0.32f
        val moonR = w * 0.25f

        fillPaint.shader = RadialGradient(
            moonX, moonY, moonR * 1.9f,
            Color.argb(115, 255, 61, 113),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(moonX, moonY, moonR * 1.9f, fillPaint)

        fillPaint.shader = LinearGradient(
            moonX, moonY - moonR, moonX, moonY + moonR,
            Color.rgb(255, 215, 230),
            Color.rgb(255, 61, 113),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(moonX, moonY, moonR, fillPaint)
        fillPaint.shader = null

        // Sweeping animated katana energy slash arcs
        for (arc in 0 until 3) {
            val cycle = (t * 0.65f * intensity + arc * 0.33f) % 1.0f
            val alpha = (sin(cycle * PI.toFloat()) * 230).toInt().coerceIn(0, 240)
            val yOffset = h * (0.28f + arc * 0.18f)
            val sweepRadius = w * (0.62f + arc * 0.12f)
            rectF.set(
                w * 0.5f - sweepRadius,
                yOffset - sweepRadius * 0.32f,
                w * 0.5f + sweepRadius,
                yOffset + sweepRadius * 0.32f
            )
            strokePaint.color = when (arc) {
                0 -> Color.argb(alpha, 0, 229, 255)
                1 -> Color.argb(alpha, 255, 61, 113)
                else -> Color.argb(alpha, 185, 105, 255)
            }
            strokePaint.strokeWidth = (4.5f - arc * 0.8f) * scale
            val startDeg = 195f + cycle * 90f
            canvas.drawArc(rectF, startDeg, 65f, false, strokePaint)
        }

        // Drifting anime petals & golden spirit fireflies
        for (i in particles.indices) {
            val p = particles[i]
            val prog = (p.yNorm + t * p.speed * 0.24f * intensity) % 1.0f
            val x = ((p.xNorm + sin(t * 1.5f + p.phase) * 0.06f + prog * 0.15f) % 1.0f) * w
            val y = prog * h
            if (i % 3 == 0) {
                val glowAlpha = (140 + 100 * sin(t * 3f + p.phase)).toInt().coerceIn(40, 245)
                fillPaint.color = Color.argb(glowAlpha, 255, 200, 90)
                canvas.drawCircle(x, y, (2.2f + p.size * 1.5f) * scale, fillPaint)
            } else {
                val angle = (t * 80f * p.speed + p.phase * 57f) % 360f
                val rw = (4.0f + p.size * 3.0f) * scale
                fillPaint.color = Color.argb(185, 255, 130, 185)
                canvas.save()
                canvas.translate(x, y)
                canvas.rotate(angle)
                rectF.set(-rw, -rw * 0.5f, rw, rw * 0.5f)
                canvas.drawOval(rectF, fillPaint)
                canvas.restore()
            }
        }
    }

    companion object {
        fun decodeScaledBitmap(context: Context, @DrawableRes resId: Int, maxDim: Int = 1440): Bitmap? {
            return runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeResource(context.resources, resId, bounds)
                var sampleSize = 1
                while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
                    sampleSize *= 2
                }
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                BitmapFactory.decodeResource(context.resources, resId, opts)
            }.getOrNull()
        }
    }
}
