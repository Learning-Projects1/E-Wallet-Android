package com.hashpk.ewallet.socket.receiveModels

import com.google.gson.annotations.SerializedName

class NewMessageModel (
    @SerializedName("message_id"   ) var messageId    : String?           = null,
    @SerializedName("sender_id"    ) var senderId     : String?           = null,
    @SerializedName("receiver_id"  ) var receiverId   : String?           = null,
    @SerializedName("room_id"      ) var roomId       : String?           = null,
    @SerializedName("message"      ) var message      : String?           = null,
    @SerializedName("send"         ) var send         : Boolean?          = null,
    @SerializedName("delivered"    ) var delivered    : Boolean?          = null,
    @SerializedName("seen"         ) var seen         : Boolean?          = null,
    @SerializedName("availableFor" ) var availableFor : ArrayList<String> = arrayListOf(),
    @SerializedName("createdAt"    ) var createdAt    : String?           = null,
    @SerializedName("_id"          ) var Id           : String?           = null,
    @SerializedName("__v"          ) var _v           : Int?              = null,
    @SerializedName("temp_id"          ) var tempId           : String?              = null
)