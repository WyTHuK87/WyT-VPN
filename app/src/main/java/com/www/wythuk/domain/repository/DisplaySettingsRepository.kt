package com.www.wythuk.domain.repository

import com.www.wythuk.domain.enums.MainScreenItem
import com.www.wythuk.domain.model.DisplaySettings
import com.www.wythuk.ui.theme.DarkBackground
import com.www.wythuk.ui.theme.Theme
import kotlinx.coroutines.flow.Flow

interface DisplaySettingsRepository {
    val flow: Flow<DisplaySettings>

    suspend fun getDisplaySettings(): DisplaySettings

    suspend fun updateTheme(theme: Theme)

    suspend fun updateDarkBackground(darkBackground: DarkBackground)

    suspend fun updateUseSystemColors(enabled: Boolean)

    /** ARGB, or null for the default accent */
    suspend fun updateSeedColor(color: Int?)

    suspend fun updateLocale(locale: String?)

    suspend fun updateMainScreenItem(item: MainScreenItem, visible: Boolean)

    suspend fun updateAlreadyDonated(donated: Boolean)
}
