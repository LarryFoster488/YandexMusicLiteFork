package com.korenskoy.yandexmusic.presentation.hifi

import com.korenskoy.yandexmusic.utils.CoverSize
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import kotlin.math.max

/** Clean surfaces: grain is deliberately disabled in this visual variant. */
@Suppress("UNUSED_PARAMETER")
fun Modifier.hifiGrain(enabled: Boolean, alpha: Float = 0.5f): Modifier = this

/**
 * The living background of every page: the app tint as a soft glow (or, on Android 12+ outside light
 * mode, the real cover blurred), a vignette and film grain. Static: drawn once, then only when the
 * tint changes, so it costs nothing while scrolling.
 *
 * [glowCenter] is a fraction of the size; [bottomFade] darkens the lower part for overlays.
 */
@Composable
fun HiFiBackdrop(
    modifier: Modifier = Modifier,
    tint: ArtworkTint = LocalArtworkTint.current,
    coverUrl: String? = null,
    glowCenter: Offset = Offset(0.5f, 0.24f),
    intensity: Float = 1f,
    bottomFade: Boolean = true
) {
    val lite = LocalHiFiLite.current
    val palette = HiFi.palette
    val liveBlur = !lite && coverUrl != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.ground)
    ) {
        if (liveBlur) {
            val context = LocalContext.current
            AsyncImage(
                // The small cover, shared with the mini-player and the rows: it is blurred anyway
                model = ImageRequest.Builder(context).data(coverUrl).size(CoverSize.Small.px).memoryCacheKey(CoverSize.Small.memoryKey(coverUrl)).build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = (if (palette.isDark) 0.25f else 0.14f) * intensity }
                    .blur(72.dp, BlurredEdgeTreatment.Rectangle)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val maxDim = max(size.width, size.height)
                    val center = Offset(size.width * glowCenter.x, size.height * glowCenter.y)
                    val glowAlpha = if (palette.isDark) {
                        if (liveBlur) 0.32f else 0.52f
                    } else {
                        if (liveBlur) 0.14f else 0.22f
                    }
                    val secondAlpha = if (palette.isDark) 0.22f else 0.12f
                    val glow = Brush.radialGradient(
                        colors = listOf(
                            tint.primary.copy(alpha = glowAlpha * intensity),
                            tint.primary.copy(alpha = glowAlpha * 0.3f * intensity),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxDim * 0.72f
                    )
                    val second = Brush.radialGradient(
                        colors = listOf(tint.secondary.copy(alpha = secondAlpha * intensity), Color.Transparent),
                        center = Offset(size.width * (1f - glowCenter.x * 0.3f), size.height * (glowCenter.y + 0.32f)),
                        radius = maxDim * 0.5f
                    )
                    val vignette = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Transparent, palette.ground.copy(alpha = if (palette.isDark) 0.82f else 0.65f)),
                        center = Offset(size.width * 0.5f, size.height * 0.36f),
                        radius = maxDim * 0.85f
                    )
                    val fade = Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.55f to Color.Transparent,
                        1f to palette.ground.copy(alpha = if (palette.isDark) 0.92f else 0.88f)
                    )
                    onDrawBehind {
                        drawRect(glow)
                        drawRect(second)
                        drawRect(vignette)
                        if (palette.isDark) drawRect(Color.Black.copy(alpha = 0.24f))
                        if (bottomFade) drawRect(fade)
                    }
                }
                .hifiGrain(enabled = !lite, alpha = if (palette.isDark) 0.45f else 0.18f)
        )
    }
}
