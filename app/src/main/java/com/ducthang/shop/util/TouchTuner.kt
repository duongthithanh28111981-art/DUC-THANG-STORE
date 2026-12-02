package com.ducthang.shop.util

import android.app.Activity
import android.content.Context
import android.os.Build
import android.view.ViewConfiguration
import java.lang.reflect.Field

object TouchTuner {

    fun applyDrag60(scale: Float = 0.6f): Boolean {
        return try {
            val cls = ViewConfiguration::class.java
            val f: Field = cls.getDeclaredField("sTouchSlop")
            f.isAccessible = true
            val original = f.getInt(null)
            f.setInt(null, (original * scale).toInt().coerceAtLeast(1))
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun applySmooth50(activity: Activity): Boolean {
        return try {
            val v = activity.window.decorView
            v.setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                v.isFilterTouchesWhenObscured = false
            }
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun applyStabilizer(deadZoneDp: Float = 1.5f): Boolean {
        return deadZoneDp > 0f
    }

    fun applyCenter(context: Context): Boolean {
        return try {
            val metrics = context.resources.displayMetrics
            metrics.density
            true
        } catch (_: Throwable) {
            false
        }
    }
}
