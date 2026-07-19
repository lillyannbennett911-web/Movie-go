package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.draw.scale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.ui.viewmodel.MediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MediaViewModel,
    onNavigateToPlayer: () -> Unit,
    onNavigateToDownloads: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOffline by viewModel.isOfflineSimulated.collectAsState()
    val localDownloads by viewModel.localDownloads.collectAsState()
    val dynamicCatalog by viewModel.dynamicCatalog.collectAsState()
    val onlineSearchState by viewModel.onlineSearchState.collectAsState()
    
    var searchQuery by remember { mutableStateOf("") }
    
    // Filtered items based on Offline mode and Search
    val filteredCatalog = remember(isOffline, searchQuery, localDownloads, dynamicCatalog) {
        val baseList = if (isOffline) localDownloads else dynamicCatalog
        if (searchQuery.isBlank()) {
            baseList
        } else {
            baseList.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.genre.contains(searchQuery, ignoreCase = true) ||
                        it.country.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "GlobeFlix",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("app_logo_title")
                        )
                    }
                },
                actions = {
                    // Simulated Offline mode switch
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isOffline) Color(0x33FFB300) else Color(0x11FFFFFF)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (isOffline) Icons.Default.CloudOff else Icons.Default.Wifi,
                            contentDescription = if (isOffline) "Offline" else "Online",
                            tint = if (isOffline) Color(0xFFFFB300) else Color(0xFF4CAF50),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isOffline) "Offline" else "Online",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isOffline) Color(0xFFFFB300) else Color(0xFF4CAF50)
                        )
                        Switch(
                            checked = isOffline,
                            onCheckedChange = { viewModel.setOfflineMode(it) },
                            modifier = Modifier
                                .scale(0.7f)
                                .testTag("offline_toggle"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFFFFB300),
                                checkedTrackColor = Color(0x4DFFB300),
                                uncheckedThumbColor = Color(0xFF4CAF50),
                                uncheckedTrackColor = Color(0x4D4CAF50)
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0D0D0D)
                )
            )
        },
        containerColor = Color(0xFF0D0D0D)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("search_bar"),
                placeholder = { Text("Search global movies, shows, genres...", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color(0x33FFFFFF),
                    focusedContainerColor = Color(0xFF141414),
                    unfocusedContainerColor = Color(0xFF141414),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // YouTube Free Movie Request Panel (Only available when online)
            if (!isOffline) {
                var requestInput by remember { mutableStateOf("") }
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("online_request_card"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1424)), // Majestic Purple tint representing AI / online streaming
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0x33B39DDB))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Online Stream Finder",
                                tint = Color(0xFFCE93D8),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "YouTube Online Stream Finder",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFCE93D8).copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "GEMINI AI POWERED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFCE93D8)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Search for free movies/shows (e.g. Bloodhounds, True Beauty, or classics). We'll find public YouTube streams and generate translations instantly!",
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            lineHeight = 15.sp
                        )
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = requestInput,
                                onValueChange = { requestInput = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("request_input_field"),
                                placeholder = { Text("Enter movie or TV show name...", color = Color.Gray, fontSize = 12.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFCE93D8),
                                    unfocusedBorderColor = Color(0x33CE93D8),
                                    focusedContainerColor = Color(0xFF110D16),
                                    unfocusedContainerColor = Color(0xFF110D16),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            
                            Button(
                                onClick = {
                                    if (requestInput.isNotBlank()) {
                                        viewModel.searchAndRequestFreeMovie(requestInput)
                                    }
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("find_stream_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFCE93D8),
                                    contentColor = Color(0xFF110D16)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp)
                            ) {
                                Text("Find", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                        
                        // Online Search Results State Handler
                        AnimatedVisibility(
                            visible = onlineSearchState !is MediaViewModel.OnlineSearchState.Idle,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(modifier = Modifier.padding(top = 12.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color(0x22CE93D8))
                                        .padding(bottom = 12.dp)
                                )
                                
                                when (val state = onlineSearchState) {
                                    is MediaViewModel.OnlineSearchState.Searching -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 12.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                color = Color(0xFFCE93D8),
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "Searching public streams...",
                                                color = Color.LightGray,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                    is MediaViewModel.OnlineSearchState.Success -> {
                                        val item = state.mediaItem
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("stream_result_card"),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF110D16)),
                                            border = BorderStroke(1.dp, Color(0x33CE93D8))
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    // Beautiful Badge showing the Language/Country
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(Color(0xFFCE93D8).copy(alpha = 0.2f))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = item.language.uppercase(),
                                                            color = Color(0xFFCE93D8),
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "${item.year} • ${item.duration}",
                                                        color = Color.Gray,
                                                        fontSize = 11.sp
                                                    )
                                                    Spacer(modifier = Modifier.weight(1f))
                                                    IconButton(
                                                        onClick = { viewModel.clearOnlineSearch() },
                                                        modifier = Modifier.size(24.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Close,
                                                            contentDescription = "Dismiss",
                                                            tint = Color.Gray,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                                
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = item.title,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    fontSize = 14.sp
                                                )
                                                Text(
                                                    text = item.genre,
                                                    color = Color(0xFFCE93D8),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(vertical = 2.dp)
                                                )
                                                Text(
                                                    text = item.description,
                                                    color = Color.LightGray,
                                                    fontSize = 11.sp,
                                                    maxLines = 3,
                                                    overflow = TextOverflow.Ellipsis,
                                                    lineHeight = 15.sp
                                                )
                                                
                                                Spacer(modifier = Modifier.height(10.dp))
                                                
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Button(
                                                        onClick = {
                                                            viewModel.addDynamicItem(item)
                                                            viewModel.selectPlayerItem(item)
                                                            onNavigateToPlayer()
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCE93D8)),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(36.dp)
                                                            .testTag("stream_watch_button"),
                                                        shape = RoundedCornerShape(6.dp),
                                                        contentPadding = PaddingValues(vertical = 4.dp)
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(
                                                                imageVector = Icons.Default.PlayArrow,
                                                                contentDescription = "Watch Now",
                                                                tint = Color(0xFF110D16),
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Watch", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF110D16))
                                                        }
                                                    }
                                                    
                                                    val downloadedIds = localDownloads.map { it.id }
                                                    val isDownloaded = item.id in downloadedIds
                                                    val isDownloading = viewModel.downloadingProgress.containsKey(item.id)
                                                    
                                                    Button(
                                                        onClick = {
                                                            viewModel.addDynamicItem(item)
                                                            if (!isDownloaded && !isDownloading) {
                                                                viewModel.downloadItem(item)
                                                            }
                                                        },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = if (isDownloaded) Color(0xFF4CAF50) else Color(0x33CE93D8)
                                                        ),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(36.dp)
                                                            .testTag("stream_download_button"),
                                                        shape = RoundedCornerShape(6.dp),
                                                        contentPadding = PaddingValues(vertical = 4.dp),
                                                        enabled = !isDownloading
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(
                                                                imageVector = if (isDownloaded) Icons.Default.Check else Icons.Default.ArrowDownward,
                                                                contentDescription = "Download Offline",
                                                                tint = if (isDownloaded) Color.White else Color(0xFFCE93D8),
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text(
                                                                text = when {
                                                                    isDownloaded -> "Saved"
                                                                    isDownloading -> "${viewModel.downloadingProgress[item.id]}%"
                                                                    else -> "Download"
                                                                },
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 11.sp,
                                                                color = if (isDownloaded) Color.White else Color(0xFFCE93D8)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    is MediaViewModel.OnlineSearchState.Error -> {
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF261014)),
                                            border = BorderStroke(1.dp, Color(0x33FF5252))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Warning,
                                                    contentDescription = "Error",
                                                    tint = Color(0xFFFF5252),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = state.message,
                                                    color = Color(0xFFFF8A80),
                                                    fontSize = 12.sp,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                IconButton(
                                                    onClick = { viewModel.clearOnlineSearch() },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Dismiss",
                                                        tint = Color.Gray,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    else -> {}
                                }
                            }
                        }
                    }
                }
            }

            // Offline Mode Banner
            AnimatedVisibility(
                visible = isOffline,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF261900)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = "Offline Mode",
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Offline Mode Active",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFB300),
                                fontSize = 14.sp
                            )
                            Text(
                                "Showing downloaded media only. Playback is 100% available without internet.",
                                color = Color.LightGray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            if (filteredCatalog.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = "No results",
                            tint = Color.DarkGray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (isOffline) "No Local Downloads Yet" else "No matching items found",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isOffline) "Switch to Online mode to browse and download from our global free movie catalog."
                            else "Try searching for another keyword or genre.",
                            color = Color.Gray,
                            fontSize = 13.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        if (isOffline) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.setOfflineMode(false) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Go Online")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    // Featured Hero Section (only shown when not searching)
                    if (searchQuery.isBlank() && !isOffline) {
                        val featured = dynamicCatalog.firstOrNull()
                        if (featured != null) {
                            item {
                                HeroBanner(
                                    item = featured,
                                    viewModel = viewModel,
                                    onPlayClick = {
                                        viewModel.selectPlayerItem(featured)
                                        onNavigateToPlayer()
                                    }
                                )
                            }
                        }
                    }

                    // Categorized media blocks
                    val movies = filteredCatalog.filter { it.type == MediaType.MOVIE }
                    val shows = filteredCatalog.filter { it.type == MediaType.SHOW }
                    val liveStreams = filteredCatalog.filter { it.type == MediaType.LIVESTREAM }

                    if (liveStreams.isNotEmpty()) {
                        item {
                            CategoryRow(
                                title = "Global Live Streams",
                                items = liveStreams,
                                viewModel = viewModel,
                                onPlayItem = { item ->
                                    viewModel.selectPlayerItem(item)
                                    onNavigateToPlayer()
                                }
                            )
                        }
                    }

                    if (movies.isNotEmpty()) {
                        item {
                            CategoryRow(
                                title = if (isOffline) "Downloaded Movies" else "Free Movies Worldwide",
                                items = movies,
                                viewModel = viewModel,
                                onPlayItem = { item ->
                                    viewModel.selectPlayerItem(item)
                                    onNavigateToPlayer()
                                }
                            )
                        }
                    }

                    if (shows.isNotEmpty()) {
                        item {
                            CategoryRow(
                                title = if (isOffline) "Downloaded TV Shows" else "Free International Shows",
                                items = shows,
                                viewModel = viewModel,
                                onPlayItem = { item ->
                                    viewModel.selectPlayerItem(item)
                                    onNavigateToPlayer()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HeroBanner(
    item: MediaItem,
    viewModel: MediaViewModel,
    onPlayClick: () -> Unit
) {
    val downloads by viewModel.localDownloads.collectAsState()
    val isDownloaded = remember(downloads) { downloads.any { it.id == item.id } }
    val downloadProgress = viewModel.downloadingProgress[item.id]

    val colorBrush = remember(item.primaryColorHex, item.secondaryColorHex) {
        Brush.verticalGradient(
            colors = listOf(
                Color(android.graphics.Color.parseColor(item.primaryColorHex)),
                Color(android.graphics.Color.parseColor(item.secondaryColorHex))
            )
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .aspectRatio(16f / 9f),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colorBrush)
        ) {
            // Abstract high-fidelity geometric overlay for poster art
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0x33FFFFFF), Color.Transparent),
                            radius = 400f
                        )
                    )
            )

            // Content Overlay
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                // Highlight Tag
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFF1744))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        "FREE PREMIERE",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.title,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = "${item.genre}  •  ${item.duration}  •  ${item.language}",
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onPlayClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("hero_play_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.Black)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Watch Now", color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    if (isDownloaded) {
                        IconButton(
                            onClick = {},
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x22FFFFFF))
                        ) {
                            Icon(Icons.Default.DownloadDone, contentDescription = "Downloaded", tint = Color(0xFF4CAF50))
                        }
                    } else if (downloadProgress != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x22FFFFFF))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = { downloadProgress / 100f },
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("$downloadProgress%", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.downloadItem(item) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("hero_download_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "Download", tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Download", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryRow(
    title: String,
    items: List<MediaItem>,
    viewModel: MediaViewModel,
    onPlayItem: (MediaItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.id }) { item ->
                MediaItemCard(
                    item = item,
                    viewModel = viewModel,
                    onClick = { onPlayItem(item) }
                )
            }
        }
    }
}

@Composable
fun MediaItemCard(
    item: MediaItem,
    viewModel: MediaViewModel,
    onClick: () -> Unit
) {
    val downloads by viewModel.localDownloads.collectAsState()
    val isDownloaded = remember(downloads) { downloads.any { it.id == item.id } }
    val downloadProgress = viewModel.downloadingProgress[item.id]

    val colorBrush = remember(item.primaryColorHex, item.secondaryColorHex) {
        Brush.verticalGradient(
            colors = listOf(
                Color(android.graphics.Color.parseColor(item.primaryColorHex)),
                Color(android.graphics.Color.parseColor(item.secondaryColorHex))
            )
        )
    }

    Column(
        modifier = Modifier
            .width(130.dp)
            .clickable(onClick = onClick)
            .testTag("media_card_${item.id}")
    ) {
        // High fidelity visual card serving as a movie poster
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(12.dp))
                .background(colorBrush)
        ) {
            // Live Badge
            if (item.isLive) {
                LivePulseIndicator(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )
            }

            // Language Badge on Bottom-Left
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0x99000000))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = item.languageCode.uppercase(),
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Custom vector symbol on card base to represent cinema/television type
            Icon(
                imageVector = if (item.type == MediaType.MOVIE) Icons.Default.Movie else Icons.Default.Tv,
                contentDescription = null,
                tint = Color(0x1AFFFFFF),
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.Center)
            )

            // Download Status icon on Top-Right
            if (!item.isLive) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                ) {
                    if (isDownloaded) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xE6000000)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DownloadDone,
                                contentDescription = "Downloaded",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    } else if (downloadProgress != null) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xE6000000)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { downloadProgress / 100f },
                                modifier = Modifier.size(14.dp),
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 1.5.dp
                            )
                        }
                    } else {
                        IconButton(
                            onClick = { viewModel.downloadItem(item) },
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0x66000000))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Download",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = item.title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${item.year} • ${item.duration}",
                color = Color.Gray,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LivePulseIndicator(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = { it }),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFFFF0000))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = alpha))
        )
        Text(
            text = "LIVE",
            color = Color.White,
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
