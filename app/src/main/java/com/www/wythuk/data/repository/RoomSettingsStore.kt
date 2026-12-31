package com.www.wythuk.data.repository

import com.www.wythuk.domain.model.AppSettings
import com.www.wythuk.domain.repository.AutoTunnelSettingsRepository
import com.www.wythuk.domain.repository.DisplaySettingsRepository
import com.www.wythuk.domain.repository.DnsSettingsRepository
import com.www.wythuk.domain.repository.GeneralSettingRepository
import com.www.wythuk.domain.repository.IntegrationSettingsRepository
import com.www.wythuk.domain.repository.LockdownSettingsRepository
import com.www.wythuk.domain.repository.MonitoringSettingsRepository
import com.www.wythuk.domain.repository.NotificationSettingsRepository
import com.www.wythuk.domain.repository.ProxySettingsRepository
import com.www.wythuk.domain.repository.SecuritySettingsRepository
import com.www.wythuk.domain.repository.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.shareIn

class RoomSettingsStore(
    general: GeneralSettingRepository,
    display: DisplaySettingsRepository,
    notifications: NotificationSettingsRepository,
    security: SecuritySettingsRepository,
    integrations: IntegrationSettingsRepository,
    monitoring: MonitoringSettingsRepository,
    dns: DnsSettingsRepository,
    lockdown: LockdownSettingsRepository,
    autoTunnel: AutoTunnelSettingsRepository,
    proxy: ProxySettingsRepository,
    scope: CoroutineScope,
) : SettingsStore {

    private val app =
        combine(general.flow, display.flow, notifications.flow, security.flow, integrations.flow) {
            g,
            d,
            n,
            s,
            i ->
            AppSettings(general = g, display = d, notifications = n, security = s, integrations = i)
        }

    private val features =
        combine(monitoring.flow, dns.flow, lockdown.flow, autoTunnel.flow, proxy.flow) {
            m,
            d,
            l,
            a,
            p ->
            AppSettings(monitoring = m, dns = d, lockdown = l, autoTunnel = a, proxy = p)
        }

    // Replay without an initial value, so collectors get real data rather than defaults first.
    override val flow: Flow<AppSettings> =
        combine(app, features) { a, f ->
                a.copy(
                    monitoring = f.monitoring,
                    dns = f.dns,
                    lockdown = f.lockdown,
                    autoTunnel = f.autoTunnel,
                    proxy = f.proxy,
                )
            }
            .distinctUntilChanged()
            .shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)
}
