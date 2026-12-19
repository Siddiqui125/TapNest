package com.home.tapnest.googlehome

import android.content.Context
import com.google.home.FactoryRegistry
import com.google.home.Home
import com.google.home.HomeClient
import com.google.home.HomeConfig
import kotlinx.coroutines.Dispatchers

object GoogleHomeClientProvider {
    @Volatile
    private var instance: HomeClient? = null

    fun get(context: Context): HomeClient {
        return instance ?: synchronized(this) {
            instance ?: Home.getClient(
                context.applicationContext, HomeConfig(
                    coroutineContext = Dispatchers.IO,
                    factoryRegistry = FactoryRegistry()
                )
            ).also { instance = it }
        }
    }
}