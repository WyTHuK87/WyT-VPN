package com.www.wythuk.di

import com.www.wythuk.core.worker.ServiceWorker
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.dsl.module

val workerModule = module {
    workerOf(::ServiceWorker)
}
