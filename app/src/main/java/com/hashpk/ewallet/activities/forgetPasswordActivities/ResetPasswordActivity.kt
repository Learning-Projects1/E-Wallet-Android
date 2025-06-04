package com.hashpk.ewallet.activities.forgetPasswordActivities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import com.hashpk.ewallet.R
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityResetPasswordBinding
import com.hashpk.ewallet.helpers.Constants
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.LoadingDialog
import com.hashpk.ewallet.models.apiRequestModels.ResetPasswordRequestModel
import com.hashpk.ewallet.models.apiResponseModels.CommonStatusCodeMessageResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ResetPasswordActivity : AppCompatActivity() {

    private lateinit var binding : ActivityResetPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setOnClickListeners()
    }

    private fun setOnClickListeners() {
        binding.apply{
            buttonResetPassword.setOnClickListener {
                resetPassword()
            }

            buttonBack.setOnClickListener {
                onBackPressed()
            }
        }
    }

    private fun resetPassword() {
        binding.apply{
            val loadingDialog = LoadingDialog(this@ResetPasswordActivity)

            if(etNewPassword.text.isNullOrEmpty()){
                ErrorBottomSheet.loadSheet(this@ResetPasswordActivity, "Please enter new password.")
                return
            }

            if(etNewPassword.text.length < 8){
                ErrorBottomSheet.loadSheet(this@ResetPasswordActivity, "Password must be at least 8 characters.")
                return
            }

            if(etVerifyPassword.text.isNullOrEmpty()){
                ErrorBottomSheet.loadSheet(this@ResetPasswordActivity, "Please enter verify password.")
                return
            }

            if(etVerifyPassword.text.toString() != etNewPassword.text.toString()){
                ErrorBottomSheet.loadSheet(this@ResetPasswordActivity, "Password does not matched.")
                return
            }

            loadingDialog.showDialog()

            val resetPasswordRequestModel = ResetPasswordRequestModel()
            resetPasswordRequestModel.password = binding.etNewPassword.text.toString()

            RetrofitClient.getClient(this@ResetPasswordActivity).resetPassword(resetPasswordRequestModel)
                .enqueue(object : Callback<CommonStatusCodeMessageResponse>{
                    override fun onResponse(
                        call: Call<CommonStatusCodeMessageResponse>,
                        response: Response<CommonStatusCodeMessageResponse>
                    ) {
                        loadingDialog.dismissDialog()

                        if(response.isSuccessful && response.body()?.successful == true){
                            if(intent.getBooleanExtra(Constants.isForSimpleResetPassword,false)){
                                Toast.makeText(this@ResetPasswordActivity, "Password reset successfully.", Toast.LENGTH_LONG).show()
                                startActivity(Intent(this@ResetPasswordActivity, MainActivity::class.java))
                                finishAffinity()
                            }else{
                                startActivity(Intent(this@ResetPasswordActivity, PasswordResetSuccessfulActivity::class.java))
                            }
                        }else{
                            ErrorBottomSheet.loadSheet(this@ResetPasswordActivity, "Unable to update your password.")
                        }
                    }

                    override fun onFailure(
                        call: Call<CommonStatusCodeMessageResponse>,
                        t: Throwable
                    ) {
                        ErrorBottomSheet.loadSheet(this@ResetPasswordActivity, "Server is not responding.")
                        loadingDialog.dismissDialog()
                    }

                })
        }
    }
}