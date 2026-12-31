package com.www.wythuk.ui.state

import com.www.wythuk.domain.enums.StatisticRefresh

data class MonitoringUiState(
    val tunnelStatisticsEnabled: Boolean = false,
    val statisticRefresh: StatisticRefresh = StatisticRefresh.BALANCED,
    val isLoading: Boolean = true,
)
