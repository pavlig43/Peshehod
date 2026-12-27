package ru.pavlig43.peshehod.feature.profile.main.data

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.pavlig43.peshehod.data.database.PeshehodDatabase
import ru.pavlig43.peshehod.data.database.userInfo.UserInfoDto

interface UserInfoRepository {
    fun getUserInfoFlow(userId: String): Flow<UserInfo?>
    suspend fun saveUserInfo(userId: String, userInfo: UserInfo)
}

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
class UserInfoRepositoryImpl(database: PeshehodDatabase) : UserInfoRepository {
    private val userInfoDao = database.userInfoDao()

    override fun getUserInfoFlow(userId: String): Flow<UserInfo?> =
        userInfoDao.getUserInfoFlow(userId).map { dto -> dto?.let { UserInfo(name = it.name) } }

    override suspend fun saveUserInfo(userId: String, userInfo: UserInfo) {
        userInfoDao.upsertUserInfo(UserInfoDto(userId = userId, name = userInfo.name))
    }
}
