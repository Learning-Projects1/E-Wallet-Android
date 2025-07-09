package com.hashpk.ewallet.activities.authenticationActivities

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
import android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
import androidx.appcompat.app.AppCompatActivity
import com.hashpk.ewallet.R
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.activities.profileActivities.AddProfileActivity
import com.hashpk.ewallet.activities.registrationActivities.SetWalletPinActivity
import com.hashpk.ewallet.helpers.AppPreferences

class SplashActivity : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

/*        val decorView = window.decorView
        val uiOptions = (SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or SYSTEM_UI_FLAG_FULLSCREEN)
        decorView.systemUiVisibility = uiOptions

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
        }*/


        Handler(Looper.getMainLooper()).postDelayed({

            if((AppPreferences.isFirstTimeLoading(this@SplashActivity))){
                startActivity(Intent(this@SplashActivity, OnBoardingActivity::class.java))
                finish()
            }else if(AppPreferences.isUserLoggedIn(this@SplashActivity)){

                if(/*!(AppPreferences.isProfileSetUp(this@SplashActivity))*/false){
                    startActivity(Intent(this@SplashActivity, AddProfileActivity::class.java))
                    finish()
                }else if(/*!(AppPreferences.isWalletPinSetUp(this@SplashActivity))*/false){
                    startActivity(Intent(this@SplashActivity, SetWalletPinActivity::class.java))
                    finish()
                }else{
                    startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                    finish()
                }

            }else{
                startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                finish()
            }



        }, 1500)

    }


}