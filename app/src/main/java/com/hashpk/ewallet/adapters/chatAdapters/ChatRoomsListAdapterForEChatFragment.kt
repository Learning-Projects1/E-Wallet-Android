package com.hashpk.ewallet.adapters.chatAdapters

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
import com.hashpk.ewallet.activities.chatActivities.OneToOneChatActivity
import com.hashpk.ewallet.fragments.bottomNavigationFragments.EChatFragment
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.helpers.Constants
import com.hashpk.ewallet.helpers.DateTimeParse
import com.hashpk.ewallet.models.socket.ChatRoomsMainModel
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class ChatRoomsListAdapterForEChatFragment(
    private val context: MainActivity,
    var chatRooms: ArrayList<ChatRoomsMainModel>
) : RecyclerView.Adapter<ChatRoomsListAdapterForEChatFragment.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
       val view = LayoutInflater.from(parent.context).inflate(R.layout.chat_profile_item_view_for_e_chat_fragment,parent,false)
        return ViewHolder(view)
    }

    @SuppressLint("SetTextI18n", "SimpleDateFormat")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val model = chatRooms[position]

        holder.apply {
            try {
                Glide.with(context)
                    .load(model.user?.profile?.profileImage)
                    .placeholder(R.color.grey_300)
                    .error(R.color.grey_300)
                    .into(profileImage)
            }catch (e:Exception){}

            tvUserName.text = "${model.user?.profile?.firstName ?: ""} ${model.user?.profile?.lastName ?: ""}"
            tvMessage.text = model.chat.last().message

            setDateAndTime(model.chat.last().createdAt!!, tvTimeDate)




            itemView.setOnClickListener {

                val intent = Intent(context, OneToOneChatActivity::class.java)
                intent.putExtra(Constants.senderID, AppPreferences.getUserID(context))
                if(model.user1Id?.equals(AppPreferences.getUserID(context)) == true){
                    intent.putExtra(Constants.receiverID, model.user2Id)
                }else{
                    intent.putExtra(Constants.receiverID, model.user1Id)
                }
                intent.putExtra(Constants.roomID, model.roomId)
                intent.putExtra(Constants.position, position)
                context.startActivity(intent)
            }


            if(model.roomId == EChatFragment.typingId){
                tvMessage.visibility = View.GONE
                tvRoomTyping.visibility = View.VISIBLE
            }
            else{
                tvRoomTyping.visibility = View.GONE
                tvMessage.visibility = View.VISIBLE
            }

            var count = 0

            for (msg in model.chat){
                if(msg.receiver_id == AppPreferences.getUserID(context) && (msg.seen != true)){
                    count++
                }
            }

            if(count != 0){
                tvUnreadCount.text = count.toString()
                tvUnreadCount.visibility = View.VISIBLE
            }
            else{
                tvUnreadCount.visibility = View.INVISIBLE
            }

            if(EChatFragment.onlineIds.contains(if(model.user1Id == AppPreferences.getUserID(context)){
                model.user2Id
            }else{
                model.user1Id
            })){
                onlineDot.visibility = View.VISIBLE
            }
            else{
                onlineDot.visibility = View.GONE
            }

        }
    }

    @SuppressLint("SimpleDateFormat", "SetTextI18n")
    private fun setDateAndTime(createdAt: String, tvTimeDate: TextView) {
        if(createdAt.isNotEmpty()){
            val postFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
            val newDateStr: String = postFormatter.format(Date())
            var dateTime = ""
            if(DateTimeParse.getYear(createdAt) != DateTimeParse.getYear(newDateStr)){
                dateTime += "${DateTimeParse.getMonth(createdAt)} ${DateTimeParse.getYear(createdAt)}\n"
            }
            else if(DateTimeParse.getDayMonth(createdAt) != DateTimeParse.getDayMonth(newDateStr)){
                dateTime += "${DateTimeParse.getDayMonth(createdAt)}\n"
            }
            dateTime += DateTimeParse.getHourMinutes(createdAt)
            tvTimeDate.text = dateTime
            tvTimeDate.visibility = View.VISIBLE
        }else{
            tvTimeDate.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int {
        return chatRooms.size
    }

    inner class ViewHolder(itemView: View) :RecyclerView.ViewHolder(itemView){
        val profileImage : ImageView = itemView.findViewById(R.id.profileImage)
        val onlineDot : ImageView = itemView.findViewById(R.id.onlineDot)
        val tvUserName : TextView = itemView.findViewById(R.id.tvUserName)
        val tvMessage : TextView = itemView.findViewById(R.id.tvMessage)
        val tvRoomTyping : TextView = itemView.findViewById(R.id.tvRoomTyping)
        val tvUnreadCount : TextView = itemView.findViewById(R.id.tvUnreadCount)
        val tvTimeDate : TextView = itemView.findViewById(R.id.tvTimeDate)
    }

}