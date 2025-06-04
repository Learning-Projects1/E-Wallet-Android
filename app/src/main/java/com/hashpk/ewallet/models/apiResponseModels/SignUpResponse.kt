package com.hashpk.ewallet.models.apiResponseModels

class SignUpResponse {
    var successful : Boolean ?= null
    var code : Int ?= null
    var message : String ?= null
    var phone_otp_id : String ?= null
}