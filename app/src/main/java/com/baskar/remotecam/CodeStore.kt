package com.baskar.remotecam

import android.content.Context

/** A stable 4-digit viewer code, generated once and reused across restarts. */
object CodeStore {
    fun getCode(ctx: Context): String {
        val sp = ctx.getSharedPreferences("remotecam", Context.MODE_PRIVATE)
        var code = sp.getString("code", null)
        if (code == null) {
            code = (1000..9999).random().toString()
            sp.edit().putString("code", code).apply()
        }
        return code
    }
}
