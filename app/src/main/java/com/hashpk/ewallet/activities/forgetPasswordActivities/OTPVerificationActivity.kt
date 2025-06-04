package com.hashpk.ewallet.activities.forgetPasswordActivities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.hashpk.ewallet.helpers.Constants
import com.hashpk.ewallet.activities.authenticationActivities.LoginActivity
import com.hashpk.ewallet.activities.forgetWalletPinActivities.ResetWalletPinActivity
import com.hashpk.ewallet.activities.registrationActivities.SetWalletPinActivity
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityOtpverificationBinding
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.LoadingDialog
import com.hashpk.ewallet.models.apiResponseModels.CommonStatusCodeMessageResponse
import retrofit2.Call
import retrofit2.Response

class OTPVerificationActivity : AppCompatActivity() {

    private lateinit var binding : ActivityOtpverificationBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpverificationBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setOnClickListeners()
    }

    private fun setOnClickListeners() {
        binding.apply{
            buttonVerifyOTP.setOnClickListener {
            if(intent.getBooleanExtra(Constants.isFromLoginActivity, false) ||
                intent.getBooleanExtra(Constants.isFromSignUpActivity, false)) {
                verifyPhoneOTP()
            }else if(intent.getBooleanExtra(Constants.isFromForgetPasswordMainActivity, false) ){
                verifyForgetPasswordOTP()
            }else if(intent.getBooleanExtra(Constants.isFromSendForgetWalletPinActivity,false)){
                verifyForgetWalletPinOTP()
            }
        }

            buttonBack.setOnClickListener {
                onBackPressed()
            }
        }
    }

    private fun verifyPhoneOTP() {
        val otpId = intent.getStringExtra("phoneOTPID")


        if(binding.etOTP.text.isNullOrEmpty()){
            ErrorBottomSheet.loadSheet(this@OTPVerificationActivity, "OTP can not be empty.")
            return
        }

        if(binding.etOTP.length() < 6){
            ErrorBottomSheet.loadSheet(this@OTPVerificationActivity, "Please enter 6 digit OTP.")
            return
        }



        if(otpId != null){

            val loadingDialog = LoadingDialog(this@OTPVerificationActivity)

            loadingDialog.showDialog()

            RetrofitClient.getClient(this@OTPVerificationActivity).verifyPhoneOTP(otpId,binding.etOTP.text.toString(),"phone")
                .enqueue(object : retrofit2.Callback<CommonStatusCodeMessageResponse>{
                    override fun onResponse(
                        call: Call<CommonStatusCodeMessageResponse>,
                        response: Response<CommonStatusCodeMessageResponse>
                    ) {
                        loadingDialog.dismissDialog()

                        if(response.isSuccessful && response.body()?.successful == true){
                            startActivity(Intent(this@OTPVerificationActivity, LoginActivity::class.java))
                            Toast.makeText(this@OTPVerificationActivity,"OTP verified successfully.", Toast.LENGTH_SHORT).show()
                            finishAffinity()
                        }else{
                            ErrorBottomSheet.loadSheet(this@OTPVerificationActivity, "${response.body()?.message}")
                        }
                    }

                    override fun onFailure(
                        call: Call<CommonStatusCodeMessageResponse>,
                        t: Throwable
                    ) {
                        ErrorBottomSheet.loadSheet(this@OTPVerificationActivity, "Server is not responding.")
                        loadingDialog.dismissDialog()
                    }

                })
        }
    }

    private fun verifyForgetPasswordOTP() {
        val otpId = intent.getStringExtra(Constants.phoneOTPID)


        if(binding.etOTP.text.isNullOrEmpty()){
            ErrorBottomSheet.loadSheet(this@OTPVerificationActivity, "OTP can not be empty.")
            return
        }

        if(binding.etOTP.length() < 6){
            ErrorBottomSheet.loadSheet(this@OTPVerificationActivity, "Please enter 6 digit OTP.")
            return
        }



        if(otpId != null){

            val loadingDialog = LoadingDialog(this@OTPVerificationActivity)

            loadingDialog.showDialog()

            RetrofitClient.getClient(this@OTPVerificationActivity).verifyForgetPasswordOTP(otpId,binding.etOTP.text.toString(),"forgetPassword")
                .enqueue(object : retrofit2.Callback<CommonStatusCodeMessageResponse>{
                    override fun onResponse(
                        call: Call<CommonStatusCodeMessageResponse>,
                        response: Response<CommonStatusCodeMessageResponse>
                    ) {
                        loadingDialog.dismissDialog()

                        if(response.isSuccessful && response.body()?.successful == true){
                            startActivity(Intent(this@OTPVerificationActivity, ResetPasswordActivity::class.java))
                        }else{
                            ErrorBottomSheet.loadSheet(this@OTPVerificationActivity, "${response.body()?.message}")
                        }
                    }

                    override fun onFailure(
                        call: Call<CommonStatusCodeMessageResponse>,
                        t: Throwable
                    ) {
                        ErrorBottomSheet.loadSheet(this@OTPVerificationActivity, "Server is not responding.")
                        loadingDialog.dismissDialog()
                    }

                })
        }
    }

    private fun verifyForgetWalletPinOTP(){
        val otpId = intent.getStringExtra(Constants.walletOTPID)
        val verifyWalletOTPToken = intent.getStringExtra("Verify_wallet_otp_token")


        if(binding.etOTP.text.isNullOrEmpty()){
            ErrorBottomSheet.loadSheet(this@OTPVerificationActivity, "OTP can not be empty.")
            return
        }

        if(binding.etOTP.length() < 6){
            ErrorBottomSheet.loadSheet(this@OTPVerificationActivity, "Please enter 6 digit OTP.")
            return
        }



        if(otpId != null){

            val loadingDialog = LoadingDialog(this@OTPVerificationActivity)

            loadingDialog.showDialog()

            RetrofitClient.getClient(this@OTPVerificationActivity).verifyForgetWalletPinOTP(
                verifyWalletOTPToken.toString()
                ,otpId,binding.etOTP.text.toString(),
                "forgetWalletPin")
                .enqueue(object : retrofit2.Callback<CommonStatusCodeMessageResponse>{
                    override fun onResponse(
                        call: Call<CommonStatusCodeMessageResponse>,
                        response: Response<CommonStatusCodeMessageResponse>
                    ) {
                        loadingDialog.dismissDialog()

                        if(response.isSuccessful && response.body()?.successful == true){
                            val resetToken = response.headers().get("reset_wallet_pin_token")
                            val intent = Intent(this@OTPVerificationActivity, ResetWalletPinActivity::class.java)
                            intent.putExtra("reset_wallet_pin_token", resetToken)
                            startActivity(intent)
                        }else{
                            ErrorBottomSheet.loadSheet(this@OTPVerificationActivity, "${response.body()?.message}")
                        }
                    }

                    override fun onFailure(
                        call: Call<CommonStatusCodeMessageResponse>,
                        t: Throwable
                    ) {
                        ErrorBottomSheet.loadSheet(this@OTPVerificationActivity, "Server is not responding.")
                        loadingDialog.dismissDialog()
                    }

                })
        }
    }
}