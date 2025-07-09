package com.hashpk.ewallet.activities.authenticationActivities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.activities.forgetPasswordActivities.ForgetPasswordMainActivity
import com.hashpk.ewallet.activities.profileActivities.AddProfileActivity
import com.hashpk.ewallet.activities.registrationActivities.SetWalletPinActivity
import com.hashpk.ewallet.activities.registrationActivities.SignUpActivity
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityLoginBinding
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.LoadingDialog
import com.hashpk.ewallet.models.apiRequestModels.LoginRequestModel
import com.hashpk.ewallet.models.apiResponseModels.LoginResponseModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var binding : ActivityLoginBinding

    private var fcmToken:String?=null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setDataToViews()

        setOnClickListeners()

        getFCMToken()

    }

    companion object{
        var userPhoneNumber : String ?= null
    }

    private fun setDataToViews() {
        binding.apply {
            buttonVerifyPhoneNumber.visibility = View.GONE
        }
    }

    private fun setOnClickListeners() {

        binding.apply {

            tvForgetPassword.setOnClickListener {
                startActivity(Intent(this@LoginActivity, ForgetPasswordMainActivity::class.java))
            }

            buttonBack.setOnClickListener{
                onBackPressed()
            }

            buttonLogin.setOnClickListener {
                userLogin()
            }

            tvRegister.setOnClickListener {
                startActivity(Intent(this@LoginActivity, SignUpActivity::class.java))
            }

            buttonVerifyPhoneNumber.setOnClickListener {
                verifyOTP()
            }

        }
    }


    private fun userLogin() {
        binding.apply{
            val loadingDialog = LoadingDialog(this@LoginActivity)

            if (etMobileNumber.text.isNullOrEmpty()){
                ErrorBottomSheet.loadSheet(this@LoginActivity, "Please enter phone number.")
                return
            }

            if(etMobileNumber.text.length < 10){
                ErrorBottomSheet.loadSheet(this@LoginActivity, "Invalid phone number.")
                return
            }

            if(etPassword.text.isNullOrEmpty()){
                ErrorBottomSheet.loadSheet(this@LoginActivity, "Please enter your password.")
                return
            }

            if(etPassword.text.length < 8){
                ErrorBottomSheet.loadSheet(this@LoginActivity, "Incorrect password. Please try again.")
                return
            }

            val loginRequestModel = LoginRequestModel(
                "+92${etMobileNumber.text}",
                            etPassword.text.toString(),
                            fcmToken ?: "")

            loadingDialog.showDialog()

            RetrofitClient.getClient(this@LoginActivity).loginUser(loginRequestModel)
                .enqueue(object : Callback<LoginResponseModel>{
                    override fun onResponse(call: Call<LoginResponseModel>, response: Response<LoginResponseModel>) {
                        loadingDialog.dismissDialog()

                        if(
                            response.isSuccessful &&
                            response.body()?.wrongPhonePassword == false &&
                            response.body()?.emailVerified == true &&
                            response.body()?.phoneVerified == true
                        ){

                            /**Saving data in preferences*/
                            AppPreferences.saveLoginData(this@LoginActivity, response.body()?.data)

                            /**Saving auth token in preferences*/
                            AppPreferences.setAuthToken(this@LoginActivity, "${response.headers().get("Auth_token")}")

                            if(/*response.body()?.data?.checks?.profileSetup ==*/ false){
                                startActivity(Intent(this@LoginActivity, AddProfileActivity::class.java))
                                finishAffinity()
                            }else if(/*response.body()?.data?.checks?.walletPinSetup ==*/ false){
                                startActivity(Intent(this@LoginActivity, SetWalletPinActivity::class.java))
                                finishAffinity()
                            }else{
                                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                                finishAffinity()
                            }
                        }else if(
                                response.isSuccessful &&
                                response.body()?.wrongPhonePassword == true
                        ){

                            ErrorBottomSheet.loadSheet(this@LoginActivity, "Wrong phone number or password!")

                        }else if(
                            response.isSuccessful &&
                            response.body()?.emailVerified == false &&
                            response.body()?.phoneVerified == false
                        ){
                            ErrorBottomSheet.loadSheet(this@LoginActivity, "Please verify your phone number and email")
                            binding.buttonVerifyPhoneNumber.visibility = View.VISIBLE

                        }
                        else if(
                            response.isSuccessful &&
                            response.body()?.phoneVerified == false
                        ){
                            ErrorBottomSheet.loadSheet(this@LoginActivity, "Please verify your phone number and try again.")
                            binding.buttonVerifyPhoneNumber.visibility = View.VISIBLE

                        }else if(
                            response.isSuccessful &&
                            response.body()?.emailVerified == false
                        ){
                            ErrorBottomSheet.loadSheet(this@LoginActivity, "Please verify your email and try again.")

                        }


                    }

                    override fun onFailure(call: Call<LoginResponseModel>, t: Throwable) {
                        ErrorBottomSheet.loadSheet(this@LoginActivity, "Server is not responding.")
                        loadingDialog.dismissDialog()
                    }

                })
        }
    }

    private fun verifyOTP() {

        if(binding.etMobileNumber.length() >= 10){
            userPhoneNumber = "${binding.etMobileNumber.text}"
        }
        startActivity(Intent(this@LoginActivity, GetOTPFromLoginActivity::class.java))
    }

    private fun getFCMToken(){
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->

            if (!task.isSuccessful) {
                return@OnCompleteListener
            }

            // Get new FCM registration token
            fcmToken = task.result
            Log.d("token1", fcmToken.toString())
        })
    }
}