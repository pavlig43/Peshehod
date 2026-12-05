package ru.pavlig43.peshehod.data.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(entities = [], version = 1)
@ConstructedBy(PeshehodDatabaseConstructor::class)
abstract class PeshehodDatabase : RoomDatabase() {
}

@Suppress("KotlinNoActualForExpect")
expect object PeshehodDatabaseConstructor : RoomDatabaseConstructor<PeshehodDatabase> {
    override fun initialize(): PeshehodDatabase

}

fun getDatabase(
    builder: RoomDatabase.Builder<PeshehodDatabase>
): PeshehodDatabase {
    return builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
