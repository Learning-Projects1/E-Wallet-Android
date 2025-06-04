package com.hashpk.ewallet.socket.emitModels

class SendMessage(
    var sender_id: String,
    var receiver_id: String,
    var room_id: String,
    var message: String,
    var temp_id: String
)