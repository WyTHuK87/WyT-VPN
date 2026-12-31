package com.www.wythuk.di

import android.os.StrictMode
import com.www.wythuk.BuildConfig
import com.www.wythuk.data.network.KtorClient
import org.koin.dsl.module

val networkModule = module {
    single {
        val client =
            if (BuildConfig.DEBUG) {
                val oldPolicy = StrictMode.allowThreadDiskReads()
                try {
                    KtorClient.create()
                } finally {
                    StrictMode.setThreadPolicy(oldPolicy)
                }
            } else {
                KtorClient.create()
            }
        client
    }
}
