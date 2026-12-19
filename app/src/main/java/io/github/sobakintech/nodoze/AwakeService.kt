package io.github.sobakintech.nodoze

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.service.quicksettings.TileService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AwakeService : Service() {

    private lateinit var wakeLock: PowerManager.WakeLock

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = stopSelf()
    }

    // Deprecated in favour of FLAG_KEEP_SCREEN_ON, which only works inside an app's own window.
    @Suppress("DEPRECATION")
    override fun onCreate() {
        super.onCreate()
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK, "Nodoze:screen")
        registerReceiver(
            screenOffReceiver,
            IntentFilter(Intent.ACTION_SCREEN_OFF),
            RECEIVER_NOT_EXPORTED,
        )
    }

    @Suppress("WakelockTimeout")
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        goForeground()
        if (!wakeLock.isHeld) wakeLock.acquire()
        _running.value = true
        refreshTile()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        _running.value = false
        refreshTile()
        if (wakeLock.isHeld) wakeLock.release()
        unregisterReceiver(screenOffReceiver)
        super.onDestroy()
    }

    private fun refreshTile() {
        TileService.requestListeningState(this, ComponentName(this, NodozeTileService::class.java))
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun goForeground() {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL, getString(R.string.app_name), NotificationManager.IMPORTANCE_LOW)
        )
        val notification = Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_nodoze)
            .setContentTitle(getString(R.string.keeping_awake))
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, notification)
        }
    }

    companion object {
        private const val CHANNEL = "awake"

        private val _running = MutableStateFlow(false)
        val running: StateFlow<Boolean> = _running.asStateFlow()

        fun toggle(context: Context) {
            val intent = Intent(context, AwakeService::class.java)
            if (running.value) context.stopService(intent) else context.startForegroundService(intent)
        }
    }
}
