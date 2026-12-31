package com.www.wythuk.data.mapper

import com.www.wythuk.data.entity.ProxySettings as Entity
import com.www.wythuk.domain.model.ProxySettings as Domain

fun Entity.toDomain(): Domain =
    Domain(
        id = id,
        socks5ProxyEnabled = socks5ProxyEnabled,
        socks5ProxyBindAddress = socks5ProxyBindAddress,
        httpProxyEnabled = httpProxyEnabled,
        httpProxyBindAddress = httpProxyBindAddress,
        proxyUsername = proxyUsername,
        proxyPassword = proxyPassword,
        allowSocks4 = allowSocks4,
        adGuardAutomationEnabled = adGuardAutomationEnabled,
        adGuardAutomationPassword = adGuardAutomationPassword,
    )

fun Domain.toEntity(): Entity =
    Entity(
        id = id,
        socks5ProxyEnabled = socks5ProxyEnabled,
        socks5ProxyBindAddress = socks5ProxyBindAddress,
        httpProxyEnabled = httpProxyEnabled,
        httpProxyBindAddress = httpProxyBindAddress,
        proxyUsername = proxyUsername,
        proxyPassword = proxyPassword,
        allowSocks4 = allowSocks4,
        adGuardAutomationEnabled = adGuardAutomationEnabled,
        adGuardAutomationPassword = adGuardAutomationPassword,
    )
