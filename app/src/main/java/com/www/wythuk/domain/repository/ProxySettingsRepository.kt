package com.www.wythuk.domain.repository

import com.www.wythuk.domain.model.ProxySettings
import kotlinx.coroutines.flow.Flow

interface ProxySettingsRepository {
    suspend fun upsert(proxySettings: ProxySettings)

    val flow: Flow<ProxySettings>

    suspend fun getProxySettings(): ProxySettings
}
