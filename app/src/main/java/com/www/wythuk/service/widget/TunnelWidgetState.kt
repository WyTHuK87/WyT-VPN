package com.www.wythuk.service.widget

import com.www.wythuk.core.lock.AppLockManager
import com.www.wythuk.core.orchestration.TunnelCoordinator
import com.www.wythuk.domain.repository.DisplaySettingsRepository
import com.www.wythuk.domain.repository.LockdownSettingsRepository
import com.www.wythuk.domain.repository.TunnelRepository
import com.www.wythuk.service.autotunnel.AutoTunnelStateHolder
import com.www.wythuk.ui.state.DisplayTunnelState
import com.www.wythuk.ui.theme.ThemeConfig
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

data class WidgetTunnel(val id: Int, val name: String, val state: DisplayTunnelState?) {
    val isActive: Boolean
        get() = state != null
}

data class TunnelWidgetState(
    val tunnels: List<WidgetTunnel>,
    // What connect starts when nothing is active
    val quickStartNames: List<String>,
    val lockEnabled: Boolean,
    val themeConfig: ThemeConfig,
    val autoTunnelActive: Boolean = false,
    val killSwitchEnabled: Boolean = false,
) {
    val active: List<WidgetTunnel> = tunnels.filter { it.isActive }

    /** The worst state across active tunnels, or null when none are */
    val overall: DisplayTunnelState? =
        active
            .mapNotNull { it.state }
            .let { states ->
                when {
                    states.isEmpty() -> null
                    DisplayTunnelState.HandshakeFailure in states ->
                        DisplayTunnelState.HandshakeFailure
                    else ->
                        states.firstOrNull { it != DisplayTunnelState.Connected }
                            ?: DisplayTunnelState.Connected
                }
            }
}

object TunnelWidgetStateSource : KoinComponent {
    private val tunnelRepository: TunnelRepository by inject()
    private val tunnelCoordinator: TunnelCoordinator by inject()
    private val appLockManager: AppLockManager by inject()
    private val displaySettingsRepository: DisplaySettingsRepository by inject()
    private val autoTunnelStateHolder: AutoTunnelStateHolder by inject()
    private val lockdownRepository: LockdownSettingsRepository by inject()

    /** Auto-tunnel and kill switch, which the toggles show */
    val toggles: Flow<Pair<Boolean, Boolean>>
        get() =
            combine(
                    autoTunnelStateHolder.active,
                    lockdownRepository.flow.map { it.enabled },
                    ::Pair,
                )
                .distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    val flow: Flow<TunnelWidgetState>
        get() =
            combine(
                    tunnelRepository.userTunnelsFlow,
                    tunnelCoordinator.backendStatus.map { it.activeTunnels }.distinctUntilChanged(),
                    appLockManager.state.map { it.quickControlsLocked }.distinctUntilChanged(),
                    displaySettingsRepository.flow.map { it.themeConfig }.distinctUntilChanged(),
                ) { tunnels, active, lockEnabled, themeConfig ->
                    val widgetTunnels = tunnels.map { (val id, val name) ->
                        WidgetTunnel(
                            id = id,
                            name = name,
                            state = active[id]?.let { DisplayTunnelState.from(it) },
                        )
                    }
                    TunnelWidgetState(widgetTunnels, emptyList(), lockEnabled, themeConfig)
                }
                .combine(toggles) { state, (autoTunnel, killSwitch) ->
                    state.copy(autoTunnelActive = autoTunnel, killSwitchEnabled = killSwitch)
                }
                .mapLatest { state ->
                    if (state.active.isNotEmpty() || state.tunnels.isEmpty()) state
                    else
                        state.copy(
                            quickStartNames = tunnelCoordinator.quickStartTunnels().map { it.name },
                        )
                }
                .distinctUntilChanged()
}
