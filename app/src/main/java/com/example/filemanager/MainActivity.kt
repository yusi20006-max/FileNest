package com.example.filemanager

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.filemanager.ui.nav.AppNav
import com.example.filemanager.ui.settings.SettingsViewModel
import com.example.filemanager.ui.theme.FileNestTheme
import com.example.filemanager.util.IncomingShare

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIncomingShare()
        setContent {
            val settings: SettingsViewModel = viewModel()
            val settingsState by settings.state.collectAsStateWithLifecycle()
            val notificationPermission = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { /* denied permission still leaves audio playback functional; notification UI is optional */ }
            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            FileNestTheme(themeMode = settingsState.themeMode) {
                AppNav()
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun handleIncomingShare() {
        val uris: List<Uri> = when (intent?.action) {
            Intent.ACTION_SEND -> listOfNotNull(intent?.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))
            Intent.ACTION_SEND_MULTIPLE -> intent?.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM).orEmpty()
            else -> emptyList()
        }
        if (uris.isEmpty()) return
        Thread {
            val saved = uris.mapNotNull { IncomingShare.copy(this, it) }
            runOnUiThread {
                val message = if (saved.isEmpty()) "ذخیره فایل اشتراک‌گذاری‌شده ممکن نشد"
                else "فایل در پوشه Shared ذخیره شد (${saved.size} مورد)"
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
        }.start()
    }
}
