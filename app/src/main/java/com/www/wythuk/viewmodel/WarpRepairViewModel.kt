package com.www.wythuk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.www.wythuk.core.orchestration.TunnelCoordinator
import com.www.wythuk.data.network.DnsOption
import com.www.wythuk.data.network.WarpParams
import com.www.wythuk.domain.model.TunnelConfig
import com.www.wythuk.domain.repository.MonitoringSettingsRepository
import com.www.wythuk.domain.repository.TunnelRepository
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val log = Logger.withTag("WarpRepair")

private const val ATTEMPTS = 12
private const val HANDSHAKE_WAIT_SECONDS = 15

sealed interface WarpRepairState {
    data object Idle : WarpRepairState

    data class Running(val attempt: Int, val total: Int) : WarpRepairState

    data class CheckingDns(val name: String) : WarpRepairState

    data class Fixed(val dns: String, val endpoint: String) : WarpRepairState

    data object NoTunnel : WarpRepairState

    data object Failed : WarpRepairState
}

class WarpRepairViewModel(
    private val tunnelRepository: TunnelRepository,
    private val tunnelCoordinator: TunnelCoordinator,
    private val monitoringRepository: MonitoringSettingsRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<WarpRepairState>(WarpRepairState.Idle)
    val state = _state.asStateFlow()

    private var job: Job? = null

    fun repair(tunnelId: Int) {
        if (job?.isActive == true) return
        job =
            viewModelScope.launch {
                try {
                    search(tunnelId)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    log.e(e) { "WARP repair failed" }
                    _state.value = WarpRepairState.Failed
                }
            }
    }

    fun dismiss() {
        job?.cancel()
        _state.value = WarpRepairState.Idle
    }

    private suspend fun search(tunnelId: Int) {
        val tunnel =
            tunnelRepository.getAll().firstOrNull {
                it.id == tunnelId && WarpParams.isWarp(it.name, it.quickConfig)
            }
        if (tunnel == null) {
            _state.value = WarpRepairState.NoTunnel
            return
        }
        // The handshake time comes from the statistics
        monitoringRepository.updateStatisticsEnabled(true)

        var fixed = false
        try {
            // Resolve with the usual network, before the tunnel takes over
            tunnelCoordinator.stopTunnel(tunnel.id)
            val dnsServers =
                withContext(Dispatchers.IO) {
                    DnsOption.ALL.mapNotNull { option ->
                        option.resolve()?.let { option.name to it }
                    }
                }
            val variants = WarpParams.variants(ATTEMPTS, dnsServers.first().second)
            for ((index, params) in variants.withIndex()) {
                _state.value = WarpRepairState.Running(index + 1, variants.size)
                // DNS does not affect the handshake, so it is chosen only once there is one
                if (!connect(tunnel, params)) continue
                for ((optionIndex, option) in dnsServers.withIndex()) {
                    val (name, servers) = option
                    _state.value = WarpRepairState.CheckingDns(name)
                    // The tunnel is already running with the first option
                    val connected =
                        optionIndex == 0 || connect(tunnel, params.copy(dns = servers))
                    if (connected && hasInternet()) {
                        fixed = true
                        _state.value = WarpRepairState.Fixed(name, params.endpoint)
                        return
                    }
                }
            }
            _state.value = WarpRepairState.Failed
        } finally {
            // Nothing worked or the search was cancelled, put the old config back
            if (!fixed) {
                withContext(NonCancellable) {
                    tunnelCoordinator.stopTunnel(tunnel.id)
                    tunnelRepository.save(tunnel)
                }
            }
        }
    }

    /** Restarts the tunnel with [params] and waits for a handshake */
    private suspend fun connect(tunnel: TunnelConfig, params: WarpParams): Boolean {
        val candidate = tunnel.copy(quickConfig = params.applyTo(tunnel.quickConfig))
        tunnelCoordinator.stopTunnel(tunnel.id)
        tunnelRepository.save(candidate)
        tunnelCoordinator.startTunnel(candidate)
        repeat(HANDSHAKE_WAIT_SECONDS) {
            delay(1_000)
            val active = tunnelCoordinator.backendStatus.value.activeTunnels[tunnel.id]
            val handshake =
                active?.activeConfig?.peers?.any { (it.lastHandshakeSeconds ?: 0L) > 0L } == true
            if (handshake) return true
        }
        return false
    }

    /** A real request, so that a DNS server that does not answer is rejected too */
    private suspend fun hasInternet(): Boolean =
        withContext(Dispatchers.IO) {
            runCatching {
                    val connection =
                        URL("https://www.cloudflare.com/cdn-cgi/trace").openConnection()
                            as HttpURLConnection
                    try {
                        connection.connectTimeout = 5_000
                        connection.readTimeout = 5_000
                        connection.responseCode == 200
                    } finally {
                        connection.disconnect()
                    }
                }
                .getOrDefault(false)
        }
}
