package com.www.wythuk.ui.screens.autotunnel

import android.app.Activity
import android.net.VpnService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.www.wythuk.R
import com.www.wythuk.ui.common.button.SurfaceRow
import com.www.wythuk.ui.common.text.DescriptionText
import com.www.wythuk.viewmodel.WarpRepairState
import com.www.wythuk.viewmodel.WarpRepairViewModel
import org.koin.compose.viewmodel.koinActivityViewModel

@Composable
fun WarpRepairRow(tunnelId: Int, viewModel: WarpRepairViewModel = koinActivityViewModel()) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    val vpnPermission =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == Activity.RESULT_OK) viewModel.repair(tunnelId)
        }

    SurfaceRow(
        leading = { Icon(Icons.Outlined.Build, contentDescription = null) },
        title = stringResource(R.string.warp_repair),
        description = { DescriptionText(stringResource(R.string.warp_repair_desc)) },
        onClick = {
            val request = VpnService.prepare(context)
            if (request == null) viewModel.repair(tunnelId) else vpnPermission.launch(request)
        },
    )

    val current = state
    if (current != WarpRepairState.Idle) {
        val message =
            when (current) {
                is WarpRepairState.Running ->
                    stringResource(R.string.warp_repair_running, current.attempt, current.total)
                is WarpRepairState.CheckingDns ->
                    stringResource(R.string.warp_repair_dns, current.name)
                is WarpRepairState.Fixed ->
                    stringResource(R.string.warp_repair_fixed, current.dns, current.endpoint)
                WarpRepairState.NoTunnel -> stringResource(R.string.warp_repair_no_tunnel)
                else -> stringResource(R.string.warp_repair_failed)
            }
        val running =
            current is WarpRepairState.Running || current is WarpRepairState.CheckingDns
        AlertDialog(
            // A stray tap outside must not cancel the search
            onDismissRequest = { if (!running) viewModel.dismiss() },
            title = { Text(stringResource(R.string.warp_repair)) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = viewModel::dismiss) {
                    Text(stringResource(if (running) R.string.cancel else R.string.warp_repair_close))
                }
            },
        )
    }
}
