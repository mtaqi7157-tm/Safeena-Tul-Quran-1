package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioMode
import com.example.audio.AudioPlaybackState
import com.example.audio.RepeatMode
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.LocalSafeenaColors
import com.example.ui.theme.UrduNastaliqFontFamily
import kotlin.math.cos
import kotlin.math.sin

fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
}

fun shareText(context: Context, subject: String, body: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    context.startActivity(Intent.createChooser(intent, subject))
}

@Composable
fun IslamicGeometricWatermark(
    modifier: Modifier = Modifier,
    lineColor: Color = LocalSafeenaColors.current.goldAccent.copy(alpha = 0.08f)
) {
    Canvas(modifier = modifier) {
        val step = 110.dp.toPx()
        val radius = 28.dp.toPx()
        var y = step / 2
        while (y < size.height + step) {
            var x = step / 2
            while (x < size.width + step) {
                val path = Path()
                for (i in 0 until 8) {
                    val angle = Math.toRadians((i * 45.0))
                    val px = x + radius * cos(angle).toFloat()
                    val py = y + radius * sin(angle).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path = path, color = lineColor, style = Stroke(width = 1.dp.toPx()))
                drawCircle(color = lineColor, radius = radius * 0.42f, center = Offset(x, y), style = Stroke(width = 0.8.dp.toPx()))
                x += step
            }
            y += step
        }
    }
}

@Composable
fun BismillahCard(modifier: Modifier = Modifier) {
    val colors = LocalSafeenaColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.readingPaper,
        border = BorderStroke(1.dp, colors.goldBorder),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                    fontFamily = ArabicQuranFontFamily,
                    fontSize = 26.sp,
                    lineHeight = 42.sp,
                    color = colors.headerGreen,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے",
                fontFamily = UrduNastaliqFontFamily,
                fontSize = 14.sp,
                lineHeight = 26.sp,
                color = colors.readingMutedInk,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafeenaTopAppBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val colors = LocalSafeenaColors.current
    TopAppBar(
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.goldAccent.copy(alpha = 0.95f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate back",
                        tint = Color.White
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colors.headerGreen,
            titleContentColor = Color.White,
            actionIconContentColor = Color.White
        )
    )
}

@Composable
fun PersistentAudioPlayerBar(
    audioState: AudioPlaybackState,
    onTogglePlayPause: () -> Unit,
    onPreviousAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onSeek: (Int) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onCycleRepeat: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!audioState.isVisible) return

    val colors = LocalSafeenaColors.current
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("audio_player_bar"),
        color = colors.headerGreen,
        contentColor = Color.White,
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, colors.goldAccent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.goldAccent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (audioState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = colors.goldAccent,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = "Audio active",
                            tint = colors.goldAccent
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = audioState.currentTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = audioState.errorMessage ?: if (audioState.isLoading) "Loading audio recitation..." else audioState.currentSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (audioState.errorMessage != null) Color(0xFFFFB4AB) else colors.goldAccent.copy(alpha = 0.9f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (audioState.audioMode == AudioMode.AYAH_BY_AYAH) {
                    IconButton(
                        onClick = onPreviousAyah,
                        modifier = Modifier.testTag("audio_prev_button")
                    ) {
                        Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous Ayah", tint = Color.White)
                    }
                }

                IconButton(
                    onClick = onTogglePlayPause,
                    enabled = !audioState.isLoading && audioState.errorMessage == null,
                    modifier = Modifier.testTag("audio_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (audioState.isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                        contentDescription = if (audioState.isPlaying) "Pause audio" else "Play audio",
                        tint = colors.goldAccent,
                        modifier = Modifier.size(34.dp)
                    )
                }

                if (audioState.audioMode == AudioMode.AYAH_BY_AYAH) {
                    IconButton(
                        onClick = onNextAyah,
                        modifier = Modifier.testTag("audio_next_button")
                    ) {
                        Icon(Icons.Filled.SkipNext, contentDescription = "Next Ayah", tint = Color.White)
                    }
                }

                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.KeyboardArrowDown else Icons.Filled.Tune,
                        contentDescription = "Audio controls",
                        tint = Color.White
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("audio_close_button")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close audio player", tint = Color.White.copy(alpha = 0.8f))
                }
            }

            if (audioState.durationMs > 0) {
                Slider(
                    value = audioState.positionMs.toFloat().coerceIn(0f, audioState.durationMs.toFloat()),
                    onValueChange = { onSeek(it.toInt()) },
                    valueRange = 0f..audioState.durationMs.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = colors.goldAccent,
                        activeTrackColor = colors.goldAccent,
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.height(24.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val repeatLabel = when (audioState.repeatMode) {
                            RepeatMode.NONE -> "Repeat: Off"
                            RepeatMode.REPEAT_AYAH -> "Repeat: Ayah"
                            RepeatMode.REPEAT_SURAH -> "Repeat: Surah"
                        }
                        OutlinedButton(
                            onClick = onCycleRepeat,
                            border = BorderStroke(1.dp, colors.goldAccent),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                        ) {
                            Icon(Icons.Filled.Repeat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(repeatLabel, style = MaterialTheme.typography.labelMedium)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { spd ->
                                FilterChip(
                                    selected = audioState.speed == spd,
                                    onClick = { onSpeedChange(spd) },
                                    label = { Text("${spd}x", fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = colors.goldAccent,
                                        selectedLabelColor = colors.headerGreen,
                                        labelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Volume",
                            tint = colors.goldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Slider(
                            value = audioState.volume,
                            onValueChange = onVolumeChange,
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = colors.goldAccent,
                                activeTrackColor = colors.goldAccent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${(audioState.volume * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

fun toArabicDigits(number: Int): String {
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch.isDigit()) arabicDigits[ch - '0'] else ch
    }.joinToString("")
}

@Composable
fun SectionHeaderRow(
    title: String,
    urduTitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = LocalSafeenaColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!urduTitle.isNullOrBlank()) {
                Text(
                    text = urduTitle,
                    fontFamily = UrduNastaliqFontFamily,
                    fontSize = 13.sp,
                    color = colors.readingMutedInk
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, color = colors.goldAccent, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
