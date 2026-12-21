package com.example.core.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.core.data.SettingsStore
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec

sealed class PinVerifyResult {
    data object Success : PinVerifyResult()
    data class WrongPin(val attemptsRemainingBeforeLock: Int) : PinVerifyResult()
    data class LockedOut(val secondsRemaining: Long) : PinVerifyResult()
    data object NotConfigured : PinVerifyResult()
}

interface PinCipher {
    fun encrypt(plain: ByteArray): ByteArray
    fun decrypt(payload: ByteArray): ByteArray
}

/**
 * Hardware-backed AES-256-GCM cipher using a key stored in AndroidKeyStore.
 * Never exports key material outside the secure keystore.
 */
class AndroidKeystorePinCipher : PinCipher {
    override fun encrypt(plain: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plain)
        return byteArrayOf(iv.size.toByte()) + iv + ciphertext
    }

    override fun decrypt(payload: ByteArray): ByteArray {
        val ivLength = payload[0].toInt() and 0xFF
        val iv = payload.copyOfRange(1, 1 + ivLength)
        val ciphertext = payload.copyOfRange(1 + ivLength, payload.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
        return cipher.doFinal(ciphertext)
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "glassui_app_pin_aes_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}

/**
 * Manages the optional secondary "GlassUI PIN" layer.
 * - Never reads, checks, or replaces the real Android system PIN.
 * - Stores only a salted PBKDF2-HMAC-SHA256 hash wrapped inside an AndroidKeyStore AES-GCM envelope.
 * - Enforces exponential lockout after 5 wrong attempts.
 */
class GlassPinManager(
    private val settingsStore: SettingsStore,
    private val cipher: PinCipher = AndroidKeystorePinCipher(),
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) {
    private val random = SecureRandom()

    suspend fun setPin(pin: String): Boolean {
        val clean = pin.filter { it.isDigit() }
        if (clean.length !in MIN_PIN_LENGTH..MAX_PIN_LENGTH) return false

        val salt = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
        val hash = deriveHash(clean, salt)
        val rawRecord = ByteArray(1 + salt.size + hash.size)
        rawRecord[0] = salt.size.toByte()
        System.arraycopy(salt, 0, rawRecord, 1, salt.size)
        System.arraycopy(hash, 0, rawRecord, 1 + salt.size, hash.size)

        val encrypted = cipher.encrypt(rawRecord)
        val encoded = Base64.encodeToString(encrypted, Base64.NO_WRAP)
        settingsStore.savePinRecord(encoded)
        settingsStore.savePinLockoutState(0, 0L)
        return true
    }

    suspend fun clearPin() {
        settingsStore.savePinRecord(null)
    }

    suspend fun isPinSet(): Boolean = !settingsStore.readPinRecord().isNullOrBlank()

    suspend fun remainingLockoutSeconds(): Long {
        val (_, lockedUntil) = settingsStore.readPinLockoutState()
        val diff = lockedUntil - clockMillis()
        return if (diff > 0L) ((diff + 999L) / 1000L) else 0L
    }

    suspend fun verifyPin(pin: String): PinVerifyResult {
        val lockedSeconds = remainingLockoutSeconds()
        if (lockedSeconds > 0L) return PinVerifyResult.LockedOut(lockedSeconds)

        val encoded = settingsStore.readPinRecord() ?: return PinVerifyResult.NotConfigured
        val rawRecord = runCatching {
            val encrypted = Base64.decode(encoded, Base64.NO_WRAP)
            cipher.decrypt(encrypted)
        }.getOrElse {
            return PinVerifyResult.NotConfigured
        }

        val saltLength = rawRecord[0].toInt() and 0xFF
        if (rawRecord.size <= 1 + saltLength) return PinVerifyResult.NotConfigured

        val salt = rawRecord.copyOfRange(1, 1 + saltLength)
        val expectedHash = rawRecord.copyOfRange(1 + saltLength, rawRecord.size)
        val actualHash = deriveHash(pin, salt)

        return if (MessageDigest.isEqual(expectedHash, actualHash)) {
            settingsStore.savePinLockoutState(0, 0L)
            PinVerifyResult.Success
        } else {
            val (prevAttempts, _) = settingsStore.readPinLockoutState()
            val nextAttempts = prevAttempts + 1
            if (nextAttempts >= MAX_FREE_ATTEMPTS) {
                val backoffTier = (nextAttempts - MAX_FREE_ATTEMPTS).coerceIn(0, LOCKOUT_SECONDS.lastIndex)
                val lockoutSec = LOCKOUT_SECONDS[backoffTier]
                settingsStore.savePinLockoutState(nextAttempts, clockMillis() + lockoutSec * 1000L)
                PinVerifyResult.LockedOut(lockoutSec)
            } else {
                settingsStore.savePinLockoutState(nextAttempts, 0L)
                PinVerifyResult.WrongPin(MAX_FREE_ATTEMPTS - nextAttempts)
            }
        }
    }

    suspend fun resetLockoutAfterBiometric() {
        settingsStore.savePinLockoutState(0, 0L)
    }

    private fun deriveHash(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, HASH_BITS)
        val factory = SecretKeyFactory.getInstance(PBKDF2_ALGO)
        return try {
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    companion object {
        const val MIN_PIN_LENGTH = 4
        const val MAX_PIN_LENGTH = 6
        const val MAX_FREE_ATTEMPTS = 5
        private const val SALT_BYTES = 16
        private const val HASH_BITS = 256
        private const val PBKDF2_ITERATIONS = 120_000
        private const val PBKDF2_ALGO = "PBKDF2WithHmacSHA256"
        private val LOCKOUT_SECONDS = longArrayOf(30L, 60L, 120L, 300L, 600L)
    }
}
