package com.hashpk.ewallet.adapters.walletTransferActivitiesAdapters

import android.annotation.SuppressLint
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.hashpk.ewallet.R
import com.hashpk.ewallet.activities.walletTransferActivities.GettingReceiverAccountNumberActivity
import com.hashpk.ewallet.activities.walletTransferActivities.WalletTransferGetAmountActivity
import com.hashpk.ewallet.databinding.SyncContactsItemViewForGettingReceiverAccountNumberActivityBinding
import com.hashpk.ewallet.helpers.Constants
import com.hashpk.ewallet.models.apiResponseModels.SyncContactsDataModel

class SyncedContactsAdapter(
   private val context: GettingReceiverAccountNumberActivity,
   private val  data: ArrayList<SyncContactsDataModel>
) : RecyclerView.Adapter<SyncedContactsAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = SyncContactsItemViewForGettingReceiverAccountNumberActivityBinding.inflate(
            LayoutInflater.from(parent.context),parent,false)

        return ViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val model = data[position]

        holder.binding.apply {
            tvName.text = "${model.profile?.firstName ?: ""} ${model.profile?.lastName ?: ""}"
            tvPhoneNumber.text = model.profile?.phoneNumber

            try{
                Glide.with(context).load(model.profile?.profileImage).placeholder(R.color.grey_300).error(R.color.grey_300).into(userImage)
            }catch (e:Exception){}
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(context, WalletTransferGetAmountActivity::class.java)
            intent.putExtra(Constants.receiverFullName, "${model.profile?.firstName ?: ""} ${model.profile?.lastName ?: ""}")
            intent.putExtra(Constants.receiverPhoneNumber, model.profile?.phoneNumber)
            intent.putExtra(Constants.receiverImageURL, model.profile?.profileImage)
            context.startActivity(intent)

            GettingReceiverAccountNumberActivity.receiverFullName = "${model.profile?.firstName ?: ""} ${model.profile?.lastName ?: ""}"
            GettingReceiverAccountNumberActivity.receiverAccountNumber = model.profile?.phoneNumber
            GettingReceiverAccountNumberActivity.receiverImageURL = model.profile?.profileImage
        }
    }

    override fun getItemCount(): Int {
        return  data.size
    }

    class ViewHolder(val binding: SyncContactsItemViewForGettingReceiverAccountNumberActivityBinding) :RecyclerView.ViewHolder(binding.root)
}