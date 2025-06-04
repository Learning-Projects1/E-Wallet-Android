package com.hashpk.ewallet.activities.authenticationActivities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.hashpk.ewallet.activities.forgetPasswordActivities.OTPVerificationActivity
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityGetOtpfromLoginBinding
import com.hashpk.ewallet.helpers.Constants
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.LoadingDialog
import com.hashpk.ewallet.models.apiResponseModels.GetForgetPasswordOTPResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GetOTPFromLoginActivity : AppCompatActivity() {

    private lateinit var binding : ActivityGetOtpfromLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGetOtpfromLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setDataToViews()

        setOnClickListeners()
    }

    private fun setDataToViews() {
        binding.apply {
            if(!LoginActivity.userPhoneNumber.isNullOrEmpty()){
                etMobileNumber.setText(LoginActivity.userPhoneNumber)
            }
        }
    }

    private fun setOnClickListeners() {
        binding.apply {
            buttonGetOTP.setOnClickListener {
                getOTP()
            }

            buttonBack.setOnClickListener {
                onBackPressed()
            }
        }
    }

    private fun getOTP() {
        binding.apply{
            val loadingDialog = LoadingDialog(this@GetOTPFromLoginActivity)

            if (etMobileNumber.text.isNullOrEmpty() ||
                    etMobileNumber.text.length < 10){
                ErrorBottomSheet.loadSheet(this@GetOTPFromLoginActivity, "Invalid phone number.")
                return
            }

            loadingDialog.showDialog()


            RetrofitClient.getClient(this@GetOTPFromLoginActivity).sendPhoneVerificationOTP("+92${binding.etMobileNumber.text}")
                .enqueue(object : Callback<GetForgetPasswordOTPResponse> {
                    override fun onResponse(call: Call<GetForgetPasswordOTPResponse>, response: Response<GetForgetPasswordOTPResponse>) {
                        loadingDialog.dismissDialog()

                        if(response.isSuccessful && response.body()?.successful == true){
                            val intent = Intent(this@GetOTPFromLoginActivity, OTPVerificationActivity::class.java)
                            intent.putExtra(Constants.isFromLoginActivity, true)
                            intent.putExtra("phoneOTPID", response.body()?.phone_otp_id)
                            startActivity(intent)

                            Toast.makeText(this@GetOTPFromLoginActivity, "OTP sent successfully.", Toast.LENGTH_LONG).show()
                        }else{
                            ErrorBottomSheet.loadSheet(this@GetOTPFromLoginActivity, "${response.body()?.message}")
                        }
                    }

                    override fun onFailure(call: Call<GetForgetPasswordOTPResponse>, t: Throwable) {
                        ErrorBottomSheet.loadSheet(this@GetOTPFromLoginActivity, "Server is not responding.")
                        loadingDialog.dismissDialog()
                    }

                })
        }
    }
}