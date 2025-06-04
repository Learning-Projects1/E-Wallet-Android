package com.hashpk.ewallet.activities.addCashToWalletActivities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.hashpk.ewallet.databinding.ActivityGetDepositAmountBinding

class GetDepositAmountActivity : AppCompatActivity() {

    private lateinit var binding : ActivityGetDepositAmountBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGetDepositAmountBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setOnClickListeners()
    }

    private fun setOnClickListeners() {
        binding.apply {

            buttonBack.setOnClickListener {
                onBackPressed()
            }

            buttonDepositAmount.setOnClickListener {

                if(etAmount.text.toString() != "0" && etAmount.text.isNotEmpty()){
                    val intent = Intent(this@GetDepositAmountActivity, ConfirmAddCashActivity::class.java)
                    intent.putExtra("amount", etAmount.text.toString())
                    startActivity(intent)
                }

            }

        }
    }
}