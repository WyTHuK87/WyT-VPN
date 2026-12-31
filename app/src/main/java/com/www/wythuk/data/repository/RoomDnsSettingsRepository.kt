package com.www.wythuk.data.repository

import com.www.wythuk.data.dao.DnsSettingsDao
import com.www.wythuk.data.entity.DnsSettings as Entity
import com.www.wythuk.data.mapper.toDomain
import com.www.wythuk.data.mapper.toEntity
import com.www.wythuk.domain.model.DnsSettings as Domain
import com.www.wythuk.domain.repository.DnsSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomDnsSettingsRepository(private val dnsSettingsDao: DnsSettingsDao) :
    DnsSettingsRepository {
    override suspend fun upsert(dnsSettings: Domain) {
        dnsSettingsDao.upsert(dnsSettings.toEntity())
    }

    override val flow: Flow<Domain>
        get() = dnsSettingsDao.getDnsSettingsFlow().map { (it ?: Entity()).toDomain() }

    override suspend fun getDnsSettings(): Domain {
        return (dnsSettingsDao.getDnsSettings() ?: Entity()).toDomain()
    }

    override suspend fun updateGlobalDnsEnabled(enabled: Boolean) {
        dnsSettingsDao.updateGlobalDnsEnabled(enabled)
    }
}
