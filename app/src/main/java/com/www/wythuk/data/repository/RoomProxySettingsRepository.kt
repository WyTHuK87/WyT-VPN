package com.www.wythuk.data.repository

import com.www.wythuk.data.dao.ProxySettingsDao
import com.www.wythuk.data.entity.ProxySettings as Entity
import com.www.wythuk.data.mapper.toDomain
import com.www.wythuk.data.mapper.toEntity
import com.www.wythuk.domain.model.ProxySettings as Domain
import com.www.wythuk.domain.repository.ProxySettingsRepository
import kotlinx.coroutines.flow.map

class RoomProxySettingsRepository(private val proxySettingsDao: ProxySettingsDao) :
    ProxySettingsRepository {

    override suspend fun upsert(proxySettings: Domain) {
        proxySettingsDao.upsert(proxySettings.toEntity())
    }

    override val flow = proxySettingsDao.getProxySettingsFlow().map { (it ?: Entity()).toDomain() }

    override suspend fun getProxySettings(): Domain {
        return (proxySettingsDao.getProxySettings() ?: Entity()).toDomain()
    }
}
