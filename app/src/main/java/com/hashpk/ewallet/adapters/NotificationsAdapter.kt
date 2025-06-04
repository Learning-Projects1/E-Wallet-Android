package com.hashpk.ewallet.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hashpk.ewallet.activities.NotificationsActivity
import com.hashpk.ewallet.databinding.NotificationsItemViewLayoutBinding
import com.hashpk.ewallet.helpers.DateTimeParse
import com.hashpk.ewallet.models.apiResponseModels.GetNotificationsDataModel

class NotificationsAdapter(
    private val context: NotificationsActivity,
    private val notificationsList: ArrayList<GetNotificationsDataModel>
) : RecyclerView.Adapter<NotificationsAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = NotificationsItemViewLayoutBinding.inflate(
            LayoutInflater.from(parent.context),parent,false)

        return ViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val model = notificationsList[position]

        holder.binding.apply {
            notificationTitle.text = model.title
            notificationBody.text = model.body
            tvDateTime.text =  "${DateTimeParse.getDayMonthYear(model.createdAt!!)} at ${DateTimeParse.getHourMinutes(model.createdAt!!)}"
        }

    }

    override fun getItemCount(): Int {
        return  notificationsList.size
    }

    class ViewHolder(val binding: NotificationsItemViewLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)
}