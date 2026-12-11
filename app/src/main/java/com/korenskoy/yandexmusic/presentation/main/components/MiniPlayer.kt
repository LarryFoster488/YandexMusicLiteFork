package com.korenskoy.yandexmusic.presentation.main.components

import com.korenskoy.yandexmusic.presentation.hifi.showsExplicit
import com.korenskoy.yandexmusic.presentation.hifi.TrackTitleLine
import androidx.compose.material.icons.rounded.SkipPrevious
import com.korenskoy.yandexmusic.utils.cover
import com.korenskoy.yandexmusic.utils.CoverSize
import androidx.compose.runtime.getValue
import com.korenskoy.yandexmusic.presentation.hifi.HiFiMotion
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.korenskoy.yandexmusic.presentation.hifi.hifiGlass
import com.korenskoy.yandexmusic.R
import com.korenskoy.yandexmusic.data.dto.TrackDetailsDto
import com.korenskoy.yandexmusic.presentation.hifi.HiFi
import com.korenskoy.yandexmusic.presentation.hifi.PlayPauseGlyph
import com.korenskoy.yandexmusic.utils.browserUserAgent
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private val MiniShape = RoundedCornerShape(20.dp)

/** What a drag on the mini-player does. Pure; unit-tested. */
object MiniGesture {
    /** [LOCKED]: a sideways drag while swiping away is off; it moves nothing. */
    enum class Axis { NONE, HORIZONTAL, VERTICAL, LOCKED }
    enum class Outcome { NONE, DISMISS, OPEN }

    /** Sideways past 100 dp dismisses; up past 48 dp opens the player. */
    const val DISMISS_DP = 100f
    const val OPEN_DP = 48f
    const val OPEN_VELOCITY_Y = -450f

    fun axisOf(dx: Float, dy: Float): Axis = when {
        dx == 0f && dy == 0f -> Axis.NONE
        abs(dx) >= abs(dy) -> Axis.HORIZONTAL
        else -> Axis.VERTICAL
    }

    fun outcome(axis: Axis, offsetX: Float, offsetY: Float, density: Float, velocityY: Float = 0f): Outcome = when {
        axis == Axis.HORIZONTAL && abs(offsetX) > DISMISS_DP * density -> Outcome.DISMISS
        axis == Axis.VERTICAL && (-offsetY > OPEN_DP * density * 0.6f || velocityY < OPEN_VELOCITY_Y) -> Outcome.OPEN
        else -> Outcome.NONE
    }
}

/**
 * The floating mini-player: a glass capsule above the tab bar with the cover, the track, a metal
 * play/pause knob and "next". Swipe sideways to dismiss; pull it up and it rises after the finger and
 * opens the full player. [progress] is read only while drawing the
 * hairline at the bottom, so the capsule itself is not recomposed on every progress tick.
 */
@Composable
fun MiniPlayer(
    track: TrackDetailsDto,
    isPlaying: Boolean,
    progress: () -> Long,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    /** "Назад" before "Пуск/Пауза"; null hides it. */
    onPrevClick: (() -> Unit)? = null,
    swipeToDismiss: Boolean = true,
    coverModifier: Modifier = Modifier,
    isBuffering: Boolean = false
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val density = LocalDensity.current
    LaunchedEffect(track.idString) { offsetX.snapTo(0f) }
    val open by androidx.compose.runtime.rememberUpdatedState(onClick)
    val dismiss by androidx.compose.runtime.rememberUpdatedState(onDismiss)
    val swipeToDismissNow by androidx.compose.runtime.rememberUpdatedState(swipeToDismiss)
    val durationMs = (track.durationMs ?: 0L).coerceAtLeast(0L)

    val palette = HiFi.palette
    val miniBorder = if (palette.isDark) Color.White.copy(alpha = 0.12f) else palette.glassBorder
    val progressTrack = if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color(0xFF11141C).copy(alpha = 0.14f)
    val progressFill = MaterialTheme.colorScheme.primary
    val playerColors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
            .graphicsLayer {
                alpha = 1f - (abs(offsetX.value) / (300f * density.density)).coerceIn(0f, 0.8f)
                // Pulled up, the capsule grows a little towards the player it opens
                val lift = (-offsetY.value / (80f * density.density)).coerceIn(0f, 1f)
                scaleX = 1f + 0.04f * lift
                scaleY = 1f + 0.04f * lift
            }
            .hifiGlass(MiniShape, fill = if (palette.isDark) Color(0xF221222B) else Color(0xFFF9F3EC), border = miniBorder)
            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.cd_razvernut_pleer), onClick = onClick)
            .pointerInput(Unit) {
                // The first clear movement decides: sideways dismisses, upwards opens the player
                var axis = MiniGesture.Axis.NONE
                val velocityTracker = VelocityTracker()
                detectDragGestures(
                    onDragStart = {
                        axis = MiniGesture.Axis.NONE
                        velocityTracker.resetTracking()
                    },
                    onDragEnd = {
                        val vy = velocityTracker.calculateVelocity().y
                        when (MiniGesture.outcome(axis, offsetX.value, offsetY.value, density.density, vy)) {
                            MiniGesture.Outcome.DISMISS -> scope.launch {
                                offsetX.animateTo(if (offsetX.value > 0) 1000f else -1000f)
                                dismiss()
                            }
                            MiniGesture.Outcome.OPEN -> {
                                open()
                                scope.launch { offsetY.animateTo(0f, HiFiMotion.spring()) }
                            }
                            MiniGesture.Outcome.NONE -> scope.launch {
                                launch { offsetX.animateTo(0f, HiFiMotion.spring()) }
                                offsetY.animateTo(0f, HiFiMotion.spring())
                            }
                        }
                    },
                    onDragCancel = {
                        velocityTracker.resetTracking()
                        scope.launch {
                            launch { offsetX.animateTo(0f) }
                            offsetY.animateTo(0f)
                        }
                    }
                ) { change, drag ->
                    change.consume()
                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                    if (axis == MiniGesture.Axis.NONE) {
                        axis = MiniGesture.axisOf(drag.x, drag.y)
                        // Sideways does nothing when swiping away is off: a bump in the car must not stop the music
                        if (axis == MiniGesture.Axis.HORIZONTAL && !swipeToDismissNow) axis = MiniGesture.Axis.LOCKED
                    }
                    scope.launch {
                        when (axis) {
                            MiniGesture.Axis.HORIZONTAL -> offsetX.snapTo(offsetX.value + drag.x)
                            // Up follows the finger with resistance, down hardly moves
                            MiniGesture.Axis.VERTICAL -> offsetY.snapTo(
                                (offsetY.value + drag.y * if (offsetY.value + drag.y < 0) 0.6f else 0.15f)
                                    .coerceIn(-120f * density.density, 12f * density.density)
                            )
                            MiniGesture.Axis.NONE, MiniGesture.Axis.LOCKED -> Unit
                        }
                    }
                }
            }
            .drawBehind {
                // Progress hairline along the bottom edge
                if (durationMs > 0 && !track.isRadio) {
                    val fraction = (progress().toFloat() / durationMs).coerceIn(0f, 1f)
                    val inset = 15.dp.toPx()
                    val y = size.height - 2.dp.toPx()
                    val w = size.width - inset * 2
                    drawLine(progressTrack, Offset(inset, y), Offset(inset + w, y), 2.dp.toPx())
                    if (fraction > 0f) drawLine(progressFill, Offset(inset, y), Offset(inset + w * fraction, y), 2.dp.toPx())
                }
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val context = LocalContext.current
            Box(
                modifier = coverModifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (track.isRadio) Color.White else palette.placeholder),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .cover(track.coverUri, CoverSize.Small)
                        .crossfade(true)
                        .apply { if (track.isRadio) browserUserAgent() }
                        .build(),
                    contentDescription = stringResource(R.string.cd_oblozhka),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                TrackTitleLine(
                    title = track.title ?: stringResource(R.string.bez_nazvaniya),
                    explicit = track.showsExplicit,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                if (track.isRadio) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(palette.live))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.mini_player_live), color = palette.textSecondary, fontSize = 13.sp, maxLines = 1)
                    }
                } else {
                    Text(
                        text = track.artists.joinToString { it.name ?: "" }.ifEmpty { stringResource(R.string.player_unknown_artist) },
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            if (onPrevClick != null) {
                IconButton(onClick = onPrevClick, modifier = Modifier.size(44.dp)) {
                    Icon(
                        Icons.Rounded.SkipPrevious,
                        contentDescription = stringResource(if (track.isRadio) R.string.cd_prev_station else R.string.cd_predyduschiy_trek),
                        tint = palette.textPrimary,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }
            val playDescription = stringResource(R.string.cd_vosproizvedenie_ili_pauza)
            FilledTonalIconButton(
                onClick = onPlayPauseClick,
                modifier = Modifier.size(46.dp).semantics { contentDescription = playDescription },
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = playerColors.primaryContainer,
                    contentColor = playerColors.onPrimaryContainer
                )
            ) {
                if (isBuffering) {
                    CircularProgressIndicator(modifier = Modifier.size(23.dp), strokeWidth = 2.dp, color = playerColors.onPrimaryContainer)
                } else {
                    PlayPauseGlyph(isPlaying = isPlaying, size = 23.dp, tint = playerColors.onPrimaryContainer)
                }
            }
            IconButton(onClick = onNextClick, modifier = Modifier.size(44.dp)) {
                Icon(
                    Icons.Rounded.SkipNext,
                    contentDescription = stringResource(if (track.isRadio) R.string.cd_next_station else R.string.cd_sleduyuschiy_trek),
                    tint = palette.textPrimary,
                    modifier = Modifier.size(25.dp)
                )
            }
        }
    }
}
