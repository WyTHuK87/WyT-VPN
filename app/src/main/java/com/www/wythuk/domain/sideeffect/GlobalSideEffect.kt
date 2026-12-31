package com.www.wythuk.domain.sideeffect

import android.net.Uri
import com.dokar.sonner.ToastType
import com.www.wythuk.domain.enums.TunnelMode
import com.www.wythuk.domain.model.TunnelConfig
import com.www.wythuk.util.StringValue
import java.io.File

sealed class GlobalSideEffect {

    data class Snackbar(
        val message: StringValue,
        val type: ToastType,
        val actionLabel: String? = null,
        val onAction: (() -> Unit)? = null,
        val durationMs: Long? = null,
    ) : GlobalSideEffect()

    data object PopBackStack : GlobalSideEffect()

    data class LaunchUrl(val url: String) : GlobalSideEffect()

    data class ExportFile(
        val uri: Uri?,
        val fileName: String,
        val mimeType: String,
        val successMessage: StringValue,
        val prepareFile: suspend (File) -> Unit,
        val onComplete: () -> Unit = {},
    ) : GlobalSideEffect()

    data class RequestVpnPermission(
        val requestingMode: TunnelMode?,
        val config: TunnelConfig?,
        val enableKillSwitch: Boolean = false,
    ) : GlobalSideEffect()

    data class RequestNotificationPermission(val pendingAction: NotificationPendingAction) :
        GlobalSideEffect()


    data object CreateAppPin : GlobalSideEffect()

    data object PromptDeviceLock : GlobalSideEffect()
}

sealed class NotificationPendingAction {
    data class StartTunnel(val config: TunnelConfig) : NotificationPendingAction()

    data object ToggleAutoTunnel : NotificationPendingAction()
}
