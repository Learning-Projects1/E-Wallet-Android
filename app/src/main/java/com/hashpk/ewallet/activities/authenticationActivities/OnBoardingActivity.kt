package com.hashpk.ewallet.activities.authenticationActivities

import android.annotation.SuppressLint
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.hashpk.ewallet.R
import com.hashpk.ewallet.fragments.onBoardingFragments.FirstOnBoardingFragment
import com.hashpk.ewallet.fragments.onBoardingFragments.SecondOnBoardingFragment
import com.hashpk.ewallet.fragments.onBoardingFragments.ThirdOnBoardingFragment
import com.hashpk.ewallet.helpers.AppPreferences

class OnBoardingActivity : AppCompatActivity() {

    private var mainFragmentContainer: ConstraintLayout?=null
    private var nextButton: Button?=null
    private var backButton: Button?=null
    private var buttonSkip: Button?=null
    private var circle1: ImageView?=null
    private var circle2: ImageView?=null
    private var circle3: ImageView?=null
    private var loadedFragment:Int=1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_on_boarding)

        hideOnBoardingOnNextRun()

        initializeViews()

        setOnClickListeners()

        mainFragmentContainer!!.animate().scaleX(0.0f).scaleY(0.0f)
            .withEndAction{
                supportFragmentManager.beginTransaction()
                    .add(R.id.fragmentContainerInOnBoarding, FirstOnBoardingFragment())
                    .commit()
                mainFragmentContainer!!.animate().scaleX(1.0f).scaleY(1.0f).setDuration(250L).start()
            }.setDuration(0L).start()

    }

    private fun hideOnBoardingOnNextRun() {
        AppPreferences.hideOnBoarding(this@OnBoardingActivity)
    }

    @SuppressLint("UseCompatLoadingForDrawables", "SetTextI18n")
    private fun setOnClickListeners() {
        buttonSkip?.setOnClickListener {
            startActivity(Intent(this@OnBoardingActivity, LoginActivity::class.java))
            finish()
        }

        nextButton!!.setOnClickListener {
            when(loadedFragment){
                1->{
                    circle1!!.setImageDrawable(getDrawable(R.drawable.on_boarding_inactive_circle))
                    circle2!!.setImageDrawable(getDrawable(R.drawable.on_boarding_active_rectangle))
                    circle3!!.setImageDrawable(getDrawable(R.drawable.on_boarding_inactive_circle))
                    loadedFragment=2
                    loadFragment(SecondOnBoardingFragment())
                    backButton!!.background=getDrawable(R.drawable.button_back_fill_grey_400)
                }
                2->{
                    circle1!!.setImageDrawable(getDrawable(R.drawable.on_boarding_inactive_circle))
                    circle2!!.setImageDrawable(getDrawable(R.drawable.on_boarding_inactive_circle))
                    circle3!!.setImageDrawable(getDrawable(R.drawable.on_boarding_active_rectangle))
                    loadedFragment=3
                    loadFragment(ThirdOnBoardingFragment())
                    backButton!!.background=getDrawable(R.drawable.button_back_fill_grey_400)

                    nextButton?.text = "Start"
                }
                3->{
                    startActivity(Intent(this@OnBoardingActivity, LoginActivity::class.java))
                    finish()
                }
            }
        }

        backButton!!.setOnClickListener {
            when(loadedFragment){
                2->{
                    circle1!!.setImageDrawable(getDrawable(R.drawable.on_boarding_active_rectangle))
                    circle2!!.setImageDrawable(getDrawable(R.drawable.on_boarding_inactive_circle))
                    circle3!!.setImageDrawable(getDrawable(R.drawable.on_boarding_inactive_circle))
                    loadedFragment=1
                    loadFragment(FirstOnBoardingFragment())
                    backButton!!.background =  ContextCompat.getDrawable(this@OnBoardingActivity, R.drawable.back_button_disable)
                    nextButton?.text = "Next"
                }
                3->{
                    circle1!!.setImageDrawable(getDrawable(R.drawable.on_boarding_inactive_circle))
                    circle2!!.setImageDrawable(getDrawable(R.drawable.on_boarding_active_rectangle))
                    circle3!!.setImageDrawable(getDrawable(R.drawable.on_boarding_inactive_circle))
                    loadedFragment=2
                    loadFragment(SecondOnBoardingFragment())

                    nextButton?.text = "Next"
                }
            }
        }
    }

    private fun loadFragment(fragment: Fragment){
        mainFragmentContainer!!.animate().scaleX(0.0f).scaleY(0.0f)
            .withEndAction{
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainerInOnBoarding,fragment)
                    .commit()
                mainFragmentContainer!!.animate().scaleX(1.0f).scaleY(1.0f).setDuration(250L).start()
            }.setDuration(250L).start()
    }

    private fun initializeViews() {
        mainFragmentContainer=findViewById(R.id.fragmentContainerInOnBoarding)
        nextButton=findViewById(R.id.nextButtonInOnBoarding)
        backButton=findViewById(R.id.buttonBackInOnBoardingActivity)
        buttonSkip=findViewById(R.id.buttonSkipInOnBoardingActivity)
        circle1=findViewById(R.id.onBoardingCircle1)
        circle2=findViewById(R.id.onBoardingCircle2)
        circle3=findViewById(R.id.onBoardingCircle3)
    }
}