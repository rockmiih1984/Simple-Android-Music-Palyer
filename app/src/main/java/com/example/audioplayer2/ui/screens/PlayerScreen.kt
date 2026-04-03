package com.example.audioplayer2.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.audioplayer2.model.AudioTrack
import com.example.audioplayer2.service.PlayerState
import com.example.audioplayer2.ui.theme.*
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun PlayerScreen(
    playerState: PlayerState,
    allTracks: List<AudioTrack>,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onShuffleToggle: () -> Unit,
    onRepeatToggle: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTrack = playerState.currentTrack
    val currentPosition = playerState.currentPosition
    val duration = playerState.duration
    val progress = if (duration > 0) currentPosition.toFloat() / duration else 0f
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Voltar",
                        tint = TextPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                Text(
                    text = "Now Playing",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                
                IconButton(onClick = { /* Menu */ }) {
                    Icon(
                        imageVector = Icons.Default.MoreHoriz,
                        contentDescription = "Mais opções",
                        tint = TextPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Album Art
            AlbumArt(
                track = currentTrack,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(horizontal = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Track Info
            if (currentTrack != null) {
                Text(
                    text = currentTrack.title,
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = currentTrack.artist,
                        color = TextSecondary,
                        fontSize = 16.sp,
                        maxLines = 1
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Box(
                        modifier = Modifier
                            .background(TextTertiary.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "HQ",
                            color = TextTertiary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Text(
                    text = "Nenhuma música selecionada",
                    color = TextSecondary,
                    fontSize = 16.sp
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Progress Bar with Waveform
            if (currentTrack != null) {
                ProgressBar(
                    progress = progress,
                    currentPosition = currentPosition,
                    duration = duration,
                    onSeek = onSeekTo,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Playback Controls
            PlaybackControls(
                isPlaying = playerState.isPlaying,
                isShuffleEnabled = playerState.isShuffleEnabled,
                repeatMode = playerState.repeatMode,
                onPlayPause = onPlayPause,
                onNext = onNext,
                onPrevious = onPrevious,
                onShuffleToggle = onShuffleToggle,
                onRepeatToggle = onRepeatToggle,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Volume Control
            VolumeControl(
                volume = playerState.volume,
                onVolumeChange = onVolumeChange,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun AlbumArt(
    track: AudioTrack?,
    modifier: Modifier = Modifier
) {
    if (track?.albumArtUri != null) {
        Image(
            painter = rememberAsyncImagePainter(model = track.albumArtUri),
            contentDescription = "Capa do álbum",
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .background(DarkSurface),
            contentScale = ContentScale.Crop
        )
    } else {
        // Placeholder com gradiente
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(PinkAccent, PinkAccentLight, Purple80)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(80.dp)
            )
        }
    }
}

@Composable
fun ProgressBar(
    progress: Float,
    currentPosition: Long,
    duration: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableStateOf(0f) }
    
    val displayProgress = if (isDragging) dragProgress else progress
    
    Column(modifier = modifier) {
        // Waveform visualization
        WaveformVisualizer(
            progress = displayProgress,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        )
        
        // Slider
        Slider(
            value = displayProgress,
            onValueChange = { 
                isDragging = true
                dragProgress = it
            },
            onValueChangeFinished = {
                isDragging = false
                onSeek((dragProgress * duration).toLong())
            },
            colors = SliderDefaults.colors(
                thumbColor = ProgressPink,
                activeTrackColor = ProgressPink,
                inactiveTrackColor = ProgressBackground
            ),
            modifier = Modifier.fillMaxWidth()
        )
        
        // Time labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = AudioTrack.formatDuration(currentPosition),
                color = TextTertiary,
                fontSize = 12.sp
            )
            Text(
                text = AudioTrack.formatDuration(duration),
                color = TextTertiary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun WaveformVisualizer(
    progress: Float,
    modifier: Modifier = Modifier
) {
    // Gerar barras de waveform aleatórias (simulação)
    val barCount = 60
    val bars = remember { List(barCount) { Random.nextFloat() * 0.7f + 0.3f } }
    
    Canvas(modifier = modifier) {
        val barWidth = size.width / (barCount * 2)
        val spacing = barWidth
        
        bars.forEachIndexed { index, heightFactor ->
            val x = index * (barWidth + spacing)
            val isActive = index < barCount * progress
            
            val barHeight = size.height * heightFactor * 0.8f
            val y = (size.height - barHeight) / 2
            
            drawLine(
                color = if (isActive) ProgressPink else ProgressBackground.copy(alpha = 0.5f),
                start = Offset(x, y),
                end = Offset(x, y + barHeight),
                strokeWidth = barWidth,
                alpha = if (isActive) 1f else 0.5f
            )
        }
    }
}

@Composable
fun PlaybackControls(
    isPlaying: Boolean,
    isShuffleEnabled: Boolean,
    @androidx.media3.common.Player.RepeatMode repeatMode: Int,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onShuffleToggle: () -> Unit,
    onRepeatToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Shuffle Button
        ControlButton(
            icon = Icons.Default.Shuffle,
            onClick = onShuffleToggle,
            isActive = isShuffleEnabled,
            modifier = Modifier.size(48.dp)
        )
        
        // Previous Button
        ControlButton(
            icon = Icons.Default.SkipPrevious,
            onClick = onPrevious,
            modifier = Modifier.size(56.dp)
        )
        
        // Play/Pause Button (maior e com destaque)
        PlayPauseButton(
            isPlaying = isPlaying,
            onClick = onPlayPause,
            modifier = Modifier.size(72.dp)
        )
        
        // Next Button
        ControlButton(
            icon = Icons.Default.SkipNext,
            onClick = onNext,
            modifier = Modifier.size(56.dp)
        )
        
        // Repeat Button
        ControlButton(
            icon = when (repeatMode) {
                androidx.media3.common.Player.REPEAT_MODE_ONE -> Icons.Default.RepeatOne
                else -> Icons.Default.Repeat
            },
            onClick = onRepeatToggle,
            isActive = repeatMode != androidx.media3.common.Player.REPEAT_MODE_OFF,
            modifier = Modifier.size(48.dp)
        )
    }
}

@Composable
fun ControlButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false
) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (isActive) IconActive else IconInactive,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(8.dp)
    )
}

@Composable
fun PlayPauseButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Glow effect
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )
    
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Glow background
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(
                    color = PinkAccent.copy(alpha = glowAlpha),
                    shape = CircleShape
                )
        )
        
        // Main button
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(PinkAccent, CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Pausar" else "Reproduzir",
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

@Composable
fun VolumeControl(
    volume: Float,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.VolumeDown,
            contentDescription = null,
            tint = TextTertiary,
            modifier = Modifier.size(20.dp)
        )
        
        Slider(
            value = volume,
            onValueChange = onVolumeChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = TextSecondary,
                activeTrackColor = TextSecondary,
                inactiveTrackColor = ProgressBackground
            ),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        )
        
        Icon(
            imageVector = Icons.Default.VolumeUp,
            contentDescription = null,
            tint = TextTertiary,
            modifier = Modifier.size(20.dp)
        )
    }
}
