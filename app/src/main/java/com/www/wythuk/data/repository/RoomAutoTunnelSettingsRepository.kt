package com.www.wythuk.data.repository

import com.www.wythuk.data.dao.AutoTunnelSettingsDao
import com.www.wythuk.data.entity.AutoTunnelSettings as Entity
import com.www.wythuk.data.mapper.toDomain
import com.www.wythuk.data.mapper.toEntity
import com.www.wythuk.domain.model.AutoTunnelSettings as Domain
import com.www.wythuk.domain.repository.AutoTunnelSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomAutoTunnelSettingsRepository(private val autoTunnelSettingsDao: AutoTunnelSettingsDao) :
    AutoTunnelSettingsRepository {
    override suspend fun upsert(autoTunnelSettings: Domain) {
        autoTunnelSettingsDao.upsert(autoTunnelSettings.toEntity())
    }

    override val flow: Flow<Domain>
        get() =
            autoTunnelSettingsDao.getAutoTunnelSettingsFlow().map { (it ?: Entity()).toDomain() }

    override suspend fun getAutoTunnelSettings(): Domain {
        return (autoTunnelSettingsDao.getAutoTunnelSettings() ?: Entity()).toDomain()
    }

    override suspend fun updateAutoTunnelEnabled(enabled: Boolean) {
        autoTunnelSettingsDao.updateAutoTunnelEnabled(enabled)
    }

    override suspend fun updateDisableOnCaptivePortal(enabled: Boolean) {
        autoTunnelSettingsDao.updateDisableOnCaptivePortal(enabled)
    }

    override suspend fun updateWifiWithoutInternetAsMobile(enabled: Boolean) {
        autoTunnelSettingsDao.updateWifiWithoutInternetAsMobile(enabled)
    }

    override suspend fun updateAndroidAutoSettle(enabled: Boolean) {
        autoTunnelSettingsDao.updateAndroidAutoSettle(enabled)
    }

    override suspend fun updateRespectOtherVpn(enabled: Boolean) {
        autoTunnelSettingsDao.updateRespectOtherVpn(enabled)
    }

    override suspend fun updateTunnelFallback(enabled: Boolean) {
        autoTunnelSettingsDao.updateTunnelFallback(enabled)
    }

    override suspend fun updateWifiStopDelay(seconds: Int) {
        autoTunnelSettingsDao.updateWifiStopDelay(seconds)
    }
}
