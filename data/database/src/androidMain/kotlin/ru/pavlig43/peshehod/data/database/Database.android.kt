package ru.pavlig43.peshehod.data.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<PeshehodDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath("peshehod.db")
    return Room.databaseBuilder(
        context = appContext,
        name = dbFile.absolutePath,
    )
}
