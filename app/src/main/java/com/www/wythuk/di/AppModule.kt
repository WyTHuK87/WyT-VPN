package com.www.wythuk.di

import android.content.Context
import android.os.PowerManager
import android.os.StrictMode
import com.zaneschepke.logcatter.LogReader
import com.zaneschepke.logcatter.LogcatReader
import com.www.wythuk.BuildConfig
import com.www.wythuk.core.shortcut.DynamicShortcutManager
import com.www.wythuk.core.shortcut.ShortcutManager
import com.www.wythuk.domain.repository.GlobalEffectRepository
import com.www.wythuk.domain.repository.SelectedTunnelsRepository
import com.www.wythuk.notification.AndroidNotificationService
import com.www.wythuk.notification.NotificationService
import com.www.wythuk.service.ServiceManager
import com.www.wythuk.service.autotunnel.AutoTunnelEvents
import com.www.wythuk.service.autotunnel.AutoTunnelStateHolder
import com.www.wythuk.ui.screens.tunnels.picker.TunnelPickResults
import com.www.wythuk.util.FileUtils
import com.www.wythuk.util.network.NetworkUtils
import com.www.wythuk.viewmodel.AutoTunnelViewModel
import com.www.wythuk.viewmodel.ConfigEditViewModel
import com.www.wythuk.viewmodel.LockdownViewModel
import com.www.wythuk.viewmodel.LoggerViewModel
import com.www.wythuk.viewmodel.MonitoringViewModel
import com.www.wythuk.viewmodel.ProxySettingsViewModel
import com.www.wythuk.viewmodel.SettingsViewModel
import com.www.wythuk.viewmodel.SharedAppViewModel
import com.www.wythuk.viewmodel.WarpRepairViewModel
import com.www.wythuk.viewmodel.SplitTunnelViewModel
import com.www.wythuk.viewmodel.TunnelPickerViewModel
import com.www.wythuk.viewmodel.TunnelViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val appModule = module {
    single<CoroutineScope>(named(Scope.APPLICATION)) {
        CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }
    single<LogReader> {
        val version = BuildConfig.VERSION_NAME
        val flavor = BuildConfig.FLAVOR
        if (BuildConfig.DEBUG) {
            val readPolicy = StrictMode.allowThreadDiskReads()
            val writePolicy = StrictMode.allowThreadDiskWrites()
            try {
                val storageDir = androidContext().filesDir.absolutePath
                LogcatReader.init(storageDir = storageDir, appVersion = version, appFlavor = flavor)
            } finally {
                StrictMode.setThreadPolicy(readPolicy)
                StrictMode.setThreadPolicy(writePolicy)
            }
        } else {
            val storageDir = androidContext().filesDir.absolutePath
            LogcatReader.init(storageDir = storageDir, appVersion = version, appFlavor = flavor)
        }
    }

    single<PowerManager> {
        androidContext().getSystemService(Context.POWER_SERVICE) as PowerManager
    }
    singleOf(::AndroidNotificationService) bind NotificationService::class
    single { ServiceManager(androidContext()) }

    singleOf(::GlobalEffectRepository)

    single { FileUtils(androidContext(), get(named(Dispatcher.IO))) }
    single<ShortcutManager> { DynamicShortcutManager(androidContext(), get(named(Dispatcher.IO))) }
    singleOf(::SelectedTunnelsRepository)

    single { NetworkUtils(get(named(Dispatcher.IO))) }

    viewModelOf(::AutoTunnelViewModel)
    viewModel { [id: Int?] -> ConfigEditViewModel(get(), get(), get(), get(), get(), get(), id) }
    viewModelOf(::LockdownViewModel)
    viewModelOf(::LoggerViewModel)
    viewModelOf(::MonitoringViewModel)
    viewModelOf(::ProxySettingsViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::SharedAppViewModel)
    viewModelOf(::WarpRepairViewModel)
    viewModel { [id: Int] -> SplitTunnelViewModel(get(), get(), get(), get(), get(), id) }
    viewModelOf(::TunnelPickerViewModel)
    single { TunnelPickResults() }
    single { AutoTunnelEvents() }
    viewModel { [id: Int] -> TunnelViewModel(get(), get(), get(), get(), get(), get(), get(), id) }

    singleOf(::AutoTunnelStateHolder)
}
