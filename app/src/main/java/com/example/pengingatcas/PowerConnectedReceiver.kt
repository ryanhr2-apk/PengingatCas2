package com.example.pengingatcas

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Dipicu saat charger dicolokkan / dicabut.
 * Kedua action ini masih diperbolehkan didaftarkan lewat manifest
 * (tidak kena pembatasan implicit broadcast di Android 8+).
 */
class PowerConnectedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_POWER_CONNECTED -> {
                val serviceIntent = Intent(context, BatteryMonitorService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    ContextCompat.startForegroundService(context, serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            }
            Intent.ACTION_POWER_DISCONNECTED -> {
                context.stopService(Intent(context, BatteryMonitorService::class.java))
            }
        }
    }
}
