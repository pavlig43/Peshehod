package ru.pavlig43.peshehod.data.database

import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import ru.pavlig43.peshehod.data.database.avatar.AvatarDao
import ru.pavlig43.peshehod.data.database.avatar.AvatarDto
import ru.pavlig43.peshehod.data.database.userInfo.UserInfoDao
import ru.pavlig43.peshehod.data.database.userInfo.UserInfoDto


@Database(
    entities = [
        AvatarDto::class,
        UserInfoDto::class,
    ],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@ConstructedBy(PeshehodDatabaseConstructor::class)
abstract class PeshehodDatabase : RoomDatabase() {
    abstract fun avatarDao(): AvatarDao
    abstract fun userInfoDao(): UserInfoDao
}

@Suppress("KotlinNoActualForExpect")
expect object PeshehodDatabaseConstructor : RoomDatabaseConstructor<PeshehodDatabase> {
    override fun initialize(): PeshehodDatabase
}

fun getDatabase(builder: RoomDatabase.Builder<PeshehodDatabase>): PeshehodDatabase = builder
    .setDriver(BundledSQLiteDriver())
    .build()
