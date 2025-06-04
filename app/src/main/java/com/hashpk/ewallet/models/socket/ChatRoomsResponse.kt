package com.hashpk.ewallet.models.socket

import com.google.gson.annotations.SerializedName

class ChatRoomsResponse (
    @SerializedName("chatRooms" ) var chatRooms : ArrayList<ChatRoomsMainModel> = arrayListOf()
)

data class ChatRoomsMainModel (

    @SerializedName("room_id"   ) var roomId    : String?           = null,
    @SerializedName("user1_id"  ) var user1Id   : String?           = null,
    @SerializedName("user2_id"  ) var user2Id   : String?           = null,
    @SerializedName("createdAt" ) var createdAt : String?           = null,

    @SerializedName("user"      ) var user      : ChatRoomsUserModel?             = ChatRoomsUserModel(),

    @SerializedName("chat"      ) var chat      : ArrayList<ChatRoomsChatModel> = arrayListOf()

)

data class ChatRoomsUserModel (

    @SerializedName("profile" ) var profile : ChatRoomsProfileModel? = ChatRoomsProfileModel(),
    @SerializedName("_id"     ) var Id      : String?  = null,
    @SerializedName("user_id" ) var userId  : String?  = null

)

data class ChatRoomsProfileModel (

    @SerializedName("profileImage" ) var profileImage : String? = null,
    @SerializedName("firstName"    ) var firstName    : String? = null,
    @SerializedName("lastName"     ) var lastName     : String? = null

)

data class ChatRoomsChatModel(
    @SerializedName("send" ) var send : Boolean? = null,
    @SerializedName("delivered" ) var delivered : Boolean? = null,
    @SerializedName("seen" ) var seen : Boolean? = null,
    @SerializedName("_id" ) var _id : String? = null,
    @SerializedName("message_id" ) var message_id : String? = null,
    @SerializedName("sender_id" ) var sender_id : String? = null,
    @SerializedName("receiver_id" ) var receiver_id : String? = null,
    @SerializedName("room_id" ) var room_id : String? = null,
    @SerializedName("message" ) var message : String? = null,
    @SerializedName("type" ) var type : String? = null,
    @SerializedName("createdAt" ) var createdAt : String? = null,
    @SerializedName("temp_id" ) var tempId : String? = null,

)