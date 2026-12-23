package ru.pavlig43.peshehod.data.database.avatar

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("avatar")
data class AvatarDto(
    @PrimaryKey
    val userId: String,
    val photoId: String,
    val syncStatus: PhotoSyncStatus,
)

enum class PhotoSyncStatus {
    PENDING_UPLOAD,
    SYNCED,
    PENDING_DELETE,
}
