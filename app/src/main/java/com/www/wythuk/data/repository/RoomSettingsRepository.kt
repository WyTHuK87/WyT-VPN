package com.www.wythuk.data.repository

import com.www.wythuk.data.dao.GeneralSettingsDao
import com.www.wythuk.data.entity.GeneralSettings as Entity
import com.www.wythuk.data.mapper.toDomain
import com.www.wythuk.domain.enums.TunnelMode
import com.www.wythuk.domain.model.GeneralSettings as Domain
import com.www.wythuk.domain.repository.GeneralSettingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomSettingsRepository(private val dao: GeneralSettingsDao) : GeneralSettingRepository {
    override val flow: Flow<Domain> = dao.flow().map { (it ?: Entity()).toDomain() }

    override suspend fun getGeneralSettings(): Domain = (dao.get() ?: Entity()).toDomain()

    override suspend fun updateAppMode(tunnelMode: TunnelMode) = dao.updateTunnelMode(tunnelMode)

    override suspend fun updateMultiTunnel(enabled: Boolean) = dao.updateMultiTunnel(enabled)

    override suspend fun updateGlobalSplitTunnel(enabled: Boolean) =
        dao.updateGlobalSplitTunnel(enabled)

    override suspend fun updateGlobalAmneziaEnabled(enabled: Boolean) =
        dao.updateGlobalAmnezia(enabled)

    override suspend fun updateStrictSplitTunnel(enabled: Boolean) =
        dao.updateStrictSplitTunnel(enabled)

    override suspend fun updateTunnelScripting(enabled: Boolean) =
        dao.updateTunnelScripting(enabled)

    override suspend fun updatePacketTtl(ttl: Int?) = dao.updatePacketTtl(ttl)
}
