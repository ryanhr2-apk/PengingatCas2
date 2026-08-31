package com.example.pengingatcas

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

class BatteryMonitorService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var alreadyTriggered = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL

            if (level >= 0 && scale > 0) {
                val percent = (level * 100) / scale
                if (percent >= 100 && isCharging && !alreadyTriggered) {
                    alreadyTriggered = true
                    playReminderSound()
                    showFullBatteryNotification()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        startForeground(NOTIF_ID_SERVICE, buildMonitoringNotification())
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ALARM) {
            stopReminderSound()
            getSystemService(NotificationManager::class.java)?.cancel(NOTIF_ID_ALERT)
            stopSelf()
            return START_NOT_STICKY
        }
        alreadyTriggered = false
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(batteryReceiver)
        } catch (e: Exception) {
            // receiver mungkin sudah tidak terdaftar, aman diabaikan
        }
        stopReminderSound()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun playReminderSound() {
        val prefs = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE)
        val savedUri = prefs.getString(MainActivity.KEY_SOUND_URI, null)
        val soundUri: Uri = if (savedUri != null) Uri.parse(savedUri)
        else RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@BatteryMonitorService, soundUri)
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopReminderSound() {
        mediaPlayer?.let {
            if (it.isPlaying) it.stop()
            it.release()
        }
        mediaPlayer = null
    }

    private fun showFullBatteryNotification() {
        val stopIntent = Intent(this, StopAlarmReceiver::class.java)
        val stopPendingIntent = PendingIntent.getBroadcast(
            this, 0, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID_ALERT)
            .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
            .setContentTitle("Baterai Penuh 100%")
            .setContentText("Cabut charger sekarang. Ketuk tombol untuk menghentikan suara.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "Hentikan Suara", stopPendingIntent)
            .build()

        getSystemService(NotificationManager::class.java)?.notify(NOTIF_ID_ALERT, notification)
    }

    private fun buildMonitoringNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID_SERVICE)
            .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
            .setContentTitle("Memantau pengisian daya")
            .setContentText("Kamu akan diingatkan saat baterai mencapai 100%")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)

            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID_SERVICE, "Status Pemantauan",
                    NotificationManager.IMPORTANCE_LOW
                )
            )

            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID_ALERT, "Pengingat Baterai Penuh",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    // suara diputar manual lewat MediaPlayer (looping), channel dibuat senyap
                    setSound(null, null)
                }
            )
        }
    }

    companion object {
        const val CHANNEL_ID_SERVICE = "monitoring_channel"
        const val CHANNEL_ID_ALERT = "alert_channel"
        const val NOTIF_ID_SERVICE = 1
        const val NOTIF_ID_ALERT = 2
        const val ACTION_STOP_ALARM = "com.example.pengingatcas.STOP_ALARM"
    }
}
