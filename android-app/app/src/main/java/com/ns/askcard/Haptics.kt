package com.ns.askcard

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

class OracleHaptics(private val context: Context) {
    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(VibratorManager::class.java)
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }

    fun deal() = pulse(7, 28)

    fun light() = pulse(18, 55)

    fun medium() = pulse(36, 115)

    fun heavy() = pulse(70, 210)

    private fun pulse(durationMs: Long, amplitude: Int) {
        val target = vibrator ?: return
        if (!target.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            target.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
        } else {
            @Suppress("DEPRECATION")
            target.vibrate(durationMs)
        }
    }
}

@Composable
fun rememberOracleHaptics(): OracleHaptics {
    val context = LocalContext.current
    return remember(context) { OracleHaptics(context.applicationContext) }
}
