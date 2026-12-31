package com.www.wythuk.data.mapper

import com.www.wythuk.data.entity.MonitoringSettings as Entity
import com.www.wythuk.domain.model.MonitoringSettings as Domain

fun Entity.toDomain(): Domain =
    Domain(
        id = id,
        tunnelStatisticsEnabled = tunnelStatisticsEnabled,
        tunnelStatisticsPollInterval = tunnelStatisticsPollInterval,
        isLocalLogsEnabled = isLocalLogsEnabled,
        seamlessRecoveryEnabled = seamlessRecoveryEnabled,
        seamlessRecoveryBounceDelaySec = seamlessRecoveryBounceDelaySec,
    )

fun Domain.toEntity(): Entity =
    Entity(
        id = id,
        tunnelStatisticsEnabled = tunnelStatisticsEnabled,
        tunnelStatisticsPollInterval = tunnelStatisticsPollInterval,
        isLocalLogsEnabled = isLocalLogsEnabled,
        seamlessRecoveryEnabled = seamlessRecoveryEnabled,
        seamlessRecoveryBounceDelaySec = seamlessRecoveryBounceDelaySec,
    )
