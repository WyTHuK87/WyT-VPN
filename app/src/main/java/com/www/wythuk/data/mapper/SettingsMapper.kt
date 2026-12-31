package com.www.wythuk.data.mapper

import android.os.Build
import com.www.wythuk.data.entity.DisplaySettings as DisplayEntity
import com.www.wythuk.data.entity.GeneralSettings as GeneralEntity
import com.www.wythuk.data.entity.IntegrationSettings as IntegrationEntity
import com.www.wythuk.data.entity.NotificationSettings as NotificationEntity
import com.www.wythuk.data.entity.SecuritySettings as SecurityEntity
import com.www.wythuk.domain.model.DisplaySettings
import com.www.wythuk.domain.model.GeneralSettings
import com.www.wythuk.domain.model.IntegrationSettings
import com.www.wythuk.domain.model.NotificationSettings
import com.www.wythuk.domain.model.SecuritySettings
import com.www.wythuk.ui.theme.DarkBackground
import com.www.wythuk.ui.theme.Theme
import com.www.wythuk.ui.theme.ThemeConfig

fun GeneralEntity.toDomain(): GeneralSettings =
    GeneralSettings(
        id = id,
        tunnelMode = tunnelMode,
        isMultiTunnelEnabled = isMultiTunnelEnabled,
        // The shared app list is always in use
        isGlobalSplitTunnelEnabled = true,
        isGlobalAmneziaEnabled = isGlobalAmneziaEnabled,
        // Always on where Android supports it (10+), there is no switch for it
        strictSplitTunnelEnabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q,
        tunnelScriptingEnabled = tunnelScriptingEnabled,
        packetTtl = packetTtl,
    )

fun DisplayEntity.toDomain(): DisplaySettings =
    DisplaySettings(
        id = id,
        themeConfig =
            ThemeConfig(
                theme = enumOrDefault(theme, Theme.SYSTEM),
                darkBackground = enumOrDefault(darkBackground, DarkBackground.DEFAULT),
                useSystemColors = useSystemColors,
                seedColor = customSeedColor,
            ),
        locale = locale,
        showStatus = showStatus,
        showUptime = showUptime,
        showPeerDetails = showPeerDetails,
        showEndpoint = showEndpoint,
        showProxy = showProxy,
        showRestoreCount = showRestoreCount,
        alreadyDonated = alreadyDonated,
    )

fun NotificationEntity.toDomain(): NotificationSettings =
    NotificationSettings(
        id = id,
        isLiveUpdatesEnabled = isLiveUpdatesEnabled,
        showOrigin = showOrigin,
        showTransfer = showTransfer,
        showRecovery = showRecovery,
        failureTint = failureTint,
    )

fun SecurityEntity.toDomain(): SecuritySettings =
    SecuritySettings(
        id = id,
        isAppLockEnabled = isPinLockEnabled,
        screenRecordingSecurityEnabled = screenRecordingSecurityEnabled,
        appLockMethod = appLockMethod,
        lockQuickControls = lockQuickControls,
    )

fun IntegrationEntity.toDomain(): IntegrationSettings =
    IntegrationSettings(
        id = id,
        isShortcutsEnabled = isShortcutsEnabled,
        isRestoreOnBootEnabled = isRestoreOnBootEnabled,
        isAlwaysOnVpnEnabled = isAlwaysOnVpnEnabled,
        isRemoteControlEnabled = isRemoteControlEnabled,
        remoteKey = remoteKey,
    )

/** Unknown values, from a newer version or a bad restore, fall back instead of crashing */
private inline fun <reified T : Enum<T>> enumOrDefault(value: String, default: T): T =
    enumValues<T>().firstOrNull { it.name.equals(value, ignoreCase = true) } ?: default
