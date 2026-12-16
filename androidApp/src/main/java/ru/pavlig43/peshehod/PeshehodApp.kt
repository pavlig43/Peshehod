package ru.pavlig43.peshehod

import android.app.Application
import ru.pavlig43.peshehod.composeapp.createAndroidAppGraph
import ru.pavlig43.peshehod.composeapp.di.AppGraph

class PeshehodApp : Application() {
    val appGraph: AppGraph by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        createAndroidAppGraph(applicationContext)
    }

    override fun onCreate() {
        super.onCreate()
        appGraph
    }
}
