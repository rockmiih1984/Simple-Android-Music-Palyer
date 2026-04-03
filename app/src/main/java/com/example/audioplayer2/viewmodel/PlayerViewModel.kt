package com.example.audioplayer2.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audioplayer2.model.AlbumInfo
import com.example.audioplayer2.model.ArtistInfo
import com.example.audioplayer2.model.AudioTrack
import com.example.audioplayer2.model.FolderInfo
import com.example.audioplayer2.repository.AudioRepository
import com.example.audioplayer2.service.PlayerManager
import com.example.audioplayer2.service.PlayerState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlayerViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = AudioRepository(application)
    
    // Expor o estado do PlayerManager
    val playerState: StateFlow<PlayerState> = PlayerManager.playerState
    
    private val _allTracks = kotlinx.coroutines.flow.MutableStateFlow<List<AudioTrack>>(emptyList())
    val allTracks: StateFlow<List<AudioTrack>> = _allTracks.asStateFlow()
    
    private val _albums = kotlinx.coroutines.flow.MutableStateFlow<List<AlbumInfo>>(emptyList())
    val albums: StateFlow<List<AlbumInfo>> = _albums.asStateFlow()
    
    private val _artists = kotlinx.coroutines.flow.MutableStateFlow<List<ArtistInfo>>(emptyList())
    val artists: StateFlow<List<ArtistInfo>> = _artists.asStateFlow()
    
    private val _folders = kotlinx.coroutines.flow.MutableStateFlow<Map<String, List<AudioTrack>>>(emptyMap())
    val folders: StateFlow<Map<String, List<AudioTrack>>> = _folders.asStateFlow()
    
    private val _folderInfos = kotlinx.coroutines.flow.MutableStateFlow<List<FolderInfo>>(emptyList())
    val folderInfos: StateFlow<List<FolderInfo>> = _folderInfos.asStateFlow()
    
    private val _isLoading = kotlinx.coroutines.flow.MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    init {
        Log.d("PlayerViewModel", "ViewModel inicializado")
        loadAudioTracks()
    }
    
    fun loadAudioTracks() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d("PlayerViewModel", "Carregando tracks do dispositivo...")
                val tracks = repository.getAllAudioTracks()
                _allTracks.value = tracks
                
                // Armazenar no PlayerManager para usar quando mudar de música
                PlayerManager.setAllTracks(tracks)
                
                Log.d("PlayerViewModel", "Tracks carregadas: ${tracks.size}")
                
                // Carregar álbuns e artistas
                _albums.value = repository.getAlbums(tracks)
                _artists.value = repository.getArtists(tracks)
                _folders.value = repository.getFolders(tracks)
                _folderInfos.value = repository.getFolderInfos(tracks)
                
                Log.d("PlayerViewModel", "Álbuns: ${_albums.value.size}, Artistas: ${_artists.value.size}, Pastas: ${_folderInfos.value.size}")
            } catch (e: Exception) {
                Log.e("PlayerViewModel", "Erro ao carregar tracks", e)
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun playTrack(track: AudioTrack, trackList: List<AudioTrack> = listOf(track), startIndex: Int = 0) {
        Log.d("PlayerViewModel", "playTrack chamado para: ${track.title}")
        Log.d("PlayerViewModel", "PlayerManager service: ${PlayerManager.getService()}")
        PlayerManager.playTrack(track, trackList, startIndex)
    }
    
    fun togglePlayPause() {
        PlayerManager.togglePlayPause()
    }
    
    fun seekTo(position: Long) {
        PlayerManager.seekTo(position)
    }
    
    fun setVolume(volume: Float) {
        PlayerManager.setVolume(volume)
    }
    
    fun nextTrack() {
        PlayerManager.nextTrack()
    }
    
    fun previousTrack() {
        PlayerManager.previousTrack()
    }
    
    fun toggleShuffle() {
        PlayerManager.toggleShuffle()
    }
    
    fun toggleRepeat() {
        PlayerManager.toggleRepeat()
    }
}
