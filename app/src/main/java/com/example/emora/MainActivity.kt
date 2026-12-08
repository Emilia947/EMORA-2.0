package com.example.emora

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.emora.navigation.AppNavigation
import com.example.emora.ui.theme.EMORATheme

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val prefs = getSharedPreferences("emora_settings", MODE_PRIVATE)

        setContent {
            val darkTheme = androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf(
                    prefs.getBoolean("dark_theme", false)
                )
            }

            EMORATheme(darkTheme = darkTheme.value) {
                AppNavigation(
                    darkTheme = darkTheme.value,
                    onDarkThemeChange = { enabled ->
                        darkTheme.value = enabled
                        prefs.edit().putBoolean("dark_theme", enabled).apply()
                    }
                )
            }
        }
    }
}
