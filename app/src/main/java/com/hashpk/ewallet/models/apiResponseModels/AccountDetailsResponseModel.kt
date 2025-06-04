package com.hashpk.ewallet.models.apiResponseModels

import com.google.gson.annotations.SerializedName

data class AccountDetailsResponseModel(
    @SerializedName("successful"           ) var successful         : Boolean? = null,
    @SerializedName("code"                 ) var code               : Int?     = null,
    @SerializedName("message"              ) var message            : String?  = null,
    @SerializedName("data"                 ) var data               : AccountLimitsResponseData?    = AccountLimitsResponseData()
)


data class AccountLimitsResponseAccountLimits (

    @SerializedName("totalLimit"     ) var totalLimit     : String? = null,
    @SerializedName("availableLimit" ) var availableLimit : String? = null

)

data class AccountLimitsResponseTransferLimits (

    @SerializedName("totalTransferLimit"     ) var totalTransferLimit     : String?    = null,
    @SerializedName("availableTransferLimit" ) var availableTransferLimit : String?    = null,
    @SerializedName("lastTransferTime"       ) var lastTransferTime       : String? = null

)

data class AccountLimitsResponseAccountDetails (

    @SerializedName("accountLimits"  ) var accountLimits  : AccountLimitsResponseAccountLimits?  = AccountLimitsResponseAccountLimits(),
    @SerializedName("transferLimits" ) var transferLimits : AccountLimitsResponseTransferLimits? = AccountLimitsResponseTransferLimits(),
    @SerializedName("cardNumber"     ) var cardNumber     : String?         = null,
    @SerializedName("currentBalance" ) var currentBalance : String?            = null

)

data class AccountLimitsResponseData (

    @SerializedName("accountDetails"  ) var accountDetails  : AccountLimitsResponseAccountDetails?  = AccountLimitsResponseAccountDetails(),

)