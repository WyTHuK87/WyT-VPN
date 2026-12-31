package com.www.wythuk.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager.IMPORTANCE_LOW
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.Action
import androidx.core.app.NotificationCompat.Builder
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.NotificationManagerCompat.IMPORTANCE_HIGH
import com.www.wythuk.MainActivity
import com.www.wythuk.R
import com.www.wythuk.core.broadcast.NotificationActionReceiver
import com.www.wythuk.core.lock.AppLockManager
import com.www.wythuk.core.lock.PinGateActivity
import com.www.wythuk.domain.enums.NotificationAction
import com.www.wythuk.notification.NotificationService.Companion.EXTRA_ID

class AndroidNotificationService(
    override val context: Context,
    private val appLockManager: AppLockManager,
) : NotificationService {

    private val notificationManager = NotificationManagerCompat.from(context)

    override fun createNotification(
        channel: NotificationChannels,
        title: CharSequence,
        subText: String?,
        actions: Collection<Action>,
        description: String,
        showTimestamp: Boolean,
        onGoing: Boolean,
        onlyAlertOnce: Boolean,
        groupKey: String?,
        isGroupSummary: Boolean,
        style: NotificationCompat.Style?,
        requestPromotedOngoing: Boolean,
        shortCriticalText: String?,
        chronometerBaseMillis: Long?,
        color: Int?,
        smallIcon: Int?,
    ): Notification {
        notificationManager.createNotificationChannel(channel.asChannel())
        return channel
            .asBuilder()
            .apply {
                actions.forEach { addAction(it) }
                setContentTitle(title)
                if (subText != null) setSubText(subText)
                setContentIntent(
                    PendingIntent.getActivity(
                        context,
                        0,
                        Intent(context, MainActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                        PendingIntent.FLAG_IMMUTABLE,
                    ),
                )
                setContentText(description)
                setOnlyAlertOnce(onlyAlertOnce)
                setOngoing(onGoing)
                setShowWhen(showTimestamp)
                setSmallIcon(smallIcon ?: channel.defaultSmallIcon)
                if (color != null) {
                    setColor(color)
                }
                extras.putBoolean("android.app.preferSmallIcon", true)
                if (groupKey != null) {
                    setGroup(groupKey)
                    if (isGroupSummary) {
                        setGroupSummary(true)
                    }
                }
                style?.let { setStyle(it) }
                if (requestPromotedOngoing) {
                    setRequestPromotedOngoing(true)
                }
                shortCriticalText?.let { setShortCriticalText(it) }
                chronometerBaseMillis?.let {
                    setWhen(it)
                    setUsesChronometer(true)
                }
            }
            .build()
    }

    override fun createNotificationAction(
        notificationAction: NotificationAction,
        extraId: Int?,
        authenticationRequired: Boolean,
    ): Action {
        val actionIntent =
            Intent(context, NotificationActionReceiver::class.java).apply {
                action = notificationAction.name
                if (extraId != null) putExtra(EXTRA_ID, extraId)
            }
        val pendingIntent =
            if (appLockManager.state.value.quickControlsLocked) {
                PinGateActivity.pendingIntent(
                    context,
                    extraId ?: 0,
                    PinGateActivity.Action.NOTIFICATION,
                    forwarded = actionIntent,
                )
            } else {
                PendingIntent.getBroadcast(
                    context,
                    extraId ?: 0,
                    actionIntent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                )
            }
        return Action.Builder(
                R.drawable.qs_logo,
                notificationAction.title(context),
                pendingIntent,
            )
            .setAuthenticationRequired(authenticationRequired)
            .build()
    }

    override fun remove(notificationId: Int) {
        notificationManager.cancel(notificationId)
    }

    override fun show(notificationId: Int, notification: Notification) {
        with(notificationManager) {
            if (
                ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            notify(notificationId, notification)
        }
    }

    private fun NotificationChannels.asBuilder(): Builder {
        return when (this) {
            is NotificationChannels.Tunnel.VPN ->
                Builder(context, context.getString(R.string.vpn_channel_id))
            is NotificationChannels.Tunnel.Proxy ->
                Builder(context, context.getString(R.string.proxy_channel_id))
            NotificationChannels.AutoTunnel ->
                Builder(context, context.getString(R.string.auto_tunnel_channel_id))

            NotificationChannels.Errors ->
                Builder(context, context.getString(R.string.errors_channel_id))
            NotificationChannels.Events ->
                Builder(context, context.getString(R.string.events_channel_id))
        }
    }

    sealed class NotificationChannels(val channelId: Int, val importance: Int) {
        sealed class Tunnel(channelId: Int, importance: Int) :
            NotificationChannels(channelId, importance) {

            data object VPN :
                Tunnel(channelId = R.string.vpn_channel_id, importance = IMPORTANCE_LOW)

            data object Proxy :
                Tunnel(channelId = R.string.proxy_channel_id, importance = IMPORTANCE_LOW)
        }

        data object AutoTunnel :
            NotificationChannels(
                channelId = R.string.auto_tunnel_channel_id,
                importance = IMPORTANCE_LOW,
            )

        data object Events :
            NotificationChannels(
                channelId = R.string.events_channel_id,
                importance = IMPORTANCE_LOW,
            )

        data object Errors :
            NotificationChannels(
                channelId = R.string.errors_channel_id,
                importance = IMPORTANCE_HIGH,
            )

        companion object {
            val all: List<NotificationChannels> =
                listOf(Errors, Events, Tunnel.VPN, Tunnel.Proxy, AutoTunnel)
        }
    }

    private val NotificationChannels.defaultSmallIcon: Int
        get() =
            when (this) {
                NotificationChannels.AutoTunnel -> R.drawable.qs_logo_auto
                else -> R.drawable.qs_logo
            }

    fun NotificationChannels.asChannel(): NotificationChannel {
        val [nameResId, descriptionResId] =
            when (this) {
                is NotificationChannels.Tunnel.VPN ->
                    R.string.vpn_channel_name to R.string.vpn_channel_desc
                is NotificationChannels.Tunnel.Proxy ->
                    R.string.proxy_channel_name to R.string.proxy_channel_desc
                NotificationChannels.AutoTunnel ->
                    R.string.auto_tunnel_channel_name to R.string.auto_tunnel_channel_desc
                NotificationChannels.Errors ->
                    R.string.errors_channel_name to R.string.errors_channel_desc
                NotificationChannels.Events ->
                    R.string.events_channel_name to R.string.events_channel_desc
            }

        return NotificationChannel(
                context.getString(channelId),
                context.getString(nameResId),
                importance,
            )
            .apply { description = context.getString(descriptionResId) }
    }

    override fun createAllChannels() {
        // Clean old channels, and  a missing id is a no-op. The system refuses a channel with a running
        // foreground service, which no legacy id can have.
        LEGACY_CHANNEL_IDS.forEach {
            runCatching { notificationManager.deleteNotificationChannel(it) }
        }
        NotificationChannels.all.forEach { channel ->
            notificationManager.createNotificationChannel(channel.asChannel())
        }
    }

    private companion object {
        // Legacy channels that were improperly localized
        val LEGACY_CHANNEL_IDS =
            listOf(
                "App Channel",
                "tg_proxy",
                "Watcher Channel",
                "Beobachter Kanal",
                "Wächterkanal",
                "Watcher Kanaal",
                "Canal del obvervador",
                "Canal de surveillance",
                "Canal de vigia",
                "Canale d'osservazione",
                "İzleyici Kanalı",
                "Kanał strażnika",
                "Saluran Pengamat",
                "Канал наблюдателя",
                "守护者频道",
                "Canal de VPN",
                "Canale VPN",
                "Canal VPN",
                "Kanał VPN",
                "Saluran VPN",
                "VPN Kanaal",
                "VPN Kanal",
                "VPN Kanál",
                "VPN Kanalı",
                "VPN-канал",
                "VPNチャンネル",
                "VPN频道",
                "VPN 频道",
                "Канал VPN",
            )
    }
}
