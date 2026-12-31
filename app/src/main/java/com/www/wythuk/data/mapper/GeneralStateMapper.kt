package com.www.wythuk.data.mapper

import com.www.wythuk.data.entity.AppState as Entity
import com.www.wythuk.domain.model.AppState as Domain

fun Entity.toDomain(): Domain =
    Domain(
        isLocationDisclosureShown = isLocationDisclosureShown,
        isBatteryOptimizationDisableShown = isBatteryOptimizationDisableShown,
        isNotificationPermissionRequested = isNotificationPermissionRequested,
        shouldShowDonationSnackbar = shouldShowDonationSnackbar,
        isDesktopPromptShown = isDesktopPromptShown,
    )
