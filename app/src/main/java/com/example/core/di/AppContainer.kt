package com.example.core.di

import android.content.Context
import com.example.controlcenter.SystemController
import com.example.core.data.SettingsRepository
import com.example.core.permissions.PermissionHelper
import com.example.core.security.GlassPinManager
import com.example.launcher.AppRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val settingsRepository = SettingsRepository(appContext)
    val permissionHelper = PermissionHelper(appContext)
    val appRepository = AppRepository(appContext)
    val systemController = SystemController(appContext)
    val pinManager = GlassPinManager(settingsRepository)
}
