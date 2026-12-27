package ru.pavlig43.peshehod.data.database.userInfo

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("user_info")
data class UserInfoDto(
    @PrimaryKey
    val userId: String,
    val name: String
)
