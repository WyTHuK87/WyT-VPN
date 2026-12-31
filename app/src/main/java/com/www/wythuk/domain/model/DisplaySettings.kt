package com.www.wythuk.domain.model

import com.www.wythuk.domain.enums.MainScreenItem
import com.www.wythuk.ui.theme.ThemeConfig

data class DisplaySettings(
    val id: Int = 0,
    val themeConfig: ThemeConfig = ThemeConfig(),
    val locale: String? = null,
    val showStatus: Boolean = true,
    val showUptime: Boolean = true,
    val showPeerDetails: Boolean = true,
    val showEndpoint: Boolean = true,
    val showProxy: Boolean = true,
    val showRestoreCount: Boolean = false,
    val alreadyDonated: Boolean = false,
) {
    fun shows(item: MainScreenItem): Boolean =
        when (item) {
            MainScreenItem.STATUS -> showStatus
            MainScreenItem.UPTIME -> showUptime
            MainScreenItem.RESTORE_COUNT -> showRestoreCount
            MainScreenItem.PEER_DETAILS -> showPeerDetails
            MainScreenItem.ENDPOINT -> showEndpoint
            MainScreenItem.PROXY -> showProxy
        }

    val showsPeerStats: Boolean
        get() = showPeerDetails || showEndpoint

    val showsAnyStat: Boolean
        get() = MainScreenItem.entries.any { shows(it) }

    /** Whether the main screen shows anything that reveals the user's servers. */
    val showsSensitiveInfo: Boolean
        get() = MainScreenItem.entries.any { it.sensitive && shows(it) }
}
