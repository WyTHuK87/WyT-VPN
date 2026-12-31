package com.www.wythuk.ui.screens.settings

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.www.wythuk.R
import com.www.wythuk.domain.enums.TunnelMode
import com.www.wythuk.ui.LocalNavController
import com.www.wythuk.ui.common.button.PreferenceTrailing
import com.www.wythuk.ui.common.button.SurfaceRow
import com.www.wythuk.ui.common.button.TrailingSlot
import com.www.wythuk.ui.common.label.GroupLabel
import com.www.wythuk.ui.common.text.DescriptionText
import com.www.wythuk.ui.navigation.Route
import com.www.wythuk.ui.screens.settings.components.GlobalSplitRow
import com.www.wythuk.ui.screens.settings.proxy.compoents.AppModeBottomSheet
import com.www.wythuk.util.extensions.asTitleString
import com.www.wythuk.util.extensions.capitalize
import com.www.wythuk.viewmodel.SettingsViewModel
import com.www.wythuk.viewmodel.SharedAppViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.viewmodel.koinActivityViewModel
import org.orbitmvi.orbit.compose.collectAsState

/** Backend mode, Telegram proxy and the app list shared by all tunnels. */
@Composable
fun TunnelSection(
    viewModel: SettingsViewModel = koinViewModel(),
    sharedViewModel: SharedAppViewModel = koinActivityViewModel(),
) {
    val context = LocalContext.current
    val navController = LocalNavController.current
    val locale = LocalLocale.current.platformLocale
    val uiState by viewModel.collectAsState()

    if (uiState.isLoading) return

    var showAppModeSheet by rememberSaveable { mutableStateOf(false) }
    val appMode = uiState.settings.tunnelMode

    if (showAppModeSheet)
        AppModeBottomSheet(sharedViewModel::setAppMode, uiState.settings.tunnelMode) {
            showAppModeSheet = false
        }

    Column {
        GroupLabel(
            stringResource(R.string.tunnel).capitalize(locale),
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        SurfaceRow(
            leading = {
                Icon(ImageVector.vectorResource(R.drawable.sdk), contentDescription = null)
            },
            trailing = { modifier ->
                val expand =
                    @Composable {
                        Box(modifier = Modifier.pointerInput(Unit) { detectTapGestures {} }) {
                            IconButton(onClick = { showAppModeSheet = true }, modifier) {
                                Icon(
                                    Icons.Outlined.ExpandMore,
                                    contentDescription = stringResource(R.string.select),
                                )
                            }
                        }
                    }
                when (uiState.settings.tunnelMode) {
                    TunnelMode.VPN -> TrailingSlot { expand() }
                    TunnelMode.PROXY -> PreferenceTrailing { expand() }
                }
            },
            title = stringResource(R.string.backend_mode),
            description = { DescriptionText(appMode.asTitleString(context)) },
            onClick = {
                when (appMode) {
                    TunnelMode.PROXY -> navController.push(Route.ProxySettings)
                    TunnelMode.VPN -> showAppModeSheet = true
                }
            },
        )
        SurfaceRow(
            leading = { Icon(Icons.Outlined.MonitorHeart, null) },
            title = stringResource(R.string.tg_proxy),
            onClick = { navController.push(Route.TgProxy) },
        )
        GlobalSplitRow(viewModel, sharedViewModel)
    }
}
