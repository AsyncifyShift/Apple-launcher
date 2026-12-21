package com.example

import com.example.launcher.AppCatalog
import com.example.launcher.InstalledApp
import com.example.launcher.LauncherViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LauncherViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeAppCatalog : AppCatalog {
        override suspend fun loadLaunchableApps() = listOf(
            InstalledApp("com.example.calc", "Calculator"),
            InstalledApp("com.example.cam", "Camera"),
            InstalledApp("com.example.notes", "Notes")
        )
        override fun launchApp(packageName: String) = true
        override fun openAppInfo(packageName: String) = true
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `search hide and folder operations update launcher state`() = runTest {
        val store = LockScreenViewModelTest.FakeSettingsStore()
        val vm = LauncherViewModel(FakeAppCatalog(), store)

        val loaded = vm.uiState.first { it.allApps.isNotEmpty() }
        assertEquals(3, loaded.visibleApps.size)

        vm.setSearchQuery("cam")
        assertEquals(1, vm.uiState.first { it.searchQuery == "cam" }.visibleApps.size)
        vm.setSearchQuery("")

        vm.toggleHideApp("com.example.calc")
        assertEquals(1, store.state.value.hiddenPackages.size)

        vm.createOrAddToFolder("Tools", "com.example.notes")
        assertTrue(store.state.value.folders.any { it.name == "Tools" && it.packageNames.contains("com.example.notes") })
    }
}
