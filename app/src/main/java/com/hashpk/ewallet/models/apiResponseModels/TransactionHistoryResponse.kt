package com.hashpk.ewallet.models.apiResponseModels

data class TransactionHistoryResponse(
    val code: Int? = null,
    val data: List<TransactionHistoryDataModel>  ?= null,
    val message: String?  = null,
    val successful: Boolean? = null
)

data class TransactionHistoryDataModel(
    val amount: String? = null,
    val completed: Boolean? = null,
    val createdAt: String? = null,
    val depositDone: Boolean? = null,
    val detuctionDone: Boolean? = null,
    val note: String? = null,
    val profile: TransactionHistoryProfileModel? = null,
    val receiver_id: String? = null,
    val send_id: String? = null,
    val transactionType: String? = null,
    val transaction_id: String? = null
)

data class TransactionHistoryProfileModel(
    val email: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val phoneNumber: String? = null,
    val profileImage: String? = null,
    val user_id: String ?= null
)