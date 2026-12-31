package com.www.wythuk

import android.app.Application
import android.os.StrictMode
import androidx.core.os.UserManagerCompat
import androidx.work.Configuration
import co.touchlab.kermit.Logger
import com.wgtunnel.backend.BackendLog
import com.wgtunnel.backend.LogLevel
import com.wgtunnel.backend.service.AlwaysOnCallback
import com.wgtunnel.backend.service.RuntimeManager
import com.zaneschepke.logcatter.LogReader
import com.www.wythuk.core.orchestration.AutoTunnelCoordinator
import com.www.wythuk.domain.repository.DisplaySettingsRepository
import com.www.wythuk.core.event.TunnelEventDispatcher
import com.www.wythuk.core.orchestration.AppBoostrapCoordinator
import com.www.wythuk.core.orchestration.StartupCoordinator
import com.www.wythuk.core.orchestration.TunnelCoordinator
import com.www.wythuk.core.shortcut.ShortcutManager
import com.www.wythuk.core.tunnel.AppProvider
import com.www.wythuk.core.tunnel.TunnelOriginHolder
import com.www.wythuk.core.tunnel.TunnelProvider
import com.www.wythuk.data.backup.DatabaseBackup
import com.www.wythuk.di.Dispatcher
import com.www.wythuk.di.Scope
import com.www.wythuk.di.appModule
import com.www.wythuk.di.coordinatorModule
import com.www.wythuk.di.databaseModule
import com.www.wythuk.di.dispatchersModule
import com.www.wythuk.di.networkModule
import com.www.wythuk.di.tunnelBackendProviderModule
import com.www.wythuk.di.workerModule
import com.www.wythuk.domain.repository.IntegrationSettingsRepository
import com.www.wythuk.notification.NotificationService
import com.www.wythuk.service.autotunnel.AutoTunnelEvents
import com.www.wythuk.service.autotunnel.AutoTunnelStateHolder
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.factory.KoinWorkerFactory
import org.koin.core.annotation.KoinViewModelScopeApi
import org.koin.core.component.KoinComponent
import org.koin.core.context.GlobalContext.startKoin
import org.koin.core.option.viewModelScopeFactory
import org.koin.core.qualifier.named

private val log = Logger.withTag("WireGuardAutoTunnel")

class WireGuardAutoTunnel : Application(), KoinComponent, Configuration.Provider {

    private val applicationScope: CoroutineScope by inject(named(Scope.APPLICATION))
    private val ioDispatcher: CoroutineDispatcher by inject(named(Dispatcher.IO))

    private val boostrapCoordinator: AppBoostrapCoordinator by inject()

    private val notificationService: NotificationService by inject()

    private val startupCoordinator: StartupCoordinator by inject()

    private val tunnelCoordinator: TunnelCoordinator by inject()

    private val autoTunnelStateHolder: AutoTunnelStateHolder by inject()

    private val alwaysOnCallback =
        object : AlwaysOnCallback {
            override fun alwaysOnTriggered() {
                applicationScope.launch { startupCoordinator.handleAlwaysOnTrigger() }
            }

            override fun onStickyRestart() {
                applicationScope.launch { startupCoordinator.restoreAfterStickyRestart() }
            }

            override fun onVpnRevoked() {
                // Before our tunnels stop, so auto tunnel doesn't take the VPN straight back
                autoTunnelStateHolder.notifyVpnRevoked()
                startupCoordinator.markVpnRevoked()
                applicationScope.launch { startupCoordinator.handleVpnRevoked() }
            }
        }

    @OptIn(KoinViewModelScopeApi::class)
    override fun onCreate() {
        super.onCreate()
        DatabaseBackup.applyPendingRestore(this)
        BackendLog.setMinLevel(if (BuildConfig.DEBUG) LogLevel.Debug else LogLevel.Info)
        startKoin {
            androidContext(this@WireGuardAutoTunnel)
            if (BuildConfig.DEBUG) androidLogger()
            modules(
                dispatchersModule,
                appModule,
                databaseModule,
                tunnelBackendProviderModule,
                workerModule,
                coordinatorModule,
                networkModule,
            )
            options(viewModelScopeFactory())
        }
        instance = this

        notificationService.createAllChannels()

        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build(),
            )
            StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().detectAll().penaltyLog().build())
        }

        RuntimeManager.alwaysOnCallback = alwaysOnCallback

        val dispatcher = get<TunnelEventDispatcher>()
        val provider = get<TunnelProvider>()

        // for notifications
        dispatcher.bind(
            applicationScope,
            merge(provider.events, get<AutoTunnelEvents>().events),
            tunnelCoordinator.errors,
        )
        get<TunnelOriginHolder>().bind(applicationScope, tunnelCoordinator.actions)
        get<AppProvider>().bind(applicationScope)

        applicationScope.launch(ioDispatcher) {
            boostrapCoordinator.bootstrap(this@WireGuardAutoTunnel)
        }

        refreshShortcuts()
        disableAutoTunnel()
        enableSystemColorsOnce()
    }

    private fun enableSystemColorsOnce() {
        if (!UserManagerCompat.isUserUnlocked(this)) return
        applicationScope.launch(ioDispatcher) {
            val prefs = getSharedPreferences("defaults", MODE_PRIVATE)
            if (prefs.getBoolean("system_colors", false)) return@launch
            boostrapCoordinator.isReady.first { it }
            get<DisplaySettingsRepository>().updateUseSystemColors(true)
            prefs.edit().putBoolean("system_colors", true).apply()
        }
    }

    private fun disableAutoTunnel() {
        if (!UserManagerCompat.isUserUnlocked(this)) return
        applicationScope.launch(ioDispatcher) { get<AutoTunnelCoordinator>().disable() }
    }

    private fun refreshShortcuts() {
        if (!UserManagerCompat.isUserUnlocked(this)) return
        applicationScope.launch(ioDispatcher) {
            try {
                boostrapCoordinator.isReady.first { it }
                if (
                    get<IntegrationSettingsRepository>().getIntegrationSettings().isShortcutsEnabled
                ) {
                    get<ShortcutManager>().addShortcuts()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                log.w(e) { "Failed to refresh shortcuts" }
            }
        }
    }

    // WorkManager starts on first use, not with the process, so a process started before the
    // user unlocks after boot never opens its database
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(KoinWorkerFactory()).build()

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        // numeric compare also covers the deprecated levels above background on older apis
        if (level >= TRIM_MEMORY_BACKGROUND) {
            applicationScope.launch { get<LogReader>().clearBufferedLogs() }
        }
    }

    companion object {
        lateinit var instance: WireGuardAutoTunnel
            private set
    }
}
