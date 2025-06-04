package com.hashpk.ewallet.activities.addCashToWalletActivities

import android.annotation.SuppressLint
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.databinding.ActivityAddCashSuccessfulBinding
import com.hashpk.ewallet.helpers.AppPreferences

class AddCashSuccessfulActivity : AppCompatActivity() {

    private lateinit var binding : ActivityAddCashSuccessfulBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCashSuccessfulBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setDataToViews()

        setOnClickListeners()
    }

    @SuppressLint("SetTextI18n")
    private fun setDataToViews() {
        binding.apply {

            tvAmount.text = "Rs. ${intent.getStringExtra("depositAmount")}"
            tvBalance.text = "Rs. ${AppPreferences.getWalletBalance(this@AddCashSuccessfulActivity)}"
        }
    }

    private fun setOnClickListeners() {
        binding.apply {
            buttonBackToHome.setOnClickListener {
                backToHome()
            }
        }
    }

    private fun backToHome(){
        val intent = Intent(this@AddCashSuccessfulActivity, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        backToHome()
    }
}