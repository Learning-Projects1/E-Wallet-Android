package com.hashpk.ewallet.models.apiResponseModels

import com.google.gson.annotations.SerializedName

class GetHomeTransactionsAndFavoritesResponse (
    @SerializedName("successful" ) var successful : Boolean? = null,
    @SerializedName("code"       ) var code       : Int?     = null,
    @SerializedName("message"    ) var message    : String?  = null,
    @SerializedName("data"       ) var data       : GetHomeTransactionsAndFavoritesDataModel?    = GetHomeTransactionsAndFavoritesDataModel()
)

data class GetHomeTransactionsAndFavoritesDataModel (

    @SerializedName("currentBalance" ) var currentBalance : String?                    = null,
    @SerializedName("favourties"     ) var favourties     : ArrayList<GetHomeFavoritesModel>   = arrayListOf(),
    @SerializedName("transactions"   ) var transactions   : ArrayList<GetHomeTransactionsModel> = arrayListOf()

)

data class GetHomeFavoritesModel (

    @SerializedName("user_id"      ) var userId       : String? = null,
    @SerializedName("firstName"    ) var firstName    : String? = null,
    @SerializedName("lastName"     ) var lastName     : String? = null,
    @SerializedName("email"        ) var email        : String? = null,
    @SerializedName("phoneNumber"  ) var phoneNumber  : String? = null,
    @SerializedName("profileImage" ) var profileImage : String? = null

)

data class GetHomeTransactionsAndFavoritesProfileModel (

    @SerializedName("user_id"      ) var userId       : String? = null,
    @SerializedName("firstName"    ) var firstName    : String? = null,
    @SerializedName("lastName"     ) var lastName     : String? = null,
    @SerializedName("email"        ) var email        : String? = null,
    @SerializedName("phoneNumber"  ) var phoneNumber  : String? = null,
    @SerializedName("profileImage" ) var profileImage : String? = null

)

data class GetHomeTransactionsModel (

    @SerializedName("transaction_id"  ) var transactionId   : String?  = null,
    @SerializedName("send_id"         ) var sendId          : String?  = null,
    @SerializedName("receiver_id"     ) var receiverId      : String?  = null,
    @SerializedName("transactionType" ) var transactionType : String?  = null,
    @SerializedName("note"            ) var note            : String?  = null,
    @SerializedName("amount"          ) var amount          : String?     = null,
    @SerializedName("completed"       ) var completed       : Boolean? = null,
    @SerializedName("detuctionDone"   ) var detuctionDone   : Boolean? = null,
    @SerializedName("depositDone"     ) var depositDone     : Boolean? = null,
    @SerializedName("createdAt"       ) var createdAt       : String?  = null,
    @SerializedName("profile"         ) var profile         : GetHomeTransactionsAndFavoritesProfileModel? = GetHomeTransactionsAndFavoritesProfileModel()

)