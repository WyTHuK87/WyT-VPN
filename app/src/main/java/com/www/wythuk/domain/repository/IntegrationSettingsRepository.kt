package com.www.wythuk.domain.repository

import com.www.wythuk.domain.model.IntegrationSettings
import kotlinx.coroutines.flow.Flow

interface IntegrationSettingsRepository {
    val flow: Flow<IntegrationSettings>

    suspend fun getIntegrationSettings(): IntegrationSettings

    suspend fun updateShortcuts(enabled: Boolean)

    suspend fun updateRestoreOnBoot(enabled: Boolean)

    suspend fun updateAlwaysOnVpn(enabled: Boolean)

    suspend fun updateRemoteControl(enabled: Boolean, key: String?)

    suspend fun updateRemoteKey(key: String?)
}
