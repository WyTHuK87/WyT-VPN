package com.www.wythuk.domain.events

import com.www.wythuk.R
import com.www.wythuk.util.StringValue

sealed class BackendMessage {

    data object DynamicDnsSuccess : BackendMessage()

    fun toStringRes() =
        when (this) {
            DynamicDnsSuccess -> R.string.ddns_success_message
        }

    fun toStringValue() = StringValue.StringResource(this.toStringRes())
}
