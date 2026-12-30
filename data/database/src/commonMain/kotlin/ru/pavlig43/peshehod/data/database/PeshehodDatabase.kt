package ru.pavlig43.peshehod.data.database

import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import ru.pavlig43.peshehod.data.database.avatar.AvatarDao
import ru.pavlig43.peshehod.data.database.avatar.AvatarDto
import ru.pavlig43.peshehod.data.database.userInfo.UserInfoDao
import ru.pavlig43.peshehod.data.database.userInfo.UserInfoDto


@Database(
    entities = [
        AvatarDto::class,
        UserInfoDto::class,
    ],
    version = 3,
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

private val migration2To3 = object : Migration(2, 3) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE avatar RENAME COLUMN photoId TO avatarId")
    }
}

fun getDatabase(builder: RoomDatabase.Builder<PeshehodDatabase>): PeshehodDatabase = builder
    .setDriver(BundledSQLiteDriver())
    .addMigrations(migration2To3)
    .build()
