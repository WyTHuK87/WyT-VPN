package com.www.wythuk.domain.repository

import com.www.wythuk.domain.model.NotificationSettings
import kotlinx.coroutines.flow.Flow

interface NotificationSettingsRepository {
    val flow: Flow<NotificationSettings>

    suspend fun getNotificationSettings(): NotificationSettings

    suspend fun updateLiveUpdates(enabled: Boolean)

    suspend fun updateShowOrigin(enabled: Boolean)

    suspend fun updateShowTransfer(enabled: Boolean)

    suspend fun updateShowRecovery(enabled: Boolean)

    suspend fun updateFailureTint(enabled: Boolean)
}
