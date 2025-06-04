package com.hashpk.ewallet.models.apiResponseModels

class SendForgetWalletPinOTPResponse {
    var successful : Boolean ?= null
    var code : Int ?= null
    var message : String ?= null
    var wallet_otp_id : String ?= null
}
