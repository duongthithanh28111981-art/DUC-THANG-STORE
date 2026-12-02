package com.ducthang.shop.util

import android.app.ActivityManager
import android.content.Context
import android.os.Build

object Booster {

    fun killBackground(context: Context): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val before = freeRamPercent(am)
        am.killBackgroundProcesses("com.dts.freefireth")
        am.killBackgroundProcesses("com.dts.freefiremax")
        am.killBackgroundProcesses("com.garena.game.kgvn")
        return freeRamPercent(am) - before
    }

    fun freeRamPercent(am: ActivityManager): Int {
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        return ((mi.availMem.toDouble() / mi.totalMem.toDouble()) * 100).toInt()
    }

    fun isGameModeAvailable(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
}
