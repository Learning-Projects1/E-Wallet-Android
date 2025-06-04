package com.hashpk.ewallet.activities.settingsActivities

import android.annotation.SuppressLint
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityAccountDetailsBinding
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.helpers.DateTimeParse
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.ExpireTheSession
import com.hashpk.ewallet.models.apiResponseModels.AccountDetailsResponseModel
import com.hashpk.ewallet.models.apiResponseModels.GetNotificationsResponse
import retrofit2.Call
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class AccountDetailsActivity : AppCompatActivity() {

    private lateinit var binding : ActivityAccountDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAccountDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setDataToViews()

        setOnClickListeners()

        getAccountDetails()

    }

    @SuppressLint("SetTextI18n")
    private fun setDataToViews() {
        binding.apply {
            tvBalance.text = "${AppPreferences.getWalletBalance(this@AccountDetailsActivity)} PKR"
            tvPhoneNumber.text = AppPreferences.getUserPhoneNumber(this@AccountDetailsActivity)
            tvEmail.text = AppPreferences.getUserEmail(this@AccountDetailsActivity)
            tvCNIC.text = AppPreferences.getUserCNIC(this@AccountDetailsActivity)
        }
    }

    private fun setOnClickListeners() {
        binding.apply { 
            buttonBack.setOnClickListener { 
             onBackPressed()
            }

            tvTryAgain.setOnClickListener {
                getAccountDetails()
            }
        }
    }


    private fun getAccountDetails(){
        binding.apply{

            shimmerLayout.visibility = View.VISIBLE
            mainDataLayout.visibility = View.GONE
            tvTryAgain.visibility = View.GONE

            RetrofitClient.getClient(this@AccountDetailsActivity).getAccountDetails()
                .enqueue(object : retrofit2.Callback<AccountDetailsResponseModel> {
                    @SuppressLint("SetTextI18n", "SimpleDateFormat")
                    override fun onResponse(
                        call: Call<AccountDetailsResponseModel>,
                        response: Response<AccountDetailsResponseModel>
                    ) {
                    shimmerLayout.visibility = View.GONE
                        if (response.isSuccessful && response.body()?.code == 200 && response.body()?.data != null) {

                            tvBalance.text =
                                "${response.body()?.data?.accountDetails?.currentBalance} PKR"


                            tvAccountLimit.text =
                                "${response.body()?.data?.accountDetails?.currentBalance ?: "0"} / ${
                                    AppPreferences.getTotalAccountLimit(this@AccountDetailsActivity) ?: "0"
                                }"
                            accountLimitProgressIndicator.max =
                                response.body()?.data?.accountDetails?.accountLimits?.totalLimit?.toInt()
                                    ?: 0
                            accountLimitProgressIndicator.progress =
                                response.body()?.data?.accountDetails?.currentBalance?.toInt()
                                    ?: 0

                            var usedTransferLimit = "0"

                            val postFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
                            val newDateStr: String = postFormatter.format(Date())

                            if (DateTimeParse.getDayMonth(
                                    response.body()?.data?.accountDetails?.transferLimits?.lastTransferTime
                                        ?: ""
                                ) == DateTimeParse.getDayMonth(newDateStr)
                            ) {
                                val limit =
                                    (response.body()?.data?.accountDetails?.transferLimits?.totalTransferLimit?.toInt()
                                        ?: 0) - (response.body()?.data?.accountDetails?.transferLimits?.availableTransferLimit?.toInt()
                                        ?: 0)
                                usedTransferLimit = limit.toString()
                            }

                            tvTransferLimit.text =
                                "$usedTransferLimit / ${response.body()?.data?.accountDetails?.transferLimits?.totalTransferLimit ?: "0"}"
                            transferProgressIndicator.max =
                                response.body()?.data?.accountDetails?.transferLimits?.totalTransferLimit?.toInt()
                                    ?: 0
                            transferProgressIndicator.progress = usedTransferLimit.toInt()

                            mainDataLayout.visibility = View.VISIBLE

                        } else if (response.isSuccessful && response.body()?.code == 401) {
                            ExpireTheSession.make(this@AccountDetailsActivity)
                        } else {
                            ErrorBottomSheet.loadSheet(
                                this@AccountDetailsActivity,
                                "Something went wrong!"
                            )
                        tvTryAgain.visibility = View.VISIBLE
                        }
                    }

                    override fun onFailure(call: Call<AccountDetailsResponseModel>, t: Throwable) {
                        ErrorBottomSheet.loadSheet(
                            this@AccountDetailsActivity,
                            "Server is not responding!"
                        )
                    tvTryAgain.visibility = View.VISIBLE
                    shimmerLayout.visibility = View.GONE
                    }

                })
        }
    }

}