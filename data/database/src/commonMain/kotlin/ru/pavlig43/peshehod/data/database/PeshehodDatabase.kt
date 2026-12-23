package ru.pavlig43.peshehod.data.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import ru.pavlig43.peshehod.data.database.avatar.AvatarDao
import ru.pavlig43.peshehod.data.database.avatar.AvatarDto


@Database(
    entities = [
        AvatarDto::class,

    ],
    version = 1,
)
@ConstructedBy(PeshehodDatabaseConstructor::class)
abstract class PeshehodDatabase : RoomDatabase() {
    abstract fun avatarDao(): AvatarDao
}

@Suppress("KotlinNoActualForExpect")
expect object PeshehodDatabaseConstructor : RoomDatabaseConstructor<PeshehodDatabase> {
    override fun initialize(): PeshehodDatabase
}

fun getDatabase(builder: RoomDatabase.Builder<PeshehodDatabase>): PeshehodDatabase = builder
    .setDriver(BundledSQLiteDriver())
    .build()
