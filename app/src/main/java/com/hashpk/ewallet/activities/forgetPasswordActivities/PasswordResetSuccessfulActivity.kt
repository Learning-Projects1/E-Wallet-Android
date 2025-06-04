package com.hashpk.ewallet.activities.forgetPasswordActivities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import com.hashpk.ewallet.R
import com.hashpk.ewallet.activities.authenticationActivities.LoginActivity

class PasswordResetSuccessfulActivity : AppCompatActivity() {

    private var buttonBack : ImageView ?=null
    private var buttonBackToLogin : Button?=null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_password_reset_successful)

        initializeViews()

        setOnClickListeners()
    }

    private fun setOnClickListeners() {
        buttonBack?.setOnClickListener{
            onBackPressed()
        }

        buttonBackToLogin?.setOnClickListener {
            startActivity(Intent(this@PasswordResetSuccessfulActivity, LoginActivity::class.java))
            finishAffinity()
        }
    }

    private fun initializeViews() {
        buttonBack = findViewById(R.id.buttonBackInPasswordResetSuccessfulActivity)
        buttonBackToLogin = findViewById(R.id.buttonBackToLoginInPasswordResetSuccessfulActivity)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this@PasswordResetSuccessfulActivity, LoginActivity::class.java))
        finishAffinity()
    }
}