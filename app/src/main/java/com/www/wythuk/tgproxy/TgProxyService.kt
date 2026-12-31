package com.www.wythuk.tgproxy

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.os.IBinder
import android.widget.Toast
import com.requiemsystems.tgwsproxy.core.ProxyConfig
import com.requiemsystems.tgwsproxy.core.TgWsProxyServer
import com.www.wythuk.MainActivity
import com.www.wythuk.R
import java.security.SecureRandom
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class TgProxyService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()
    private var server: TgWsProxyServer? = null
    private var network: Network? = null

    private val networkCallback =
        object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(available: Network) {
                val changed = network != null && network != available
                network = available
                if (changed) scope.launch { server?.onNetworkChanged() }
            }
        }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        getSystemService(ConnectivityManager::class.java)
            .registerDefaultNetworkCallback(networkCallback)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, notification())
        scope.launch {
            mutex.withLock {
                if (server != null) return@withLock
                val created = TgWsProxyServer(config(this@TgProxyService))
                try {
                    created.start()
                    server = created
                    running.value = true
                } catch (e: Exception) {
                    android.util.Log.e("TgProxyService", "Proxy start failed", e)
                    created.stop()
                    // Most often the port is taken by another app
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                                this@TgProxyService,
                                R.string.tg_proxy_start_failed,
                                Toast.LENGTH_LONG,
                            )
                            .show()
                    }
                    stopSelf()
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        getSystemService(ConnectivityManager::class.java)
            .unregisterNetworkCallback(networkCallback)
        running.value = false
        // Waits for a start in progress, so the listening port is always released
        scope.launch {
            mutex.withLock {
                server?.stop()
                server = null
            }
        }
        super.onDestroy()
    }

    private fun notification(): Notification {
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(
                NotificationChannel(
                    getString(R.string.proxy_channel_id),
                    getString(R.string.proxy_channel_name),
                    NotificationManager.IMPORTANCE_LOW,
                )
            )
        val open =
            PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java)
                    .setAction(MainActivity.ACTION_OPEN_TG_PROXY)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE,
            )
        return Notification.Builder(this, getString(R.string.proxy_channel_id))
            .setSmallIcon(R.drawable.vpn_on)
            .setContentTitle(getString(R.string.tg_proxy))
            .setContentIntent(open)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val NOTIFICATION_ID = 7443
        private const val DEFAULT_PORT = 1443
        val PORTS = 1024..65535
        private val running = MutableStateFlow(false)
        val isRunning = running.asStateFlow()

        /** Local-only proxy with a random secret that is kept between launches */
        fun config(context: Context): ProxyConfig {
            val prefs = context.getSharedPreferences("tg_proxy", MODE_PRIVATE)
            val secret =
                prefs.getString("secret", null)
                    ?: ByteArray(16)
                        .also { SecureRandom().nextBytes(it) }
                        .joinToString("") { "%02x".format(it) }
                        .also { prefs.edit().putString("secret", it).apply() }
            return ProxyConfig(port = port(context), secret = secret, cacheDir = context.cacheDir)
        }

        /** Forgets the secret, so the next [config] call creates a new one */
        fun resetSecret(context: Context) {
            context.getSharedPreferences("tg_proxy", MODE_PRIVATE).edit().remove("secret").apply()
        }

        fun port(context: Context): Int =
            context.getSharedPreferences("tg_proxy", MODE_PRIVATE).getInt("port", DEFAULT_PORT)

        fun setPort(context: Context, port: Int) {
            context.getSharedPreferences("tg_proxy", MODE_PRIVATE).edit().putInt("port", port).apply()
        }
    }
}
