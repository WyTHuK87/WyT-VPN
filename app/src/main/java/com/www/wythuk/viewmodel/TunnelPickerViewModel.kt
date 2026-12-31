package com.www.wythuk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.www.wythuk.domain.model.TunnelConfig
import com.www.wythuk.domain.model.TunnelGroup
import com.www.wythuk.domain.repository.TunnelGroupRepository
import com.www.wythuk.domain.repository.TunnelRepository
import com.www.wythuk.ui.state.tunnelsInListOrder
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TunnelPickerViewModel(
    private val tunnelRepository: TunnelRepository,
    groupRepository: TunnelGroupRepository,
) : ViewModel() {

    data class Data(val tunnels: List<TunnelConfig>, val groups: List<TunnelGroup>)

    val data: StateFlow<Data?> =
        combine(tunnelRepository.userTunnelsFlow, groupRepository.flow) { tunnels, groups ->
                Data(tunnelsInListOrder(groups, tunnels), groups)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setMobileDataTunnel(tunnel: TunnelConfig?) = viewModelScope.launch {
        tunnelRepository.updateMobileDataTunnel(tunnel)
    }

    fun setEthernetTunnel(tunnel: TunnelConfig?) = viewModelScope.launch {
        tunnelRepository.updateEthernetTunnel(tunnel)
    }
}
