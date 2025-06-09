package com.hashpk.ewallet.models.apiResponseModels

import com.google.gson.annotations.SerializedName

data class LoginResponseModel (
    @SerializedName("successful"           ) var successful         : Boolean? = null,
    @SerializedName("code"                 ) var code               : Int?     = null,
    @SerializedName("message"              ) var message            : String?  = null,
    @SerializedName("wrong_phone_password" ) var wrongPhonePassword : Boolean? = null,
    @SerializedName("emailVerified"        ) var emailVerified      : Boolean? = null,
    @SerializedName("phoneVerified"         ) var phoneVerified       : Boolean? = null,
    @SerializedName("data"                 ) var data               : LoginResponseDataModel?    = LoginResponseDataModel()
)

data class LoginResponseDataModel (

    @SerializedName("profile"        ) var profile        : LoginResponseProfileModel?          = LoginResponseProfileModel(),
    @SerializedName("accountDetails" ) var accountDetails : LoginResponseAccountDetails?   = LoginResponseAccountDetails(),
    @SerializedName("checks"         ) var checks         : LoginResponseChecks?           = LoginResponseChecks(),
    @SerializedName("user_id"        ) var userId         : String?           = null,
    @SerializedName("profile_image_id"        ) var profile_image_id         : String?           = null,
    @SerializedName("qr_code_image_id"        ) var qr_code_image_id         : String?           = null,
    @SerializedName("createdAt"      ) var createdAt      : String?           = null,
    @SerializedName("updatedAt"      ) var updatedAt      : String?           = null,
    @SerializedName("chatRooms"      ) var chatRooms      : ArrayList<String> = arrayListOf(),
    @SerializedName("groupChatRooms" ) var groupChatRooms : ArrayList<String> = arrayListOf()

)

data class LoginResponseUserAddress (

    @SerializedName("latitude"  ) var latitude  : String? = null,
    @SerializedName("longitude" ) var longitude : String? = null,
    @SerializedName("zip"       ) var zip       : String? = null,
    @SerializedName("street"    ) var street    : String? = null,
    @SerializedName("city"      ) var city      : String? = null,
    @SerializedName("state"     ) var state     : String? = null,
    @SerializedName("country"   ) var country   : String? = null

)

data class LoginResponseProfileModel (

    @SerializedName("address"      ) var address      : LoginResponseUserAddress? = LoginResponseUserAddress(),
    @SerializedName("profileImage" ) var profileImage : String?  = null,
    @SerializedName("qrCodeImage"  ) var qrCodeImage  : String?  = null,
    @SerializedName("firstName"    ) var firstName    : String?  = null,
    @SerializedName("lastName"     ) var lastName     : String?  = null,
    @SerializedName("email"        ) var email        : String?  = null,
    @SerializedName("phoneNumber"  ) var phoneNumber  : String?  = null,
    @SerializedName("cnic"         ) var cnic         : String?  = null,
    @SerializedName("dateOfBirth"  ) var dateOfBirth  : String?  = null,
    @SerializedName("age"          ) var age          : String?     = null,
    @SerializedName("about"        ) var about        : String?  = null

)

data class LoginResponseAccountLimits (

    @SerializedName("totalLimit"     ) var totalLimit     : String? = null,
    @SerializedName("availableLimit" ) var availableLimit : String? = null

)

data class LoginResponseTransferLimits (

    @SerializedName("totalTransferLimit"     ) var totalTransferLimit     : String?    = null,
    @SerializedName("availableTransferLimit" ) var availableTransferLimit : String?    = null,
    @SerializedName("lastTransferTime"       ) var lastTransferTime       : String? = null

)

data class LoginResponseAccountDetails (

    @SerializedName("accountLimits"  ) var accountLimits  : LoginResponseAccountLimits?  = LoginResponseAccountLimits(),
    @SerializedName("transferLimits" ) var transferLimits : LoginResponseTransferLimits? = LoginResponseTransferLimits(),
    @SerializedName("cardNumber"     ) var cardNumber     : String?         = null,
    @SerializedName("currentBalance" ) var currentBalance : String?            = null

)

data class LoginResponseChecks (

    @SerializedName("profileSetup"       ) var profileSetup       : Boolean? = null,
    @SerializedName("socialProfileSetup" ) var socialProfileSetup : Boolean? = null,
    @SerializedName("phoneVerfied"       ) var phoneVerfied       : Boolean? = null,
    @SerializedName("cardLinked"         ) var cardLinked         : Boolean? = null,
    @SerializedName("fingerPrintAdded"   ) var fingerPrintAdded   : Boolean? = null,
    @SerializedName("emailVerified"      ) var emailVerified      : Boolean? = null,
    @SerializedName("walletPinSetup"      ) var walletPinSetup      : Boolean? = null,

)