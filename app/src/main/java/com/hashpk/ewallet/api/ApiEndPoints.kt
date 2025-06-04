package com.hashpk.ewallet.api

object ApiEndPoints {
    const val signUp = "authentication/signup"
    const val login = "authentication/login"
    const val sendForgetPasswordOTP = "authentication/sendForgetPasswordOtp"
    const val verifyForgetPasswordOTP = "authentication/verfiyForgetPasswordOtp"
    const val verifyForgetWalletPinOTP = "authentication/verfiyForgetWalletPinOtp"
    const val verifyPhoneOTP = "authentication/verfiyPhone"
    const val sendPhoneVerificationOTP = "authentication/sendPhoneVerficationOtp"
    const val changePassword = "authentication/changePassword"
    const val uploadProfileImage = "user/uploadProfileImage"
    const val updateUserProfile = "user/updateProfile"
    const val setWalletPin = "authentication/setWalletPin"
    const val linkCard = "user/linkCard"
    const val unlinkCard = "user/unlinkCard"
    const val verifyWalletPin = "authentication/verifyWalletPin"
    const val addCash = "wallet/addCash"
    const val syncContacts = "user/syncContacts"
    const val walletTransfer = "wallet/walletTransfer"
    const val transactionHistory = "user/transactionHistory"
    const val currentBalance = "user/currentBalance"
    const val userHome = "user/home"
    const val sendForgetWalletPinOTP = "authentication/sendForgetWalletPinOtp"
    const val resetWalletPin = "authentication/resetWalletPin"
    const val getNotifications = "user/notifications"
    const val getAccountDetails = "user/accountDetails"

}