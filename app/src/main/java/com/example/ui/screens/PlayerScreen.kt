package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.GTranslate
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.ui.viewmodel.MediaViewModel
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    viewModel: MediaViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeItem by viewModel.activePlayerItem.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val progressMs by viewModel.playbackProgressMs.collectAsState()
    val speed by viewModel.playbackSpeed.collectAsState()
    
    val captionsEnabled by viewModel.areCaptionsEnabled.collectAsState()
    val aiTranslationActive by viewModel.isAiTranslationActive.collectAsState()
    val targetLanguage by viewModel.targetLanguage.collectAsState()
    val currentCaption by viewModel.currentActiveCaption.collectAsState()
    val translatingState by viewModel.translatingState.collectAsState()

    var isMuted by remember { mutableStateOf(false) }
    var speedMenuExpanded by remember { mutableStateOf(false) }
    var langMenuExpanded by remember { mutableStateOf(false) }

    val languages = listOf("English", "Spanish", "German", "Japanese", "Hindi", "French", "Portuguese", "Chinese")

    if (activeItem == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Text("No media loaded", color = Color.White)
        }
        return
    }

    val item = activeItem!!
    val totalDurationMs = remember(item.duration) {
        if (item.isLive) 3600000L else parseDurationToMs(item.duration)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = item.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${item.country} • ${item.genre} • Free Stream",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("player_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF060606)
                )
            )
        },
        containerColor = Color(0xFF060606),
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // --- Cinematic Interactive Media Player Viewport ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(Color.Black)
                    .border(1.dp, Color(0x1AFFFFFF))
                    .testTag("player_viewport"),
                contentAlignment = Alignment.Center
            ) {
                // Interactive Moving Video Scene Canvas
                PlayerVisualizerCanvas(
                    isPlaying = isPlaying,
                    genre = item.genre,
                    primaryColorHex = item.primaryColorHex,
                    secondaryColorHex = item.secondaryColorHex
                )

                // Live Streaming Indicator Overlay
                if (item.isLive) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Red)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("LIVE BROADCAST", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // --- High-Contrast Subtitle Text Overlay (Movie Style) ---
                if (captionsEnabled && currentCaption.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp, start = 24.dp, end = 24.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xCC000000))
                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = currentCaption,
                            color = if (aiTranslationActive && item.language.lowercase() != targetLanguage.lowercase()) Color(0xFFFFEB3B) else Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp,
                            modifier = Modifier.testTag("caption_text_label")
                        )
                    }
                }
            }

            // --- Player Timeline / Control Slider Bar ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A0A0A))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                // Time elapsed/remaining row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (item.isLive) "LIVE: " + formatMs(progressMs) else formatMs(progressMs),
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = if (item.isLive) "Endless Stream" else formatMs(totalDurationMs),
                        color = Color.Gray,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                if (item.isLive) {
                    // Live stream has an infinite flowing bar
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .padding(vertical = 1.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color.Red,
                        trackColor = Color(0x22FFFFFF)
                    )
                } else {
                    Slider(
                        value = progressMs.toFloat(),
                        onValueChange = { viewModel.seekTo(it.toLong()) },
                        valueRange = 0f..totalDurationMs.toFloat(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("player_timeline_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = Color(0x22FFFFFF)
                        )
                    )
                }

                // Control buttons row (Rewind, Play, Forward, Mute, Speed)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Speed Controller
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x11FFFFFF))
                                .clickable { speedMenuExpanded = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Speed, contentDescription = "Speed", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${speed}x", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        DropdownMenu(
                            expanded = speedMenuExpanded,
                            onDismissRequest = { speedMenuExpanded = false },
                            modifier = Modifier.background(Color(0xFF1E1E1E))
                        ) {
                            listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s}x", color = Color.White) },
                                    onClick = {
                                        viewModel.setPlaybackSpeed(s)
                                        speedMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Playback actions
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.seekTo((progressMs - 10000).coerceAtLeast(0L)) },
                            enabled = !item.isLive
                        ) {
                            Icon(Icons.Default.FastRewind, contentDescription = "Rewind 10s", tint = if (item.isLive) Color.DarkGray else Color.White, modifier = Modifier.size(24.dp))
                        }

                        IconButton(
                            onClick = { viewModel.togglePlayPause() },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .testTag("play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.Black,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        IconButton(
                            onClick = { viewModel.seekTo((progressMs + 10000).coerceAtMost(totalDurationMs)) },
                            enabled = !item.isLive
                        ) {
                            Icon(Icons.Default.FastForward, contentDescription = "Forward 10s", tint = if (item.isLive) Color.DarkGray else Color.White, modifier = Modifier.size(24.dp))
                        }
                    }

                    // Volume controller toggle
                    IconButton(
                        onClick = { isMuted = !isMuted },
                        modifier = Modifier.testTag("volume_toggle")
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.Default.VolumeMute else Icons.Default.VolumeUp,
                            contentDescription = "Mute Toggle",
                            tint = if (isMuted) Color.Red else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // --- Smart AI Caption & Translations Settings panel ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0x1AFFFFFF))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "AI Feature", tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "AI Smart Subtitle Translators",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "GlobeFlix automatically syncs audio captions and translates non-native content to your target language in real-time.",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Controls Row 1: Enable Captions
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.Subtitles, contentDescription = "Subtitles", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                            Text("Enable On-Screen Captions", color = Color.White, fontSize = 13.sp)
                        }
                        Switch(
                            checked = captionsEnabled,
                            onCheckedChange = { viewModel.toggleCaptions() },
                            modifier = Modifier.testTag("enable_captions_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    // Controls Row 2: AI Translate
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.GTranslate, contentDescription = "Translate", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                            Column {
                                Text("AI Active translation (Gemini API)", color = Color.White, fontSize = 13.sp)
                                if (aiTranslationActive) {
                                    Text("Translates on-the-fly via Gemini 3.5 Flash", color = MaterialTheme.colorScheme.primary, fontSize = 9.sp)
                                }
                            }
                        }
                        Switch(
                            checked = aiTranslationActive,
                            onCheckedChange = { viewModel.toggleAiTranslation() },
                            modifier = Modifier.testTag("ai_translation_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Dropdown selector for Target translation language
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Select Target Translation Language", color = Color.Gray, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1E1E1E))
                                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                                .clickable { langMenuExpanded = true }
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = targetLanguage,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("▼", color = Color.Gray, fontSize = 10.sp)
                            }

                            DropdownMenu(
                                expanded = langMenuExpanded,
                                onDismissRequest = { langMenuExpanded = false },
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .background(Color(0xFF1E1E1E))
                            ) {
                                languages.forEach { lang ->
                                    DropdownMenuItem(
                                        text = { Text(lang, color = Color.White) },
                                        onClick = {
                                            viewModel.selectTargetLanguage(lang)
                                            langMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerVisualizerCanvas(
    isPlaying: Boolean,
    genre: String,
    primaryColorHex: String,
    secondaryColorHex: String
) {
    val infiniteTransition = rememberInfiniteTransition(label = "player_animation")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )

    val primaryColor = Color(android.graphics.Color.parseColor(primaryColorHex))
    val secondaryColor = Color(android.graphics.Color.parseColor(secondaryColorHex))

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Draw deep ambient cinema glow background
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(primaryColor, secondaryColor)
            )
        )

        // Draw genre-specific moving elements
        if (isPlaying) {
            when {
                genre.contains("Romance", ignoreCase = true) -> {
                    // Draw flowing, romantic sine waves
                    val path = Path()
                    path.moveTo(0f, height / 2f)
                    for (x in 0..width.toInt() step 5) {
                        val y = (height / 2f) + sin((x / 120f) + waveOffset) * 25f
                        path.lineTo(x.toFloat(), y)
                    }
                    drawPath(path, Color(0x66FF1744), style = Stroke(width = 4.dp.toPx()))

                    val path2 = Path()
                    path2.moveTo(0f, height * 0.6f)
                    for (x in 0..width.toInt() step 5) {
                        val y = (height * 0.6f) + sin((x / 180f) - waveOffset) * 15f
                        path2.lineTo(x.toFloat(), y)
                    }
                    drawPath(path2, Color(0x33FFB300), style = Stroke(width = 3.dp.toPx()))
                }
                genre.contains("Sci-Fi", ignoreCase = true) -> {
                    // Draw neon hacker green matrix vertical falling stream lines
                    val pulse = sin(waveOffset) * 10f
                    for (i in 1..8) {
                        val x = (width / 9) * i
                        val topY = (height / 3) + pulse
                        val bottomY = (height * 0.7f) - pulse
                        drawLine(
                            color = Color(0x4D00E5FF),
                            start = Offset(x, topY),
                            end = Offset(x, bottomY),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                }
                genre.contains("News", ignoreCase = true) -> {
                    // News anchor desk & global network grid lines
                    val xPos = (width / 2) + sin(waveOffset) * 50f
                    drawCircle(
                        color = Color(0x1A00E5FF),
                        radius = 120.dp.toPx(),
                        center = Offset(width / 2f, height / 2f)
                    )
                    drawCircle(
                        color = Color(0x33FFFFFF),
                        radius = 6.dp.toPx(),
                        center = Offset(xPos, height / 2f)
                    )
                }
                else -> {
                    // Standard cinematic abstract dynamic waveforms
                    val path = Path()
                    path.moveTo(0f, height / 2f)
                    for (x in 0..width.toInt() step 10) {
                        val y = (height / 2f) + sin((x / 100f) + waveOffset) * 35f
                        path.lineTo(x.toFloat(), y)
                    }
                    drawPath(path, Color(0x33FFFFFF), style = Stroke(width = 2.5.dp.toPx()))
                }
            }
        } else {
            // Paused state: simple horizontal steady timeline indicator
            drawLine(
                color = Color(0x33FFFFFF),
                start = Offset(0f, height / 2f),
                end = Offset(width, height / 2f),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}

fun formatMs(ms: Long): String {
    val totalSecs = ms / 1000
    val h = totalSecs / 3600
    val m = (totalSecs % 3600) / 60
    val s = totalSecs % 60
    return if (h > 0) {
        String.format("%02d:%02d:%02d", h, m, s)
    } else {
        String.format("%02d:%02d", m, s)
    }
}

fun parseDurationToMs(duration: String): Long {
    return when {
        duration.contains("h") && duration.contains("m") -> {
            val h = duration.substringBefore("h").trim().toLongOrNull() ?: 0L
            val m = duration.substringAfter("h").substringBefore("m").trim().toLongOrNull() ?: 0L
            (h * 3600 + m * 60) * 1000L
        }
        duration.contains("m") -> {
            val m = duration.substringBefore("m").trim().toLongOrNull() ?: 0L
            m * 60 * 1000L
        }
        else -> 60000L // Default mock 1 minute
    }
}
