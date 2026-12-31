package com.www.wythuk.domain.model

import com.www.wythuk.domain.enums.AppLockMethod

data class SecuritySettings(
    val id: Int = 0,
    val isAppLockEnabled: Boolean = false,
    val screenRecordingSecurityEnabled: Boolean = false,
    val appLockMethod: AppLockMethod = AppLockMethod.PIN,
    val lockQuickControls: Boolean = true,
)
