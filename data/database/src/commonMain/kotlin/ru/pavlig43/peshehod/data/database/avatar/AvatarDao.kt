package ru.pavlig43.peshehod.data.database.avatar

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AvatarDao {

    @Query("SELECT * FROM avatar WHERE userId = :userId")
    fun getPhotoFlow(userId: String): Flow<AvatarDto?>

    @Upsert
    suspend fun upsertAvatar(avatarDto: AvatarDto)

    @Query("DELETE FROM avatar WHERE userId = :userId")
    suspend fun deleteAvatar(userId: String)
}
