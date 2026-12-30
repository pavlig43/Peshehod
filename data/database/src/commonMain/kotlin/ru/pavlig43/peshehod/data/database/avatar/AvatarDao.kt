package ru.pavlig43.peshehod.data.database.avatar

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AvatarDao {

    @Query("SELECT * FROM avatar WHERE userId = :userId")
    fun getLocalAvatarFlow(userId: String): Flow<AvatarDto?>

    @Query("SELECT * FROM avatar WHERE userId = :userId")
    suspend fun getLocalAvatar(userId: String): AvatarDto?

    @Query("""
        UPDATE avatar SET syncStatus = 'SYNCED'
        WHERE userId = :userId
        AND avatarId = :avatarId
        AND syncStatus = 'PENDING_UPLOAD'
    """)
    suspend fun confirmRemoteUpload(userId: String,avatarId: String)

    @Query("""
        DELETE FROM avatar
        WHERE userId = :userId
        AND avatarId = :avatarId
        AND syncStatus = 'PENDING_DELETE'
    """)
    suspend fun confirmRemoteDelete(userId: String,avatarId: String)

    @Upsert
    suspend fun upsertLocalAvatar(avatarDto: AvatarDto)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(avatarDto: AvatarDto): Long

}
