package com.www.wythuk.di

import com.www.wythuk.core.integration.AdGuardAutomation
import com.www.wythuk.core.orchestration.AppBoostrapCoordinator
import com.www.wythuk.core.orchestration.AutoTunnelCoordinator
import com.www.wythuk.core.orchestration.DnsSettingsCoordinator
import com.www.wythuk.core.orchestration.FileExportCoordinator
import com.www.wythuk.core.orchestration.NotificationActionCoordinator
import com.www.wythuk.core.orchestration.ShortcutCoordinator
import com.www.wythuk.core.orchestration.StartupCoordinator
import com.www.wythuk.core.orchestration.TunnelBackendCoordinator
import com.www.wythuk.core.orchestration.TunnelCoordinator
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val coordinatorModule = module {
    singleOf(::FileExportCoordinator)
    singleOf(::ShortcutCoordinator)
    singleOf(::NotificationActionCoordinator)
    singleOf(::TunnelBackendCoordinator)
    singleOf(::StartupCoordinator)
    singleOf(::AutoTunnelCoordinator)
    singleOf(::DnsSettingsCoordinator)
    single {
        TunnelCoordinator(
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(named(Scope.APPLICATION)),
        )
    }
    single { AdGuardAutomation(get(), get(), get(), get(named(Scope.APPLICATION))) }
    singleOf(::AppBoostrapCoordinator)
}
