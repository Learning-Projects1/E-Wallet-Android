package com.hashpk.ewallet.activities.walletTransferActivities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.bumptech.glide.Glide
import com.hashpk.ewallet.R
import com.hashpk.ewallet.databinding.ActivityWalletTransferGetAmountBinding
import com.hashpk.ewallet.helpers.Constants
import com.hashpk.ewallet.helpers.ErrorBottomSheet

class WalletTransferGetAmountActivity : AppCompatActivity() {

    private lateinit var binding : ActivityWalletTransferGetAmountBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletTransferGetAmountBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setDataToViews()

        setOnClickListeners()
    }

    companion object{
        var transactionAmount : String ?= null
        var transactionNote : String ?= null
    }

    private fun setDataToViews() {
        binding.apply {

            try{
                Glide.with(this@WalletTransferGetAmountActivity).load(GettingReceiverAccountNumberActivity.receiverImageURL).placeholder(R.drawable.ic_round_person_24).error(R.drawable.ic_round_person_24).into(userImage)
            }catch (e:Exception){}

            tvReceiverName.text = GettingReceiverAccountNumberActivity.receiverFullName
            tvReceiverPhoneNumber.text = GettingReceiverAccountNumberActivity.receiverAccountNumber
        }
    }

    private fun setOnClickListeners() {
        binding.apply {

            buttonBack.setOnClickListener {
                onBackPressed()
            }

            buttonProceed.setOnClickListener {

                if(etAmount.text.isNotEmpty() && etAmount.text.toString() != "0"){
                    transactionAmount = etAmount.text.toString()
                    transactionNote = if(etMessage.text.isNotEmpty()){
                        etMessage.text.toString()
                    } else{
                        ""
                    }

                    startActivity(Intent(this@WalletTransferGetAmountActivity, WalletTransferConfirmTransactionActivity::class.java))

                }else if(etAmount.text.isEmpty()){
                    ErrorBottomSheet.loadSheet(this@WalletTransferGetAmountActivity, "Please enter amount.")
                }else if(etAmount.text.toString() == "0"){
                    ErrorBottomSheet.loadSheet(this@WalletTransferGetAmountActivity, "Amount can not be zero.")
                }
            }

        }
    }
}