package com.www.wythuk.ui.screens.tunnels.picker

import androidx.annotation.Keep
import androidx.annotation.StringRes
import com.www.wythuk.R
import kotlinx.serialization.Serializable

@Keep
@Serializable
enum class TunnelPickerKind(@param:StringRes val titleRes: Int) {
    ENTRY(R.string.entry_tunnel),
    FALLBACKS(R.string.fallback_tunnels),
    MOBILE_DATA(R.string.preferred_tunnel),
    ETHERNET(R.string.preferred_tunnel),
    COPY_SPLIT(R.string.copy_from),
    COPY_CONFIG(R.string.copy_from);

    val isAutoTunnel: Boolean
        get() = this == MOBILE_DATA || this == ETHERNET
}
