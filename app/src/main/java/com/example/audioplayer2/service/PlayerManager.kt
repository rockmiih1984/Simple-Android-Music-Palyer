package com.example.audioplayer2.service

import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

object PlayerManager {
    
    private var playerService: AudioPlayerService? = null
    
    // Armazenar todas as músicas para buscar albumArtUri quando mudar
    private var allTracks: List<com.example.audioplayer2.model.AudioTrack> = emptyList()
    
    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()
    
    private var positionUpdateJob: Job? = null
    
    fun setAllTracks(tracks: List<com.example.audioplayer2.model.AudioTrack>) {
        allTracks = tracks
        Log.d("PlayerManager", "All tracks set: ${tracks.size}")
    }
    
    fun bindService(service: AudioPlayerService) {
        Log.d("PlayerManager", "bindService chamado")
        playerService = service
        
        // Observar mudanças do player
        service.getPlayer()?.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                val state = when (playbackState) {
                    Player.STATE_IDLE -> "IDLE"
                    Player.STATE_BUFFERING -> "BUFFERING"
                    Player.STATE_READY -> "READY"
                    Player.STATE_ENDED -> "ENDED"
                    else -> "UNKNOWN"
                }
                Log.d("PlayerManager", "Estado do player: $state")
                
                // Se o player ficou IDLE inesperadamente, tentar recuperar
                if (playbackState == Player.STATE_IDLE && _playerState.value.currentTrack != null) {
                    Log.w("PlayerManager", "Player ficou IDLE inesperadamente, tentando recuperar...")
                    recoverPlayer()
                }
                
                updatePlayerState()
            }
            
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                Log.d("PlayerManager", "isPlaying: $isPlaying")
                if (isPlaying) {
                    startPositionUpdates()
                } else {
                    stopPositionUpdates()
                }
                updatePlayerState()
            }
            
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                Log.e("PlayerManager", "Erro no player: ${error.message}, errorCode: ${error.errorCode}")
                Log.e("PlayerManager", "Tentando recuperar do erro...")
                
                // Tentar recuperar do erro
                recoverPlayer()
            }
            
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                Log.d("PlayerManager", "MediaItem transition: ${mediaItem?.mediaMetadata?.title}, reason: $reason")
                
                // Atualizar currentTrack quando a música muda
                if (mediaItem != null) {
                    val metadata = mediaItem.mediaMetadata
                    val uri = mediaItem.localConfiguration?.uri
                    Log.d("PlayerManager", "Atualizando currentTrack para: ${metadata.title}")
                    
                    // Buscar a track completa na lista para pegar albumArtUri
                    val existingTrack = allTracks.find { it.uri == uri }
                    
                    val currentTrack = if (existingTrack != null) {
                        // Usar a track existente com todas as informações
                        existingTrack
                    } else {
                        // Criar uma track básica se não encontrar
                        com.example.audioplayer2.model.AudioTrack(
                            id = 0,
                            title = metadata.title?.toString() ?: "Desconhecido",
                            artist = metadata.artist?.toString() ?: "Desconhecido",
                            album = metadata.albumTitle?.toString() ?: "Desconhecido",
                            duration = service.getDuration(),
                            uri = uri ?: android.net.Uri.EMPTY,
                            folderPath = "",
                            albumArtUri = null
                        )
                    }
                    
                    _playerState.update { currentState ->
                        currentState.copy(currentTrack = currentTrack)
                    }
                }
                
                updatePlayerState()
            }
        })
        
        // Iniciar atualizações de posição
        startPositionUpdates()
        
        updatePlayerState()
    }
    
    private fun recoverPlayer() {
        playerService?.let { service ->
            try {
                Log.d("PlayerManager", "Tentando recuperar player...")
                
                // Parar atualizações de posição
                stopPositionUpdates()
                
                // Obter track atual
                val currentTrack = _playerState.value.currentTrack
                val currentPosition = service.getCurrentPosition()
                
                if (currentTrack != null) {
                    Log.d("PlayerManager", "Recriando player com track: ${currentTrack.title}")
                    
                    // Criar novo MediaItem
                    val mediaItem = MediaItem.Builder()
                        .setUri(currentTrack.uri)
                        .setMediaMetadata(
                            androidx.media3.common.MediaMetadata.Builder()
                                .setTitle(currentTrack.title)
                                .setArtist(currentTrack.artist)
                                .setAlbumTitle(currentTrack.album)
                                .build()
                        )
                        .build()
                    
                    // Limpar e adicionar nova track
                    service.getPlayer()?.clearMediaItems()
                    service.getPlayer()?.setMediaItem(mediaItem)
                    service.getPlayer()?.seekTo(currentPosition)
                    service.getPlayer()?.prepare()
                    service.play()
                    
                    // Reiniciar atualizações de posição
                    startPositionUpdates()
                    
                    Log.d("PlayerManager", "Player recuperado com sucesso!")
                } else {
                    Log.w("PlayerManager", "Não há track atual para recuperar")
                }
            } catch (e: Exception) {
                Log.e("PlayerManager", "Erro ao recuperar player: ${e.message}", e)
            }
        }
    }
    
    private fun startPositionUpdates() {
        // Cancelar job anterior se existir
        positionUpdateJob?.cancel()
        
        // Iniciar novo job para atualizar posição
        positionUpdateJob = GlobalScope.launch(Dispatchers.Main) {
            while (isActive) {
                if (playerService?.isPlaying() == true) {
                    updatePosition()
                }
                delay(500) // Atualizar a cada 500ms
            }
        }
    }
    
    private fun stopPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = null
    }
    
    private fun updatePosition() {
        playerService?.let { service ->
            val currentPosition = service.getCurrentPosition()
            val duration = service.getDuration()
            
            _playerState.update { currentState ->
                currentState.copy(
                    currentPosition = currentPosition,
                    duration = duration
                )
            }
        }
    }
    
    fun unbindService() {
        stopPositionUpdates()
        playerService = null
    }
    
    fun getService(): AudioPlayerService? = playerService
    
    private fun updatePlayerState() {
        playerService?.let { service ->
            _playerState.update { currentState ->
                currentState.copy(
                    isPlaying = service.isPlaying(),
                    duration = service.getDuration(),
                    currentPosition = service.getCurrentPosition()
                )
            }
        }
    }
    
    fun playTrack(track: com.example.audioplayer2.model.AudioTrack, trackList: List<com.example.audioplayer2.model.AudioTrack> = listOf(track), startIndex: Int = 0) {
        Log.d("PlayerManager", "playTrack chamado: ${track.title}")
        Log.d("PlayerManager", "playerService: $playerService")
        Log.d("PlayerManager", "Track URI: ${track.uri}")
        Log.d("PlayerManager", "AlbumArt URI: ${track.albumArtUri}")
        Log.d("PlayerManager", "Player existente: ${playerService?.getPlayer()}")
        
        playerService?.let { service ->
            Log.d("PlayerManager", "Service encontrado, criando MediaItems...")
            
            // Limpar playlist atual antes de adicionar novas músicas
            service.getPlayer()?.clearMediaItems()
            
            // Criar MediaItems para todas as tracks
            val mediaItems = trackList.map { t ->
                Log.d("PlayerManager", "Criando MediaItem para: ${t.title}, URI: ${t.uri}, Artwork: ${t.albumArtUri}")
                MediaItem.Builder()
                    .setUri(t.uri)
                    .setMediaMetadata(
                        androidx.media3.common.MediaMetadata.Builder()
                            .setTitle(t.title)
                            .setArtist(t.artist)
                            .setAlbumTitle(t.album)
                            .setArtworkUri(t.albumArtUri) // Adicionar URI da capa
                            .build()
                    )
                    .build()
            }
            
            Log.d("PlayerManager", "MediaItems criados: ${mediaItems.size}")
            
            // Adicionar todas as tracks e reproduzir
            service.addMediaItems(mediaItems)
            
            Log.d("PlayerManager", "MediaItems adicionados, preparando player...")
            
            // Preparar o player
            service.getPlayer()?.prepare()
            
            Log.d("PlayerManager", "Player preparado, dando play...")
            
            // Dar play
            service.getPlayer()?.seekTo(startIndex, 0)
            service.play()
            
            // Log do volume
            Log.d("PlayerManager", "Volume atual: ${service.getPlayer()?.volume}")
            
            _playerState.update { currentState ->
                currentState.copy(currentTrack = track)
            }
            
            Log.d("PlayerManager", "Play iniciado para: ${track.title}")
        } ?: run {
            Log.e("PlayerManager", "playerService é NULL! Não é possível reproduzir.")
        }
    }
    
    fun togglePlayPause() {
        playerService?.let { service ->
            if (service.isPlaying()) {
                service.pause()
            } else {
                service.play()
            }
        }
    }
    
    fun seekTo(position: Long) {
        playerService?.seekTo(position)
        _playerState.update { it.copy(currentPosition = position) }
    }
    
    fun setVolume(volume: Float) {
        playerService?.setVolume(volume)
        _playerState.update { it.copy(volume = volume) }
    }
    
    fun nextTrack() {
        playerService?.seekToNext()
    }
    
    fun previousTrack() {
        playerService?.seekToPrevious()
    }
    
    fun toggleShuffle() {
        val newState = !playerState.value.isShuffleEnabled
        playerService?.setShuffleModeEnabled(newState)
        _playerState.update { it.copy(isShuffleEnabled = newState) }
    }
    
    fun toggleRepeat() {
        val currentMode = playerState.value.repeatMode
        val newMode = when (currentMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            Player.REPEAT_MODE_ONE -> Player.REPEAT_MODE_OFF
            else -> Player.REPEAT_MODE_OFF
        }
        playerService?.setRepeatMode(newMode)
        _playerState.update { it.copy(repeatMode = newMode) }
    }
}
