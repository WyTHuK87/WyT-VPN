package com.www.wythuk.domain.repository

import com.www.wythuk.domain.model.LockdownSettings
import kotlinx.coroutines.flow.Flow

interface LockdownSettingsRepository {
    suspend fun upsert(lockdownSettings: LockdownSettings)

    val flow: Flow<LockdownSettings>

    suspend fun getLockdownSettings(): LockdownSettings
}
