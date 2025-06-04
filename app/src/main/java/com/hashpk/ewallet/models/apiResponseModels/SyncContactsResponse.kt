package com.hashpk.ewallet.models.apiResponseModels

import com.google.gson.annotations.SerializedName

class SyncContactsResponse (
        @SerializedName("successful" ) var successful : Boolean?        = null,
        @SerializedName("code"       ) var code       : Int?            = null,
        @SerializedName("message"    ) var message    : String?         = null,
        @SerializedName("data"       ) var data       : ArrayList<SyncContactsDataModel> = arrayListOf()
)

data class SyncContactsDataModel (

        @SerializedName("profile" ) var profile : SyncContactsProfileModel? = SyncContactsProfileModel(),
        @SerializedName("user_id" ) var userId  : String?  = null

)

data class SyncContactsProfileModel (

        @SerializedName("profileImage" ) var profileImage : String?  = null,
        @SerializedName("firstName"    ) var firstName    : String?  = null,
        @SerializedName("lastName"     ) var lastName     : String?  = null,
        @SerializedName("email"        ) var email        : String?  = null,
        @SerializedName("phoneNumber"  ) var phoneNumber  : String?  = null,
        @SerializedName("cnic"         ) var cnic         : String?  = null,
        @SerializedName("dateOfBirth"  ) var dateOfBirth  : String?  = null,
        @SerializedName("age"          ) var age          : String?  = null,
        @SerializedName("about"        ) var about        : String?  = null

)