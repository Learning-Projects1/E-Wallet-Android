package com.hashpk.ewallet.activities.walletTransferActivities

import android.annotation.SuppressLint
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.databinding.ActivityWalletTransferSuccessfulBinding
import com.hashpk.ewallet.helpers.Constants

class WalletTransferSuccessfulActivity : AppCompatActivity() {

    private lateinit var binding : ActivityWalletTransferSuccessfulBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletTransferSuccessfulBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setDataToViews()

        setOnClickListeners()
    }

    private fun setOnClickListeners() {
        binding.apply {

            buttonBackToHome.setOnClickListener {
                val intent = Intent(this@WalletTransferSuccessfulActivity, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(intent)
            }

            buttonViewReceipt.setOnClickListener {
               val intent =  Intent(this@WalletTransferSuccessfulActivity, WalletTransferReceiptActivity::class.java)
                intent.putExtra(Constants.isFromWalletTransferConfirmTransaction, true)
                startActivity(intent)
            }

        }
    }

    @SuppressLint("SetTextI18n")
    private fun setDataToViews() {
        binding.apply{

            tvAmount.text = "Rs. ${WalletTransferGetAmountActivity.transactionAmount}"
            tvReceiverName.text = GettingReceiverAccountNumberActivity.receiverFullName
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()

        val intent = Intent(this@WalletTransferSuccessfulActivity, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
    }
}