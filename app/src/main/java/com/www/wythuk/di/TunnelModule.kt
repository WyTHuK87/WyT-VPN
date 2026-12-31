package com.www.wythuk.di

import android.net.NetworkCapabilities
import co.touchlab.kermit.Logger
import com.wgtunnel.backend.ApplicationProvider
import com.wgtunnel.backend.Backend
import com.wgtunnel.backend.TunnelBackend
import com.wgtunnel.backend.exception.ShellException
import com.wgtunnel.backend.shell.ShellExecutor
import com.wgtunnel.backend.system.NetworkSnapshot
import com.zaneschepke.networkmonitor.AndroidNetworkMonitor
import com.zaneschepke.networkmonitor.NetworkMonitor
import com.zaneschepke.networkmonitor.StableNetworkEngine
import com.www.wythuk.core.event.TunnelEventDispatcher
import com.www.wythuk.core.lock.AppLockManager
import com.www.wythuk.core.tunnel.AppProvider
import com.www.wythuk.core.tunnel.StrictSplitDefaults
import com.www.wythuk.core.tunnel.TunnelBackendProvider
import com.www.wythuk.core.tunnel.TunnelOriginHolder
import com.www.wythuk.core.tunnel.TunnelProvider
import com.www.wythuk.domain.repository.AutoTunnelSettingsRepository
import com.www.wythuk.lifecyle.AppVisibilityObserver
import com.www.wythuk.notification.AndroidTunnelNotificationService
import com.www.wythuk.notification.TunnelNotificationService
import com.www.wythuk.util.extensions.to
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

private val log = Logger.withTag("TunnelModule")

val tunnelBackendProviderModule = module {
    single<TunnelNotificationService> { AndroidTunnelNotificationService(get()) }
    single { AppVisibilityObserver() }
    // Eager, so it sees the app go to the background and starts on the main thread
    single(createdAtStart = true) {
        AppLockManager(androidContext(), get(), get(), get(named(Scope.APPLICATION)))
    }
    singleOf(::TunnelEventDispatcher)

    singleOf(::TunnelOriginHolder)
    singleOf(::StrictSplitDefaults)

    single {
        AppProvider(
            notificationService = get(),
            tunnelNotificationService = get(),
            tunnelRepository = get(),
            notificationRepository = get(),
            tunnelOriginHolder = get(),
            autoTunnelStateHolder = get(),
        )
    } bind ApplicationProvider::class

    single {
        StableNetworkEngine(
            get<CoroutineScope>(named(Scope.APPLICATION)),
            get<NetworkMonitor>().connectivityStateFlow,
        )
    }

    single<NetworkMonitor> {
        AndroidNetworkMonitor(
            androidContext(),
            object : AndroidNetworkMonitor.ConfigurationListener {
                override suspend fun runRootShellCommand(cmd: String): String? {
                    return try {
                        withTimeout(3_000.milliseconds) {
                            withContext(Dispatchers.IO) {
                                val result = ShellExecutor().run(cmd)
                                result.output
                            }
                        }
                    } catch (e: ShellException) {
                        log.e(e) { e.message }
                        null
                    }
                }

                override val detectionMethod =
                    get<AutoTunnelSettingsRepository>()
                        .flow
                        .distinctUntilChangedBy { it.wifiDetectionMethod }
                        .map { it.wifiDetectionMethod.to() }

                override val wifiWithoutInternetAsMobile =
                    get<AutoTunnelSettingsRepository>()
                        .flow
                        .distinctUntilChangedBy { it.isWifiWithoutInternetAsMobileEnabled }
                        .map { it.isWifiWithoutInternetAsMobileEnabled }
            },
            get<CoroutineScope>(named(Scope.APPLICATION)),
        )
    }

    single<Backend> {
        val scope = get<CoroutineScope>(named(Scope.APPLICATION))
        val androidMonitor = get<NetworkMonitor>()

        val mappedNetworkState: StateFlow<NetworkSnapshot?> =
            androidMonitor.connectivityStateFlow
                .filterNotNull()
                .map { state ->
                    NetworkSnapshot(
                        key = state.activeNetwork.key(),
                        hasIpv6 = state.hasIpv6,
                        isUsable = state.hasUsableNetwork(),
                        network = state.activeNetwork.network,
                        isValidated =
                            state.activeNetwork.capabilities?.hasCapability(
                                NetworkCapabilities.NET_CAPABILITY_VALIDATED,
                            ) == true,
                    )
                }
                .stateIn(scope = scope, started = SharingStarted.Eagerly, initialValue = null)

        val networkMonitor =
            object : com.wgtunnel.backend.system.NetworkMonitor {
                override val networkState: StateFlow<NetworkSnapshot?> = mappedNetworkState
            }
        TunnelBackend(scope, get(), networkMonitor)
    }

    single<TunnelProvider> {
        TunnelBackendProvider(
            get<Backend>(),
            get(),
            get(named(Scope.APPLICATION)),
            get(named(Dispatcher.IO)),
        )
    }
}
