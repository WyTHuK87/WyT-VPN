package com.www.wythuk.domain.repository

import com.www.wythuk.domain.model.DnsSettings
import kotlinx.coroutines.flow.Flow

interface DnsSettingsRepository {
    suspend fun upsert(dnsSettings: DnsSettings)

    val flow: Flow<DnsSettings>

    suspend fun getDnsSettings(): DnsSettings

    suspend fun updateGlobalDnsEnabled(enabled: Boolean)
}
