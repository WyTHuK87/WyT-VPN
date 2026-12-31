package com.www.wythuk.ui.screens.tunnels.splittunnel.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.www.wythuk.R
import com.www.wythuk.domain.model.InstalledPackage
import com.www.wythuk.ui.LocalIsAndroidTV
import com.www.wythuk.ui.common.banner.InfoNotice
import com.www.wythuk.ui.common.label.GroupLabel
import com.www.wythuk.ui.screens.tunnels.splittunnel.state.SplitBehavior
import com.www.wythuk.ui.state.MultihopSplitNote
import com.www.wythuk.ui.state.SplitAppListSummary

@Composable
fun SplitTunnelContent(
    activeBehavior: SplitBehavior,
    selectedPackages: Set<String>,
    installedPackages: List<InstalledPackage>,
    onAppSelectionToggle: (String, Boolean) -> Unit,
    showSystemApps: Boolean,
    globalOverride: SplitAppListSummary? = null,
    multihopNote: MultihopSplitNote? = null,
    inactiveNotice: Pair<String, String>? = null,
    entryFor: List<String> = emptyList(),
) {
    val isTv = LocalIsAndroidTV.current
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (isTv) focusRequester.requestFocus() }

    var query by rememberSaveable { mutableStateOf("") }
    val locale = LocalLocale.current
    // Pin the selection from the first time this mode is shown.
    val showApps = activeBehavior != SplitBehavior.ALL
    val pinnedByBehavior = remember { mutableMapOf<SplitBehavior, Set<String>>() }
    val pinnedPackages =
        if (showApps) pinnedByBehavior.getOrPut(activeBehavior) { selectedPackages } else emptySet()
    val filteredAndSortedPackages =
        remember(
            installedPackages,
            query,
            pinnedPackages,
            selectedPackages,
            showSystemApps,
            locale,
        ) {
            filterAndSortPackages(
                installedPackages,
                query,
                pinnedPackages,
                selectedPackages,
                showSystemApps,
                locale,
            )
        }

    Column(modifier = Modifier.fillMaxSize()) {
        if (inactiveNotice != null) {
            InfoNotice(title = inactiveNotice.first, message = inactiveNotice.second)
        }
        if (globalOverride != null) {
            InfoNotice(
                title = stringResource(R.string.managed_globally),
                message = stringResource(R.string.split_override_notice),
                detail = splitAppsLabel(globalOverride),
            )
        }
        if (multihopNote != null) {
            InfoNotice(
                title = stringResource(R.string.multihop),
                message = multihopSplitLabel(multihopNote),
            )
        }
        if (entryFor.isNotEmpty()) {
            InfoNotice(
                title = stringResource(R.string.multihop),
                message =
                    stringResource(R.string.multihop_entry_for_notice, entryFor.joinToString()),
            )
        }
        if (showApps) {
            Column(modifier = Modifier.padding(top = 16.dp).focusRequester(focusRequester)) {
                GroupLabel(
                    stringResource(
                        when (activeBehavior) {
                            SplitBehavior.INCLUDE -> R.string.select_apps_to_include
                            SplitBehavior.EXCLUDE -> R.string.select_apps_to_exclude
                            SplitBehavior.ALL -> R.string.select_apps_to_exclude
                        },
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                AppSearchField(query = query, onQueryChange = { query = it })
            }
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filteredAndSortedPackages, key = { it.packageName }) { pkg ->
                    val selected = selectedPackages.contains(pkg.packageName)
                    AppListItem(
                        installedPackage = pkg,
                        isSelected = selected,
                        onToggle = { onAppSelectionToggle(pkg.packageName, it) },
                    )
                }
            }
        }
    }
}
