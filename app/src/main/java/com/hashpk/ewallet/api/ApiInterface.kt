package com.hashpk.ewallet.api

import com.hashpk.ewallet.models.apiRequestModels.LoginRequestModel
import com.hashpk.ewallet.models.apiRequestModels.UserSignUpRequestModel
import com.hashpk.ewallet.models.apiResponseModels.*
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.*

interface ApiInterface {

    @POST(ApiEndPoints.signUp)
    fun userSignUp(
        @Body params : UserSignUpRequestModel
    ):Call<SignUpResponse>


    @POST(ApiEndPoints.login)
    fun loginUser(
        @Body params: LoginRequestModel
    ):Call<LoginResponseModel>


    @FormUrlEncoded
    @POST(ApiEndPoints.sendForgetPasswordOTP)
    fun sendForgetPasswordOTP(
        @Field("phoneNumber") phoneNumber : String,
        @Field("cnic") CNIC : String,
    ):Call<GetForgetPasswordOTPResponse>

    @FormUrlEncoded
    @POST(ApiEndPoints.sendPhoneVerificationOTP)
    fun sendPhoneVerificationOTP(
        @Field("phoneNumber") phoneNumber : String,
    ):Call<GetForgetPasswordOTPResponse>


    @FormUrlEncoded
    @POST(ApiEndPoints.verifyForgetPasswordOTP)
    fun verifyForgetPasswordOTP(
        @Field("id") otpId : String,
        @Field("otp") otp : String,
        @Field("type") type : String,
    ):Call<CommonStatusCodeMessageResponse>

    @FormUrlEncoded
    @POST(ApiEndPoints.verifyForgetWalletPinOTP)
    fun verifyForgetWalletPinOTP(
        @Header("verify_wallet_otp_token") verifyWalletPinOTPToken : String,
        @Field("id") otpId : String,
        @Field("otp") otp : String,
        @Field("type") type : String,
    ):Call<CommonStatusCodeMessageResponse>

    @FormUrlEncoded
    @POST(ApiEndPoints.verifyPhoneOTP)
    fun verifyPhoneOTP(
        @Field("id") otpId : String,
        @Field("otp") otp : String,
        @Field("type") type : String,
    ):Call<CommonStatusCodeMessageResponse>



    @POST(ApiEndPoints.changePassword)
    fun resetPassword(
        @Body body: Any
    ):Call<CommonStatusCodeMessageResponse>

    @POST(ApiEndPoints.uploadProfileImage)
    fun uploadProfileImage(
        @Body requestBody: RequestBody
    ):Call<CommonStatusCodeMessageResponse>


    @FormUrlEncoded
    @POST(ApiEndPoints.updateUserProfile)
    fun updateUserProfile(
        @Field("firstName") firstName : String,
        @Field("lastName") lastName : String,
        @Field("dateOfBirth") dateOfBirth : String,
        @Field("age") age : String,
        @Field("about") about : String,
        @Field("latitude") latitude : String,
        @Field("longitude") longitude : String,
        @Field("zip") zip : String,
        @Field("street") street : String,
        @Field("city") city : String,
        @Field("state") state : String,
        @Field("country") country : String,
    ):Call<CommonStatusCodeMessageResponse>


    @FormUrlEncoded
    @POST(ApiEndPoints.setWalletPin)
    fun setWalletPin(
        @Field("wallet_pin") walletPin : String
    ):Call<CommonStatusCodeMessageResponse>


    @FormUrlEncoded
    @POST(ApiEndPoints.linkCard)
    fun linkDebitCart(
        @Field("cardNumber") cardNumber : String
    ):Call<CommonStatusCodeMessageResponse>


    @DELETE(ApiEndPoints.unlinkCard)
    fun unlinkCard():Call<CommonStatusCodeMessageResponse>


    @FormUrlEncoded
    @POST(ApiEndPoints.verifyWalletPin)
    fun verifyWalletPin(
        @Field("wallet_pin") walletPin : String
    ):Call<CommonStatusCodeMessageResponse>


    @FormUrlEncoded
    @POST(ApiEndPoints.addCash)
    fun addCashToWallet(
        @Field("amount") amount : String
    ):Call<AddCashToWalletResponse>


    @POST(ApiEndPoints.syncContacts)
    fun syncContact(
        @Body param : Any
    ):Call<SyncContactsResponse>


    @FormUrlEncoded
    @POST(ApiEndPoints.walletTransfer)
    fun walletTransfer(
        @Field("accountNumber") accountNumber : String,
        @Field("amount") amount : String,
        @Field("note") note : String,
    ):Call<WalletTransferResponse>


    @GET(ApiEndPoints.currentBalance)
    fun getCurrentBalance():Call<GetCurrentBalanceResponse>


    @GET(ApiEndPoints.userHome)
    fun getHomeTransactionsAndFavoritesData():Call<GetHomeTransactionsAndFavoritesResponse>


    @GET(ApiEndPoints.transactionHistory)
    fun getTransactionHistory():Call<TransactionHistoryResponse>


    @FormUrlEncoded
    @POST(ApiEndPoints.sendForgetWalletPinOTP)
    fun sendForgetWalletPin(
        @Field("phoneNumber") phoneNumber : String,
        @Field("cnic") CNIC : String,
    ):Call<SendForgetWalletPinOTPResponse>


    @FormUrlEncoded
    @POST(ApiEndPoints.resetWalletPin)
    fun resetWalletPin(
        @Header("reset_wallet_pin_token") resetWalletPinToken : String,
        @Field("wallet_pin") walletPin : String
    ):Call<CommonStatusCodeMessageResponse>


    @GET(ApiEndPoints.getNotifications)
    fun getNotifications():Call<GetNotificationsResponse>


    @GET(ApiEndPoints.getAccountDetails)
    fun getAccountDetails():Call<AccountDetailsResponseModel>
}