package com.hashpk.ewallet.adapters.transactionsFragmentAdapters

import android.annotation.SuppressLint
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.hashpk.ewallet.R
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.activities.walletTransferActivities.GettingReceiverAccountNumberActivity
import com.hashpk.ewallet.activities.walletTransferActivities.WalletTransferConfirmTransactionActivity
import com.hashpk.ewallet.activities.walletTransferActivities.WalletTransferGetAmountActivity
import com.hashpk.ewallet.activities.walletTransferActivities.WalletTransferReceiptActivity
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.models.apiResponseModels.TransactionHistoryDataModel
import java.util.*

class TransactionsAdapterForTransactionsFragment(
    private val context: MainActivity,
    private val history: List<TransactionHistoryDataModel>
):
    RecyclerView.Adapter<TransactionsAdapterForTransactionsFragment.MyViewHolder>() {

    var mDate : String?= null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
//        val binding = TransactionsItemViewForTransactionFragmentBinding.inflate(LayoutInflater.from(parent.context))
//        return MyViewHolder(binding)
        val view = LayoutInflater.from(parent.context).inflate(R.layout.transactions_item_view_for_transaction_fragment,parent,false)
        return MyViewHolder(view)

    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val model = history[position]

        holder.apply {

        val date = getDate(model.createdAt)
        val time = getTime(model.createdAt)

            if(position == 0){
                tvDate.text = date
                mDate = date
                tvDate.visibility = View.VISIBLE
            }else{
                if(date != mDate){
                    tvDate.text = date
                    mDate = date
                    tvDate.visibility = View.VISIBLE
                }else{
                    tvDate.visibility = View.GONE
                }
            }

            try{
                Glide.with(context)
                    .load(model.profile?.profileImage)
                    .placeholder(R.color.grey_300)
                    .error(R.color.grey_300)
                    .into(image)
            }catch (e:Exception){}

            tvName.text = "${model.profile?.firstName ?: ""} ${model.profile?.lastName ?: ""}"
            tvTime.text = time
            tvAmount.text = "Rs. ${model.amount}"

            if(model.transactionType == "wallet_transfer"){
                tvTransactionType.text = "Wallet Transfer"
            }else{
                tvTransactionType.text = "Add Cash"
            }


            if(model.transactionType == "add_cash"){
                tvTransactionTag.text = "Added"
                tvTransactionTag.background = ContextCompat.getDrawable(context, R.drawable.add_cash_tag_background)
                tvTransactionTag.setTextColor(ContextCompat.getColor(context,R.color.blue))

            }else if(model.transactionType == "wallet_transfer"){
                if(AppPreferences.getUserID(context) == model.senderId) {
                    tvTransactionTag.text = "Sent"
                    tvTransactionTag.background = ContextCompat.getDrawable(context, R.drawable.money_sent_tag_background)
                    tvTransactionTag.setTextColor(ContextCompat.getColor(context,R.color.red))
                }else{
                    tvTransactionTag.text = "Received"
                    tvTransactionTag.background = ContextCompat.getDrawable(context, R.drawable.money_received_tag_background)
                    tvTransactionTag.setTextColor(ContextCompat.getColor(context,R.color.green))
                }

                Log.d("2", "UserId: ${AppPreferences.getUserID(context)}, ${model.senderId}")
            }else{
                tvTransactionTag.visibility = View.GONE
            }


            /**Click listener*/
            itemView.setOnClickListener {
                WalletTransferConfirmTransactionActivity.transactionID = model.transaction_id
                GettingReceiverAccountNumberActivity.receiverFullName = "${model.profile?.firstName ?: ""} ${model.profile?.lastName ?: ""}"
                GettingReceiverAccountNumberActivity.receiverAccountNumber = model.profile?.phoneNumber
                WalletTransferGetAmountActivity.transactionAmount = model.amount
                WalletTransferGetAmountActivity.transactionNote = model.note

                context.startActivity(Intent(context, WalletTransferReceiptActivity::class.java))
            }

        }

        /*if(position == 2 || position == 3 || position ==4 || position ==1){
            holder.date.visibility = View.GONE
        }

        if(position != 0){
            holder.date.setTextColor(ContextCompat.getColor(context!!, R.color.grey_500))
            holder.date.text = "22 Feb,2021"
        }else{
            holder.date.setTextColor(ContextCompat.getColor(context!!, R.color.dark_orange))
            holder.date.text = "Today"
        }*/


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
        return history.size
    }


    class MyViewHolder(ItemView: View): RecyclerView.ViewHolder(ItemView) {
        val image : ImageView = itemView.findViewById(R.id.image)
        val tvDate : TextView = itemView.findViewById(R.id.tvDate)
        val tvName : TextView = itemView.findViewById(R.id.tvReceiverName)
        val tvTransactionType : TextView = itemView.findViewById(R.id.tvTransactionType)
        val tvTime : TextView = itemView.findViewById(R.id.tvTime)
        val tvTransactionTag : TextView = itemView.findViewById(R.id.tvTransactionTag)
        val tvAmount : TextView = itemView.findViewById(R.id.tvAmount)
    }

}