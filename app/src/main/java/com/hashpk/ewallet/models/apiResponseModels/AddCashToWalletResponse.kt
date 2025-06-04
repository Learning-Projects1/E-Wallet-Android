package com.hashpk.ewallet.models.apiResponseModels

class AddCashToWalletResponse {

    var successful : Boolean ?= null
    var code : Int ?= null
    var message : String ?= null
    var newBalance : String ?= null
    var data : AddCashToWalletDataModel ?= null
}

class AddCashToWalletDataModel{
    var transaction_id : String ?= null
    var send_id : String ?= null
    var receiver_id : String ?= null
    var note : String ?= null
    var amount : String ?= null
    var completed : Boolean ?= null
    var detuctionDone : Boolean ?= null
    var depositDone : Boolean ?= null
    var createdAt : String ?= null
}