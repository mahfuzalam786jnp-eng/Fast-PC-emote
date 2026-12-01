package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.VideoView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.example.R
import com.example.model.AppLinksConfig
import com.example.model.Emote
import com.example.model.EmoteRarity
import com.example.model.PreviewMediaType
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlatePanel
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YouTubeRed
import kotlin.math.cos
import kotlin.math.sin

fun stageDrawableRes(preset: String): Int {
    return when (preset.lowercase()) {
        "legendary_aura" -> R.drawable.img_emote_legendary_aura
        "tactical_dance" -> R.drawable.img_emote_tactical_dance
        "hero_stage" -> R.drawable.img_hero_stage_banner
        else -> R.drawable.img_emote_victory_pro
    }
}

@Composable
fun rememberGifImageLoader(): ImageLoader {
    val context = LocalContext.current
    return remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }
}

@Composable
fun EmoteThumbnailArtwork(
    emote: Emote,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val gifImageLoader = rememberGifImageLoader()
    val effectiveUrl = emote.thumbnailUrl.ifBlank {
        if (emote.mediaTypeEnum() == PreviewMediaType.GIF || emote.mediaTypeEnum() == PreviewMediaType.IMAGE) {
            emote.previewUrl
        } else {
            ""
        }
    }

    if (effectiveUrl.isNotBlank()) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(effectiveUrl)
                .crossfade(true)
                .build(),
            imageLoader = gifImageLoader,
            contentDescription = emote.name,
            contentScale = contentScale,
            placeholder = painterResource(stageDrawableRes(emote.stagePreset)),
            error = painterResource(stageDrawableRes(emote.stagePreset)),
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(stageDrawableRes(emote.stagePreset)),
            contentDescription = emote.name,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
fun EmoteStagePlayer(
    emote: Emote,
    isPlaying: Boolean,
    isLooping: Boolean,
    playbackSpeed: Float,
    isFavorite: Boolean,
    onTogglePlayPause: () -> Unit,
    onToggleLoop: () -> Unit,
    onCycleSpeed: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShareEmote: () -> Unit,
    onOpenFullscreen: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    stageHeight: Dp = 260.dp
) {
    val context = LocalContext.current
    val rarity = emote.rarityEnum()
    val mediaType = emote.mediaTypeEnum()
    val gifImageLoader = rememberGifImageLoader()
    val hasExternalUrl = emote.previewUrl.isNotBlank()

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = CharcoalSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, rarity.accentColor.copy(alpha = 0.75f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stageHeight)
                    .background(ObsidianBlack)
            ) {
                // Atmospheric stage backdrop
                Image(
                    painter = painterResource(R.drawable.img_hero_stage_banner),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.32f)
                )

                // Active media playback engine
                when {
                    mediaType == PreviewMediaType.VIDEO && hasExternalUrl -> {
                        EmoteVideoStage(
                            videoUriString = emote.previewUrl,
                            isPlaying = isPlaying,
                            isLooping = isLooping,
                            fallbackPreset = emote.stagePreset,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    (mediaType == PreviewMediaType.GIF || mediaType == PreviewMediaType.IMAGE) && hasExternalUrl -> {
                        val pulseScale = if (isPlaying) 1.04f else 1.0f
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(emote.previewUrl)
                                .crossfade(true)
                                .build(),
                            imageLoader = gifImageLoader,
                            contentDescription = emote.name,
                            contentScale = ContentScale.Fit,
                            placeholder = painterResource(stageDrawableRes(emote.stagePreset)),
                            error = painterResource(stageDrawableRes(emote.stagePreset)),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                                .graphicsLayer {
                                    scaleX = pulseScale
                                    scaleY = pulseScale
                                }
                        )
                    }
                    else -> {
                        KineticStageCanvas(
                            emote = emote,
                            isPlaying = isPlaying,
                            isLooping = isLooping,
                            playbackSpeed = playbackSpeed,
                            rarityColor = rarity.accentColor,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Tactical HUD corner overlay + gradient scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.5f),
                                    Color.Transparent,
                                    ObsidianBlack.copy(alpha = 0.85f)
                                )
                            )
                        )
                )

                // Top HUD badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RarityBadge(rarity = rarity)
                        Surface(
                            color = ObsidianBlack.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, TacticalBorder)
                        ) {
                            Text(
                                text = emote.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = if (isPlaying) NeonGreen.copy(alpha = 0.18f) else SlatePanel.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isPlaying) NeonGreen else TacticalBorder
                            )
                        ) {
                            Text(
                                text = if (isPlaying) "LIVE ${playbackSpeed}X" else "PAUSED",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isPlaying) NeonGreen else TextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        if (onOpenFullscreen != null) {
                            IconButton(
                                onClick = onOpenFullscreen,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ObsidianBlack.copy(alpha = 0.78f))
                                    .border(1.dp, TacticalBorder, RoundedCornerShape(6.dp))
                                    .testTag("stage_fullscreen_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Fullscreen,
                                    contentDescription = stringResource(R.string.action_fullscreen),
                                    tint = GoldAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Emote Name & Description inside Stage
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Text(
                        text = emote.name.uppercase(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (emote.description.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = emote.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Gaming Control Deck
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlatePanel)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onTogglePlayPause,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("stage_play_pause_button"),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonGreen,
                            contentColor = ObsidianBlack
                        )
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = stringResource(
                                if (isPlaying) R.string.action_pause else R.string.action_play
                            ),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isPlaying) "PAUSE" else "PLAY",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleLoop,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("stage_loop_button"),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isLooping) GoldAccent else TacticalBorder
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isLooping) GoldAccent.copy(alpha = 0.14f) else Color.Transparent,
                            contentColor = if (isLooping) GoldAccent else TextSecondary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Loop,
                            contentDescription = stringResource(R.string.action_loop),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isLooping) "LOOP" else "1X",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    OutlinedButton(
                        onClick = onCycleSpeed,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("stage_speed_button"),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, TacticalBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Speed,
                            contentDescription = "Playback speed",
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${playbackSpeed}x",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("stage_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = stringResource(R.string.action_favorite),
                            tint = if (isFavorite) GoldAccent else TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onShareEmote,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("stage_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(R.string.action_share_emote),
                            tint = NeonGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KineticStageCanvas(
    emote: Emote,
    isPlaying: Boolean,
    isLooping: Boolean,
    playbackSpeed: Float,
    rarityColor: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "emote_stage_motion")
    val durationMs = ((2600f / playbackSpeed).toInt()).coerceIn(900, 5000)

    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = if (isLooping) RepeatMode.Restart else RepeatMode.Reverse
        ),
        label = "phase"
    )
    val bounce by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (durationMs / 2).coerceAtLeast(500), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    val activePhase = if (isPlaying) phase else 0.2f
    val activeBounce = if (isPlaying) bounce else 0f

    val translateY = when (emote.stagePreset) {
        "tactical_dance" -> activeBounce * 10f
        "legendary_aura" -> -kotlin.math.abs(activeBounce) * 12f
        else -> activeBounce * 7f
    }
    val rotationZVal = when (emote.stagePreset) {
        "tactical_dance" -> activeBounce * 4.5f
        "legendary_aura" -> activeBounce * 2.2f
        else -> activeBounce * 1.5f
    }
    val scaleVal = when (emote.stagePreset) {
        "legendary_aura" -> 1.02f + kotlin.math.abs(activeBounce) * 0.06f
        "tactical_dance" -> 1.0f + (activeBounce + 1f) * 0.03f
        else -> 1.01f + kotlin.math.abs(activeBounce) * 0.04f
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Hologram floor rings & particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.52f)
            val maxRadius = size.minDimension * 0.42f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        rarityColor.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxRadius * 1.35f
                ),
                center = center,
                radius = maxRadius * 1.35f
            )

            // Rotating segmented tactical rings
            val angleDeg = activePhase * 360f
            drawArc(
                color = rarityColor.copy(alpha = 0.65f),
                startAngle = angleDeg,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(center.x - maxRadius, center.y - maxRadius),
                size = androidx.compose.ui.geometry.Size(maxRadius * 2, maxRadius * 2),
                style = Stroke(width = 3.dp.toPx())
            )
            drawArc(
                color = NeonGreen.copy(alpha = 0.5f),
                startAngle = -angleDeg + 180f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(center.x - maxRadius * 0.82f, center.y - maxRadius * 0.82f),
                size = androidx.compose.ui.geometry.Size(maxRadius * 1.64f, maxRadius * 1.64f),
                style = Stroke(width = 2.dp.toPx())
            )

            // Orbiting energy sparks
            for (i in 0 until 8) {
                val theta = (activePhase * Math.PI * 2.0) + (i * Math.PI / 4.0)
                val r = maxRadius * (0.72f + (i % 3) * 0.16f)
                val px = center.x + (cos(theta) * r).toFloat()
                val py = center.y + (sin(theta) * r * 0.55f).toFloat()
                drawCircle(
                    color = if (i % 2 == 0) rarityColor else NeonGreen,
                    radius = if (i % 2 == 0) 3.5.dp.toPx() else 2.5.dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }

        Image(
            painter = painterResource(stageDrawableRes(emote.stagePreset)),
            contentDescription = emote.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 14.dp)
                .graphicsLayer {
                    translationY = translateY
                    rotationZ = rotationZVal
                    scaleX = scaleVal
                    scaleY = scaleVal
                }
        )
    }
}

@Composable
private fun EmoteVideoStage(
    videoUriString: String,
    isPlaying: Boolean,
    isLooping: Boolean,
    fallbackPreset: String,
    modifier: Modifier = Modifier
) {
    var hasError by remember(videoUriString) { mutableStateOf(false) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    if (hasError) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(stageDrawableRes(fallbackPreset)),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                color = ObsidianBlack.copy(alpha = 0.8f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Text(
                    text = "Unable to stream video URL",
                    color = CrimsonError,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        return
    }

    AndroidView(
        factory = { ctx ->
            VideoView(ctx).apply {
                setVideoURI(Uri.parse(videoUriString))
                setOnPreparedListener { mp ->
                    mp.isLooping = isLooping
                    if (isPlaying) start()
                }
                setOnErrorListener { _, _, _ ->
                    hasError = true
                    true
                }
                videoViewRef = this
            }
        },
        update = { view ->
            if (isPlaying && !view.isPlaying) {
                runCatching { view.start() }
            } else if (!isPlaying && view.isPlaying) {
                runCatching { view.pause() }
            }
        },
        modifier = modifier
    )

    DisposableEffect(videoUriString) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
        }
    }
}

@Composable
fun RarityBadge(
    rarity: EmoteRarity,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = rarity.accentColor.copy(alpha = 0.16f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, rarity.accentColor.copy(alpha = 0.8f))
    ) {
        Text(
            text = rarity.label,
            style = MaterialTheme.typography.labelSmall,
            color = rarity.accentColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun TelegramPaperPlaneIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val plane = Path().apply {
            moveTo(w * 0.92f, h * 0.14f)
            lineTo(w * 0.08f, h * 0.48f)
            lineTo(w * 0.40f, h * 0.60f)
            lineTo(w * 0.78f, h * 0.28f)
            lineTo(w * 0.50f, h * 0.66f)
            lineTo(w * 0.76f, h * 0.86f)
            close()
        }
        drawPath(path = plane, color = tint)
    }
}

@Composable
fun YouTubePlayBadgeIcon(
    badgeColor: Color = YouTubeRed,
    playTint: Color = Color.White,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = badgeColor,
            topLeft = Offset(0f, h * 0.14f),
            size = androidx.compose.ui.geometry.Size(w, h * 0.72f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.22f, w * 0.22f)
        )
        val triangle = Path().apply {
            moveTo(w * 0.40f, h * 0.34f)
            lineTo(w * 0.68f, h * 0.50f)
            lineTo(w * 0.40f, h * 0.66f)
            close()
        }
        drawPath(path = triangle, color = playTint)
    }
}

@Composable
fun TelegramSupportButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .testTag("telegram_support_button"),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = TelegramBlue.copy(alpha = 0.18f),
            contentColor = Color.White
        ),
        border = BorderStroke(1.dp, TelegramBlue)
    ) {
        TelegramPaperPlaneIcon(
            tint = TelegramBlue,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.btn_telegram_support),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun WatchOnYouTubeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .testTag("watch_youtube_button"),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = YouTubeRed.copy(alpha = 0.18f),
            contentColor = Color.White
        ),
        border = BorderStroke(1.dp, YouTubeRed)
    ) {
        YouTubePlayBadgeIcon(
            badgeColor = YouTubeRed,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.btn_watch_youtube),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun launchExternalCommunityLink(
    context: Context,
    rawUrl: String,
    onNotConfigured: () -> Unit,
    onLaunchError: (String) -> Unit
) {
    if (!AppLinksConfig.isConfiguredUrl(rawUrl)) {
        onNotConfigured()
        return
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl.trim())).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(intent)
    }.onFailure {
        onLaunchError("No app or browser available to open this link.")
    }
}

fun shareEmoteIntent(context: Context, emote: Emote) {
    val shareText = buildString {
        append("Check out \"${emote.name}\" [${emote.rarity}] in FAST EMOTE!")
        if (emote.description.isNotBlank()) {
            append("\n${emote.description}")
        }
        if (emote.previewUrl.isNotBlank()) {
            append("\nPreview: ${emote.previewUrl}")
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "FAST EMOTE - ${emote.name}")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Share Emote"))
}

@Composable
fun UnconfiguredLinkDialog(
    channelLabel: String,
    placeholderText: String,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onOpenAdminPanel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedCard,
        titleContentColor = GoldAccent,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = "$channelLabel Link Pending",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Current slot value: $placeholderText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Text(
                    text = if (isAdmin) {
                        "Open the Admin Command Panel to set your official $channelLabel URL."
                    } else {
                        "An authorized FAST EMOTE admin has not configured the official $channelLabel URL yet."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            if (isAdmin) {
                Button(
                    onClick = {
                        onDismiss()
                        onOpenAdminPanel()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = ObsidianBlack
                    )
                ) {
                    Text("CONFIGURE IN ADMIN")
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("OK", color = NeonGreen)
                }
            }
        },
        dismissButton = {
            if (isAdmin) {
                TextButton(onClick = onDismiss) {
                    Text("CLOSE", color = TextSecondary)
                }
            }
        }
    )
}

@Composable
fun TacticalLoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CircularProgressIndicator(
                color = NeonGreen,
                trackColor = TacticalBorder,
                strokeWidth = 3.dp,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = stringResource(R.string.loading_arena),
                style = MaterialTheme.typography.labelLarge,
                color = GoldAccent
            )
        }
    }
}

@Composable
fun TacticalErrorScreen(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = SlatePanel,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = CrimsonError,
                    modifier = Modifier.size(42.dp)
                )
                Text(
                    text = "ARENA SYNC INTERRUPTED",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = ObsidianBlack
                    )
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.error_retry).uppercase())
                }
            }
        }
    }
}

@Composable
fun TacticalEmptyState(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SlatePanel,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, TacticalBorder)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(NeonGreen.copy(alpha = 0.12f))
                    .border(1.dp, NeonGreen.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = NeonGreen,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = ObsidianBlack
                    )
                ) {
                    Text(actionLabel.uppercase(), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun EmoteCompactCard(
    emote: Emote,
    isFavorite: Boolean,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rarity = emote.rarityEnum()
    val borderColor = when {
        isSelected -> NeonGreen
        else -> rarity.accentColor.copy(alpha = 0.45f)
    }
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("emote_card_${emote.id}"),
        color = if (isSelected) ElevatedCard else SlatePanel,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .background(ObsidianBlack)
            ) {
                EmoteThumbnailArtwork(
                    emote = emote,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.85f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RarityBadge(rarity = rarity)
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(ObsidianBlack.copy(alpha = 0.7f))
                            .testTag("fav_toggle_${emote.id}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = stringResource(R.string.action_favorite),
                            tint = if (isFavorite) GoldAccent else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Trending / New tag
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (emote.trendingFlag) {
                        MiniStatusChip("HOT", NeonGreen)
                    }
                    if (emote.newFlag) {
                        MiniStatusChip("NEW", GoldAccent)
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = emote.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = emote.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun MiniStatusChip(label: String, accent: Color) {
    Surface(
        color = accent.copy(alpha = 0.22f),
        shape = RoundedCornerShape(3.dp),
        border = BorderStroke(0.75.dp, accent)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}
