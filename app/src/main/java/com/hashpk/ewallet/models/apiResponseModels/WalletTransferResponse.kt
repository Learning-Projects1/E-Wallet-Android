package com.hashpk.ewallet.models.apiResponseModels

import com.google.gson.annotations.SerializedName

data class WalletTransferResponse (
    @SerializedName("successful" ) var successful : Boolean? = null,
    @SerializedName("code"       ) var code       : Int?     = null,
    @SerializedName("message"    ) var message    : String?  = null,
    @SerializedName("data"       ) var data       : WalletTransferDataModel?    = WalletTransferDataModel()

)

data class WalletTransferDataModel(
@SerializedName("transaction_id"  ) var transactionId   : String?  = null,
@SerializedName("send_id"         ) var sendId          : String?  = null,
@SerializedName("receiver_id"     ) var receiverId      : String?  = null,
@SerializedName("transactionType" ) var transactionType : String?  = null,
@SerializedName("note"            ) var note            : String?  = null,
@SerializedName("amount"          ) var amount          : Int?     = null,
@SerializedName("completed"       ) var completed       : Boolean? = null,
@SerializedName("detuctionDone"   ) var detuctionDone   : Boolean? = null,
@SerializedName("depositDone"     ) var depositDone     : Boolean? = null,
@SerializedName("createdAt"       ) var createdAt       : String?  = null
)