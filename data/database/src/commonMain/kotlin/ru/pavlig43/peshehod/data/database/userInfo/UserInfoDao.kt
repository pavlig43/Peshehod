package ru.pavlig43.peshehod.data.database.userInfo

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface UserInfoDao {
    @Query("SELECT * FROM user_info WHERE userId = :userId")
    fun getUserInfoFlow(userId: String): Flow<UserInfoDto?>

    @Upsert
    suspend fun upsertUserInfo(userInfo: UserInfoDto)
}
