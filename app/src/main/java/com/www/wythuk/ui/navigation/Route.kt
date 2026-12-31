package com.www.wythuk.ui.navigation

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.navigation3.runtime.NavKey
import com.www.wythuk.R
import com.www.wythuk.ui.screens.tunnels.picker.TunnelPickerKind
import kotlinx.serialization.Serializable

@Keep
@Serializable
sealed class Route : NavKey {

    @Keep
    @Serializable
    data object Lock : Route(), SecureRoute {
        override val requiresProtection: Boolean
            get() = true
    }

    @Keep
    @Serializable
    data object Tunnels : Route(), SecureRoute {
        override val requiresProtection: Boolean
            get() = true
    }

    @Keep @Serializable data class TunnelSettings(val id: Int) : Route()

    @Keep
    @Serializable
    data class Config(val id: Int, val live: Boolean = false) : Route(), SecureRoute {
        override val requiresProtection: Boolean
            get() = true
    }

    @Keep @Serializable data class IPv6(val id: Int) : Route()

    @Keep @Serializable data class Failover(val id: Int) : Route()

    @Keep
    @Serializable
    data class ConfigEdit(val id: Int?) : Route(), SecureRoute {
        override val requiresProtection: Boolean
            get() = true
    }

    @Keep
    @Serializable
    data class SplitTunnelGlobal(val id: Int) : Route(), SecureRoute {
        override val requiresProtection: Boolean
            get() = true
    }

    @Keep
    @Serializable
    data object ProxySettings : Route(), SecureRoute {
        override val requiresProtection: Boolean
            get() = true
    }

    @Keep @Serializable data object TgProxy : Route()

    @Keep @Serializable data object Appearance : Route()

    @Keep @Serializable data object Display : Route()

    @Keep @Serializable data object TunnelDetails : Route()

    @Keep @Serializable data object Notifications : Route()

    @Keep
    @Serializable
    data object AutoTunnel : Route(), SecureRoute {
        override val requiresProtection: Boolean
            get() = true
    }

    @Keep
    @Serializable
    data class TunnelPicker(val kind: TunnelPickerKind, val id: Int? = null) : Route()

}

enum class Tab(
    val startRoute: Route,
    val titleRes: Int,
    val inactiveIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val activeIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val index: Int,
) {
    TUNNELS(Route.Tunnels, R.string.tunnels, Icons.Outlined.Home, Icons.Filled.Home, 0),
    SETTINGS(Route.AutoTunnel, R.string.settings, Icons.Outlined.Settings, Icons.Filled.Settings, 1);

    companion object {
        fun fromRoute(route: Route): Tab =
            when (route) {
                is Route.TunnelPicker -> if (route.kind.isAutoTunnel) SETTINGS else TUNNELS
                is Route.Tunnels,
                is Route.TunnelSettings,
                is Route.ConfigEdit,
                is Route.Lock,
                is Route.Config,
                is Route.IPv6,
                is Route.Failover -> TUNNELS
                is Route.AutoTunnel,
                is Route.SplitTunnelGlobal,
                Route.ProxySettings,
                Route.TgProxy,
                Route.Appearance,
                Route.Display,
                Route.TunnelDetails,
                Route.Notifications -> SETTINGS
            }
    }
}

interface SecureRoute {
    val requiresProtection: Boolean
}
