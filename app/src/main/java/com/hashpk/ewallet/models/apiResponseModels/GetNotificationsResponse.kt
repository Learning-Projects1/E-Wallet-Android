package com.hashpk.ewallet.models.apiResponseModels

class GetNotificationsResponse {
    var successful : Boolean ?= null
    var code : Int ?= null
    var message : String ?= null

    var data : ArrayList<GetNotificationsDataModel> ?= arrayListOf()
}

class GetNotificationsDataModel{
    var notification_id : String ?= null
    var user_id : String ?= null
    var title : String ?= null
    var body : String ?= null
    var createdAt : String ?= null
}

