package com.www.wythuk.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.www.wythuk.R
import com.www.wythuk.data.AppDatabase
import com.www.wythuk.data.DataStoreManager
import com.www.wythuk.data.DatabaseCallback
import com.www.wythuk.data.backup.DatabaseBackup
import com.www.wythuk.data.migrations.MIGRATION_23_24
import com.www.wythuk.data.migrations.MIGRATION_25_26
import com.www.wythuk.data.migrations.MIGRATION_28_29
import com.www.wythuk.data.migrations.MIGRATION_44_45
import com.www.wythuk.data.migrations.MIGRATION_48_49
import com.www.wythuk.data.repository.DataStoreAppStateRepository
import com.www.wythuk.data.repository.InstalledAndroidPackageRepository
import com.www.wythuk.data.repository.RoomAutoTunnelSettingsRepository
import com.www.wythuk.data.repository.RoomDisplaySettingsRepository
import com.www.wythuk.data.repository.RoomDnsSettingsRepository
import com.www.wythuk.data.repository.RoomIntegrationSettingsRepository
import com.www.wythuk.data.repository.RoomLockdownSettingsRepository
import com.www.wythuk.data.repository.RoomMonitoringSettingsRepository
import com.www.wythuk.data.repository.RoomNotificationSettingsRepository
import com.www.wythuk.data.repository.RoomProxySettingsRepository
import com.www.wythuk.data.repository.RoomSecuritySettingsRepository
import com.www.wythuk.data.repository.RoomSettingsRepository
import com.www.wythuk.data.repository.RoomSettingsStore
import com.www.wythuk.data.repository.RoomTunnelGroupRepository
import com.www.wythuk.data.repository.RoomTunnelRepository
import com.www.wythuk.domain.repository.AppStateRepository
import com.www.wythuk.domain.repository.AutoTunnelSettingsRepository
import com.www.wythuk.domain.repository.DisplaySettingsRepository
import com.www.wythuk.domain.repository.DnsSettingsRepository
import com.www.wythuk.domain.repository.GeneralSettingRepository
import com.www.wythuk.domain.repository.InstalledPackageRepository
import com.www.wythuk.domain.repository.IntegrationSettingsRepository
import com.www.wythuk.domain.repository.LockdownSettingsRepository
import com.www.wythuk.domain.repository.MonitoringSettingsRepository
import com.www.wythuk.domain.repository.NotificationSettingsRepository
import com.www.wythuk.domain.repository.ProxySettingsRepository
import com.www.wythuk.domain.repository.SecuritySettingsRepository
import com.www.wythuk.domain.repository.SettingsStore
import com.www.wythuk.domain.repository.TunnelGroupRepository
import com.www.wythuk.domain.repository.TunnelRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.annotation.KoinViewModelScopeApi
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.onClose
import org.koin.viewmodel.scope.viewModelScope

@OptIn(KoinExperimentalAPI::class, KoinViewModelScopeApi::class)
val databaseModule = module {
    single<RoomDatabase.Callback> { DatabaseCallback(lazy { get() }) }

    single {
        Room.databaseBuilder(
                androidContext(),
                AppDatabase::class.java,
                get<Context>().getString(R.string.db_name),
            )
            .addMigrations(
                MIGRATION_23_24(get<DataStoreManager>().dataStore),
                MIGRATION_25_26,
                MIGRATION_28_29,
                MIGRATION_44_45,
                MIGRATION_48_49,
            )
            .fallbackToDestructiveMigration(true)
            .addCallback(get())
            .build()
    }

    single { get<AppDatabase>().generalSettingsDao() }
    single { get<AppDatabase>().displaySettingsDao() }
    single { get<AppDatabase>().notificationSettingsDao() }
    single { get<AppDatabase>().securitySettingsDao() }
    single { get<AppDatabase>().integrationSettingsDao() }
    single { get<AppDatabase>().lockdownSettingsDao() }
    single { get<AppDatabase>().dnsSettingsDao() }
    single { get<AppDatabase>().autoTunnelSettingsDao() }
    single { get<AppDatabase>().monitoringSettingsDao() }
    single { get<AppDatabase>().proxySettingsDoa() }
    single { get<AppDatabase>().tunnelConfigDoa() }
    single { get<AppDatabase>().tunnelGroupDao() }

    single { DataStoreManager(androidContext(), get(named(Dispatcher.IO))) }

    single<AppStateRepository> {
        DataStoreAppStateRepository(get(), get(named(Scope.APPLICATION)), get(named(Dispatcher.IO)))
    }
    singleOf(::RoomAutoTunnelSettingsRepository) bind AutoTunnelSettingsRepository::class
    singleOf(::RoomDnsSettingsRepository) bind DnsSettingsRepository::class
    singleOf(::RoomLockdownSettingsRepository) bind LockdownSettingsRepository::class
    singleOf(::RoomMonitoringSettingsRepository) bind MonitoringSettingsRepository::class
    singleOf(::RoomProxySettingsRepository) bind ProxySettingsRepository::class
    singleOf(::RoomSettingsRepository) bind GeneralSettingRepository::class
    singleOf(::RoomDisplaySettingsRepository) bind DisplaySettingsRepository::class
    singleOf(::RoomNotificationSettingsRepository) bind NotificationSettingsRepository::class
    singleOf(::RoomSecuritySettingsRepository) bind SecuritySettingsRepository::class
    singleOf(::RoomIntegrationSettingsRepository) bind IntegrationSettingsRepository::class
    single<SettingsStore> {
        RoomSettingsStore(
            general = get(),
            display = get(),
            notifications = get(),
            security = get(),
            integrations = get(),
            monitoring = get(),
            dns = get(),
            lockdown = get(),
            autoTunnel = get(),
            proxy = get(),
            scope = get(named(Scope.APPLICATION)),
        )
    }
    singleOf(::RoomTunnelRepository) bind TunnelRepository::class
    singleOf(::RoomTunnelGroupRepository) bind TunnelGroupRepository::class
    single {
        DatabaseBackup(
            androidContext(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(named(Dispatcher.IO)),
        )
    }
    viewModelScope {
        scoped<InstalledPackageRepository> {
            InstalledAndroidPackageRepository(androidContext(), get(named(Dispatcher.IO)))
        } onClose { (it as? AutoCloseable)?.close() }
    }
}
