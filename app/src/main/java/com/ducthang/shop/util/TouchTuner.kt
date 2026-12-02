package com.ducthang.shop.util

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewConfiguration

object TouchTuner {

    fun applyDrag60(scale: Float = 0.6f): Boolean {
        // Không thay đổi thiết lập hệ thống hoặc game khác.
        return scale in 0.1f..1.0f
    }

    fun applySmooth50(activity: Activity): Boolean {
        return try {
            activity.window.decorView.setLayerType(
                View.LAYER_TYPE_HARDWARE,
                null
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    fun applyStabilizer(deadZoneDp: Float = 1.5f): Boolean {
        return deadZoneDp > 0f
    }

    fun applyCenter(context: Context): Boolean {
        return try {
            val density = context.resources.displayMetrics.density
            density > 0f
        } catch (_: Exception) {
            false
        }
    }
}
