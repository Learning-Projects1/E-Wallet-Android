package com.hashpk.ewallet.activities.walletTransferActivities

import android.annotation.SuppressLint
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.databinding.ActivityWalletTransferReceiptBinding
import com.hashpk.ewallet.helpers.Constants

class WalletTransferReceiptActivity : AppCompatActivity() {

    private lateinit var binding : ActivityWalletTransferReceiptBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletTransferReceiptBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setDataToViews()

        setOnClickListeners()
    }

    @SuppressLint("SetTextI18n")
    private fun setDataToViews() {
        binding.apply{

            tvTransactionID.text = WalletTransferConfirmTransactionActivity.transactionID
            tvReceiverName.text = GettingReceiverAccountNumberActivity.receiverFullName
            tvReceiverAccountNumber.text = GettingReceiverAccountNumberActivity.receiverAccountNumber
            tvTotalAmount.text = "Rs. ${WalletTransferGetAmountActivity.transactionAmount}"
            tvMessage.text = WalletTransferGetAmountActivity.transactionNote

            if(!intent.getBooleanExtra(Constants.isFromWalletTransferConfirmTransaction,false)){
                buttonBackToHome.text = "Back"
            }
        }
    }

    private fun setOnClickListeners() {
        binding.apply {
            buttonBackToHome.setOnClickListener {

                if(intent.getBooleanExtra(Constants.isFromWalletTransferConfirmTransaction,false)) {
                    val intent = Intent(this@WalletTransferReceiptActivity, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    startActivity(intent)
                }else{
                    onBackPressed()
                }
            }
        }
    }

    override fun onBackPressed() {
        if(intent.getBooleanExtra(Constants.isFromWalletTransferConfirmTransaction,false)) {
            val intent = Intent(this@WalletTransferReceiptActivity, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
        }else{
            super.onBackPressed()
        }
    }
}