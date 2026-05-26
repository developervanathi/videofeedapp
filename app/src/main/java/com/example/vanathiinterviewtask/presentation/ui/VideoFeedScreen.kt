package com.example.vanathiinterviewtask.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.vanathiinterviewtask.domain.model.Video
import com.example.vanathiinterviewtask.presentation.VideoFeedUiState
import com.example.vanathiinterviewtask.presentation.VideoFeedViewModel
import com.example.vanathiinterviewtask.presentation.ui.components.PlayerManager
import com.example.vanathiinterviewtask.presentation.ui.components.VideoPlayerView
import kotlinx.coroutines.flow.collectLatest

@Composable
fun VideoFeedScreen(
    viewModel: VideoFeedViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // PlayerManager is scoped to this screen's lifecycle
    val playerManager = remember { PlayerManager(context) }

    // Synchronize PlayerManager with ViewModel/UI State
    LaunchedEffect(playerManager) {
        playerManager.onProgressUpdate = viewModel::onProgressUpdate
        playerManager.onBufferingChanged = viewModel::onBufferingChanged
        playerManager.onPlaybackError = viewModel::onPlaybackError
    }

    // Handle lifecycle events to pause/resume playback
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> playerManager.pause()
                Lifecycle.Event.ON_RESUME -> if (uiState.isPlaying) playerManager.play()
                Lifecycle.Event.ON_DESTROY -> playerManager.release()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            playerManager.release()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        when {
            uiState.isInitialLoading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            uiState.initialError != null -> {
                ErrorState(
                    message = uiState.initialError!!,
                    onRetry = viewModel::loadInitialVideos,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            uiState.showVideoList -> {
                VideoPager(
                    uiState = uiState,
                    playerManager = playerManager,
                    onVideoVisible = viewModel::onVideoVisible,
                    onLoadMore = viewModel::loadMoreVideos,
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onSeek = viewModel::onSeek
                )
            }
            uiState.showEmptyState -> {
                Text(
                    text = "No videos available",
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
fun VideoPager(
    uiState: VideoFeedUiState,
    playerManager: PlayerManager,
    onVideoVisible: (Int) -> Unit,
    onLoadMore: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeek: (Float) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { uiState.videos.size })

    // Pagination trigger
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage >= uiState.videos.size - 2) {
            onLoadMore()
        }
        onVideoVisible(pagerState.currentPage)
    }

    // React to video change
    LaunchedEffect(uiState.currentVisibleIndex) {
        val video = uiState.videos.getOrNull(uiState.currentVisibleIndex)
        video?.let { playerManager.loadVideo(it.videoUrl) }
    }

    // React to play/pause state
    LaunchedEffect(uiState.isPlaying) {
        if (uiState.isPlaying) playerManager.play() else playerManager.pause()
    }

    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        beyondViewportPageCount = 1
    ) { index ->
        val video = uiState.videos[index]
        VideoFeedItem(
            video = video,
            isVisible = index == uiState.currentVisibleIndex,
            uiState = uiState,
            playerManager = playerManager,
            onTogglePlayPause = onTogglePlayPause,
            onSeek = onSeek
        )
    }

    // Pagination loading indicator or error
    if (uiState.isPaginationLoading) {
        Box(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 64.dp)
                    .size(32.dp),
                strokeWidth = 2.dp
            )
        }
    } else if (uiState.paginationError != null) {
        Box(modifier = Modifier.fillMaxSize().padding(bottom = 64.dp), contentAlignment = Alignment.BottomCenter) {
            Button(onClick = onLoadMore) {
                Text("Retry loading more")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoFeedItem(
    video: Video,
    isVisible: Boolean,
    uiState: VideoFeedUiState,
    playerManager: PlayerManager,
    onTogglePlayPause: () -> Unit,
    onSeek: (Float) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onTogglePlayPause() })
            }
    ) {
        // Thumbnail/Placeholder while loading or if it's not the visible video
        AsyncImage(
            model = video.thumbnailUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Player surface
        if (isVisible) {
            VideoPlayerView(
                player = playerManager.player,
                modifier = Modifier.fillMaxSize()
            )

            // Buffering indicator
            if (uiState.isBuffering) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }

        // Overlay: Bottom Gradient, Info and Progress Bar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f)),
                        startY = 0.6f * 2000f // Rough estimate or use BoxWithConstraints
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
            ) {
                Text(
                    text = "@${video.authorName}",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                // Only show progress for the active video
                if (isVisible) {
                    VideoProgressBar(
                        progress = uiState.playbackProgress,
                        bufferedProgress = uiState.bufferedProgress,
                        onSeek = { 
                            onSeek(it)
                            playerManager.seekTo((it * uiState.videoDurationMs).toLong())
                        }
                    )
                }
            }
        }

        // Pause Icon Overlay
        if (!uiState.isPlaying && isVisible) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "Paused",
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.Center)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoProgressBar(
    progress: Float,
    bufferedProgress: Float,
    onSeek: (Float) -> Unit
) {
    Slider(
        value = progress,
        onValueChange = onSeek,
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp),
        colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = Color.White,
            inactiveTrackColor = Color.White.copy(alpha = 0.3f)
        ),
        thumb = {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(Color.White, CircleShape)
            )
        }
    )
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}
