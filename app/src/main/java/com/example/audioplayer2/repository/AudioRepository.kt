package com.example.audioplayer2.repository

import android.content.ContentUris
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.example.audioplayer2.model.AlbumInfo
import com.example.audioplayer2.model.ArtistInfo
import com.example.audioplayer2.model.AudioTrack
import com.example.audioplayer2.model.FolderInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class AudioRepository(private val context: Context) {
    
    suspend fun getAllAudioTracks(): List<AudioTrack> = withContext(Dispatchers.IO) {
        val audioTracks = mutableListOf<AudioTrack>()
        
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }
        
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.ALBUM_ID
        )
        
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"
        
        context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val title = cursor.getString(titleColumn)
                val artist = cursor.getString(artistColumn) ?: "Desconhecido"
                val album = cursor.getString(albumColumn) ?: "Desconhecido"
                val duration = cursor.getLong(durationColumn)
                val filePath = cursor.getString(dataColumn)
                val albumId = cursor.getLong(albumIdColumn)
                
                val contentUri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id
                )
                
                val albumArtUri = getAlbumArtUri(albumId)
                
                val folderPath = File(filePath).parent ?: "Desconhecido"
                
                audioTracks.add(
                    AudioTrack(
                        id = id,
                        title = title,
                        artist = artist,
                        album = album,
                        duration = duration,
                        uri = contentUri,
                        folderPath = folderPath,
                        albumArtUri = albumArtUri
                    )
                )
            }
        }
        
        audioTracks
    }
    
    private fun getAlbumArtUri(albumId: Long): Uri? {
        return try {
            ContentUris.withAppendedId(
                Uri.parse("content://media/external/audio/albumart"),
                albumId
            )
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun getAlbums(tracks: List<AudioTrack>): List<AlbumInfo> = withContext(Dispatchers.IO) {
        val albumMap = mutableMapOf<String, AlbumInfo>()
        
        tracks.forEach { track ->
            val key = "${track.album}-${track.artist}"
            if (albumMap.containsKey(key)) {
                val existing = albumMap[key]!!
                albumMap[key] = existing.copy(trackCount = existing.trackCount + 1)
            } else {
                albumMap[key] = AlbumInfo(
                    albumName = track.album,
                    artist = track.artist,
                    trackCount = 1,
                    albumArtUri = track.albumArtUri?.toString()
                )
            }
        }
        
        albumMap.values.toList().sortedBy { it.albumName }
    }
    
    suspend fun getArtists(tracks: List<AudioTrack>): List<ArtistInfo> = withContext(Dispatchers.IO) {
        val artistMap = mutableMapOf<String, ArtistInfo>()
        
        tracks.forEach { track ->
            if (artistMap.containsKey(track.artist)) {
                val existing = artistMap[track.artist]!!
                val albums = tracks.filter { it.artist == track.artist }.map { it.album }.distinct().size
                artistMap[track.artist] = existing.copy(
                    trackCount = existing.trackCount + 1,
                    albumCount = albums
                )
            } else {
                val albums = tracks.filter { it.artist == track.artist }.map { it.album }.distinct().size
                artistMap[track.artist] = ArtistInfo(
                    artistName = track.artist,
                    trackCount = 1,
                    albumCount = albums
                )
            }
        }
        
        artistMap.values.toList().sortedBy { it.artistName }
    }
    
    suspend fun getFolders(tracks: List<AudioTrack>): Map<String, List<AudioTrack>> = withContext(Dispatchers.IO) {
        tracks.groupBy { it.folderPath }
            .mapValues { it.value.sortedBy { track -> track.title } }
    }
    
    suspend fun getFolderInfos(tracks: List<AudioTrack>): List<FolderInfo> = withContext(Dispatchers.IO) {
        tracks.groupBy { it.folderPath }
            .map { (path, folderTracks) ->
                FolderInfo(
                    folderPath = path,
                    trackCount = folderTracks.size,
                    totalDuration = folderTracks.sumOf { it.duration }
                )
            }
            .sortedBy { it.folderName }
    }
    
    fun getAlbumArtBytes(albumArtUri: Uri?): ByteArray? {
        if (albumArtUri == null) return null
        
        return try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, albumArtUri)
            retriever.embeddedPicture
        } catch (e: Exception) {
            null
        }
    }
}
