package com.example.pengingatcas

import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var tvSelectedSound: TextView

    // Launcher untuk memilih file audio (mp3, dll) dari memori internal/eksternal HP
    private val pickAudioLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            // Simpan izin akses permanen ke file yang dipilih
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            prefs.edit().putString(KEY_SOUND_URI, uri.toString()).apply()
            tvSelectedSound.text = "Suara dipilih: ${uri.lastPathSegment}"
            Toast.makeText(this, "Suara pengingat berhasil disimpan", Toast.LENGTH_SHORT).show()
        }
    }

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* tidak perlu aksi khusus */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        tvSelectedSound = findViewById(R.id.tvSelectedSound)

        val savedUri = prefs.getString(KEY_SOUND_URI, null)
        tvSelectedSound.text = if (savedUri != null)
            "Suara dipilih: ${Uri.parse(savedUri).lastPathSegment}"
        else
            "Belum ada suara dipilih (memakai nada notifikasi default)"

        findViewById<Button>(R.id.btnPilihSuara).setOnClickListener {
            // audio/* mencakup mp3 dan format audio lain di memori internal/eksternal
            pickAudioLauncher.launch(arrayOf("audio/*"))
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notifPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    companion object {
        const val PREFS_NAME = "pengingat_cas_prefs"
        const val KEY_SOUND_URI = "sound_uri"
    }
}
