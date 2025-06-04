package com.hashpk.ewallet.helpers

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.hashpk.ewallet.R
import com.hashpk.ewallet.activities.authenticationActivities.LoginActivity
import com.hashpk.ewallet.activities.forgetWalletPinActivities.SendForgetWalletPinActivity
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.VerifyWalletPinBottomSheetLayoutBinding
import com.hashpk.ewallet.models.apiResponseModels.CommonStatusCodeMessageResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object VerifyWalletPinBottomSheet {

    @SuppressLint("InflateParams")
    fun loadSheet(context: Context, function: () -> Unit){
        val context1 = context as Activity
        if(!context1.isFinishing || !context1.isDestroyed) {
            val bottomSheetDialog = BottomSheetDialog(context, R.style.BottomSheetDialogTheme)
            bottomSheetDialog.setCancelable(true)
            val binding = VerifyWalletPinBottomSheetLayoutBinding.inflate(bottomSheetDialog.layoutInflater)
            bottomSheetDialog.setContentView(binding.root)


            binding.buttonVerify.setOnClickListener{

                val loadingDialog = LoadingDialog(context)

                if(binding.pinView.text?.length!! != 4){
                    ErrorBottomSheet.loadSheet(context, "Please enter valid wallet pin.")
                    return@setOnClickListener
                }

                loadingDialog.showDialog()

                RetrofitClient.getClient(context).verifyWalletPin(binding.pinView.text.toString())
                    .enqueue(object : Callback<CommonStatusCodeMessageResponse>{
                        override fun onResponse(
                            call: Call<CommonStatusCodeMessageResponse>,
                            response: Response<CommonStatusCodeMessageResponse>
                        ) {
                            loadingDialog.dismissDialog()
                            if(response.isSuccessful && response.body()?.code == "200"){
                                /**Saving auth token in preferences*/
                                AppPreferences.setWalletToken(context, "${response.headers().get("Wallet_token")}")
                                function()
                                bottomSheetDialog.dismiss()
                            }else if(response.isSuccessful && response.body()?.code == "401"){
                                ExpireTheSession.make(context)

                            }else if(response.isSuccessful && response.body()?.code == "400"){
                                ErrorBottomSheet.loadSheet(context, "Invalid wallet pin.")
                            }
                            else{
                                ErrorBottomSheet.loadSheet(context, "Something went wrong.")
                            }
                        }

                        override fun onFailure(
                            call: Call<CommonStatusCodeMessageResponse>,
                            t: Throwable
                        ) {
                            ErrorBottomSheet.loadSheet(context, "Server is not responding.")
                            loadingDialog.dismissDialog()
                        }

                    })

            }

            binding.tvForgetPinCode.setOnClickListener {
                context.startActivity(Intent(context, SendForgetWalletPinActivity::class.java))
            }


            bottomSheetDialog.show()
        }
    }
}