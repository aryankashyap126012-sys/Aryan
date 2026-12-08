package com.example.data

import com.example.R
import com.example.model.LiveMotionStyle
import com.example.model.WallpaperCategory
import com.example.model.WallpaperItem

object WallpaperCatalog {

    val allWallpapers: List<WallpaperItem> = listOf(
        WallpaperItem(
            id = "live_tokyo_gtr_rain",
            title = "Tokyo Midnight GT-R",
            subtitle = "Rain-slicked Shinjuku alley • Live neon rain",
            category = WallpaperCategory.CARS,
            isLive = true,
            imageRes = R.drawable.img_car_cyber_gt,
            motionStyle = LiveMotionStyle.NEON_RAIN,
            accentHex = 0xFF00E5FF,
            secondaryHex = 0xFFFF3D71,
            resolutionLabel = "60 FPS • 4K",
            tags = listOf("gtr", "supercar", "jdm", "tokyo", "rain", "cyberpunk", "live", "car")
        ),
        WallpaperItem(
            id = "live_anime_ronin_aura",
            title = "Neo-Tokyo Cyber Ronin",
            subtitle = "Violet katana spirit embers & falling petals",
            category = WallpaperCategory.ANIME,
            isLive = true,
            imageRes = R.drawable.img_anime_neon_ronin,
            motionStyle = LiveMotionStyle.SAKURA_SPIRITS,
            accentHex = 0xFF9D4EDD,
            secondaryHex = 0xFF00E5FF,
            resolutionLabel = "60 FPS • 4K",
            tags = listOf("anime", "samurai", "ronin", "katana", "cyberpunk", "violet", "live")
        ),
        WallpaperItem(
            id = "live_synthwave_horizon",
            title = "Hyperdrive Synth '84",
            subtitle = "Real-time 3D perspective neon highway & retro sun",
            category = WallpaperCategory.CARS,
            isLive = true,
            imageRes = null,
            motionStyle = LiveMotionStyle.SYNTHWAVE_GRID,
            accentHex = 0xFFFF3D71,
            secondaryHex = 0xFF00E5FF,
            resolutionLabel = "60 FPS • GPU",
            tags = listOf("synthwave", "outrun", "car", "highway", "neon", "retro", "live", "animation")
        ),
        WallpaperItem(
            id = "live_touge_drift_sparks",
            title = "Akagi Touge Apex",
            subtitle = "Glowing rotors & mountain drift speed streaks",
            category = WallpaperCategory.CARS,
            isLive = true,
            imageRes = R.drawable.img_car_touge_drift,
            motionStyle = LiveMotionStyle.TOUGE_SPEED,
            accentHex = 0xFFFF7B00,
            secondaryHex = 0xFFFF3D71,
            resolutionLabel = "60 FPS • 4K",
            tags = listOf("supra", "drift", "jdm", "touge", "car", "racing", "sparks", "live")
        ),
        WallpaperItem(
            id = "live_shrine_meteors",
            title = "Celestial Torii Meteors",
            subtitle = "Animated starfall & shimmering lake reflection",
            category = WallpaperCategory.ANIME,
            isLive = true,
            imageRes = R.drawable.img_anime_sky_shrine,
            motionStyle = LiveMotionStyle.METEOR_SKY,
            accentHex = 0xFFFF9E64,
            secondaryHex = 0xFF7AA2F7,
            resolutionLabel = "60 FPS • 4K",
            tags = listOf("anime", "sky", "shinkai", "meteor", "torii", "clouds", "live")
        ),
        WallpaperItem(
            id = "live_crimson_katana_slash",
            title = "Crimson Moon Slash",
            subtitle = "Procedural anime sword arcs, moon halo & fireflies",
            category = WallpaperCategory.ANIME,
            isLive = true,
            imageRes = null,
            motionStyle = LiveMotionStyle.CYBER_SLASH,
            accentHex = 0xFFFF3D71,
            secondaryHex = 0xFF9D4EDD,
            resolutionLabel = "60 FPS • GPU",
            tags = listOf("anime", "katana", "slash", "moon", "fireflies", "animation", "live")
        ),
        WallpaperItem(
            id = "still_shibuya_gtr",
            title = "Shibuya Widebody GT",
            subtitle = "Ultra-crisp wet asphalt reflections • Static 4K",
            category = WallpaperCategory.CARS,
            isLive = false,
            imageRes = R.drawable.img_car_cyber_gt,
            motionStyle = LiveMotionStyle.NONE,
            accentHex = 0xFF00E5FF,
            secondaryHex = 0xFFFF3D71,
            resolutionLabel = "4K UHD",
            tags = listOf("car", "gtr", "widebody", "tokyo", "night", "neon")
        ),
        WallpaperItem(
            id = "still_crimson_touge",
            title = "Dusk Hairpin Coupe",
            subtitle = "Matte crimson JDM legend at sunset • Static 4K",
            category = WallpaperCategory.CARS,
            isLive = false,
            imageRes = R.drawable.img_car_touge_drift,
            motionStyle = LiveMotionStyle.NONE,
            accentHex = 0xFFFF4D6D,
            secondaryHex = 0xFFFFB703,
            resolutionLabel = "4K UHD",
            tags = listOf("car", "drift", "jdm", "coupe", "sunset", "mountain")
        ),
        WallpaperItem(
            id = "still_neon_ronin",
            title = "Phantom Blade Rooftop",
            subtitle = "Cyberpunk anime warrior key visual • Static 4K",
            category = WallpaperCategory.ANIME,
            isLive = false,
            imageRes = R.drawable.img_anime_neon_ronin,
            motionStyle = LiveMotionStyle.NONE,
            accentHex = 0xFFB5179E,
            secondaryHex = 0xFF00E5FF,
            resolutionLabel = "4K UHD",
            tags = listOf("anime", "warrior", "katana", "cyberpunk", "rooftop")
        ),
        WallpaperItem(
            id = "still_shrine_twilight",
            title = "Starlight Shrine Horizon",
            subtitle = "Dreamy twilight clouds & torii mirror • Static 4K",
            category = WallpaperCategory.ANIME,
            isLive = false,
            imageRes = R.drawable.img_anime_sky_shrine,
            motionStyle = LiveMotionStyle.NONE,
            accentHex = 0xFFFF9E64,
            secondaryHex = 0xFF4CC9F0,
            resolutionLabel = "4K UHD",
            tags = listOf("anime", "scenery", "clouds", "stars", "torii", "twilight")
        )
    )

    val defaultLiveWallpaperId: String = "live_tokyo_gtr_rain"

    fun findById(id: String): WallpaperItem =
        allWallpapers.firstOrNull { it.id == id } ?: allWallpapers.first()
}
