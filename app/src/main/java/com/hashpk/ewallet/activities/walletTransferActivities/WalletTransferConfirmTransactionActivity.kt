package com.hashpk.ewallet.activities.walletTransferActivities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.hashpk.ewallet.R
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityWalletTransferConfirmTransactionBinding
import com.hashpk.ewallet.helpers.*
import com.hashpk.ewallet.models.apiResponseModels.CommonStatusCodeMessageResponse
import com.hashpk.ewallet.models.apiResponseModels.WalletTransferResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class WalletTransferConfirmTransactionActivity : AppCompatActivity() {

    private lateinit var binding : ActivityWalletTransferConfirmTransactionBinding

    private var isPinVerified = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletTransferConfirmTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setDataToViews()

        setOnClickListeners()
    }

    companion object{
        var transactionID : String ?= null
    }

    private fun setOnClickListeners() {
        binding.apply {
            buttonBack.setOnClickListener {
                onBackPressed()
            }

            buttonConfirmTransaction.setOnClickListener {
                if(isPinVerified){
                    makeTransaction()
                }else{
                    VerifyWalletPinBottomSheet.loadSheet(this@WalletTransferConfirmTransactionActivity){
                        isPinVerified = true
                        makeTransaction()
                    }
                }
            }
        }
    }

    private fun makeTransaction() {
        val loadingDialog = LoadingDialog(this@WalletTransferConfirmTransactionActivity)

        loadingDialog.showDialog()

        RetrofitClient.getClient(this@WalletTransferConfirmTransactionActivity).walletTransfer(
            GettingReceiverAccountNumberActivity.receiverAccountNumber.toString(),
            WalletTransferGetAmountActivity.transactionAmount.toString(),
            WalletTransferGetAmountActivity.transactionNote.toString()
        ).enqueue(object : Callback<WalletTransferResponse>{
            override fun onResponse(
                call: Call<WalletTransferResponse>,
                response: Response<WalletTransferResponse>
            ) {
                loadingDialog.dismissDialog()

                if(response.isSuccessful && response.body()?.code == 200){

                    val intent = Intent(this@WalletTransferConfirmTransactionActivity, WalletTransferSuccessfulActivity::class.java)
                    startActivity(intent)

                    transactionID = response.body()?.data?.transactionId

                    val previousBalance = AppPreferences.getWalletBalance(this@WalletTransferConfirmTransactionActivity)

                    if(!previousBalance.isNullOrEmpty()){
                        try{
                            val currentBalance = previousBalance.toInt() - (WalletTransferGetAmountActivity.transactionAmount?.toInt()!!)
                            AppPreferences.setWalletBalance(this@WalletTransferConfirmTransactionActivity, currentBalance.toString())
                        }catch (e:Exception){}
                    }


                }else if(response.isSuccessful && response.body()?.code == 401){
                    ExpireTheSession.make(this@WalletTransferConfirmTransactionActivity)

                }else if(response.isSuccessful && response.body()?.code == 402){
                    VerifyWalletPinBottomSheet.loadSheet(this@WalletTransferConfirmTransactionActivity){
                        makeTransaction()
                    }
                }
                else{
                    ErrorBottomSheet.loadSheet(this@WalletTransferConfirmTransactionActivity, "${response.body()?.message}")
                }
            }

            override fun onFailure(call: Call<WalletTransferResponse>, t: Throwable) {
                ErrorBottomSheet.loadSheet(this@WalletTransferConfirmTransactionActivity, "Server is not responding.")
                loadingDialog.dismissDialog()
            }

        })
    }

    @SuppressLint("SetTextI18n")
    private fun setDataToViews() {
        binding.apply{
            val receiverImageUrl = GettingReceiverAccountNumberActivity.receiverImageURL

            val userProfileImage = AppPreferences.getUserProfileImage(this@WalletTransferConfirmTransactionActivity)

            /**Setting user info*/
            if (!userProfileImage.isNullOrEmpty()) {
                try {
                    Glide.with(this@WalletTransferConfirmTransactionActivity)
                        .load(userProfileImage)
                        .placeholder(R.drawable.ic_round_person_24)
                        .error(R.drawable.ic_round_person_24)
                        .into(userImage)
                }catch (e:Exception){}
            }
            tvUserName.text = "${AppPreferences.getUserFirstName(this@WalletTransferConfirmTransactionActivity)} ${AppPreferences.getUserLastName(this@WalletTransferConfirmTransactionActivity)}"
            tvUserPhoneNumber.text = AppPreferences.getUserPhoneNumber(this@WalletTransferConfirmTransactionActivity)

            /**Setting receiver info*/
            if (!receiverImageUrl.isNullOrEmpty()) {
                try {
                    Glide.with(this@WalletTransferConfirmTransactionActivity)
                        .load(receiverImageUrl)
                        .placeholder(R.drawable.ic_round_person_24)
                        .error(R.drawable.ic_round_person_24)
                        .into(receiverImage)
                }catch (e:Exception){}
            }
            tvReceiverName.text = GettingReceiverAccountNumberActivity.receiverFullName
            tvReceiverPhoneNumber.text = GettingReceiverAccountNumberActivity.receiverAccountNumber

            /**Transaction info*/
            tvAmount.text = "Rs. ${WalletTransferGetAmountActivity.transactionAmount}"
            tvAccountTitle.text = GettingReceiverAccountNumberActivity.receiverFullName
            tvTotalAmount.text = "${WalletTransferGetAmountActivity.transactionAmount} PKR"
            tvMessage.text = WalletTransferGetAmountActivity.transactionNote
        }
    }
}