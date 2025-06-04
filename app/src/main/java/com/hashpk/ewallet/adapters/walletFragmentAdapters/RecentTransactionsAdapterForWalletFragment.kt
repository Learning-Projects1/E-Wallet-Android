package com.hashpk.ewallet.adapters.walletFragmentAdapters

import android.annotation.SuppressLint
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.hashpk.ewallet.R
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.activities.walletTransferActivities.GettingReceiverAccountNumberActivity
import com.hashpk.ewallet.activities.walletTransferActivities.WalletTransferConfirmTransactionActivity
import com.hashpk.ewallet.activities.walletTransferActivities.WalletTransferGetAmountActivity
import com.hashpk.ewallet.activities.walletTransferActivities.WalletTransferReceiptActivity
import com.hashpk.ewallet.models.apiResponseModels.GetHomeTransactionsModel

class RecentTransactionsAdapterForWalletFragment(
    private val context: MainActivity,
    private val transactions: ArrayList<GetHomeTransactionsModel>
) : RecyclerView.Adapter<RecentTransactionsAdapterForWalletFragment.ViewHolder>() {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.recent_transactions_item_view_for_wallet_fragment,parent,false)
        return ViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val model = transactions[position]

        holder.apply {

            val date = getDate(model.createdAt)
            val time = getTime(model.createdAt)

            try{
                Glide.with(context)
                    .load(model.profile?.profileImage)
                    .placeholder(R.color.grey_300)
                    .error(R.color.grey_300)
                    .into(profileImage)
            }catch (e:Exception){}

            tvTitle.text = "${model.profile?.firstName ?: ""} ${model.profile?.lastName}"
            tvTransactionType.text = if(model.transactionType == "wallet_transfer"){
                "Wallet Transfer"
            }else{
                ""
            }
            tvPrice.text = "Rs. ${model.amount}"
            tvTime.text = "$date , $time"


            /**Click listener*/
            itemView.setOnClickListener {
                WalletTransferConfirmTransactionActivity.transactionID = model.transactionId
                GettingReceiverAccountNumberActivity.receiverFullName = "${model.profile?.firstName ?: ""} ${model.profile?.lastName ?: ""}"
                GettingReceiverAccountNumberActivity.receiverAccountNumber = model.profile?.phoneNumber
                WalletTransferGetAmountActivity.transactionAmount = model.amount
                WalletTransferGetAmountActivity.transactionNote = model.note

                context.startActivity(Intent(context, WalletTransferReceiptActivity::class.java))
            }
        }
    }

    private fun getDate(createdAt: String?): String? {

        var date : String?= null
        try{
            val dateTimeArr = createdAt?.split("T")?.toTypedArray()

            date = dateTimeArr?.get(0)
        }catch (e:Exception){
        }
        return date
    }

    private fun getTime(createdAt: String?): String?{
        var time : String?= null
        try{
            val dateTimeArr = createdAt?.split("T")?.toTypedArray()

            val timeArr = dateTimeArr?.get(1)?.split(":")?.toTypedArray()

            time = "${timeArr?.get(0)}:${timeArr?.get(1)}"
        }catch (e:Exception){
        }
        return time
    }

    override fun getItemCount(): Int {
        return if(transactions.size < 10) transactions.size else 10
    }

    class ViewHolder (iteView : View) : RecyclerView.ViewHolder(iteView) {
        val tvTitle : TextView = iteView.findViewById(R.id.tvTitle)
        val tvTransactionType : TextView = iteView.findViewById(R.id.tvTransactionType)
        val tvPrice : TextView = iteView.findViewById(R.id.tvPirce)
        val tvTime : TextView = iteView.findViewById(R.id.tvTime)
        val profileImage : ImageView = iteView.findViewById(R.id.profileImage)
    }
}