package com.www.wythuk.domain.repository

import com.www.wythuk.domain.enums.AppLockMethod
import com.www.wythuk.domain.model.SecuritySettings
import kotlinx.coroutines.flow.Flow

interface SecuritySettingsRepository {
    val flow: Flow<SecuritySettings>

    suspend fun getSecuritySettings(): SecuritySettings

    suspend fun updateAppLock(enabled: Boolean, method: AppLockMethod)

    suspend fun updateLockQuickControls(enabled: Boolean)

    suspend fun updateScreenRecordingSecurity(enabled: Boolean)
}
