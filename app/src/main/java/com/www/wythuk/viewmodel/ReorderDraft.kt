package com.www.wythuk.viewmodel

import com.www.wythuk.domain.model.TunnelConfig
import com.www.wythuk.domain.model.TunnelGroup

internal data class ReorderDraft(
    val tunnels: List<TunnelConfig>,
    val groups: List<TunnelGroup>,
    val scopeGroupId: Int?,
    val sortAscending: Boolean? = null,
    val originalTunnels: List<TunnelConfig>,
    val originalGroups: List<TunnelGroup>,
    val latencies: Map<Int, Double> = emptyMap(),
)
