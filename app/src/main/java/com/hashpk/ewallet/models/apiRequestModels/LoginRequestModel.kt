package com.hashpk.ewallet.models.apiRequestModels

import com.google.gson.annotations.SerializedName

class LoginRequestModel (

    @SerializedName("phoneNumber") var phoneNumber : String ?= null,

    @SerializedName("password") var password : String ?= null,

    @SerializedName("fcmToken") var fcmToken : String ?= null,
)