package com.hashpk.ewallet.socket.emitModels


class DeleteForEveryOne (var message_ids : ArrayList<String> ,
                         var for_id :String)

// for_id will be user id of other user with which you are currently chatting
// or to you want to notify that messages are deleted from this chat for every one
// so that will delete the messages instantly from second user