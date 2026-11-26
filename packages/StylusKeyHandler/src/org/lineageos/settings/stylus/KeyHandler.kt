/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.stylus

import android.content.Context
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.KeyEvent
import com.android.internal.os.DeviceKeyHandler

class KeyHandler(context: Context) : DeviceKeyHandler {

    private val packageContext =
        context.createPackageContext(KeyHandler::class.java.getPackage()!!.name, 0)

    private val eventHandler = EventHandler(packageContext)

    // Sysfs writes go to the touch controller, so keep them off the input thread.
    private val ioHandler = Handler(HandlerThread(TAG).apply { start() }.looper)

    override fun handleKeyEvent(event: KeyEvent): KeyEvent? {
        if (event.action != KeyEvent.ACTION_DOWN) return event

        val scanCode = event.scanCode

        return when (scanCode) {
            PEN_REMOVED -> {
                Log.d(TAG, "Stylus removed: $scanCode")
                // The driver also sets this from hall_pen, wait for it to see the pull first.
                ioHandler.postDelayed({ Utils.setStylusMode(true) }, STYLUS_MODE_DELAY_MS)
                eventHandler.handleRemoved()
                null
            }
            PEN_INSERTED -> {
                Log.d(TAG, "Stylus inserted: $scanCode")
                eventHandler.handleInserted()
                null
            }
            else -> event
        }
    }

    companion object {
        private const val TAG = "KeyHandler"

        private const val PEN_REMOVED = 601
        private const val PEN_INSERTED = 602

        private const val STYLUS_MODE_DELAY_MS = 200L
    }
}
