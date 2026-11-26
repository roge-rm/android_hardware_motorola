/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.stylus

import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.os.SystemClock
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import android.util.Log
import java.io.File

class Utils(private val context: Context) {

    private val powerManager = context.getSystemService(PowerManager::class.java)!!
    private val vibrator = context.getSystemService(Vibrator::class.java)!!
    private val packageManager = context.packageManager

    fun turnScreenOn() {
        powerManager.wakeUp(SystemClock.uptimeMillis(), PowerManager.WAKE_REASON_GESTURE, TAG)
    }

    fun turnScreenOff() {
        powerManager.goToSleep(SystemClock.uptimeMillis())
    }

    fun vibrateIfNeeded(effect: VibrationEffect) {
        vibrator.vibrate(effect, HARDWARE_FEEDBACK_VIBRATION_ATTRIBUTES)
    }

    fun launchApp(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        intent?.let {
            try {
                context.startActivity(it)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to launch $packageName", e)
            }
        } ?: Log.w(TAG, "No launch intent found for $packageName")
    }

    fun isSetupComplete(): Boolean {
        return Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.DEVICE_PROVISIONED,
            0,
        ) != 0 &&
            Settings.Secure.getInt(
                context.contentResolver,
                Settings.Secure.USER_SETUP_COMPLETE,
                0,
            ) != 0
    }

    companion object {
        private const val TAG = "Utils"

        private const val STYLUS_MODE_PATH = "/sys/class/touchscreen/primary/stylus_mode"

        // Passive pen mode in the touch driver. It rejects writes while the pen is in, and
        // keeps the value across suspend, so this is only needed after a pull.
        fun setStylusMode(enabled: Boolean) {
            try {
                File(STYLUS_MODE_PATH).writeText(if (enabled) "1" else "0")
            } catch (e: Exception) {
                Log.w(TAG, "Failed to write $STYLUS_MODE_PATH", e)
            }
        }

        // Vibration attributes
        val HARDWARE_FEEDBACK_VIBRATION_ATTRIBUTES =
            VibrationAttributes.createForUsage(VibrationAttributes.USAGE_HARDWARE_FEEDBACK)

        // Vibration effects
        val VIBRATE_HEAVY_CLICK = VibrationEffect.get(VibrationEffect.EFFECT_HEAVY_CLICK)
    }
}
