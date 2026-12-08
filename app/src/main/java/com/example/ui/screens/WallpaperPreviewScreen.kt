package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MotionPhotosOn
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.WallpaperItem
import com.example.ui.components.WallpaperVisualCanvas
import com.example.ui.theme.CrimsonNitro
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SubtleBorder
import com.example.wallpaper.WallpaperTarget
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperPreviewScreen(
    item: WallpaperItem,
    isFavorite: Boolean,
    isActiveLive: Boolean,
    motionIntensity: Float,
    isApplying: Boolean,
    statusMessage: String?,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onApplyStatic: (WallpaperTarget) -> Unit,
    onActivateLive: () -> Unit,
    onConsumeStatus: () -> Unit
) {
    var showClockOverlay by remember { mutableStateOf(false) }
    var showTargetSheet by remember { mutableStateOf(false) }
    var parallaxX by remember { mutableFloatStateOf(0.5f) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            snackbarHostState.showSnackbar(statusMessage)
            onConsumeStatus()
        }
    }

    val accentColor = Color(item.accentHex)

    Scaffold(
        containerColor = ObsidianBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            )
        }
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(item.id) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        parallaxX = (parallaxX + dragAmount / 900f).coerceIn(0f, 1f)
                    }
                }
        ) {
            WallpaperVisualCanvas(
                item = item,
                animateLive = item.isLive,
                intensity = motionIntensity,
                parallaxX = parallaxX,
                maxDecodeDim = 1600,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle top and bottom atmospheric scrims for legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x88090A0F),
                            0.22f to Color.Transparent,
                            0.62f to Color.Transparent,
                            1.0f to Color(0xE8090A0F)
                        )
                    )
            )

            // Realistic Lock Screen Clock Preview Overlay
            AnimatedVisibility(
                visible = showClockOverlay,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 110.dp)
            ) {
                LockScreenClockMockup()
            }

            // Top floating bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xA6090A0F),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = Color.White
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = if (showClockOverlay) ElectricCyan else Color(0xA6090A0F),
                        border = BorderStroke(
                            1.dp,
                            if (showClockOverlay) ElectricCyan else Color.White.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = { showClockOverlay = !showClockOverlay },
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("toggle_clock_overlay")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessTime,
                                contentDescription = stringResource(R.string.action_toggle_preview_overlay),
                                tint = if (showClockOverlay) ObsidianBackground else Color.White
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0xA6090A0F),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("preview_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = stringResource(
                                    if (isFavorite) R.string.action_unfavorite else R.string.action_favorite
                                ),
                                tint = if (isFavorite) CrimsonNitro else Color.White
                            )
                        }
                    }
                }
            }

            // Bottom Frosted Dock
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xD911131C),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier.widthIn(max = 560.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            if (item.isLive) {
                                LivePulseBadge(
                                    label = item.motionStyle.badgeLabel,
                                    accentColor = accentColor
                                )
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = item.resolutionLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        if (item.isLive) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = onActivateLive,
                                    enabled = !isApplying,
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ElectricCyan,
                                        contentColor = ObsidianBackground
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("set_live_wallpaper_button")
                                ) {
                                    Icon(
                                        imageVector = if (isActiveLive) Icons.Rounded.CheckCircle else Icons.Rounded.MotionPhotosOn,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isActiveLive) "Live Active • Re-apply" else stringResource(R.string.action_set_live_wallpaper),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = { showTargetSheet = true },
                                    enabled = !isApplying,
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.dp, SubtleBorder),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .minimumInteractiveComponentSize()
                                        .testTag("apply_still_button")
                                ) {
                                    if (isApplying) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = ElectricCyan
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Wallpaper,
                                            contentDescription = "Set as static wallpaper",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            Button(
                                onClick = { showTargetSheet = true },
                                enabled = !isApplying,
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricCyan,
                                    contentColor = ObsidianBackground
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("apply_wallpaper_button")
                            ) {
                                if (isApplying) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = ObsidianBackground
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Applying…", fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Wallpaper,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.action_apply_wallpaper),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTargetSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTargetSheet = false },
            containerColor = ObsidianSurface,
            contentColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Apply Wallpaper To",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Text(
                    text = "Choose where you want ${item.title} displayed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))

                WallpaperTargetOption(
                    icon = Icons.Rounded.Home,
                    label = stringResource(R.string.action_home_screen),
                    tag = "apply_home_button",
                    onClick = {
                        showTargetSheet = false
                        onApplyStatic(WallpaperTarget.HOME)
                    }
                )
                WallpaperTargetOption(
                    icon = Icons.Rounded.Lock,
                    label = stringResource(R.string.action_lock_screen),
                    tag = "apply_lock_button",
                    onClick = {
                        showTargetSheet = false
                        onApplyStatic(WallpaperTarget.LOCK)
                    }
                )
                WallpaperTargetOption(
                    icon = Icons.Rounded.Smartphone,
                    label = stringResource(R.string.action_both_screens),
                    tag = "apply_both_button",
                    onClick = {
                        showTargetSheet = false
                        onApplyStatic(WallpaperTarget.BOTH)
                    }
                )
            }
        }
    }
}

@Composable
private fun WallpaperTargetOption(
    icon: ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = ElectricCyan)
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = label, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun LockScreenClockMockup() {
    val now = remember { Date() }
    val timeText = remember(now) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(now) }
    val dateText = remember(now) { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(now) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = dateText,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.92f)
        )
        Text(
            text = timeText,
            fontSize = 72.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            letterSpacing = (-2).sp
        )
    }
}
