package com.hashpk.ewallet.activities.linkedCardActivities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.google.android.material.snackbar.Snackbar
import com.hashpk.ewallet.activities.authenticationActivities.LoginActivity
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityLinkedCardMainBinding
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.LoadingDialog
import com.hashpk.ewallet.models.apiResponseModels.CommonStatusCodeMessageResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LinkedCardMainActivity : AppCompatActivity() {

    private lateinit var binding : ActivityLinkedCardMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLinkedCardMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setDataToViews()

        setOnClickListeners()
    }

    override fun onResume() {
        super.onResume()
        setDataToViews()
    }

    private fun setDataToViews() {
        binding.apply{
            if (AppPreferences.isCardLinked(this@LinkedCardMainActivity)) {

                val cardNumber = AppPreferences.getCardNumber(this@LinkedCardMainActivity)

                if(!cardNumber.isNullOrEmpty() && cardNumber.length >= 4){
                    tvCardLastFourDigits.text = cardNumber.substring(cardNumber.length - 4)
                }else{
                    tvCardLastFourDigits.text = "XXXX"
                }


                linkedCardLayout.visibility = View.VISIBLE
                addNewCardLayout.visibility = View.GONE
            }else{
                linkedCardLayout.visibility = View.GONE
                addNewCardLayout.visibility = View.VISIBLE
            }
        }
    }

    private fun setOnClickListeners() {
        binding.apply {
            buttonAddNewCard.setOnClickListener {
                startActivity(Intent(this@LinkedCardMainActivity, AddNewCardActivity::class.java))
            }

            buttonBack.setOnClickListener {
                onBackPressed()
            }

            tvRemoveCard.setOnClickListener {
                unlinkCard()
            }
        }
    }

    private fun unlinkCard() {
        val loadingDialog = LoadingDialog(this@LinkedCardMainActivity)

        loadingDialog.showDialog()

        RetrofitClient.getClient(this@LinkedCardMainActivity).unlinkCard()
            .enqueue(object : Callback<CommonStatusCodeMessageResponse>{
                override fun onResponse(
                    call: Call<CommonStatusCodeMessageResponse>,
                    response: Response<CommonStatusCodeMessageResponse>
                ) {
                    loadingDialog.dismissDialog()
                    if(response.isSuccessful && response.body()?.code == "200"){
                        Snackbar.make(binding.root, "Card removed successfully from your wallet.", Snackbar.LENGTH_SHORT).show()
                        AppPreferences.changeCardLinkingStatus(this@LinkedCardMainActivity, false)

                        setDataToViews()
                    }else if(response.isSuccessful && response.body()?.code == "401"){
                        Toast.makeText(this@LinkedCardMainActivity, "Session expired", Toast.LENGTH_LONG).show()
                        AppPreferences.clearLoginInfo(this@LinkedCardMainActivity)
                        startActivity(Intent(this@LinkedCardMainActivity, LoginActivity::class.java))
                        finishAffinity()
                    }else{
                        ErrorBottomSheet.loadSheet(this@LinkedCardMainActivity, response.body()?.message.toString())
                    }
                }

                override fun onFailure(call: Call<CommonStatusCodeMessageResponse>, t: Throwable) {
                    ErrorBottomSheet.loadSheet(this@LinkedCardMainActivity, "Server is not responding.")
                    loadingDialog.dismissDialog()

                }

            })
    }
}