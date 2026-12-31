package com.www.wythuk.ui.screens.tunnels.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ContentPasteGo
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.www.wythuk.R
import com.www.wythuk.ui.LocalIsAndroidTV
import com.www.wythuk.ui.common.sheet.CustomBottomSheet
import com.www.wythuk.ui.common.sheet.SheetOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TunnelImportSheet(
    onDismiss: () -> Unit,
    onFileClick: () -> Unit,
    onQrClick: () -> Unit,
    onManualImportClick: () -> Unit,
    onClipboardClick: () -> Unit,
    onUrlClick: () -> Unit,
    onWarpClick: () -> Unit,
) {
    val isTv = LocalIsAndroidTV.current

    CustomBottomSheet(
        buildList {
            add(
                SheetOption(
                    Icons.Outlined.FileOpen,
                    stringResource(R.string.add_tunnels_text),
                    onClick = {
                        onDismiss()
                        onFileClick()
                    },
                ),
            )
            if (!isTv)
                add(
                    SheetOption(
                        Icons.Outlined.QrCode,
                        stringResource(R.string.add_from_qr),
                        onClick = {
                            onDismiss()
                            onQrClick()
                        },
                    ),
                )
            add(
                SheetOption(
                    Icons.Outlined.ContentPasteGo,
                    stringResource(R.string.add_from_clipboard),
                    onClick = {
                        onDismiss()
                        onClipboardClick()
                    },
                ),
            )
            add(
                SheetOption(
                    Icons.Outlined.Link,
                    stringResource(R.string.add_from_url),
                    onClick = {
                        onDismiss()
                        onUrlClick()
                    },
                ),
            )
            add(
                SheetOption(
                    Icons.Outlined.Create,
                    stringResource(R.string.create_import),
                    onClick = {
                        onDismiss()
                        onManualImportClick()
                    },
                ),
            )
            add(
                SheetOption(
                    Icons.Outlined.AutoFixHigh,
                    stringResource(R.string.generate_warp),
                    onClick = {
                        onDismiss()
                        onWarpClick()
                    },
                ),
            )
        },
    ) {
        onDismiss()
    }
}
