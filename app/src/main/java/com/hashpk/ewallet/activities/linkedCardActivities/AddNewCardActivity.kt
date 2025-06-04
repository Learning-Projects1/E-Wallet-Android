package com.hashpk.ewallet.activities.linkedCardActivities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.hashpk.ewallet.activities.authenticationActivities.LoginActivity
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityAddNewCardBinding
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.LoadingDialog
import com.hashpk.ewallet.models.apiResponseModels.CommonStatusCodeMessageResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddNewCardActivity : AppCompatActivity() {

    private lateinit var binding : ActivityAddNewCardBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddNewCardBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setOnClickListeners()
    }

    private fun setOnClickListeners() {
        binding.apply{
            buttonBack.setOnClickListener {
                onBackPressed()
            }

            buttonAddCard.setOnClickListener {
                linkCard()
            }
        }
    }

    private fun linkCard() {
        binding.apply{
            val loadingDialog = LoadingDialog(this@AddNewCardActivity)

            if(etNameOnCard.text.isEmpty() || etCardNumber.text.isEmpty()){
                ErrorBottomSheet.loadSheet(this@AddNewCardActivity, "Please fill all the fields.")
                return
            }

            if(etCardNumber.text.length < 16){
                ErrorBottomSheet.loadSheet(this@AddNewCardActivity, "Card number should be 16 digits.")
                return
            }


            loadingDialog.showDialog()

            RetrofitClient.getClient(this@AddNewCardActivity).linkDebitCart(etCardNumber.text.toString())
                .enqueue(object : Callback<CommonStatusCodeMessageResponse>{
                    override fun onResponse(
                        call: Call<CommonStatusCodeMessageResponse>,
                        response: Response<CommonStatusCodeMessageResponse>
                    ) {
                        loadingDialog.dismissDialog()

                        if(response.isSuccessful && response.body()?.code == "200"){
                            Toast.makeText(this@AddNewCardActivity, "Card linked successfully.", Toast.LENGTH_LONG).show()

                            /**Saving card info*/
                            AppPreferences.changeCardLinkingStatus(this@AddNewCardActivity, true)
                            AppPreferences.setCardNumber(this@AddNewCardActivity, etCardNumber.text.toString())

                            onBackPressed()

                        }else if(response.isSuccessful && response.body()?.code == "401"){
                            Toast.makeText(this@AddNewCardActivity, "Session expired.", Toast.LENGTH_LONG).show()
                            AppPreferences.clearLoginInfo(this@AddNewCardActivity)
                            startActivity(Intent(this@AddNewCardActivity, LoginActivity::class.java))
                            finishAffinity()
                        }else{
                            ErrorBottomSheet.loadSheet(this@AddNewCardActivity, "${response.body()?.message}")
                        }
                    }

                    override fun onFailure(
                        call: Call<CommonStatusCodeMessageResponse>,
                        t: Throwable
                    ) {
                        ErrorBottomSheet.loadSheet(this@AddNewCardActivity, "Server is not responding.")
                        loadingDialog.dismissDialog()
                    }

                })
        }
    }
}