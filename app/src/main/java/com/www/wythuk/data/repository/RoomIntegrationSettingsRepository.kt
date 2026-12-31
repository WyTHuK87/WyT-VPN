package com.www.wythuk.data.repository

import com.www.wythuk.data.dao.IntegrationSettingsDao
import com.www.wythuk.data.entity.IntegrationSettings as Entity
import com.www.wythuk.data.mapper.toDomain
import com.www.wythuk.domain.model.IntegrationSettings as Domain
import com.www.wythuk.domain.repository.IntegrationSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomIntegrationSettingsRepository(private val dao: IntegrationSettingsDao) :
    IntegrationSettingsRepository {
    override val flow: Flow<Domain> = dao.flow().map { (it ?: Entity()).toDomain() }

    override suspend fun getIntegrationSettings(): Domain = (dao.get() ?: Entity()).toDomain()

    override suspend fun updateShortcuts(enabled: Boolean) = dao.updateShortcuts(enabled)

    override suspend fun updateRestoreOnBoot(enabled: Boolean) = dao.updateRestoreOnBoot(enabled)

    override suspend fun updateAlwaysOnVpn(enabled: Boolean) = dao.updateAlwaysOnVpn(enabled)

    override suspend fun updateRemoteControl(enabled: Boolean, key: String?) =
        dao.updateRemoteControl(enabled, key)

    override suspend fun updateRemoteKey(key: String?) = dao.updateRemoteKey(key)
}
