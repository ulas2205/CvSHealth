package com.example.cvshealth.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.cvshealth.notification.NotificationHelper

/**
 * Evden ayrılma nöbetçisi: kayıtlı ev WiFi ağ geçidi (gateway) kaybolunca
 * genel hatırlatıcı bildirimini gösterir. Eve dönünce yeniden kurulur.
 */
class HomeWatchService : Service() {

    private var cm: ConnectivityManager? = null
    private var fired = false
    private var firstCheck = true
    private var homeGateway: String? = null

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = check()
        override fun onLost(network: Network) = check()
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = check()
    }

    override fun onCreate() {
        super.onCreate()
        homeGateway = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("home_gateway", null)
        startForeground(NOTIF_ID, buildNotification())
        cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        cm?.registerDefaultNetworkCallback(callback)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Hizmet yeniden başlatıldığında (ör. hatırlatıcı düzenlendiğinde) gateway'i ve
        // tetim durumunu yenile: eski değerler kalmasın.
        homeGateway = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("home_gateway", null)
        fired = false
        firstCheck = true
        return START_STICKY
    }

    override fun onDestroy() {
        cm?.let { try { it.unregisterNetworkCallback(callback) } catch (_: Exception) { } }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    /** Ev ağında mıyız? Değilsek (bir kez) hatırlatıcıyı göster. */
    private fun check() {
        val gw = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("home_gateway", null) ?: return
        val cm = cm ?: return
        val net = cm.activeNetwork
        val caps = net?.let { cm.getNetworkCapabilities(it) }
        val lp = net?.let { cm.getLinkProperties(it) }
        val gateway = lp?.routes?.firstOrNull { it.isDefaultRoute }?.gateway?.hostAddress
        val onHome = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true &&
            gateway != null && gateway == gw
        if (onHome) {
            fired = false
        } else if (!fired) {
            fired = true
            // Servis uzaktayken başlatıldıysa hemen uyarma; bir sonraki evden ayrılışı bekle
            if (!firstCheck) {
                val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                var text = ""
                try {
                    val arr = org.json.JSONArray(prefs.getString("list", "[]") ?: "[]")
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        if (o.optString("trigger") == "HOME_LEAVE") { text = o.optString("text"); break }
                    }
                } catch (_: Exception) {
                }
                NotificationHelper.showGeneralReminder(this, text.ifBlank { "Hatırlatıcı" })
            }
        }
        firstCheck = false
    }

    private fun buildNotification(): android.app.Notification {
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            manager.getNotificationChannel(CHANNEL) == null
        ) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL, "Evden ayrılma nöbeti", NotificationManager.IMPORTANCE_LOW)
            )
        }
        return NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Ev ağı izleniyor")
            .setContentText("Evden ayrılınca hatırlatıcı gösterilecek")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private companion object {
        const val PREFS = "general_reminder"
        const val CHANNEL = "ev_nobeti"
        const val NOTIF_ID = 7002
    }
}
