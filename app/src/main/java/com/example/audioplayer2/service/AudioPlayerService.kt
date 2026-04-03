package com.example.audioplayer2.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaStyleNotificationHelper
import com.example.audioplayer2.MainActivity
import com.example.audioplayer2.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AudioPlayerService : Service() {
    
    private var mediaSession: MediaSession? = null
    private var player: ExoPlayer? = null
    private val binder = LocalBinder()
    
    inner class LocalBinder : Binder() {
        fun getService(): AudioPlayerService = this@AudioPlayerService
    }
    
    override fun onBind(intent: Intent?): IBinder {
        Log.d("AudioPlayerService", "onBind chamado")
        return binder
    }
    
    override fun onCreate() {
        super.onCreate()
        Log.d("AudioPlayerService", "onCreate chamado")
        
        player = ExoPlayer.Builder(this).build()
        
        val sessionActivityPendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        // Configurar MediaSession
        mediaSession = MediaSession.Builder(this, player!!)
            .setSessionActivity(sessionActivityPendingIntent)
            .build()
        
        // Criar canal de notificação
        createNotificationChannel()
        
        // Iniciar como foreground service IMMEDIATAMENTE
        val notification = createNotification()
        startForeground(NOTIFICATION_ID, notification)
        
        // Observar mudanças do player para atualizar notificação
        player?.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                updateNotification()
            }
            
            override fun onPlaybackStateChanged(playbackState: Int) {
                updateNotification()
            }
            
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                updateNotification()
            }
        })
        
        Log.d("AudioPlayerService", "Serviço criado e foreground iniciado")
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Audio Player",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Controles de reprodução de áudio"
                setShowBadge(false)
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private var updateNotificationJob: kotlinx.coroutines.Job? = null
    
    private fun createNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        val currentMetadata = player?.currentMediaItem?.mediaMetadata
        
        val title = currentMetadata?.title?.toString() ?: "Audio Player 2"
        val artist = currentMetadata?.artist?.toString() ?: "Pronto para reproduzir"
        val album = currentMetadata?.albumTitle?.toString()
        
        val isPlaying = player?.isPlaying == true
        
        // Criar intents para os botões
        val playPauseIntent = PendingIntent.getService(
            this,
            REQUEST_PLAY_PAUSE,
            Intent(this, AudioPlayerService::class.java).apply {
                action = if (isPlaying) ACTION_PAUSE else ACTION_PLAY
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        val nextIntent = PendingIntent.getService(
            this,
            REQUEST_NEXT,
            Intent(this, AudioPlayerService::class.java).apply {
                action = ACTION_NEXT
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        val previousIntent = PendingIntent.getService(
            this,
            REQUEST_PREVIOUS,
            Intent(this, AudioPlayerService::class.java).apply {
                action = ACTION_PREVIOUS
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        val stopIntent = PendingIntent.getService(
            this,
            REQUEST_STOP,
            Intent(this, AudioPlayerService::class.java).apply {
                action = ACTION_STOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        val mediaStyle = MediaStyleNotificationHelper.MediaStyle(mediaSession!!)
            .setShowActionsInCompactView(0, 1, 2) // Show previous, play/pause, next
        
        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(artist)
            .setSubText(album)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setStyle(mediaStyle)
            .setShowWhen(false)
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingIntent)
            .setDeleteIntent(stopIntent)
            .addAction(
                android.R.drawable.ic_media_previous,
                "Anterior",
                previousIntent
            )
            .addAction(
                if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (isPlaying) "Pausar" else "Reproduzir",
                playPauseIntent
            )
            .addAction(
                android.R.drawable.ic_media_next,
                "Próxima",
                nextIntent
            )
        
        // Carregar capa do álbum em background
        updateNotificationJob?.cancel()
        updateNotificationJob = CoroutineScope(Dispatchers.IO).launch {
            val albumArt = loadAlbumArt()
            withContext(Dispatchers.Main) {
                if (albumArt != null) {
                    notificationBuilder.setLargeIcon(albumArt)
                }
                val notification = notificationBuilder.build()
                val notificationManager = getSystemService(NotificationManager::class.java)
                notificationManager.notify(NOTIFICATION_ID, notification)
            }
        }
        
        return notificationBuilder.build()
    }
    
    private fun loadAlbumArt(): Bitmap? {
        return try {
            val currentMetadata = player?.currentMediaItem?.mediaMetadata ?: return null
            val artworkUri = currentMetadata.artworkUri ?: return null
            
            val inputStream = contentResolver.openInputStream(artworkUri) ?: return null
            val options = BitmapFactory.Options().apply {
                inSampleSize = 2
            }
            BitmapFactory.decodeStream(inputStream, null, options)
        } catch (e: Exception) {
            Log.e("AudioPlayerService", "Erro ao carregar capa do álbum: ${e.message}")
            null
        }
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("AudioPlayerService", "onStartCommand: ${intent?.action}")
        
        when (intent?.action) {
            ACTION_PLAY -> {
                player?.play()
                updateNotification()
            }
            ACTION_PAUSE -> {
                player?.pause()
                updateNotification()
            }
            ACTION_NEXT -> {
                player?.seekToNext()
            }
            ACTION_PREVIOUS -> {
                player?.seekToPrevious()
            }
            ACTION_STOP -> {
                player?.stop()
                stopSelf()
            }
        }
        
        return START_STICKY
    }
    
    private fun updateNotification() {
        val notification = createNotification()
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
    
    fun getPlayer(): ExoPlayer? = player
    
    fun setMediaItem(mediaItem: MediaItem) {
        player?.setMediaItem(mediaItem)
        player?.prepare()
    }
    
    fun addMediaItem(mediaItem: MediaItem) {
        player?.addMediaItem(mediaItem)
    }
    
    fun addMediaItems(mediaItems: List<MediaItem>) {
        player?.addMediaItems(mediaItems)
        updateNotification()
    }
    
    fun play() {
        player?.play()
        updateNotification()
    }
    
    fun pause() {
        player?.pause()
        updateNotification()
    }
    
    fun seekTo(position: Long) {
        player?.seekTo(position)
    }
    
    fun setVolume(volume: Float) {
        player?.volume = volume
    }
    
    fun getCurrentPosition(): Long = player?.currentPosition ?: 0
    
    fun getDuration(): Long = player?.duration ?: 0
    
    fun isPlaying(): Boolean = player?.isPlaying ?: false
    
    fun seekToNext() {
        player?.seekToNext()
    }
    
    fun seekToPrevious() {
        player?.seekToPrevious()
    }
    
    fun setRepeatMode(@Player.RepeatMode repeatMode: Int) {
        player?.repeatMode = repeatMode
    }
    
    fun setShuffleModeEnabled(enabled: Boolean) {
        player?.shuffleModeEnabled = enabled
    }
    
    override fun onDestroy() {
        Log.d("AudioPlayerService", "onDestroy chamado")
        mediaSession?.run {
            player?.release()
            release()
            mediaSession = null
        }
        player = null
        super.onDestroy()
    }
    
    companion object {
        private const val CHANNEL_ID = "audio_player_channel"
        private const val NOTIFICATION_ID = 1
        
        private const val REQUEST_PLAY_PAUSE = 1
        private const val REQUEST_NEXT = 2
        private const val REQUEST_PREVIOUS = 3
        private const val REQUEST_STOP = 4
        
        const val ACTION_PLAY = "com.example.audioplayer2.ACTION_PLAY"
        const val ACTION_PAUSE = "com.example.audioplayer2.ACTION_PAUSE"
        const val ACTION_NEXT = "com.example.audioplayer2.ACTION_NEXT"
        const val ACTION_PREVIOUS = "com.example.audioplayer2.ACTION_PREVIOUS"
        const val ACTION_STOP = "com.example.audioplayer2.ACTION_STOP"
    }
}
