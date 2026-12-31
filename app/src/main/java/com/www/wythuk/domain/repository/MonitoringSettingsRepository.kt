package com.www.wythuk.domain.repository

import com.www.wythuk.domain.model.MonitoringSettings
import kotlinx.coroutines.flow.Flow

interface MonitoringSettingsRepository {
    suspend fun upsert(monitoringSettings: MonitoringSettings)

    val flow: Flow<MonitoringSettings>

    suspend fun getMonitoringSettings(): MonitoringSettings

    suspend fun updateStatisticRefresh(statisticRefresh: Int)

    suspend fun updateStatisticsEnabled(enabled: Boolean)

    suspend fun updateLocalLogs(enabled: Boolean)

    suspend fun updateSeamlessRecovery(enabled: Boolean)

    suspend fun updateSeamlessRecoveryBounceDelay(seconds: Int)
}
