package com.hashpk.ewallet.activities.addCashToWalletActivities

import android.annotation.SuppressLint
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityConfirmAddCashBinding
import com.hashpk.ewallet.helpers.*
import com.hashpk.ewallet.models.apiResponseModels.AddCashToWalletResponse
import com.hashpk.ewallet.models.apiResponseModels.CommonStatusCodeMessageResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ConfirmAddCashActivity : AppCompatActivity() {

    private lateinit var binding : ActivityConfirmAddCashBinding

    private var amount : String ?= null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityConfirmAddCashBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setDataToViews()

        setOnClickListeners()
    }

    @SuppressLint("SetTextI18n")
    private fun setDataToViews() {
        binding.apply{
             amount = intent.getStringExtra("amount")

            tvAmount.text = "Rs. $amount"
        }
    }

    private fun setOnClickListeners() {
        binding.apply {

            buttonBack.setOnClickListener {
                onBackPressed()
            }

            buttonConfirmDeposit.setOnClickListener {
                addCashToWallet()
            }
        }
    }

    private fun addCashToWallet() {
        if(amount != null && amount != "0"){
            val loadingDialog = LoadingDialog(this@ConfirmAddCashActivity)

            loadingDialog.showDialog()

            RetrofitClient.getClient(this@ConfirmAddCashActivity).addCashToWallet(amount.toString())
                .enqueue(object : Callback<AddCashToWalletResponse>{
                    override fun onResponse(
                        call: Call<AddCashToWalletResponse>,
                        response: Response<AddCashToWalletResponse>
                    ) {
                        loadingDialog.dismissDialog()

                        if(response.isSuccessful && response.body()?.code == 200){

                            if(!response.body()?.newBalance.isNullOrEmpty()){
                                AppPreferences.setWalletBalance(this@ConfirmAddCashActivity, response.body()?.newBalance!!)
                            }

                            val intent = Intent(this@ConfirmAddCashActivity, AddCashSuccessfulActivity::class.java)
                            intent.putExtra("depositAmount", amount)
                            startActivity(intent)

                        }else if(response.isSuccessful && response.body()?.code == 401){
                            ExpireTheSession.make(this@ConfirmAddCashActivity)

                        }else if(response.isSuccessful && response.body()?.code == 402){
                            VerifyWalletPinBottomSheet.loadSheet(this@ConfirmAddCashActivity){
                                addCashToWallet()
                            }
                        }
                        else{
                            ErrorBottomSheet.loadSheet(this@ConfirmAddCashActivity, "${response.body()?.message}")
                        }
                    }

                    override fun onFailure(
                        call: Call<AddCashToWalletResponse>,
                        t: Throwable
                    ) {
                        ErrorBottomSheet.loadSheet(this@ConfirmAddCashActivity, "Server is not responding.")
                        loadingDialog.dismissDialog()
                    }

                })
        }
    }
}