package com.example.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.permissions.OemBatteryHelper
import com.example.core.ui.GlassCard
import com.example.ui.theme.LocalGlassTokens

@Composable
fun OemBatteryTipsDialog(onDismiss: () -> Unit) {
    val tips = remember { OemBatteryHelper.getTips() }
    val accent = LocalGlassTokens.current.accentColor

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.BatteryAlert, contentDescription = null, tint = accent) },
        title = { Text("Brand Battery Optimization") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Some Android manufacturers aggressively pause gesture and screen listeners. Follow the steps for your device brand:",
                    style = MaterialTheme.typography.bodyMedium
                )
                tips.forEach { tip ->
                    GlassCard(
                        elevated = tip.isCurrentDevice,
                        contentPadding = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = tip.brand,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (tip.isCurrentDevice) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Detected device",
                                        tint = accent
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            tip.steps.forEach { step ->
                                Text(
                                    text = "• $step",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got it")
            }
        }
    )
}
