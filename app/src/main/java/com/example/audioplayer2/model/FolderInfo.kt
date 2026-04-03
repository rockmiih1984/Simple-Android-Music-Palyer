package com.example.audioplayer2.model

data class FolderInfo(
    val folderPath: String,
    val trackCount: Int,
    val totalDuration: Long
) {
    val folderName: String
        get() = folderPath.substringAfterLast("/")
    
    val formattedDuration: String
        get() {
            val seconds = totalDuration / 1000
            val minutes = seconds / 60
            val hours = minutes / 60
            val remainingMinutes = minutes % 60
            
            return if (hours > 0) {
                String.format("%dh %dm", hours, remainingMinutes)
            } else {
                String.format("%d min", minutes)
            }
        }
}
