package ru.pavlig43.peshehod

import android.app.Application
import com.vk.id.VKID
import ru.pavlig43.peshehod.composeapp.createAndroidAppGraph
import ru.pavlig43.peshehod.composeapp.di.AppGraph
import ru.pavlig43.peshehod.data.network.NetworkConfig

class PeshehodApp : Application() {
    val appGraph: AppGraph by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        createAndroidAppGraph(
            applicationContext,
            NetworkConfig(
                url = BuildConfig.API_URL,
                key = BuildConfig.API_KEY,
                scheme = BuildConfig.APPLICATION_ID,
                googleWebClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID,
            ),
        )
    }

    override fun onCreate() {
        super.onCreate()
        VKID.init(this)
        appGraph
    }
}
