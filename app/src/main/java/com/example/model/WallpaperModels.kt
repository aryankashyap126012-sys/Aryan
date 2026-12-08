package com.example.model

import androidx.annotation.DrawableRes

enum class WallpaperCategory(val label: String) {
    ALL("All"),
    CARS("Cars"),
    ANIME("Anime")
}

enum class LiveMotionStyle(val badgeLabel: String, val effectSummary: String) {
    NONE("HD Still", "Crisp static 4K wallpaper"),
    NEON_RAIN("Live Rain", "Falling neon rain & street glow"),
    TOUGE_SPEED("Live Drift", "Speed warp streaks & brake sparks"),
    SAKURA_SPIRITS("Live Aura", "Drifting sakura & energy embers"),
    METEOR_SKY("Live Cosmos", "Shooting meteors & lake shimmer"),
    SYNTHWAVE_GRID("60fps Synth", "Infinite 3D neon synthwave highway"),
    CYBER_SLASH("60fps Katana", "Dynamic anime slash arcs & fireflies")
}

data class WallpaperItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: WallpaperCategory,
    val isLive: Boolean,
    @DrawableRes val imageRes: Int?,
    val motionStyle: LiveMotionStyle,
    val accentHex: Long,
    val secondaryHex: Long,
    val resolutionLabel: String,
    val tags: List<String>
)
