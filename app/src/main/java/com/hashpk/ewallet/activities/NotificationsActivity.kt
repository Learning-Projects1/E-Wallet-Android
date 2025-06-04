package com.hashpk.ewallet.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.hashpk.ewallet.adapters.NotificationsAdapter
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityNotificationsBinding
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.ExpireTheSession
import com.hashpk.ewallet.models.apiResponseModels.GetNotificationsDataModel
import com.hashpk.ewallet.models.apiResponseModels.GetNotificationsResponse
import retrofit2.Call
import retrofit2.Response

class NotificationsActivity : AppCompatActivity() {

    private lateinit var binding : ActivityNotificationsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationsBinding.inflate(layoutInflater)
        setContentView(binding.root)


        getNotifications()

        setOnClickListeners()
    }

    private fun getNotifications() {
        binding.apply {

            shimmerLayout.visibility = View.VISIBLE
            tvTryAgain.visibility = View.GONE
            notificationsRecyclerview.visibility = View.GONE

            RetrofitClient.getClient(this@NotificationsActivity).getNotifications()
                .enqueue(object : retrofit2.Callback<GetNotificationsResponse>{
                    override fun onResponse(
                        call: Call<GetNotificationsResponse>,
                        response: Response<GetNotificationsResponse>
                    ) {
                        shimmerLayout.visibility = View.GONE
                        if(response.isSuccessful && response.body()?.code == 200){

                            setDataToRecyclerview(response.body()?.data!!)
                            notificationsRecyclerview.visibility = View.VISIBLE

                        }else if(response.isSuccessful && response.body()?.code == 401){
                            ExpireTheSession.make(this@NotificationsActivity)
                        }else{
                            ErrorBottomSheet.loadSheet(this@NotificationsActivity, "Something went wrong!")
                            tvTryAgain.visibility = View.VISIBLE
                        }
                    }

                    override fun onFailure(call: Call<GetNotificationsResponse>, t: Throwable) {
                        ErrorBottomSheet.loadSheet(this@NotificationsActivity, "Server is not responding!")
                        tvTryAgain.visibility = View.VISIBLE
                        shimmerLayout.visibility = View.GONE
                    }

                })
        }
    }

    private fun setDataToRecyclerview(data: ArrayList<GetNotificationsDataModel>) {
        binding.apply {
            notificationsRecyclerview.layoutManager = LinearLayoutManager(this@NotificationsActivity)
            notificationsRecyclerview.adapter = NotificationsAdapter(this@NotificationsActivity, data)
        }
    }

    private fun setOnClickListeners() {
        binding.apply {
            buttonBack.setOnClickListener {
                onBackPressed()
            }

            tvTryAgain.setOnClickListener {
                getNotifications()
            }
        }
    }
}