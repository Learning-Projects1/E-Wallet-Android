package com.hashpk.ewallet.activities.chatActivities

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hashpk.ewallet.R
import com.hashpk.ewallet.adapters.chatAdapters.OneToOneChatAdapter
import com.hashpk.ewallet.databinding.ActivityOneToOneChatBinding
import com.hashpk.ewallet.fragments.bottomNavigationFragments.EChatFragment
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.helpers.Constants
import com.hashpk.ewallet.models.socket.ChatRoomsChatModel
import com.hashpk.ewallet.socket.SocketHandler.mSocket
import com.hashpk.ewallet.socket.emitModels.DeleteForEveryOne
import com.hashpk.ewallet.socket.emitModels.DeleteForMe
import com.hashpk.ewallet.socket.emitModels.MeTyping
import com.hashpk.ewallet.socket.emitModels.SendMessage
import com.hashpk.ewallet.socket.receiveModels.NewMessageModel
import io.socket.emitter.Emitter
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class OneToOneChatActivity : AppCompatActivity() {

    private lateinit var binding : ActivityOneToOneChatBinding

    private var chatsList : ArrayList<ChatRoomsChatModel> = arrayListOf()

    private var typingEvent  : Emitter.Listener = Emitter.Listener { args ->
        if(args[0] != null){
            runOnUiThread {
                try {

                    if(args[0] == roomID){
                        binding.apply {
                            tvTyping.visibility = View.VISIBLE
                            Handler(Looper.getMainLooper()).postDelayed({
                                tvTyping.visibility = View.GONE
                            },2000)
                        }
                    }
                }catch (e :Exception){ }
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private var newMessageEvent  : Emitter.Listener = Emitter.Listener { args ->
        if (args[0] != null) {
            runOnUiThread{
                try {
                    val gson = Gson()
                    val message = gson.fromJson(args[0].toString(), NewMessageModel::class.java)

                    if (message.senderId.equals(AppPreferences.getUserID(this@OneToOneChatActivity))) {
                        for(chat in chatsList){
                            if(message.tempId.equals(chat.tempId)){
                                chat.send = true
                                chat.message_id = message.messageId
                                binding.chatsRecyclerview.adapter?.notifyDataSetChanged()
                                break
                            }
                        }
                    }
                    else if(message.roomId == roomID) {
                        /**Received message from current opened user*/

                        /**Adding message to list*/
                        val newMessage = ChatRoomsChatModel(
                            send = message.send,
                            delivered = message.delivered,
                            seen = message.seen,
                            _id = message.Id,
                            message_id = message.messageId,
                            sender_id = message.senderId,
                            receiver_id = message.receiverId,
                            room_id = message.roomId,
                            message = message.message,
                            type = null,
                            createdAt = message.createdAt,
                            tempId = message.tempId
                        )

                        chatsList.add(newMessage)
                        loadChatsToRecView()

                    }
                    else if(message.roomId != roomID){
                        /**Other user message received*/
                        val newMessage = ChatRoomsChatModel(
                            send = message.send,
                            delivered = message.delivered,
                            seen = message.seen,
                            _id = message.Id,
                            message_id = message.messageId,
                            sender_id = message.senderId,
                            receiver_id = message.receiverId,
                            room_id = message.roomId,
                            message = message.message,
                            type = null,
                            createdAt = message.createdAt,
                            tempId = message.tempId
                        )

                        for(chatRoom in EChatFragment.chatRoomsResponse.chatRooms){
                            if(chatRoom.roomId == message.roomId){
                                chatRoom.chat.add(newMessage)
                                break
                            }
                        }
                    }

                } catch (e: Exception) {
                }
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private var messageSeenEvent  : Emitter.Listener = Emitter.Listener  { args ->
        if(args[0] != null){
            runOnUiThread {
                try {
                    val gson = Gson()
                    val message = gson.fromJson(args[0].toString(), NewMessageModel::class.java)
                    if (message.senderId.equals(AppPreferences.getUserID(this@OneToOneChatActivity))) {
                        for(chat in chatsList){
                            if(message.messageId.equals(chat.message_id)){
                                chat.seen = true
                                chat.delivered = true
                                chat.send = true
                                binding.chatsRecyclerview.adapter?.notifyDataSetChanged()
                                break
                            }
                        }
                    }
                }catch (e :Exception){ }
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private var deliveredEvent  : Emitter.Listener = Emitter.Listener { args ->
        if(args[0] != null){
            runOnUiThread {
                try {
                    val gson = Gson()
                    val message = gson.fromJson(args[0].toString(), NewMessageModel::class.java)

                    if (message.senderId.equals(AppPreferences.getUserID(this@OneToOneChatActivity))) {
                        for(chat in chatsList){
                            if(message.messageId.equals(chat.message_id)){
                                chat.delivered = true
                                chat.send = true
                                binding.chatsRecyclerview.adapter?.notifyDataSetChanged()
                                break
                            }
                        }
                    }
                }catch (e :Exception){ }
            }
        }
    }

    private var deleteEvent : Emitter.Listener = Emitter.Listener { args ->
        if(args[0] != null){
            runOnUiThread {
                try {
                    val messageIds : ArrayList<String> = Gson().fromJson(
                        args[0].toString(),
                        object : TypeToken<ArrayList<String?>?>() {}.type
                    )
                    chatsList.removeAll { messageIds.contains(it.message_id)  }
                    loadChatsToRecView()

                }catch (e :Exception){ }
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private var onlineEvent : Emitter.Listener = Emitter.Listener { args ->
        if(args[0] != null){
            runOnUiThread {
                try {
                    EChatFragment.onlineIds = Gson().fromJson(
                        args[0].toString(),
                        object : TypeToken<List<String?>?>() {}.type
                    )
                    binding.apply {
                        onlineDot.visibility = if(EChatFragment.onlineIds.contains(receiverID)){
                             View.VISIBLE
                        }
                        else{
                             View.INVISIBLE
                        }
                    }

                }catch (e :Exception){ }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOneToOneChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        listenEvents()

        getAndSetInitData()

        setOnClickListeners()

        loadChatsToRecView()

        binding.apply {
            onlineDot.visibility = if(EChatFragment.onlineIds.contains(receiverID)){
                View.VISIBLE
            }
            else{
                View.INVISIBLE
            }
        }
    }

    companion object{
        var sendID : String ?= null
        var receiverID : String ?= null
        var roomID : String ?= null
        var position : Int ?= null
        var messagesToDelete : ArrayList<String> = ArrayList()
        var deleteSelection : Boolean = false
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun listenEvents(){
        mSocket.on("new_message",newMessageEvent)
        mSocket.on("message_delivered",deliveredEvent)
        mSocket.on("message_seen",messageSeenEvent)
        mSocket.on("typing",typingEvent)
        mSocket.on("message_deleted" ,deleteEvent)
        mSocket.on("online" ,onlineEvent)
    }

    @SuppressLint("SetTextI18n")
    private fun getAndSetInitData(){

        sendID = intent.getStringExtra(Constants.senderID)
        receiverID = intent.getStringExtra(Constants.receiverID)
        roomID = intent.getStringExtra(Constants.roomID)
        position = intent.getIntExtra(Constants.position ,-1)

        chatsList = EChatFragment.chatRoomsResponse.chatRooms[position!!].chat

        /**Set data to views*/
        binding.apply {

            try{
                Glide.with(this@OneToOneChatActivity)
                    .load(EChatFragment.chatRoomsResponse.chatRooms[position ?: 0].user?.profile?.profileImage)
                    .placeholder(R.color.grey_300)
                    .error(R.color.grey_300)
                    .into(profileImage)
            }
            catch (e:Exception){

            }

            tvUserName.text = "${EChatFragment.chatRoomsResponse.chatRooms[position!!].user?.profile?.firstName ?: ""} ${EChatFragment.chatRoomsResponse.chatRooms[position!!].user?.profile?.lastName ?: ""}"
            etMessage.addTextChangedListener(object :  TextWatcher {
                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

                    val typing = MeTyping(receiverID!! , roomID!!)

                    val jsonObject = JSONObject(Gson().toJson(typing))

                   mSocket.emit("me_typing" , jsonObject)

                    if(p0?.isNotEmpty() == true){
                        buttonSendMessage.setImageDrawable(ContextCompat.getDrawable(this@OneToOneChatActivity,
                            R.drawable.ic_send_dark))
                    }else{
                        buttonSendMessage.setImageDrawable(ContextCompat.getDrawable(this@OneToOneChatActivity,
                            R.drawable.ic_send_light))
                    }
                }

                override fun afterTextChanged(p0: Editable?) {
                }

            })
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun setOnClickListeners() {
        binding.apply {
            buttonBack.setOnClickListener {
                onBackPressed()
            }
            buttonSendMessage.setOnClickListener {
                sendMessage()
            }
            deleteIcon.setOnClickListener {

                val builder = AlertDialog.Builder(this@OneToOneChatActivity)
                builder.setTitle("Delete")
                builder.setMessage("Are you sure you want to delete messages? You can't restore deleted messages.")
                builder.setIcon(R.drawable.icon_delete)
                builder.setPositiveButton("Yes") { _, _ ->
                    val messageObject = JSONObject(Gson().toJson(DeleteForMe(messagesToDelete , AppPreferences.getUserID(this@OneToOneChatActivity) ?: "")))
                    mSocket.emit("delete_for_me", messageObject)
                    messagesToDelete.clear()
                    deleteSelection = false
                    binding.chatsRecyclerview.adapter?.notifyDataSetChanged()
                    binding.deleteIcon.visibility = View.INVISIBLE
                }

                builder.setNegativeButton("No") { _, _ ->
                    messagesToDelete.clear()
                    deleteSelection = false
                    binding.chatsRecyclerview.adapter?.notifyDataSetChanged()
                    binding.deleteIcon.visibility = View.INVISIBLE
                }

                var available = true

                for(message in chatsList){
                    if(message.receiver_id == AppPreferences.getUserID(this@OneToOneChatActivity)){
                        if(messagesToDelete.contains(message.message_id)){
                            available = false
                            break
                        }
                    }
                }

               if(available){
                   builder.setNeutralButton("Delete for every one") { _, _ ->
                       val messageObject = JSONObject(Gson().toJson(DeleteForEveryOne(messagesToDelete , receiverID ?: "")))
                       mSocket.emit("delete_for_every_one", messageObject)
                       messagesToDelete.clear()
                       deleteSelection = false
                       binding.chatsRecyclerview.adapter?.notifyDataSetChanged()
                       binding.deleteIcon.visibility = View.INVISIBLE
                   }
               }

                builder.show()
            }
        }
    }

    private fun loadChatsToRecView(){
        binding.apply {
            val reverseChatsList : ArrayList<ChatRoomsChatModel> = arrayListOf()
            reverseChatsList.addAll(chatsList.reversed())
            chatsRecyclerview.layoutManager = LinearLayoutManager(this@OneToOneChatActivity,LinearLayoutManager.VERTICAL,true)
            chatsRecyclerview.adapter = OneToOneChatAdapter(this@OneToOneChatActivity,reverseChatsList)

        }
    }

    fun showDeleteIcon(){
        if(messagesToDelete.isEmpty()){
            deleteSelection = false
            binding.deleteIcon.visibility = View.INVISIBLE
        }
        else{
            binding.deleteIcon.visibility = View.VISIBLE
        }
    }

    @SuppressLint("NotifyDataSetChanged", "NewApi", "SimpleDateFormat")
    private fun sendMessage(){
        binding.apply {
            if(!etMessage.text.isNullOrEmpty()){

                val mTempId = UUID.randomUUID().toString()

                val messageData = SendMessage(
                    AppPreferences.getUserID(this@OneToOneChatActivity).toString(),
                    receiverID.toString(),
                    roomID.toString(),
                    etMessage.text.toString().trim(),
                    mTempId
                )

                val messageObject = JSONObject(Gson().toJson(messageData))

                mSocket.emit("sendMessage", messageObject)

                val postFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")

                val newDateStr: String = postFormatter.format(Date())

                /**Adding message to list*/
                val newMessage = ChatRoomsChatModel(
                    send = false,
                    delivered = false,
                    seen = false,
                    _id = null,
                    message_id = null,
                    sender_id = AppPreferences.getUserID(this@OneToOneChatActivity).toString(),
                    receiver_id = receiverID.toString(),
                    room_id = roomID.toString(),
                    message = etMessage.text.toString().trim(),
                    type = null,
                    createdAt = newDateStr,
                    tempId = mTempId
                )


                chatsList.add(newMessage)
                loadChatsToRecView()

                etMessage.setText("")

            }

        }
    }

    override fun onDestroy() {
        mSocket.off("new_message",newMessageEvent)
        mSocket.off("message_delivered",deliveredEvent)
        mSocket.off("message_seen",messageSeenEvent)
        mSocket.off("typing",typingEvent)
        mSocket.off("message_deleted" ,deleteEvent)
        mSocket.off("online" ,onlineEvent)
        messagesToDelete.clear()
        deleteSelection = false
        super.onDestroy()
    }
}