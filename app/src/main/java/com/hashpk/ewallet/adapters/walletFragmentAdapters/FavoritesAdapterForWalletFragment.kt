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
import com.hashpk.ewallet.activities.walletTransferActivities.WalletTransferGetAmountActivity
import com.hashpk.ewallet.databinding.ActivitySetWalletProfileBinding
import com.hashpk.ewallet.databinding.FavoritesItemViewForWalletFragmentBinding
import com.hashpk.ewallet.models.apiResponseModels.GetHomeFavoritesModel

class FavoritesAdapterForWalletFragment(
    private val context: MainActivity,
    private val favorites: ArrayList<GetHomeFavoritesModel>
):RecyclerView.Adapter<FavoritesAdapterForWalletFragment.MyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
//        val binding = FavoritesItemViewForWalletFragmentBinding.inflate(LayoutInflater.from(parent.context))
//
//        return MyViewHolder(binding)
        val view = LayoutInflater.from(parent.context).inflate(R.layout.favorites_item_view_for_wallet_fragment,parent,false)
        return MyViewHolder(view)

    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val model = favorites[position]

        holder.apply{
            try {
                Glide.with(context)
                    .load(model.profileImage)
                    .placeholder(R.color.grey_300)
                    .error(R.color.grey_300)
                    .into(profileImage)
            } catch (e: Exception) {

            }

            userName.text = "${model.firstName ?: ""} ${model.lastName ?: ""}"


        }

        holder.itemView.setOnClickListener {
            context.startActivity(Intent(context, WalletTransferGetAmountActivity::class.java))

            GettingReceiverAccountNumberActivity.receiverFullName = "${model.firstName ?: ""} ${model.lastName ?: ""}"
            GettingReceiverAccountNumberActivity.receiverAccountNumber = model.phoneNumber ?: ""
            GettingReceiverAccountNumberActivity.receiverImageURL = model.profileImage
        }

    }

    override fun getItemCount(): Int {
        return if(favorites.size < 10){
            favorites.size
        }else{
            10
        }
    }
    class MyViewHolder(ItemView:View):RecyclerView.ViewHolder(ItemView) {
        val userName : TextView = itemView.findViewById(R.id.userName)
        val profileImage : ImageView = itemView.findViewById(R.id.profileImage)
    }
}