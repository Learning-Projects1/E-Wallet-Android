package com.hashpk.ewallet.models.apiResponseModels

class GetCurrentBalanceResponse {
    var successful : Boolean ?= null
    var code : Int ?= null
    var message : String ?= null
    var currentBalance : String ?= null
}