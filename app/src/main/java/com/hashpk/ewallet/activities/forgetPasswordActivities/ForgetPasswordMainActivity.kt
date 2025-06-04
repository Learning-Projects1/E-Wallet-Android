package com.hashpk.ewallet.activities.forgetPasswordActivities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.hashpk.ewallet.helpers.Constants
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityForgetPasswordMainBinding
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.LoadingDialog
import com.hashpk.ewallet.models.apiResponseModels.GetForgetPasswordOTPResponse
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgetPasswordMainActivity : AppCompatActivity() {

    private lateinit var binding : ActivityForgetPasswordMainBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgetPasswordMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setOnClickListeners()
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
        val loadingDialog = LoadingDialog(this@ForgetPasswordMainActivity)

        if(binding.etMobileNumber.text.isNullOrEmpty()){
            ErrorBottomSheet.loadSheet(this@ForgetPasswordMainActivity, "Please enter phone number.")
            return
        }

        if(binding.etMobileNumber.text.length < 10){
            ErrorBottomSheet.loadSheet(this@ForgetPasswordMainActivity, "Invalid phone number.")
            return
        }

        if(binding.etCNIC.text.length < 13){
            ErrorBottomSheet.loadSheet(this@ForgetPasswordMainActivity, "Invalid CNIC number.")
            return
        }

        loadingDialog.showDialog()


        RetrofitClient.getClient(this@ForgetPasswordMainActivity).sendForgetPasswordOTP("+92${binding.etMobileNumber.text}",
        binding.etCNIC.text.toString())
            .enqueue(object : Callback<GetForgetPasswordOTPResponse>{
                override fun onResponse(call: Call<GetForgetPasswordOTPResponse>, response: Response<GetForgetPasswordOTPResponse>) {
                    loadingDialog.dismissDialog()

                    if(response.isSuccessful && response.body()?.successful == true){
                        val intent = Intent(this@ForgetPasswordMainActivity, OTPVerificationActivity::class.java)
                        intent.putExtra(Constants.isFromForgetPasswordMainActivity, true)
                        intent.putExtra(Constants.phoneOTPID, response.body()?.phone_otp_id)
                        startActivity(intent)

                        Toast.makeText(this@ForgetPasswordMainActivity, "OTP sent successfully.", Toast.LENGTH_LONG).show()
                    }else{
                        ErrorBottomSheet.loadSheet(this@ForgetPasswordMainActivity, "${response.body()?.message}")
                    }
                }

                override fun onFailure(call: Call<GetForgetPasswordOTPResponse>, t: Throwable) {
                    ErrorBottomSheet.loadSheet(this@ForgetPasswordMainActivity, "Server is not responding.")
                    loadingDialog.dismissDialog()
                }

            })
    }
}