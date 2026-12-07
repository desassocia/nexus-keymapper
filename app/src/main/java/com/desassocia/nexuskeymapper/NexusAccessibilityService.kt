package com.desassocia.nexuskeymapper

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.res.Configuration
import android.graphics.Path
import android.util.DisplayMetrics
import android.view.KeyEvent
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

class NexusAccessibilityService : AccessibilityService() {
    @Volatile private var mappings: Map<Int, TapMapping> = emptyMap()
    @Volatile private var screenWidth = 0
    @Volatile private var screenHeight = 0
    private val preferenceListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == "tap_mappings") refreshMappings()
    }

    override fun onCreate() {
        super.onCreate()
        getSharedPreferences("nexus_keymapper", MODE_PRIVATE)
            .registerOnSharedPreferenceChangeListener(preferenceListener)
        refreshMappings()
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        refreshMappings()
        refreshDisplaySize()
    }

    override fun onDestroy() {
        getSharedPreferences("nexus_keymapper", MODE_PRIVATE)
            .unregisterOnSharedPreferenceChangeListener(preferenceListener)
        super.onDestroy()
    }

    private fun refreshMappings() {
        mappings = KeyMappingStore.load(this).associateBy { it.keyCode }
    }

    private fun refreshDisplaySize() {
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        (getSystemService(WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)
        screenWidth = metrics.widthPixels
        screenHeight = metrics.heightPixels
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        refreshDisplaySize()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val mapping = mappings[event.keyCode] ?: return false
        if (event.action != KeyEvent.ACTION_DOWN) return true
        if (event.repeatCount != 0) return true

        val width = screenWidth
        val height = screenHeight
        if (width <= 0 || height <= 0) return false
        val x = (width * mapping.xPercent / 100f).coerceIn(0f, (width - 1).toFloat())
        val y = (height * mapping.yPercent / 100f).coerceIn(0f, (height - 1).toFloat())
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 1))
            .build()
        dispatchGesture(gesture, null, null)
        return true
    }
}
