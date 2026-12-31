package com.www.wythuk.ui.navigation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.ContentPasteGo
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Reorder
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.www.wythuk.R
import com.www.wythuk.ui.navigation.NavController
import com.www.wythuk.ui.navigation.Route
import com.www.wythuk.ui.navigation.Route.AutoTunnel
import com.www.wythuk.ui.navigation.Route.Config
import com.www.wythuk.ui.navigation.Route.ConfigEdit
import com.www.wythuk.ui.navigation.Route.IPv6
import com.www.wythuk.ui.navigation.Route.Lock
import com.www.wythuk.ui.navigation.Route.ProxySettings
import com.www.wythuk.ui.navigation.Route.SplitTunnelGlobal
import com.www.wythuk.ui.navigation.Route.TunnelSettings
import com.www.wythuk.ui.navigation.Route.Tunnels
import com.www.wythuk.ui.screens.pin.LocalAppLocked
import com.www.wythuk.ui.sideeffect.LocalSideEffect
import com.www.wythuk.ui.state.GlobalAppUiState
import com.www.wythuk.ui.state.NavbarState
import com.www.wythuk.viewmodel.SharedAppViewModel

@Composable
fun currentRouteAsNavbarState(
    globalState: GlobalAppUiState,
    sharedViewModel: SharedAppViewModel,
    route: Route?,
    navController: NavController,
): State<NavbarState> {
    val keyboardController = LocalSoftwareKeyboardController.current
    val resources = LocalResources.current

    return remember(route, globalState, resources) {
        derivedStateOf {
            when (route) {
                AutoTunnel -> {
                    NavbarState(
                        showBottomItems = true,
                        topTitle = resources.getString(R.string.settings),
                    )
                }
                Route.TgProxy -> {
                    NavbarState(
                        topLeading = { TvBackButton { navController.pop() } },
                        showBottomItems = true,
                        topTitle = resources.getString(R.string.tg_proxy),
                    )
                }
                Route.Appearance -> {
                    NavbarState(
                        topLeading = { TvBackButton { navController.pop() } },
                        showBottomItems = true,
                        topTitle = resources.getString(R.string.appearance),
                    )
                }
                Route.Display -> {
                    NavbarState(
                        topLeading = { TvBackButton { navController.pop() } },
                        showBottomItems = true,
                        topTitle = resources.getString(R.string.display_theme),
                    )
                }
                Route.TunnelDetails -> {
                    NavbarState(
                        topLeading = { TvBackButton { navController.pop() } },
                        showBottomItems = true,
                        topTitle = resources.getString(R.string.tunnel_details),
                    )
                }
                Route.Notifications -> {
                    NavbarState(
                        topLeading = { TvBackButton { navController.pop() } },
                        showBottomItems = true,
                        topTitle = resources.getString(R.string.notifications),
                    )
                }
                Lock -> {
                    NavbarState(showBottomItems = false)
                }
                ProxySettings -> {
                    NavbarState(
                        topLeading = { TvBackButton { navController.pop() } },
                        showBottomItems = true,
                        topTitle = resources.getString(R.string.proxy_settings),
                        topTrailing = {
                            IconButton(
                                onClick = {
                                    keyboardController?.hide()
                                    sharedViewModel.postSideEffect(LocalSideEffect.SaveChanges)
                                },
                            ) {
                                Icon(Icons.Rounded.Save, stringResource(R.string.save))
                            }
                        },
                    )
                }
                is ConfigEdit -> {
                    val tunnelName = globalState.tunnelNames[route.id]
                    NavbarState(
                        topLeading = { TvBackButton { navController.pop() } },
                        showBottomItems = true,
                        topTitle = tunnelName ?: resources.getString(R.string.new_tunnel),
                        topTrailing = {
                            IconButton(
                                onClick = {
                                    keyboardController?.hide()
                                    sharedViewModel.postSideEffect(LocalSideEffect.SaveChanges)
                                },
                            ) {
                                Icon(Icons.Rounded.Save, stringResource(R.string.save))
                            }
                            IconButton(
                                onClick = {
                                    sharedViewModel.postSideEffect(LocalSideEffect.ShowSensitive)
                                },
                            ) {
                                Icon(
                                    Icons.Outlined.RemoveRedEye,
                                    stringResource(R.string.show_password),
                                )
                            }
                            if (globalState.tunnelNames.isNotEmpty())
                                IconButton(
                                    onClick = {
                                        sharedViewModel.postSideEffect(
                                            LocalSideEffect.Modal.SelectTunnel,
                                        )
                                    },
                                ) {
                                    Icon(
                                        Icons.Outlined.ContentPasteGo,
                                        stringResource(R.string.copy_from),
                                    )
                                }
                        },
                    )
                }
                is SplitTunnelGlobal -> {
                    NavbarState(
                        topLeading = { TvBackButton { navController.pop() } },
                        topTitle = resources.getString(R.string.splt_tunneling),
                        topTrailing = {
                            var showOverflowMenu by remember { mutableStateOf(false) }
                            val showSystemApps by
                                sharedViewModel.showSplitSystemApps.collectAsStateWithLifecycle()
                            val appListSize by
                                sharedViewModel.splitAppListSize.collectAsStateWithLifecycle()
                            Row {
                                IconButton(
                                    onClick = {
                                        sharedViewModel.postSideEffect(LocalSideEffect.SaveChanges)
                                    },
                                ) {
                                    Icon(Icons.Rounded.Save, stringResource(R.string.save))
                                }
                                IconButton(onClick = { showOverflowMenu = true }) {
                                    Icon(
                                        Icons.Outlined.MoreVert,
                                        contentDescription = stringResource(R.string.more_options),
                                    )
                                }
                                DropdownMenu(
                                    expanded = showOverflowMenu && !LocalAppLocked.current,
                                    onDismissRequest = { showOverflowMenu = false },
                                    containerColor =
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                    tonalElevation = 4.dp,
                                    shadowElevation = 4.dp,
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.copy_from)) },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Outlined.ContentPasteGo,
                                                contentDescription = null,
                                            )
                                        },
                                        onClick = {
                                            showOverflowMenu = false
                                            sharedViewModel.postSideEffect(
                                                LocalSideEffect.Modal.SelectTunnel,
                                            )
                                        },
                                    )
                                    // Only the include and exclude modes have an app list
                                    appListSize?.let { size ->
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.copy_app_list)) },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Outlined.ContentCopy,
                                                    contentDescription = null,
                                                )
                                            },
                                            enabled = size > 0,
                                            onClick = {
                                                showOverflowMenu = false
                                                sharedViewModel.postSideEffect(
                                                    LocalSideEffect.CopyToClipboard,
                                                )
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = {
                                                Text(stringResource(R.string.paste_app_list))
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Outlined.ContentPaste,
                                                    contentDescription = null,
                                                )
                                            },
                                            onClick = {
                                                showOverflowMenu = false
                                                sharedViewModel.postSideEffect(
                                                    LocalSideEffect.PasteFromClipboard,
                                                )
                                            },
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(
                                                    if (showSystemApps) R.string.hide_system_apps
                                                    else R.string.show_system_apps,
                                                ),
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                if (showSystemApps) Icons.Outlined.VisibilityOff
                                                else Icons.Outlined.Visibility,
                                                contentDescription = null,
                                            )
                                        },
                                        onClick = {
                                            showOverflowMenu = false
                                            sharedViewModel.setShowSplitSystemApps(!showSystemApps)
                                        },
                                    )
                                }
                            }
                        },
                        showBottomItems = true,
                    )
                }
                is TunnelSettings -> {
                    val tunnelName = globalState.tunnelNames[route.id]
                    NavbarState(
                        topLeading = { TvBackButton { navController.pop() } },
                        showBottomItems = true,
                        topTitle = resources.getString(R.string.splt_tunneling),
                    )
                }
                Tunnels -> {
                    val selecting = globalState.selectedTunnelCount > 0
                    NavbarState(
                        topLeading =
                            when {
                                globalState.isReorderMode -> {
                                    {
                                        TvBackButton {
                                            if (globalState.reorderScopeTitle != null) {
                                                sharedViewModel.exitReorderScope()
                                            } else {
                                                sharedViewModel.cancelReorder()
                                            }
                                        }
                                    }
                                }
                                selecting -> {
                                    {
                                        IconButton(
                                            onClick = sharedViewModel::clearSelectedTunnels,
                                        ) {
                                            Icon(
                                                Icons.Rounded.Close,
                                                stringResource(R.string.cancel),
                                            )
                                        }
                                    }
                                }
                                else -> null
                            },
                        topTitle =
                            when {
                                globalState.isReorderMode &&
                                    globalState.reorderScopeTitle != null ->
                                    globalState.reorderScopeTitle
                                globalState.isReorderMode -> resources.getString(R.string.reorder)
                                selecting ->
                                    resources.getString(
                                        R.string.n_selected,
                                        globalState.selectedTunnelCount,
                                    )
                                else -> resources.getString(R.string.tunnels)
                            },
                        topTrailing = {
                            when {
                                globalState.isReorderMode ->
                                    Row {
                                        IconButton(onClick = sharedViewModel::saveReorder) {
                                            Icon(
                                                Icons.Rounded.Check,
                                                stringResource(R.string.done),
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                sharedViewModel.postSideEffect(
                                                    LocalSideEffect.Sheet.ReorderActions,
                                                )
                                            },
                                        ) {
                                            Icon(
                                                Icons.Outlined.MoreVert,
                                                stringResource(R.string.more_options),
                                            )
                                        }
                                    }
                                selecting ->
                                    Row {
                                        if (globalState.canMoveToGroup) {
                                            IconButton(
                                                onClick = {
                                                    sharedViewModel.postSideEffect(
                                                        LocalSideEffect.Sheet.MoveToGroup,
                                                    )
                                                },
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Folder,
                                                    stringResource(R.string.move_to_group),
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                sharedViewModel.postSideEffect(
                                                    LocalSideEffect.Sheet.SelectionActions,
                                                )
                                            },
                                        ) {
                                            Icon(
                                                Icons.Outlined.MoreVert,
                                                stringResource(R.string.more_options),
                                            )
                                        }
                                    }
                                else -> {
                                    var showOverflowMenu by remember { mutableStateOf(false) }
                                    val showTunnelMenu = globalState.tunnelNames.size > 1
                                    Row {
                                        IconButton(
                                            onClick = {
                                                sharedViewModel.postSideEffect(
                                                    LocalSideEffect.Sheet.ImportTunnels,
                                                )
                                            },
                                        ) {
                                            Icon(
                                                Icons.Rounded.Add,
                                                stringResource(R.string.add_tunnel),
                                            )
                                        }
                                        if (showTunnelMenu) {
                                            IconButton(onClick = { showOverflowMenu = true }) {
                                                Icon(
                                                    Icons.Outlined.MoreVert,
                                                    contentDescription =
                                                        stringResource(R.string.more_options),
                                                )
                                            }
                                            DropdownMenu(
                                                expanded =
                                                    showOverflowMenu && !LocalAppLocked.current,
                                                onDismissRequest = { showOverflowMenu = false },
                                                containerColor =
                                                    MaterialTheme.colorScheme.surface.copy(
                                                        alpha = 0.8f,
                                                    ),
                                                tonalElevation = 4.dp,
                                                shadowElevation = 4.dp,
                                            ) {
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(stringResource(R.string.reorder))
                                                    },
                                                    leadingIcon = {
                                                        Icon(
                                                            Icons.Rounded.Reorder,
                                                            contentDescription = null,
                                                        )
                                                    },
                                                    onClick = {
                                                        showOverflowMenu = false
                                                        sharedViewModel.enterReorderMode()
                                                    },
                                                )
                                                if (!globalState.hasActiveTunnel) {
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                stringResource(
                                                                    R.string.ping_servers,
                                                                ),
                                                            )
                                                        },
                                                        leadingIcon = {
                                                            Icon(
                                                                Icons.Rounded.NetworkCheck,
                                                                contentDescription = null,
                                                            )
                                                        },
                                                        onClick = {
                                                            showOverflowMenu = false
                                                            sharedViewModel.pingTunnels()
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        showBottomItems = true,
                    )
                }
                is Route.TunnelPicker -> {
                    NavbarState(
                        topLeading = { TvBackButton { navController.pop() } },
                        topTitle = resources.getString(route.kind.titleRes),
                        showBottomItems = true,
                    )
                }
                is Config -> {
                    val tunnelName = globalState.tunnelNames[route.id] ?: ""
                    NavbarState(
                        topLeading = { TvBackButton { navController.pop() } },
                        topTrailing = {
                            var showOverflowMenu by remember { mutableStateOf(false) }
                            if (!route.live) {
                                IconButton(onClick = { navController.push(ConfigEdit(route.id)) }) {
                                    Icon(
                                        Icons.Outlined.Edit,
                                        contentDescription = stringResource(R.string.edit_tunnel),
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    sharedViewModel.postSideEffect(LocalSideEffect.ShowSensitive)
                                },
                            ) {
                                Icon(
                                    Icons.Outlined.RemoveRedEye,
                                    stringResource(R.string.toggle_sensitive_data_visibility),
                                )
                            }

                            if (!route.live) {
                                IconButton(onClick = { showOverflowMenu = true }) {
                                    Icon(
                                        Icons.Outlined.MoreVert,
                                        contentDescription = stringResource(R.string.more_options),
                                    )
                                }

                                DropdownMenu(
                                    expanded = showOverflowMenu && !LocalAppLocked.current,
                                    onDismissRequest = { showOverflowMenu = false },
                                    containerColor =
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                    tonalElevation = 4.dp,
                                    shadowElevation = 4.dp,
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.show_qr)) },
                                        leadingIcon = { Icon(Icons.Default.QrCode, null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            sharedViewModel.postSideEffect(LocalSideEffect.Modal.QR)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.copy)) },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Outlined.ContentCopy,
                                                contentDescription = null,
                                            )
                                        },
                                        onClick = {
                                            showOverflowMenu = false
                                            sharedViewModel.postSideEffect(
                                                LocalSideEffect.CopyToClipboard,
                                            )
                                        },
                                    )
                                }
                            }
                        },
                        topTitle = tunnelName,
                        showBottomItems = true,
                    )
                }
                is IPv6 -> {
                    NavbarState(
                        topLeading = { TvBackButton { navController.pop() } },
                        topTitle = resources.getString(R.string.ipv6_settings),
                        showBottomItems = true,
                    )
                }
                is Route.Failover -> {
                    NavbarState(
                        topLeading = { TvBackButton { navController.pop() } },
                        topTitle = resources.getString(R.string.tunnel_fallback),
                        showBottomItems = true,
                    )
                }
                null -> {
                    NavbarState()
                }
            }
        }
    }
}
