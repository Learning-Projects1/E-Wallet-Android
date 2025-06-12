package com.hashpk.ewallet.fragments.bottomNavigationFragments

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.activities.NotificationsActivity
import com.hashpk.ewallet.activities.addCashToWalletActivities.GetDepositAmountActivity
import com.hashpk.ewallet.activities.linkedCardActivities.AddNewCardActivity
import com.hashpk.ewallet.activities.walletTransferActivities.GettingReceiverAccountNumberActivity
import com.hashpk.ewallet.adapters.walletFragmentAdapters.FavoritesAdapterForWalletFragment
import com.hashpk.ewallet.adapters.walletFragmentAdapters.RecentTransactionsAdapterForWalletFragment
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.FragmentWalletBinding
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.ExpireTheSession
import com.hashpk.ewallet.helpers.VerifyWalletPinBottomSheet
import com.hashpk.ewallet.models.apiResponseModels.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class WalletFragment : Fragment() {

    private lateinit var binding : FragmentWalletBinding

    private lateinit var context : MainActivity



    override fun onAttach(context: Context) {
        super.onAttach(context)
        this.context = context as MainActivity
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
         binding = FragmentWalletBinding.inflate(layoutInflater,container,false)


        setDataToViews()

        getHomeTransactionsAndFavorites()

        setOnClickListeners()

        return binding.root
    }


    override fun onResume() {
        super.onResume()
        setDataToViews()
    }


    @SuppressLint("SetTextI18n")
    private fun setDataToViews(){
        binding.apply{
            /**Set User Name and card info*/
            tvUserName.text = "${AppPreferences.getUserFirstName(context)} ${AppPreferences.getUserLastName(context)}"
            tvPhoneNumber.text = AppPreferences.getUserPhoneNumber(context)
            tvWalletBalance.text = AppPreferences.getWalletBalance(context) ?: "0"

            if(AppPreferences.isCardLinked(context)){
                val cardNumber = AppPreferences.getCardNumber(context)

                if(!cardNumber.isNullOrEmpty() && cardNumber.length >= 4){
                    tvCardLastFourDigits.text = cardNumber.substring(cardNumber.length - 4)
                }else{
                    tvCardLastFourDigits.text = "XXXX"
                }



                cardNumberLayout.visibility = View.VISIBLE
                buttonAddCash.visibility = View.VISIBLE
                tvLinkCard.visibility = View.GONE
            }else{
                cardNumberLayout.visibility = View.GONE
                buttonAddCash.visibility = View.GONE
                tvLinkCard.visibility = View.VISIBLE
            }
        }
    }

    private fun getHomeTransactionsAndFavorites(){

        binding.apply{
            mainDataLayout.visibility = View.GONE
            tvTryAgain.visibility = View.GONE
            shimmerLayout.visibility = View.VISIBLE

            RetrofitClient.getClient(context).getHomeTransactionsAndFavoritesData()
                .enqueue(object : Callback<GetHomeTransactionsAndFavoritesResponse> {
                    override fun onResponse(
                        call: Call<GetHomeTransactionsAndFavoritesResponse>,
                        response: Response<GetHomeTransactionsAndFavoritesResponse>
                    ) {
                        shimmerLayout.visibility = View.GONE
                        if (response.isSuccessful && response.body()?.code == 200) {

                            setTransactionsAndFavoritesData(response.body()?.data!!)
                            mainDataLayout.visibility = View.VISIBLE
                        }else if(response.isSuccessful && response.body()?.code == 401){
                            ExpireTheSession.make(context)
                        } else {
                            ErrorBottomSheet.loadSheet(context, "Something went wrong!")
                            tvTryAgain.visibility = View.VISIBLE
                        }
                    }

                    override fun onFailure(
                        call: Call<GetHomeTransactionsAndFavoritesResponse>,
                        t: Throwable
                    ) {
                        shimmerLayout.visibility = View.GONE
                        tvTryAgain.visibility = View.VISIBLE
                        ErrorBottomSheet.loadSheet(context, "Server is not responding!")
                    }

                })
        }
    }

    private fun setTransactionsAndFavoritesData(data: GetHomeTransactionsAndFavoritesDataModel) {
        binding.apply{

            if(!data.currentBalance.isNullOrEmpty()){
                tvWalletBalance.text = data.currentBalance
            }

            if (data.favourties.isNotEmpty()) {
                favoritesRecView(data.favourties)
                favoritesLayout.visibility = View.VISIBLE
            } else {
                favoritesLayout.visibility = View.GONE
            }

            if (data.transactions.isNotEmpty()) {
                recentTransactionsRecView(data.transactions)
                recentTransactionsLayout.visibility = View.VISIBLE
            } else {
                recentTransactionsLayout.visibility = View.GONE
            }
        }
    }

    private fun recentTransactionsRecView(transactions: ArrayList<GetHomeTransactionsModel>) {
        binding.apply{
            val reverseTransactions : ArrayList<GetHomeTransactionsModel> = transactions
            reverseTransactions.reverse()
            recentTransactionsRecyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, true)
            recentTransactionsRecyclerView.adapter = RecentTransactionsAdapterForWalletFragment(context,reverseTransactions)
        }
    }

    private fun favoritesRecView(favorites: ArrayList<GetHomeFavoritesModel>) {
        binding.apply{
            favoritesRecyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            favoritesRecyclerView.adapter = FavoritesAdapterForWalletFragment(context, favorites)
        }
    }

    private fun setOnClickListeners() {
        binding.apply {

            viewAllTransactionButtonInWalletFragment.setOnClickListener {
                context.loadTransactionsFragment()
            }

            buttonAddCash.setOnClickListener {
                VerifyWalletPinBottomSheet.loadSheet(context) {
                    startActivity(Intent(context, GetDepositAmountActivity::class.java))
                }
            }

            walletTransferCard.setOnClickListener {
                startActivity(Intent(context, GettingReceiverAccountNumberActivity::class.java))
            }

            jazzCashCard.setOnClickListener { ErrorBottomSheet.loadSheet(context, "Coming Soon...") }

            bankTransferCard.setOnClickListener { ErrorBottomSheet.loadSheet(context, "Coming Soon...") }

            mobileTopUpCard.setOnClickListener { ErrorBottomSheet.loadSheet(context, "Coming Soon...") }

            billPaymentCard.setOnClickListener { ErrorBottomSheet.loadSheet(context, "Coming Soon...") }

            mobileBroadBandCard.setOnClickListener { ErrorBottomSheet.loadSheet(context, "Coming Soon...") }

            buttonMenu.setOnClickListener {
                context.loadDrawer()
            }

            buttonRefreshCurrentBalance.setOnClickListener {
                getCurrentBalance()
            }

            tvLinkCard.setOnClickListener {
                startActivity(Intent(context, AddNewCardActivity::class.java))
            }

            tvTryAgain.setOnClickListener {
                getHomeTransactionsAndFavorites()
            }

            buttonNotifications.setOnClickListener {
                startActivity(Intent(context, NotificationsActivity::class.java))
            }

        }
    }

    private fun getCurrentBalance() {
        binding.apply {
            refreshBalanceProgressbar.visibility = View.VISIBLE
            tvWalletBalance.visibility = View.GONE

            RetrofitClient.getClient(context).getCurrentBalance()
                .enqueue(object : Callback<GetCurrentBalanceResponse>{
                    override fun onResponse(
                        call: Call<GetCurrentBalanceResponse>,
                        response: Response<GetCurrentBalanceResponse>
                    ) {
                        refreshBalanceProgressbar.visibility = View.GONE
                        tvWalletBalance.visibility = View.VISIBLE

                        if(response.isSuccessful && response.body()?.code == 200){

                            if(!response.body()?.currentBalance.isNullOrEmpty()){
                                tvWalletBalance.text = response.body()?.currentBalance
                                AppPreferences.setWalletBalance(context,response.body()?.currentBalance!!)
                            }
                        }else if(response.isSuccessful && response.body()?.code == 401){
                            ExpireTheSession.make(context)
                        }
                    }

                    override fun onFailure(call: Call<GetCurrentBalanceResponse>, t: Throwable) {
                        refreshBalanceProgressbar.visibility = View.GONE
                        tvWalletBalance.visibility = View.VISIBLE
                    }

                })
        }
    }

}