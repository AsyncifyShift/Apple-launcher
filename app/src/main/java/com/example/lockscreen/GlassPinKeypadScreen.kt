package com.example.lockscreen

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.security.GlassPinManager
import com.example.core.security.PinVerifyResult
import com.example.core.ui.GlassCard
import com.example.core.ui.WallpaperBackground
import com.example.core.ui.layeredGlassShadow
import com.example.ui.theme.FlowMotion
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.SignalActiveCoral
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Luminous dial-pad keypad with:
 * - FLAG_SECURE window protection while visible (prevents screenshots/recordings of digits)
 * - Finger-following light spotlight, elastic squash/overshoot, and haptics
 * - Spring-animated PIN dots with horizontal shake on wrong PIN
 * - Exponential lockout countdown
 * - Optional BiometricPrompt alternative for the secondary GlassUI PIN layer
 */
@Composable
fun GlassPinKeypadScreen(
    title: String,
    subtitle: String,
    wallpaperId: String,
    customWallpaperUri: String?,
    biometricEnabled: Boolean,
    isSetupMode: Boolean,
    pinManager: GlassPinManager,
    onAuthenticated: () -> Unit,
    onPinSaved: ((String) -> Unit)? = null,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val tokens = LocalGlassTokens.current
    val palette = tokens.palette

    // Apply FLAG_SECURE while keypad is shown so screenshots and screen recording cannot capture digits
    DisposableEffect(context) {
        val activity = context.findActivity()
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    var enteredPin by remember { mutableStateOf("") }
    var firstSetupPin by remember { mutableStateOf<String?>(null) }
    var statusText by remember { mutableStateOf(subtitle) }
    var isError by remember { mutableStateOf(false) }
    var lockoutSeconds by remember { mutableLongStateOf(0L) }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (!isSetupMode) {
            lockoutSeconds = pinManager.remainingLockoutSeconds()
        }
    }

    LaunchedEffect(lockoutSeconds) {
        if (lockoutSeconds > 0L) {
            delay(1_000L)
            lockoutSeconds = (lockoutSeconds - 1L).coerceAtLeast(0L)
            if (lockoutSeconds == 0L) {
                isError = false
                statusText = subtitle
            }
        }
    }

    fun triggerError(message: String) {
        isError = true
        statusText = message
        enteredPin = ""
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            shakeOffset.snapTo(0f)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 360
                    (-22f) at 60
                    22f at 120
                    (-16f) at 180
                    16f at 240
                    (-8f) at 300
                    0f at 360
                }
            )
        }
    }

    fun submitPin() {
        if (lockoutSeconds > 0L) return
        if (isSetupMode) {
            if (enteredPin.length < GlassPinManager.MIN_PIN_LENGTH) {
                triggerError("Enter at least ${GlassPinManager.MIN_PIN_LENGTH} digits")
                return
            }
            val first = firstSetupPin
            if (first == null) {
                firstSetupPin = enteredPin
                enteredPin = ""
                isError = false
                statusText = "Re-enter PIN to confirm"
            } else if (first == enteredPin) {
                val chosen = enteredPin
                enteredPin = ""
                scope.launch {
                    val saved = pinManager.setPin(chosen)
                    if (saved) {
                        onPinSaved?.invoke("GlassUI PIN saved (salted hash + Keystore)")
                        onAuthenticated()
                    } else {
                        firstSetupPin = null
                        triggerError("Could not save PIN")
                    }
                }
            } else {
                firstSetupPin = null
                triggerError("PINs did not match — try again")
            }
            return
        }

        val attempt = enteredPin
        if (attempt.length < GlassPinManager.MIN_PIN_LENGTH) return
        scope.launch {
            when (val result = pinManager.verifyPin(attempt)) {
                is PinVerifyResult.Success -> {
                    enteredPin = ""
                    onAuthenticated()
                }
                is PinVerifyResult.NotConfigured -> {
                    enteredPin = ""
                    onAuthenticated()
                }
                is PinVerifyResult.WrongPin -> {
                    triggerError("Wrong PIN • ${result.attemptsRemainingBeforeLock} tries left")
                }
                is PinVerifyResult.LockedOut -> {
                    lockoutSeconds = result.secondsRemaining
                    triggerError("Too many tries • wait ${result.secondsRemaining}s")
                }
            }
        }
    }

    fun launchBiometric() {
        if (isSetupMode || !biometricEnabled) return
        val activity = context.findActivity() ?: return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            statusText = "Biometric prompt requires Android 9+"
            return
        }
        runCatching {
            val prompt = BiometricPrompt.Builder(activity)
                .setTitle("GlassUI App Layer")
                .setSubtitle("Verify to continue to Android keyguard")
                .setNegativeButton("Use PIN", context.mainExecutor) { _, _ -> }
                .build()
            prompt.authenticate(
                CancellationSignal(),
                context.mainExecutor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                        scope.launch {
                            pinManager.resetLockoutAfterBiometric()
                            onAuthenticated()
                        }
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                        if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED) {
                            statusText = errString?.toString() ?: "Biometric unavailable — use PIN"
                        }
                    }
                }
            )
        }.onFailure {
            statusText = "Biometric hardware unavailable — use PIN"
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperBackground(
            presetId = wallpaperId,
            customUri = customWallpaperUri,
            blurStrength = tokens.blurStrength.coerceAtLeast(0.72f),
            scrimAlpha = 0.24f,
            meshOverlayAlpha = 0.34f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCard(cornerRadius = 24.dp, contentPadding = 10.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Protected keypad",
                                tint = tokens.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "FLAG_SECURE",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                    TextButton(
                        onClick = {
                            enteredPin = ""
                            onCancel()
                        },
                        modifier = Modifier.testTag("keypad_cancel_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Cancel", tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cancel", color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (lockoutSeconds > 0L) "Locked — try again in ${lockoutSeconds}s" else statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isError || lockoutSeconds > 0L) SignalActiveCoral else Color.White.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
                )

                if (!isSetupMode) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Secondary app layer • Android system PIN is still required next.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.56f),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Spring-animated PIN dots with horizontal shake on wrong PIN
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                ) {
                    val dotCount = if (isSetupMode) GlassPinManager.MAX_PIN_LENGTH else maxOf(4, enteredPin.length.coerceAtMost(6))
                    repeat(dotCount) { idx ->
                        val filled = idx < enteredPin.length
                        val dotScale by animateFloatAsState(
                            targetValue = if (filled) 1.25f else 1f,
                            animationSpec = FlowMotion.bouncySpring(),
                            label = "pin_dot_scale"
                        )
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = dotScale
                                    scaleY = dotScale
                                }
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isError -> SignalActiveCoral.copy(alpha = 0.7f)
                                        filled -> Color.White
                                        else -> Color.White.copy(alpha = 0.24f)
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = Color.White.copy(alpha = if (filled) 1f else 0.5f),
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }

            // Dial pad grid 0–9 + Delete + Confirm/Biometric
            val keySize = if (tokens.easyMode) 82.dp else 76.dp
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        row.forEach { digit ->
                            DialPadGlassKey(
                                label = digit,
                                size = keySize,
                                enabled = lockoutSeconds == 0L,
                                tag = "keypad_key_$digit",
                                onClick = {
                                    if (enteredPin.length < GlassPinManager.MAX_PIN_LENGTH) {
                                        isError = false
                                        enteredPin += digit
                                        if (!isSetupMode && enteredPin.length == GlassPinManager.MAX_PIN_LENGTH) {
                                            submitPin()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    DialPadIconKey(
                        icon = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Delete digit",
                        size = keySize,
                        tag = "keypad_delete",
                        onClick = {
                            if (enteredPin.isNotEmpty()) {
                                enteredPin = enteredPin.dropLast(1)
                            }
                        }
                    )
                    DialPadGlassKey(
                        label = "0",
                        size = keySize,
                        enabled = lockoutSeconds == 0L,
                        tag = "keypad_key_0",
                        onClick = {
                            if (enteredPin.length < GlassPinManager.MAX_PIN_LENGTH) {
                                isError = false
                                enteredPin += "0"
                                if (!isSetupMode && enteredPin.length == GlassPinManager.MAX_PIN_LENGTH) {
                                    submitPin()
                                }
                            }
                        }
                    )
                    if (enteredPin.length >= GlassPinManager.MIN_PIN_LENGTH || isSetupMode) {
                        DialPadIconKey(
                            icon = Icons.Rounded.Check,
                            contentDescription = "Confirm PIN",
                            size = keySize,
                            tint = tokens.accentColor,
                            tag = "keypad_confirm",
                            onClick = { submitPin() }
                        )
                    } else {
                        DialPadIconKey(
                            icon = Icons.Rounded.Fingerprint,
                            contentDescription = "Use biometrics",
                            size = keySize,
                            tint = if (biometricEnabled) tokens.accentColor else palette.contentSecondary,
                            tag = "keypad_biometric",
                            onClick = { launchBiometric() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DialPadGlassKey(
    label: String,
    size: androidx.compose.ui.unit.Dp,
    enabled: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var spot by remember { mutableStateOf<Offset?>(null) }

    val palette = tokens.palette
    val scale by animateFloatAsState(
        targetValue = if (pressed && !tokens.reduceEffects) tokens.pressScale else 1f,
        animationSpec = FlowMotion.pressSpring(),
        label = "key_scale_$label"
    )

    Box(
        modifier = Modifier
            .testTag(tag)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (!tokens.reduceEffects) {
                    Modifier.layeredGlassShadow(
                        cornerRadius = size / 2,
                        ambientColor = palette.shadowAmbient,
                        tightColor = palette.shadowTight,
                        isCircle = true
                    )
                } else Modifier
            )
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    if (enabled) listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.11f))
                    else listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.04f))
                )
            )
            .background(
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = if (enabled) 0.22f else 0.05f),
                    0.35f to Color.Transparent,
                    1f to Color.Transparent
                )
            )
            .then(
                if (!tokens.reduceEffects) {
                    Modifier.pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            spot = down.position
                            waitForUpOrCancellation()
                            spot = null
                        }
                    }
                } else Modifier
            )
            .drawBehind {
                spot?.let { offset ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                            center = offset,
                            radius = this.size.maxDimension * 0.72f
                        )
                    )
                }
            }
            .border(
                width = tokens.borderWidth,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.05f))
                ),
                shape = CircleShape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.35f))
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 30.sp,
                fontWeight = FontWeight.Light,
                fontFeatureSettings = "tnum"
            ),
            color = Color.White.copy(alpha = if (enabled) 1f else 0.4f)
        )
    }
}

@Composable
private fun DialPadIconKey(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    size: androidx.compose.ui.unit.Dp,
    tag: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val palette = tokens.palette
    val scale by animateFloatAsState(
        targetValue = if (pressed && !tokens.reduceEffects) tokens.pressScale else 1f,
        animationSpec = FlowMotion.pressSpring(),
        label = "icon_key_scale"
    )

    Box(
        modifier = Modifier
            .testTag(tag)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (!tokens.reduceEffects) {
                    Modifier.layeredGlassShadow(
                        cornerRadius = size / 2,
                        ambientColor = palette.shadowAmbient,
                        tightColor = palette.shadowTight,
                        isCircle = true
                    )
                } else Modifier
            )
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.10f))
                )
            )
            .border(
                width = tokens.borderWidth,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0.05f))
                ),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.35f))
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(26.dp)
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
