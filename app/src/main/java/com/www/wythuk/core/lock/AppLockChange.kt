package com.www.wythuk.core.lock

import com.www.wythuk.domain.enums.AppLockMethod

enum class AppLockChange {
    TURN_OFF,
    USE_PIN,
    USE_DEVICE_LOCK,
    UNLOCK_QUICK_CONTROLS,
}

data class LockConfirmation(val change: AppLockChange, val method: AppLockMethod)
