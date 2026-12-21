package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.permissions.PermissionHelper
import com.example.core.permissions.PermissionKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PermissionHelperTest {

    @Test
    fun `returns all six permission onboarding items safely`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val helper = PermissionHelper(context)
        val items = helper.getAllStatuses()

        assertEquals(6, items.size)
        assertTrue(items.any { it.kind == PermissionKind.OVERLAY })
        assertTrue(items.any { it.kind == PermissionKind.ACCESSIBILITY })
        assertTrue(items.any { it.kind == PermissionKind.NOTIFICATION_LISTENER })
        assertTrue(items.any { it.kind == PermissionKind.WRITE_SETTINGS })
        assertTrue(items.any { it.kind == PermissionKind.BATTERY_OPTIMIZATION })
        assertTrue(items.any { it.kind == PermissionKind.DEFAULT_LAUNCHER })
    }
}
