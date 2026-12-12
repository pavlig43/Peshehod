package ru.pavlig43.peshehod.data.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver


@Entity(tableName = "database_metadata")
internal data class DatabaseMetadata(@PrimaryKey val key: String, val value: String)

@Database(entities = [DatabaseMetadata::class], version = 1)
@ConstructedBy(PeshehodDatabaseConstructor::class)
abstract class PeshehodDatabase : RoomDatabase()

@Suppress("KotlinNoActualForExpect")
expect object PeshehodDatabaseConstructor : RoomDatabaseConstructor<PeshehodDatabase> {
    override fun initialize(): PeshehodDatabase
}

fun getDatabase(builder: RoomDatabase.Builder<PeshehodDatabase>): PeshehodDatabase = builder
    .setDriver(BundledSQLiteDriver())
    .build()
