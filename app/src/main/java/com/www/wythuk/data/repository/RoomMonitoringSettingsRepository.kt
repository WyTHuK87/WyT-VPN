package com.www.wythuk.data.repository

import com.www.wythuk.data.dao.MonitoringSettingsDao
import com.www.wythuk.data.entity.MonitoringSettings as Entity
import com.www.wythuk.data.mapper.toDomain
import com.www.wythuk.data.mapper.toEntity
import com.www.wythuk.domain.model.MonitoringSettings as Domain
import com.www.wythuk.domain.repository.MonitoringSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomMonitoringSettingsRepository(private val monitoringSettingsDao: MonitoringSettingsDao) :
    MonitoringSettingsRepository {
    override suspend fun upsert(monitoringSettings: Domain) {
        monitoringSettingsDao.upsert(monitoringSettings.toEntity())
    }

    override val flow: Flow<Domain>
        get() =
            monitoringSettingsDao.getMonitoringSettingsFlow().map { (it ?: Entity()).toDomain() }

    override suspend fun getMonitoringSettings(): Domain {
        return (monitoringSettingsDao.getMonitoringSettings() ?: Entity()).toDomain()
    }

    override suspend fun updateStatisticRefresh(statisticRefresh: Int) {
        monitoringSettingsDao.updateStatisticsInterval(statisticRefresh)
    }

    override suspend fun updateStatisticsEnabled(enabled: Boolean) {
        monitoringSettingsDao.updateStatisticsEnabled(enabled)
    }

    override suspend fun updateLocalLogs(enabled: Boolean) =
        monitoringSettingsDao.updateLocalLogs(enabled)

    override suspend fun updateSeamlessRecovery(enabled: Boolean) =
        monitoringSettingsDao.updateSeamlessRecovery(enabled)

    override suspend fun updateSeamlessRecoveryBounceDelay(seconds: Int) =
        monitoringSettingsDao.updateSeamlessRecoveryBounceDelay(seconds)
}
