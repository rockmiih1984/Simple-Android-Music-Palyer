package com.example.audioplayer2.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.audioplayer2.ui.screens.LibraryScreen
import com.example.audioplayer2.ui.screens.PlayerScreen
import com.example.audioplayer2.viewmodel.PlayerViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    playerViewModel: PlayerViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val playerState by playerViewModel.playerState.collectAsState()
    val allTracks by playerViewModel.allTracks.collectAsState()
    val albums by playerViewModel.albums.collectAsState()
    val artists by playerViewModel.artists.collectAsState()
    val folders by playerViewModel.folders.collectAsState()
    val folderInfos by playerViewModel.folderInfos.collectAsState()
    val isLoading by playerViewModel.isLoading.collectAsState()
    
    // Navegar automaticamente para o player quando uma música começa a tocar
    LaunchedEffect(playerState.currentTrack) {
        if (playerState.currentTrack != null && navController.currentDestination?.route != Screen.Player.route) {
            navController.navigate(Screen.Player.route) {
                launchSingleTop = true
            }
        }
    }
    
    NavHost(
        navController = navController,
        startDestination = Screen.Library.route,
        modifier = modifier
    ) {
        composable(Screen.Library.route) {
            LibraryScreen(
                tracks = allTracks,
                albums = albums,
                artists = artists,
                folders = folders,
                folderInfos = folderInfos,
                isLoading = isLoading,
                playerState = playerState,
                onTrackClick = { track, trackList, index ->
                    playerViewModel.playTrack(track, trackList, index)
                },
                onPlayPause = { playerViewModel.togglePlayPause() },
                onNext = { playerViewModel.nextTrack() },
                onPlayerClick = {
                    navController.navigate(Screen.Player.route) {
                        launchSingleTop = true
                    }
                }
            )
        }
        
        composable(Screen.Player.route) {
            PlayerScreen(
                playerState = playerState,
                allTracks = allTracks,
                onPlayPause = { playerViewModel.togglePlayPause() },
                onNext = { playerViewModel.nextTrack() },
                onPrevious = { playerViewModel.previousTrack() },
                onSeekTo = { position -> playerViewModel.seekTo(position) },
                onVolumeChange = { volume -> playerViewModel.setVolume(volume) },
                onShuffleToggle = { playerViewModel.toggleShuffle() },
                onRepeatToggle = { playerViewModel.toggleRepeat() },
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
