package com.www.wythuk.ui.state

import com.www.wythuk.domain.model.LockdownSettings

data class LockdownSettingsUiState(
    val lockdownSettings: LockdownSettings = LockdownSettings(),
    val metered: Boolean = false,
    val dualStack: Boolean = false,
    val bypassLan: Boolean = false,
    val isLoading: Boolean = true,
    val showSaveModal: Boolean = false,
)
