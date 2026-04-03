package com.example.audioplayer2.model

data class AlbumInfo(
    val albumName: String,
    val artist: String,
    val trackCount: Int,
    val albumArtUri: String? = null
)

data class ArtistInfo(
    val artistName: String,
    val trackCount: Int,
    val albumCount: Int
)
