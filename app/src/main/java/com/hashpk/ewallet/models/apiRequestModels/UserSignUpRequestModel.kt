package com.hashpk.ewallet.models.apiRequestModels
import com.google.gson.annotations.SerializedName

class UserSignUpRequestModel (
    @SerializedName("phoneNumber") var phone : String ?= null,

    @SerializedName("cnic") var cnic : String ?= null,

    @SerializedName("email") var email : String ?= null,

    @SerializedName("password") var password : String ?= null
)