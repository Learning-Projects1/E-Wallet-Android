package com.hashpk.ewallet.activities.forgetWalletPinActivities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.hashpk.ewallet.activities.forgetPasswordActivities.OTPVerificationActivity
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivitySendForgetWalletPinBinding
import com.hashpk.ewallet.helpers.Constants
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.LoadingDialog
import com.hashpk.ewallet.models.apiResponseModels.GetForgetPasswordOTPResponse
import com.hashpk.ewallet.models.apiResponseModels.SendForgetWalletPinOTPResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SendForgetWalletPinActivity : AppCompatActivity() {

    private lateinit var binding : ActivitySendForgetWalletPinBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySendForgetWalletPinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        checkIfSimpleReset()

        setOnClickListeners()
    }

    private fun checkIfSimpleReset() {
        if(intent.getBooleanExtra(Constants.isSimpleResetWallet,false)){
            binding.apply {
                tvTopHeading.text = "Reset Wallet Pin?"
                tvMessage.visibility = View.GONE
            }
        }
    }

    private fun setOnClickListeners() {
        binding.apply{

            buttonGetOTP.setOnClickListener {
                getOTP()
            }

            buttonBack.setOnClickListener{
                onBackPressed()
            }

        }
    }

    private fun getOTP() {
        val loadingDialog = LoadingDialog(this@SendForgetWalletPinActivity)

        if(binding.etMobileNumber.text.isNullOrEmpty()){
            ErrorBottomSheet.loadSheet(this@SendForgetWalletPinActivity, "Please enter phone number.")
            return
        }

        if(binding.etMobileNumber.text.length < 10){
            ErrorBottomSheet.loadSheet(this@SendForgetWalletPinActivity, "Invalid phone number.")
            return
        }

        if(binding.etCNIC.text.length < 13){
            ErrorBottomSheet.loadSheet(this@SendForgetWalletPinActivity, "Invalid CNIC number.")
            return
        }

        loadingDialog.showDialog()


        RetrofitClient.getClient(this@SendForgetWalletPinActivity).sendForgetWalletPin("+92${binding.etMobileNumber.text}",
            binding.etCNIC.text.toString())
            .enqueue(object : Callback<SendForgetWalletPinOTPResponse> {
                override fun onResponse(call: Call<SendForgetWalletPinOTPResponse>, response: Response<SendForgetWalletPinOTPResponse>) {
                    loadingDialog.dismissDialog()

                    if(response.isSuccessful && response.body()?.successful == true){

                        val verifyWalletOTPToken = response.headers().get("Verify_wallet_otp_token")

                        val intent = Intent(this@SendForgetWalletPinActivity, OTPVerificationActivity::class.java)
                        intent.putExtra(Constants.isFromSendForgetWalletPinActivity, true)
                        intent.putExtra(Constants.walletOTPID, response.body()?.wallet_otp_id)
                        intent.putExtra("Verify_wallet_otp_token", verifyWalletOTPToken)
                        startActivity(intent)

                        Toast.makeText(this@SendForgetWalletPinActivity, "OTP sent successfully.", Toast.LENGTH_LONG).show()
                    }else{
                        ErrorBottomSheet.loadSheet(this@SendForgetWalletPinActivity, "${response.body()?.message}")
                    }
                }

                override fun onFailure(call: Call<SendForgetWalletPinOTPResponse>, t: Throwable) {
                    ErrorBottomSheet.loadSheet(this@SendForgetWalletPinActivity, "Server is not responding.")
                    loadingDialog.dismissDialog()
                }

            })
    }
}