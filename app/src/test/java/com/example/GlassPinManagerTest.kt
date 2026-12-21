package com.example

import com.example.core.security.GlassPinManager
import com.example.core.security.PinCipher
import com.example.core.security.PinVerifyResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GlassPinManagerTest {

    private class IdentityTestCipher : PinCipher {
        override fun encrypt(plain: ByteArray): ByteArray = plain.reversedArray()
        override fun decrypt(payload: ByteArray): ByteArray = payload.reversedArray()
    }

    @Test
    fun `stores salted hash verifies correct pin and enforces increasing lockout after 5 wrong tries`() = runTest {
        var fakeNow = 1_000_000L
        val store = LockScreenViewModelTest.FakeSettingsStore()
        val manager = GlassPinManager(store, IdentityTestCipher()) { fakeNow }

        assertEquals(PinVerifyResult.NotConfigured, manager.verifyPin("1234"))
        assertTrue(manager.setPin("2468"))
        assertTrue(manager.isPinSet())

        // Correct PIN works
        assertEquals(PinVerifyResult.Success, manager.verifyPin("2468"))

        // 4 wrong attempts show decreasing tries remaining
        assertEquals(PinVerifyResult.WrongPin(4), manager.verifyPin("0000"))
        assertEquals(PinVerifyResult.WrongPin(3), manager.verifyPin("0000"))
        assertEquals(PinVerifyResult.WrongPin(2), manager.verifyPin("0000"))
        assertEquals(PinVerifyResult.WrongPin(1), manager.verifyPin("0000"))

        // 5th wrong attempt triggers 30s lockout
        val fifth = manager.verifyPin("0000")
        assertTrue(fifth is PinVerifyResult.LockedOut)
        assertEquals(30L, (fifth as PinVerifyResult.LockedOut).secondsRemaining)

        // While locked out, even correct PIN is rejected until cooldown passes
        assertTrue(manager.verifyPin("2468") is PinVerifyResult.LockedOut)

        // After 31 seconds cooldown expires and correct PIN unlocks and resets attempts
        fakeNow += 31_000L
        assertEquals(PinVerifyResult.Success, manager.verifyPin("2468"))

        // Clear removes PIN completely
        manager.clearPin()
        assertFalse(manager.isPinSet())
    }
}
