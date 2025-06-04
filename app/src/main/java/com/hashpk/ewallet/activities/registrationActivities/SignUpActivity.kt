package com.hashpk.ewallet.activities.registrationActivities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.TextUtils
import android.util.Patterns
import android.widget.Toast
import com.hashpk.ewallet.helpers.Constants
import com.hashpk.ewallet.activities.authenticationActivities.LoginActivity
import com.hashpk.ewallet.activities.forgetPasswordActivities.OTPVerificationActivity
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivitySignUpBinding
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.LoadingDialog
import com.hashpk.ewallet.models.apiRequestModels.UserSignUpRequestModel
import com.hashpk.ewallet.models.apiResponseModels.SignUpResponse
import retrofit2.Call
import retrofit2.Response

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding : ActivitySignUpBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setOnClickListeners()
    }

    private fun setOnClickListeners() {

        binding.apply {

            buttonBack.setOnClickListener{
                onBackPressed()
            }

            tvLogin.setOnClickListener {
                startActivity(Intent(this@SignUpActivity, LoginActivity::class.java))
            }

            buttonRegister.setOnClickListener {
                registerUser()
            }

        }
    }

    private fun registerUser() {

        binding.apply {

            val loadingDialog = LoadingDialog(this@SignUpActivity)

            if(etEmail.text.toString().isEmpty()){
                ErrorBottomSheet.loadSheet(this@SignUpActivity, "Please enter email.")
                return
            }

            if(!isValidEmail(etEmail.text.toString()) ){
                ErrorBottomSheet.loadSheet(this@SignUpActivity, "Invalid email.")
                return
            }

            if(etMobileNumber.text.toString().isEmpty()){
                ErrorBottomSheet.loadSheet(this@SignUpActivity, "Please enter mobile number.")
                return
            }

            if(etMobileNumber.text.length < 10){
                ErrorBottomSheet.loadSheet(this@SignUpActivity, "Invalid mobile number.")
                return
            }

            if(etCNIC.text.toString().isEmpty()){
                ErrorBottomSheet.loadSheet(this@SignUpActivity, "Please enter CNIC number.")
                return
            }

            if(etCNIC.text.length < 13){
                ErrorBottomSheet.loadSheet(this@SignUpActivity, "Invalid CNIC number.")
                return
            }


            if(etPassword.text.toString().isEmpty()){
                ErrorBottomSheet.loadSheet(this@SignUpActivity, "Please enter password.")
                return
            }

            if(etPassword.text.toString().length < 8){
                ErrorBottomSheet.loadSheet(this@SignUpActivity, "Password should be at least 8 characters long.")
                return
            }

            if(etRepeatPassword.text.toString().isEmpty()){
                ErrorBottomSheet.loadSheet(this@SignUpActivity, "Please enter repeat password.")
                return
            }

            if(etPassword.text.toString() != etRepeatPassword.text.toString()){
                ErrorBottomSheet.loadSheet(this@SignUpActivity, "Password does not match.")
                return
            }

            val userSignUpRequestModel = UserSignUpRequestModel(
                "+92${etMobileNumber.text}",
                etCNIC.text.toString(),
                etEmail.text.toString(),
                etPassword.text.toString()
            )

            loadingDialog.showDialog()

            RetrofitClient.getClient(this@SignUpActivity, false).userSignUp(userSignUpRequestModel)
                .enqueue(object : retrofit2.Callback<SignUpResponse>{
                    override fun onResponse(call: Call<SignUpResponse>, response: Response<SignUpResponse>) {

                        loadingDialog.dismissDialog()

                        if(response.isSuccessful && response.body()?.successful ==true){

                            Toast.makeText(this@SignUpActivity, "Account registered successfully.", Toast.LENGTH_LONG).show()

                            val intent = Intent(this@SignUpActivity, OTPVerificationActivity::class.java)
                            intent.putExtra(Constants.isFromSignUpActivity, true)
                            intent.putExtra(Constants.phoneOTPID,response.body()?.phone_otp_id)
                            startActivity(intent)
                        }else{
                            ErrorBottomSheet.loadSheet(this@SignUpActivity, response.body()?.message.toString())
                        }
                    }

                    override fun onFailure(call: Call<SignUpResponse>, t: Throwable) {
                        ErrorBottomSheet.loadSheet(this@SignUpActivity, "Server is not responding.")
                        loadingDialog.dismissDialog()
                    }

                })

        }
    }

    private fun isValidEmail(email: String): Boolean {
        return (!TextUtils.isEmpty(email)) && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}