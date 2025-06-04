package com.hashpk.ewallet.activities.forgetWalletPinActivities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.activities.authenticationActivities.LoginActivity
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityResetWalletPinBinding
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.LoadingDialog
import com.hashpk.ewallet.models.apiResponseModels.CommonStatusCodeMessageResponse
import retrofit2.Call
import retrofit2.Response

class ResetWalletPinActivity : AppCompatActivity() {

    private lateinit var binding : ActivityResetWalletPinBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetWalletPinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setOnClickListeners()
    }

    private fun setOnClickListeners() {
        binding.apply{


            buttonSave.setOnClickListener {
                setWalletPin()
            }
        }
    }

    private fun setWalletPin(){
        binding.apply {

            val loadingDialog = LoadingDialog(this@ResetWalletPinActivity)

            if(pinView.text?.length!! < 4){
                ErrorBottomSheet.loadSheet(this@ResetWalletPinActivity, "Please enter 4 digit pin.")
                return
            }

            val resetToken = intent.getStringExtra("reset_wallet_pin_token")

            if(!resetToken.isNullOrEmpty()){
                loadingDialog.showDialog()

                RetrofitClient.getClient(this@ResetWalletPinActivity).resetWalletPin(
                    resetToken,
                    pinView.text.toString()
                ).enqueue(object : retrofit2.Callback<CommonStatusCodeMessageResponse> {
                    override fun onResponse(
                        call: Call<CommonStatusCodeMessageResponse>,
                        response: Response<CommonStatusCodeMessageResponse>
                    ) {
                        loadingDialog.dismissDialog()

                        if (response.isSuccessful && response.body()?.code == "200") {
                            Toast.makeText(
                                this@ResetWalletPinActivity,
                                "Wallet pin reset successfully.",
                                Toast.LENGTH_SHORT
                            ).show()

                            startActivity(Intent(this@ResetWalletPinActivity, MainActivity::class.java))
                            finishAffinity()
                        } else if (response.isSuccessful && response.body()?.code == "401") {
                            Toast.makeText(
                                this@ResetWalletPinActivity,
                                "Session expired.",
                                Toast.LENGTH_SHORT
                            ).show()

                            AppPreferences.clearLoginInfo(this@ResetWalletPinActivity)
                            startActivity(
                                Intent(
                                    this@ResetWalletPinActivity,
                                    LoginActivity::class.java
                                )
                            )
                            finishAffinity()
                        } else {
                            ErrorBottomSheet.loadSheet(
                                this@ResetWalletPinActivity,
                                "Something went wrong."
                            )
                        }
                    }

                    override fun onFailure(
                        call: Call<CommonStatusCodeMessageResponse>,
                        t: Throwable
                    ) {
                        ErrorBottomSheet.loadSheet(
                            this@ResetWalletPinActivity,
                            "Server is not responding."
                        )
                        loadingDialog.dismissDialog()
                    }

                })
            }else{
                ErrorBottomSheet.loadSheet(this@ResetWalletPinActivity, "Unable to reset your wallet pin. Something went wrong!")
            }
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this@ResetWalletPinActivity, MainActivity::class.java))
        finishAffinity()
    }
}