package com.hashpk.ewallet.helpers

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.hashpk.ewallet.activities.authenticationActivities.LoginActivity

object ExpireTheSession {

    fun make(context: Context){
        val context1 = context as Activity
        if(!context1.isFinishing || !context1.isDestroyed) {
            Toast.makeText(context, "Session expired.", Toast.LENGTH_LONG).show()
            AppPreferences.clearLoginInfo(context)
            context.startActivity(Intent(context, LoginActivity::class.java))
            context.finishAffinity()
        }
    }
}