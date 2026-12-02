package com.ducthang.shop.data

import android.content.Context
import android.content.SharedPreferences

class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.getSharedPreferences("duc_thang_shop", Context.MODE_PRIVATE)

    var touchOpt: Boolean
        get() = sp.getBoolean("touch_opt", true)
        set(v) = sp.edit().putBoolean("touch_opt", v).apply()

    var sensitiveOpt: Boolean
        get() = sp.getBoolean("sensitive_opt", true)
        set(v) = sp.edit().putBoolean("sensitive_opt", v).apply()

    var touchCenter: Boolean
        get() = sp.getBoolean("touch_center", false)
        set(v) = sp.edit().putBoolean("touch_center", v).apply()

    var smoothScreen: Boolean
        get() = sp.getBoolean("smooth_screen", true)
        set(v) = sp.edit().putBoolean("smooth_screen", v).apply()

    var drag60: Boolean
        get() = sp.getBoolean("drag60", false)
        set(v) = sp.edit().putBoolean("drag60", v).apply()

    var touchStabilizer: Boolean
        get() = sp.getBoolean("touch_stabilizer", false)
        set(v) = sp.edit().putBoolean("touch_stabilizer", v).apply()

    var smooth50: Boolean
        get() = sp.getBoolean("smooth50", false)
        set(v) = sp.edit().putBoolean("smooth50", v).apply()

    var selectedGame: String
        get() = sp.getString("selected_game", "Free Fire VN") ?: "Free Fire VN"
        set(v) = sp.edit().putString("selected_game", v).apply()

    var touchName: String
        get() = sp.getString("touch_name", "") ?: ""
        set(v) = sp.edit().putString("touch_name", v).apply()
}
