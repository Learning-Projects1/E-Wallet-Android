package com.hashpk.ewallet.activities.registrationActivities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.activities.authenticationActivities.LoginActivity
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivitySetWalletPinBinding
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.LoadingDialog
import com.hashpk.ewallet.models.apiResponseModels.CommonStatusCodeMessageResponse
import retrofit2.Call
import retrofit2.Response

class SetWalletPinActivity : AppCompatActivity() {

    private lateinit var binding : ActivitySetWalletPinBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySetWalletPinBinding.inflate(layoutInflater)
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

            val loadingDialog = LoadingDialog(this@SetWalletPinActivity)

            if(pinView.text?.length!! < 4){
                ErrorBottomSheet.loadSheet(this@SetWalletPinActivity, "Please enter 4 digit pin.")
                return
            }

            loadingDialog.showDialog()

            RetrofitClient.getClient(this@SetWalletPinActivity).setWalletPin(
                pinView.text.toString()
            ).enqueue(object : retrofit2.Callback<CommonStatusCodeMessageResponse>{
                override fun onResponse(
                    call: Call<CommonStatusCodeMessageResponse>,
                    response: Response<CommonStatusCodeMessageResponse>
                ) {
                    loadingDialog.dismissDialog()

                    if(response.isSuccessful && response.body()?.code == "200"){
                        Toast.makeText(this@SetWalletPinActivity, "Wallet pin setup successfully.", Toast.LENGTH_SHORT).show()
                        AppPreferences.walletPinSetUpCompleted(this@SetWalletPinActivity)

                        startActivity(Intent(this@SetWalletPinActivity, MainActivity::class.java))
                        finishAffinity()
                    }else if(response.isSuccessful && response.body()?.code == "401" ){
                        Toast.makeText(this@SetWalletPinActivity, "Session expired.", Toast.LENGTH_SHORT).show()

                        AppPreferences.clearLoginInfo(this@SetWalletPinActivity)
                        startActivity(Intent(this@SetWalletPinActivity, LoginActivity::class.java))
                        finishAffinity()
                    }else{
                        ErrorBottomSheet.loadSheet(this@SetWalletPinActivity, "Something went wrong.")
                    }
                }

                override fun onFailure(call: Call<CommonStatusCodeMessageResponse>, t: Throwable) {
                    ErrorBottomSheet.loadSheet(this@SetWalletPinActivity, "Server is not responding.")
                    loadingDialog.dismissDialog()
                }

            })
        }
    }
}