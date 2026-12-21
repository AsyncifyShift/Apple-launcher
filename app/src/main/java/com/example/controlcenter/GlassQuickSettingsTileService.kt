package com.example.controlcenter

import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.MainActivity

class GlassQuickSettingsTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = if (ControlCenterAccessibilityService.isConnected()) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = "Glass Control"
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        if (!ControlCenterAccessibilityService.togglePanel()) {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra(MainActivity.EXTRA_OPEN_CONTROL_CENTER, true)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                runCatching {
                    val pending = android.app.PendingIntent.getActivity(
                        this,
                        101,
                        intent,
                        android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
                    )
                    startActivityAndCollapse(pending)
                }
            } else {
                startLegacyActivityAndCollapse(intent)
            }
        }
    }

    @android.annotation.SuppressLint("StartActivityAndCollapseDeprecated")
    @Suppress("DEPRECATION")
    private fun startLegacyActivityAndCollapse(intent: Intent) {
        runCatching { startActivityAndCollapse(intent) }
    }
}
