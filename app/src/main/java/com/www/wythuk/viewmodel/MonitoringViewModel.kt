package com.www.wythuk.viewmodel

import androidx.lifecycle.ViewModel
import com.www.wythuk.domain.enums.StatisticRefresh
import com.www.wythuk.domain.repository.MonitoringSettingsRepository
import com.www.wythuk.ui.state.MonitoringUiState
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class MonitoringViewModel(private val monitoringSettingsRepository: MonitoringSettingsRepository) :
    OrbitContainerHost<MonitoringUiState, MonitoringUiState, Nothing>, ViewModel() {

    override val container =
        orbitContainer<MonitoringUiState, Nothing>(
            MonitoringUiState(),
            buildSettings = { repeatOnSubscribedStopTimeout = 5000L },
        ) {
            monitoringSettingsRepository.flow.collect {
                val statisticRefresh = StatisticRefresh.fromValue(it.tunnelStatisticsPollInterval)
                reduce {
                    state.copy(
                        statisticRefresh = statisticRefresh,
                        tunnelStatisticsEnabled = it.tunnelStatisticsEnabled,
                        isLoading = false,
                    )
                }
            }
        }

    fun onLiveTunnelStatisticsChanged(to: Boolean) = intent {
        monitoringSettingsRepository.updateStatisticsEnabled(to)
    }

    fun onStatisticsIntervalChanged(statisticRefresh: StatisticRefresh) = intent {
        monitoringSettingsRepository.updateStatisticRefresh(statisticRefresh.value)
    }
}
