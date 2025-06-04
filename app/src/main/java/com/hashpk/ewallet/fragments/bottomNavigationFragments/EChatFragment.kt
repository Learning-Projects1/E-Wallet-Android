package com.hashpk.ewallet.fragments.bottomNavigationFragments

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.adapters.chatAdapters.ChatRoomsListAdapterForEChatFragment
import com.hashpk.ewallet.databinding.FragmentEChatBinding
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.models.socket.ChatRoomsChatModel
import com.hashpk.ewallet.models.socket.ChatRoomsResponse
import com.hashpk.ewallet.socket.SocketHandler
import com.hashpk.ewallet.socket.SocketHandler.mSocket
import com.hashpk.ewallet.socket.receiveModels.NewMessageModel
import io.socket.emitter.Emitter
import org.json.JSONObject


class EChatFragment : Fragment() {

    private lateinit var binding : FragmentEChatBinding
    private lateinit var context : MainActivity

    private var isActivityPaused = false


    @SuppressLint("NotifyDataSetChanged")
    private var newMessageEvent  : Emitter.Listener = Emitter.Listener { args ->
        if (args[0] != null) {
            context.runOnUiThread{
                try {
                    val gson = Gson()
                    val message = gson.fromJson(args[0].toString(), NewMessageModel::class.java)

                    if(message.receiverId == AppPreferences.getUserID(context)) {
                        for (chatRoom in chatRoomsResponse.chatRooms) {
                            if (chatRoom.roomId == message.roomId) {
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
                                chatRoom.chat.add(newMessage)
                                break
                            }
                        }
                    }

                    binding.apply {
                        chatRoomsRecyclerview.adapter?.notifyDataSetChanged()
                    }
                } catch (e: Exception) {
                }
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private var onlineEvent : Emitter.Listener = Emitter.Listener { args ->
        if(args[0] != null){
            context.runOnUiThread {
                try {

                    onlineIds = Gson().fromJson(
                        args[0].toString(),
                        object : TypeToken<List<String?>?>() {}.type
                    )
                    binding.apply {
                        chatRoomsRecyclerview.adapter?.notifyDataSetChanged()
                    }

                }catch (e :Exception){ }
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private var typingEvent : Emitter.Listener = Emitter.Listener  { args ->
        if(args[0] != null){
            context.runOnUiThread {
                try {
                    typingId = args[0].toString()
                    binding.apply {
                        chatRoomsRecyclerview.adapter?.notifyDataSetChanged()
                        Handler(context.mainLooper).postDelayed({
                            typingId = null
                            chatRoomsRecyclerview.adapter?.notifyDataSetChanged()
                        },2000)
                    }

                }catch (e :Exception){ }
            }
        }
    }

    private var chatRoomsEvent : Emitter.Listener = Emitter.Listener { args ->
        if (args[0] != null) {

            context.runOnUiThread {
                try{
                    binding.shimmerLayout.visibility = View.GONE

                    val gson = Gson()
                    chatRoomsResponse = gson.fromJson(args[0].toString(), ChatRoomsResponse::class.java)

                    if(chatRoomsResponse.chatRooms.isNotEmpty()){
                        setDataToRecyclerview()
                        binding.chatRoomsRecyclerview.visibility = View.VISIBLE

                    }else{
                        binding.chatRoomsRecyclerview.visibility = View.GONE
                        binding.tvNoChatsFound.visibility = View.VISIBLE
                    }
                }catch (e:Exception){
                    ErrorBottomSheet.loadSheet(context,e.message.toString())
                }
            }
        }else{
            ErrorBottomSheet.loadSheet(context, args[0].toString())

        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private var deleteEvent : Emitter.Listener = Emitter.Listener { args ->
        if(args[0] != null){
            context.runOnUiThread {
                try {
                    val messageIds : ArrayList<String> = Gson().fromJson(
                        args[0].toString(),
                        object : TypeToken<ArrayList<String?>?>() {}.type
                    )
                    for(chatRoom in chatRoomsResponse.chatRooms){
                        chatRoom.chat.removeAll { messageIds.contains(it.message_id)  }
                    }
                    binding.chatRoomsRecyclerview.adapter?.notifyDataSetChanged()

                }catch (e :Exception){ }
            }
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        this.context = context as MainActivity
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onResume() {

        mSocket.on("new_message",newMessageEvent)
        mSocket.on("typing",typingEvent)
        mSocket.on("online" , onlineEvent)
        mSocket.on("chatRooms",chatRoomsEvent)
        mSocket.on("deletedMessages" ,deleteEvent)

        binding.apply {
            if(chatRoomsResponse.chatRooms.isNotEmpty()){
                setDataToRecyclerview()
            }
            chatRoomsRecyclerview.adapter?.notifyDataSetChanged()
        }
        super.onResume()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentEChatBinding.inflate(layoutInflater)



        setOnClickListeners()

        socketHandling()

        return binding.root
    }

    companion object{
        var chatRoomsResponse : ChatRoomsResponse = ChatRoomsResponse()
        var typingId : String? = null
        var onlineIds : ArrayList<String> = ArrayList()

    }

    private fun setOnClickListeners() {
        binding.apply{
            buttonMenu.setOnClickListener {
                context.loadDrawer()
            }
        }

    }

    private fun socketHandling(){

        connectToSocket()

        if(chatRoomsResponse.chatRooms.isEmpty()){
            binding.shimmerLayout.visibility = View.VISIBLE
            binding.chatRoomsRecyclerview.visibility = View.GONE
            binding.tvNoChatsFound.visibility = View.GONE
        }

        val data = JSONObject("""{"user_id":"${AppPreferences.getUserID(context)}"}""")
        mSocket.emit("new_connection", data)

    }

    private fun connectToSocket(){
        if(!mSocket.connected()){
            SocketHandler.setSocket()
            SocketHandler.establishConnection()
        }
    }


    private fun setDataToRecyclerview() {
        binding.apply {
            chatRoomsRecyclerview.layoutManager = LinearLayoutManager(context)
            chatRoomsRecyclerview.adapter = ChatRoomsListAdapterForEChatFragment(context, chatRoomsResponse.chatRooms)
        }
    }



    override fun onPause() {
        isActivityPaused = true
        mSocket.off("new_message",newMessageEvent)
        mSocket.off("online",onlineEvent)
        mSocket.off("typing",typingEvent)
        mSocket.off("chatRooms",chatRoomsEvent)
        mSocket.off("deletedMessages" ,deleteEvent)
        super.onPause()
    }
}