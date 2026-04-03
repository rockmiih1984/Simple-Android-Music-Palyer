package com.example.audioplayer2

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.util.Log
import com.example.audioplayer2.service.AudioPlayerService
import com.example.audioplayer2.service.PlayerManager

class AudioPlayerApplication : Application() {
    
    private var playerService: AudioPlayerService? = null
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            Log.d("AudioPlayerApplication", "Serviço conectado!")
            val binder = service as AudioPlayerService.LocalBinder
            playerService = binder.getService()
            
            // Conectar ao PlayerManager
            PlayerManager.bindService(playerService!!)
            Log.d("AudioPlayerApplication", "PlayerManager conectado ao serviço")
        }
        
        override fun onServiceDisconnected(name: ComponentName?) {
            Log.d("AudioPlayerApplication", "Serviço desconectado")
            PlayerManager.unbindService()
            playerService = null
        }
    }
    
    override fun onCreate() {
        super.onCreate()
        
        // Iniciar o serviço
        val intent = Intent(this, AudioPlayerService::class.java)
        startForegroundService(intent)
        
        // Conectar ao serviço
        bindService(intent, serviceConnection, BIND_AUTO_CREATE)
    }
    
    override fun onTerminate() {
        super.onTerminate()
        unbindService(serviceConnection)
    }
}
