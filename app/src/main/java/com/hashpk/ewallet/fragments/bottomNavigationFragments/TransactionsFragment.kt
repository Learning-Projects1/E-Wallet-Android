package com.hashpk.ewallet.fragments.bottomNavigationFragments

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.adapters.transactionsFragmentAdapters.TransactionsAdapterForTransactionsFragment
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.FragmentTransactionsBinding
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.ExpireTheSession
import com.hashpk.ewallet.models.apiResponseModels.TransactionHistoryDataModel
import com.hashpk.ewallet.models.apiResponseModels.TransactionHistoryResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TransactionsFragment : Fragment() {

    private lateinit var binding : FragmentTransactionsBinding
    private lateinit var context : MainActivity

    private val transactionsList : ArrayList<TransactionHistoryDataModel> = arrayListOf()

    override fun onAttach(context: Context) {
        super.onAttach(context)
        this.context = context as MainActivity
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentTransactionsBinding.inflate(layoutInflater)


        getTransactionsRecord()

        setOnClickListeners()

        searchTransaction()

        return binding.root
    }

    private fun getTransactionsRecord(){
        binding.apply {

            shimmerLayout.visibility =View.VISIBLE
            dataLayout.visibility = View.GONE
            tvTryAgain.visibility = View.GONE

            RetrofitClient.getClient(context).getTransactionHistory()
                .enqueue(object : Callback<TransactionHistoryResponse>{
                    override fun onResponse(
                        call: Call<TransactionHistoryResponse>,
                        response: Response<TransactionHistoryResponse>
                    ) {
                        shimmerLayout.visibility = View.GONE

                        if(response.isSuccessful && response.body()?.code == 200){

                            if(response.body()?.data.isNullOrEmpty()){
                                ErrorBottomSheet.loadSheet(context, "No record found!")
                            }else{
                                transactionsList.clear()
                                transactionsList.addAll(response.body()?.data!!)
                                setDataToRecyclerview(transactionsList)
                            }
                            dataLayout.visibility = View.VISIBLE

                        }else if(response.isSuccessful && response.body()?.code == 401){
                            ExpireTheSession.make(context)
                        }else{
                            ErrorBottomSheet.loadSheet(context, "Something went wrong.")
                            tvTryAgain.visibility = View.VISIBLE
                        }
                    }

                    override fun onFailure(call: Call<TransactionHistoryResponse>, t: Throwable) {
                        shimmerLayout.visibility = View.GONE
                        tvTryAgain.visibility = View.VISIBLE
                        ErrorBottomSheet.loadSheet(context, "Server is not responding.")
                    }

                })


        }
    }

    private fun setDataToRecyclerview(transactionsList: ArrayList<TransactionHistoryDataModel>) {
        binding.apply{
            transactionsRecyclerView.layoutManager = LinearLayoutManager(context)
            transactionsRecyclerView.adapter = TransactionsAdapterForTransactionsFragment(context, transactionsList.reversed())
        }
    }

    private fun setOnClickListeners() {
        binding.apply {
            buttonMenu.setOnClickListener {
                context.loadDrawer()
            }

            tvTryAgain.setOnClickListener {
                getTransactionsRecord()
            }


        }
    }

    private fun searchTransaction(){
        binding.apply {
            val searchList : ArrayList<TransactionHistoryDataModel> = arrayListOf()
            etSearch.addTextChangedListener(object : TextWatcher{
                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                    for(transaction in transactionsList){
                        if(!transaction.profile?.firstName.isNullOrEmpty()){
                            val fullName = transaction.profile?.firstName + transaction.profile?.lastName
                            if (fullName.lowercase().contains(p0.toString().lowercase())) {
                                searchList.add(transaction)
                            }
                        }
                    }

                    setDataToRecyclerview(searchList)
                    searchList.clear()
                }

                override fun afterTextChanged(p0: Editable?) {
                    if(etSearch.text.isNullOrEmpty()){
                        setDataToRecyclerview(transactionsList)
                    }
                }

            })
        }
    }

}