package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.example.app.GlassUiApp

class MainActivity : ComponentActivity() {

    private val openControlCenterFlag = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        openControlCenterFlag.value = intent?.getBooleanExtra(EXTRA_OPEN_CONTROL_CENTER, false) == true

        val container = (application as GlassUiApplication).container
        setContent {
            GlassUiApp(
                container = container,
                initialOpenControlCenter = openControlCenterFlag.value
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_OPEN_CONTROL_CENTER, false)) {
            openControlCenterFlag.value = true
        }
    }

    companion object {
        const val EXTRA_OPEN_CONTROL_CENTER = "extra_open_control_center"
    }
}
