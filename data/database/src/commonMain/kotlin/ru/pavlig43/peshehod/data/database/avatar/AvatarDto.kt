package ru.pavlig43.peshehod.data.database.avatar

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("avatar")
data class AvatarDto(
    @PrimaryKey
    val userId: String,
    val avatarId: String,
    val syncStatus: AvatarSyncStatus,
)

enum class AvatarSyncStatus {
    PENDING_UPLOAD,
    SYNCED,
    PENDING_DELETE,
}
