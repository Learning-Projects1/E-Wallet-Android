package com.hashpk.ewallet.helpers

import android.content.Context
import android.content.Context.MODE_PRIVATE
import com.hashpk.ewallet.activities.profileActivities.UpdateProfileActivity
import com.hashpk.ewallet.models.apiResponseModels.LoginResponseDataModel

object AppPreferences {

    fun isFirstTimeLoading(context : Context) : Boolean{
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getBoolean(Constants.showOnBoarding,true))
    }

    fun hideOnBoarding(context: Context){
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putBoolean(Constants.showOnBoarding, false).apply()
    }

    fun setAuthToken(context: Context, authToken : String){
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.authToken, authToken).apply()
    }

    fun setWalletToken(context: Context, walletToken : String){
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.walletToken, walletToken).apply()
    }

    fun getAuthToken(context: Context) : String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.authToken,null))
    }

    fun getWalletToken(context: Context) : String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.walletToken,null))
    }

    fun saveLoginData(context: Context, data: LoginResponseDataModel?) {

        /**Saving user info*/
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.userId, data?.userId).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.userFirstName, data?.profile?.firstName).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.userLastName, data?.profile?.lastName).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.userCNIC, data?.profile?.cnic).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.userEmail, data?.profile?.email).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.phoneNumber, data?.profile?.phoneNumber).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.userProfileImageURL, data?.profile?.profileImage).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.dob, data?.profile?.dateOfBirth).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.age, data?.profile?.age).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.aboutMe, data?.profile?.about).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.street, data?.profile?.address?.street).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.city, data?.profile?.address?.city).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.state, data?.profile?.address?.state).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.zipCode, data?.profile?.address?.zip).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.country, data?.profile?.address?.country).apply()

        /**Saving account info*/
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.cardNumber, data?.accountDetails?.cardNumber).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.walletBalance, data?.accountDetails?.currentBalance).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.totalAccountLimit, data?.accountDetails?.accountLimits?.totalLimit).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.availableAccountLimit, data?.accountDetails?.accountLimits?.availableLimit).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.totalTransferLimit, data?.accountDetails?.transferLimits?.totalTransferLimit).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.availableTransferLimit, data?.accountDetails?.transferLimits?.availableTransferLimit).apply()



        /**Saving checks*/
//        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putBoolean(Constants.isProfileSetup, data?.checks?.profileSetup!!).apply()
//        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putBoolean(Constants.isPhoneVerified, data.checks?.phoneVerfied!!).apply()
//        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putBoolean(Constants.isEmailVerified, data.checks?.emailVerified!!).apply()
//        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putBoolean(Constants.isWalletPinSetup, data.checks?.walletPinSetup!!).apply()
//        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putBoolean(Constants.isCardLinked, data.checks?.cardLinked!!).apply()
    }

    fun clearLoginInfo(context: Context) {
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.userId).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.userFirstName).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.userLastName).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.userCNIC).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.userEmail).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.phoneNumber).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.userProfileImageURL).apply()

        /**clearing account details*/
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.cardNumber).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.walletBalance).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.totalAccountLimit).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.availableAccountLimit).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.totalTransferLimit).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.availableTransferLimit).apply()

        /**clearing checks*/
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.isProfileSetup).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.isPhoneVerified).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.isEmailVerified).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.isWalletPinSetup).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.isCardLinked).apply()

        /**clearing profile info*/
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.dob).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.age).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.aboutMe).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.street).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.city).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.state).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.zipCode).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().remove(Constants.country).apply()

    }

    fun isUserLoggedIn(context: Context): Boolean{
        return (!context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.userId, null).isNullOrEmpty())
    }

    fun isProfileSetUp(context: Context): Boolean{
        return context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getBoolean(Constants.isProfileSetup,false)
    }

    fun isWalletPinSetUp(context: Context): Boolean{
        return context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getBoolean(Constants.isWalletPinSetup,false)
    }

    fun profileSetUpCompleted(context: Context){
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putBoolean(Constants.isProfileSetup, true).apply()
    }

    fun walletPinSetUpCompleted(context: Context){
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putBoolean(Constants.isWalletPinSetup, true).apply()
    }

    fun isCardLinked(context: Context): Boolean{
        return context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getBoolean(Constants.isCardLinked,false)
    }

    fun getCardNumber(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.cardNumber,null))
    }

    fun changeCardLinkingStatus(context: Context, status : Boolean){
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putBoolean(Constants.isCardLinked, status).apply()
    }

    fun setCardNumber(context: Context, cardNumber : String){
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.cardNumber, cardNumber).apply()
    }

    fun getUserFirstName(context: Context) : String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.userFirstName, null))
    }

    fun getUserLastName(context: Context) : String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.userLastName, null))
    }

    fun getUserCNIC(context: Context) : String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.userCNIC, null))
    }

    fun getUserID(context: Context) : String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.userId, null))
    }

    fun getUserEmail(context: Context) : String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.userEmail, null))
    }

    fun getUserPhoneNumber(context: Context) : String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.phoneNumber, null))
    }

    fun setWalletBalance(context: Context, currentBalance : String){
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.walletBalance, currentBalance).apply()
    }

    fun getWalletBalance(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.walletBalance, null))
    }

    fun getUserProfileImage(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.userProfileImageURL, null))
    }

    fun getUserDob(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.dob, null))
    }

    fun getUserAge(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.age, null))
    }

    fun getUserAboutMeData(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.aboutMe, null))
    }

    fun getUserStreet(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.street, null))
    }

    fun getUserCity(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.city, null))
    }

    fun getUserState(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.state, null))
    }

    fun getUserZipCode(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.zipCode, null))
    }

    fun getUserCountry(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.country, null))
    }

    fun updateProfile(
        context: Context,
        firstName: String,
        lastName: String,
        dob: String,
        age: String,
        aboutMe: String,
        street: String,
        state: String,
        zip: String,
        country: String
    ) {
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.userFirstName, firstName).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.userLastName, lastName).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.dob, dob).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.age, age).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.aboutMe, aboutMe).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.street, street).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.state, state).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.zipCode, zip).apply()
        context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).edit().putString(Constants.country, country).apply()

    }

    fun getTotalAccountLimit(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.totalAccountLimit, null))
    }

    fun getAvailableAccountLimit(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.availableAccountLimit, null))
    }

    fun getTotalTransferLimit(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.totalTransferLimit, null))
    }

    fun getAvailableTransferLimit(context: Context): String? {
        return (context.getSharedPreferences(Constants.eWalletPreferences, MODE_PRIVATE).getString(Constants.availableTransferLimit, null))
    }

}