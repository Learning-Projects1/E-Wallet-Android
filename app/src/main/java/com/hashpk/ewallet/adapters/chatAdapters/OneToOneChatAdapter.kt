package com.hashpk.ewallet.adapters.chatAdapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.hashpk.ewallet.R
import com.hashpk.ewallet.activities.chatActivities.OneToOneChatActivity
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.helpers.DateTimeParse
import com.hashpk.ewallet.models.socket.ChatRoomsChatModel
import com.hashpk.ewallet.socket.SocketHandler
import com.hashpk.ewallet.socket.emitModels.Seen
import org.json.JSONObject
import kotlin.collections.ArrayList

class OneToOneChatAdapter(
    private val context: OneToOneChatActivity, chats: ArrayList<ChatRoomsChatModel>,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val VIEW_TYPE_SENDER = 1
        const val VIEW_TYPE_RECEIVER = 2
    }


    var chatsList: ArrayList<ChatRoomsChatModel> = chats


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        if (viewType == VIEW_TYPE_SENDER) {
            return SendViewHolder(LayoutInflater.from(context).inflate(R.layout.send_message_thread_item_view, parent, false))
        }
        return ReceiveViewHolder(LayoutInflater.from(context).inflate(R.layout.receive_message_thread_item_view, parent, false))
    }

    @SuppressLint("SetTextI18n", "NotifyDataSetChanged")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        if(chatsList[position].sender_id == AppPreferences.getUserID(context)){
            val view = (holder as SendViewHolder)
            view.bind(position)

            if(OneToOneChatActivity.messagesToDelete.contains(chatsList[position].message_id ?: "")){
                view.itemView.setBackgroundColor(context.resources.getColor(R.color.delete_message_background, null))
            }
            else{
                view.itemView.setBackgroundColor(context.resources.getColor(R.color.white, null))
            }

            view.itemView.setOnLongClickListener {
                if(!OneToOneChatActivity.messagesToDelete.contains(chatsList[position].message_id ?: "")){
                    OneToOneChatActivity.messagesToDelete.add(chatsList[position].message_id ?: "")
                    notifyDataSetChanged()
                }
                if(!OneToOneChatActivity.deleteSelection){
                    OneToOneChatActivity.deleteSelection = true
                }
                context.showDeleteIcon()
                return@setOnLongClickListener true
            }

            view.itemView.setOnClickListener {
                if(OneToOneChatActivity.deleteSelection){
                    if(OneToOneChatActivity.messagesToDelete.contains(chatsList[position].message_id ?: "")){
                        OneToOneChatActivity.messagesToDelete.remove(chatsList[position].message_id ?: "")
                    }
                    else{
                        OneToOneChatActivity.messagesToDelete.add(chatsList[position].message_id ?: "")
                    }
                    notifyDataSetChanged()
                    context.showDeleteIcon()
                }
            }
        }else{
            val view = (holder as ReceiveViewHolder)
            view.bind(position)


            if(OneToOneChatActivity.messagesToDelete.contains(chatsList[position].message_id ?: "")){
                view.itemView.setBackgroundColor(context.resources.getColor(R.color.delete_message_background, null))
            }
            else{
                view.itemView.setBackgroundColor(context.resources.getColor(R.color.white, null))
            }

            view.itemView.setOnLongClickListener {
                if(!OneToOneChatActivity.messagesToDelete.contains(chatsList[position].message_id ?: "")){
                    OneToOneChatActivity.messagesToDelete.add(chatsList[position].message_id ?: "")
                    notifyDataSetChanged()
                }
                if(!OneToOneChatActivity.deleteSelection){
                    OneToOneChatActivity.deleteSelection = true
                }
                context.showDeleteIcon()
                return@setOnLongClickListener true
            }

            view.itemView.setOnClickListener {
                if(OneToOneChatActivity.deleteSelection){
                    if(OneToOneChatActivity.messagesToDelete.contains(chatsList[position].message_id ?: "")){
                        OneToOneChatActivity.messagesToDelete.remove(chatsList[position].message_id ?: "")
                    }
                    else{
                        OneToOneChatActivity.messagesToDelete.add(chatsList[position].message_id ?: "")
                    }
                    notifyDataSetChanged()
                    context.showDeleteIcon()
                }
            }
        }
    }



    override fun getItemCount(): Int {
        return chatsList.size
    }

    override fun getItemViewType(position: Int): Int {
        return if(chatsList[position].sender_id == AppPreferences.getUserID(context)){
            VIEW_TYPE_SENDER
        }else{
            VIEW_TYPE_RECEIVER
        }
    }

    private inner class SendViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val tvMessage: TextView = itemView.findViewById(R.id.tvSenderMessage)
        val tvTime: TextView = itemView.findViewById(R.id.tvSenderTime)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val seenTick: ImageView = itemView.findViewById(R.id.seenTick)
        val deliverTick: ImageView = itemView.findViewById(R.id.deliverTick)
        val sendTick: ImageView = itemView.findViewById(R.id.sendTick)
        val clockIcon: ImageView = itemView.findViewById(R.id.clockIcon)


        fun bind(position: Int) {
            val model = chatsList[position]

            tvMessage.text = model.message
            tvTime.text = DateTimeParse.getHourMinutes(model.createdAt!!)

            if(model.seen == true){
                clearAllTicksSigns()
                seenTick.visibility = View.VISIBLE
            }else if(model.delivered == true && model.seen == false){
                clearAllTicksSigns()
                deliverTick.visibility = View.VISIBLE
            }else if(model.send == true && model.delivered == false){
                clearAllTicksSigns()
                sendTick.visibility = View.VISIBLE
            }else if(model.send == false){
                clearAllTicksSigns()
                clockIcon.visibility = View.VISIBLE
            }


            /**Date setting*/
            setThreadDate(model.createdAt!!, tvDate,position)
        }



        private fun clearAllTicksSigns() {
            clockIcon.visibility = View.GONE
            sendTick.visibility = View.GONE
            deliverTick.visibility = View.GONE
            seenTick.visibility = View.GONE
        }
    }



    private inner class ReceiveViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val tvMessage: TextView = itemView.findViewById(R.id.tvReceiverMessage)
        val tvReceiverDate: TextView = itemView.findViewById(R.id.tvReceiverDate)
        val tvTime: TextView = itemView.findViewById(R.id.tvReceiverMessageTime)



        fun bind(position: Int) {
            val model = chatsList[position]
            tvMessage.text = model.message
            tvTime.text = DateTimeParse.getHourMinutes(model.createdAt!!)

            if(model.seen == false){
                model.seen = true
                val seenObject = JSONObject(Gson().toJson(Seen(model.message_id!!)))
                SocketHandler.mSocket.emit("seen", seenObject)
            }

            /**Date setting*/
            setThreadDate(model.createdAt!!, tvReceiverDate, position)

        }

    }

    @SuppressLint("SimpleDateFormat")
    private fun setThreadDate(createdAt: String, tvDate: TextView, position: Int) {

        if(createdAt.isNotEmpty()){

            if((position-1) > 0){
                if(DateTimeParse.getDayMonthYear(createdAt) != DateTimeParse.getDayMonthYear(chatsList[(position-1)].createdAt ?: "")){
                    tvDate.text = DateTimeParse.getDayMonthYear(createdAt)
                    tvDate.visibility = View.VISIBLE
                }
                else{
                    tvDate.visibility = View.GONE
                }
            }
            else{
                tvDate.visibility = View.GONE
            }

        }
        else{
            tvDate.visibility = View.GONE
        }
    }

}