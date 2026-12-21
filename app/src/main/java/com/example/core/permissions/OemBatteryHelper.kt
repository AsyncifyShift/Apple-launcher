package com.example.core.permissions

import android.os.Build

data class OemBatteryTip(
    val brand: String,
    val steps: List<String>,
    val isCurrentDevice: Boolean
)

object OemBatteryHelper {

    fun getTips(): List<OemBatteryTip> {
        val manufacturer = Build.MANUFACTURER.lowercase()
        return listOf(
            OemBatteryTip(
                brand = "Xiaomi / Redmi / POCO",
                steps = listOf(
                    "Open App Info > Battery saver > choose 'No restrictions'.",
                    "Enable 'Autostart' in Security > Permissions.",
                    "Allow 'Display pop-up windows while running in the background'."
                ),
                isCurrentDevice = manufacturer.contains("xiaomi") || manufacturer.contains("redmi") || manufacturer.contains("poco")
            ),
            OemBatteryTip(
                brand = "Samsung One UI",
                steps = listOf(
                    "Open Settings > Device care > Battery > Background usage limits.",
                    "Add GlassUI to 'Never sleeping apps'.",
                    "Open App Info > Battery > select 'Unrestricted'."
                ),
                isCurrentDevice = manufacturer.contains("samsung")
            ),
            OemBatteryTip(
                brand = "Huawei / Honor",
                steps = listOf(
                    "Open Settings > Battery > App launch.",
                    "Disable 'Manage automatically' for GlassUI.",
                    "Enable Auto-launch, Secondary launch, and Run in background."
                ),
                isCurrentDevice = manufacturer.contains("huawei") || manufacturer.contains("honor")
            ),
            OemBatteryTip(
                brand = "Oppo / OnePlus / Realme",
                steps = listOf(
                    "Open App Info > Battery usage > enable 'Allow background activity'.",
                    "Enable 'Allow auto-launch' in App management.",
                    "Lock GlassUI in the Recents carousel for best reliability."
                ),
                isCurrentDevice = manufacturer.contains("oppo") || manufacturer.contains("oneplus") || manufacturer.contains("realme")
            )
        )
    }
}
