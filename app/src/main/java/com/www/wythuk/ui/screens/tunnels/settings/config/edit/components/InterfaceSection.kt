package com.www.wythuk.ui.screens.tunnels.settings.config.edit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wgtunnel.parser.AmneziaPresets.Mimic
import com.www.wythuk.R
import com.www.wythuk.ui.LocalIsAndroidTV
import com.www.wythuk.ui.common.label.GroupLabel
import com.www.wythuk.ui.common.text.DescriptionText
import com.www.wythuk.ui.common.textbox.ConfigurationTextBox
import com.www.wythuk.ui.state.ConfigUiState
import com.www.wythuk.ui.state.EditableInterface

@Composable
fun InterfaceSection(
    uiState: ConfigUiState,
    onInterfaceChange: (EditableInterface) -> Unit,
    onTunnelNameChange: (String) -> Unit,
    onMimic: (Mimic) -> Unit,
    onToggleScripts: () -> Unit,
    onToggleAmneziaValues: () -> Unit,
    onToggleAmneziaCompat: () -> Unit,
    onToggleDropdown: (Boolean) -> Unit,
) {
    val isTv = LocalIsAndroidTV.current

    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier.height(48.dp).padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    GroupLabel(stringResource(R.string.interface_))
                }
                Row {
                    if (isTv) {
                        RotateKeysButton { privateKey, publicKey ->
                            onInterfaceChange(
                                uiState.draft.config.`interface`.copy(
                                    privateKey = privateKey,
                                    publicKey = publicKey,
                                ),
                            )
                        }
                    }
                    InterfaceDropdown(
                        uiState = uiState,
                        onToggleDropdown = onToggleDropdown,
                        onToggleScripts = onToggleScripts,
                        onToggleAmneziaValues = onToggleAmneziaValues,
                        onToggleAmneziaCompatibility = onToggleAmneziaCompat,
                        onMimic = onMimic,
                    )
                }
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                ConfigurationTextBox(
                    value = uiState.draft.tunnelName,
                    enabled = !uiState.isRunning,
                    onValueChange = onTunnelNameChange,
                    label = stringResource(R.string.name),
                    isError = uiState.isTunnelNameTaken,
                    supportingText =
                        if (uiState.isRunning) {
                            {
                                DescriptionText(
                                    stringResource(R.string.tunnel_running_name_message),
                                )
                            }
                        } else null,
                    hint =
                        stringResource(
                                R.string.hint_template,
                                stringResource(R.string.tunnel_name),
                            )
                            .lowercase(locale = LocalLocale.current.platformLocale),
                    modifier = Modifier.fillMaxWidth(),
                )
                InterfaceFields(uiState = uiState, onInterfaceChange = onInterfaceChange)
            }
        }
    }
}
