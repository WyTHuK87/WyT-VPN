package com.www.wythuk.core.orchestration

import com.www.wythuk.domain.repository.AutoTunnelSettingsRepository
import com.www.wythuk.service.ServiceManager

class AutoTunnelCoordinator(
    private val repository: AutoTunnelSettingsRepository,
    private val serviceManager: ServiceManager,
) {

    suspend fun isStartOnBootEnabled(): Boolean {
        return repository.getAutoTunnelSettings().startOnBoot
    }

    // Auto-tunnel was removed from the app, so every request to start it turns it off
    suspend fun isEnabled(): Boolean = false

    suspend fun start() = disable()

    suspend fun enable() = disable()

    suspend fun toggle() = disable()

    suspend fun disable() {
        repository.updateAutoTunnelEnabled(false)
        serviceManager.stopAutoTunnelService()
    }
}
