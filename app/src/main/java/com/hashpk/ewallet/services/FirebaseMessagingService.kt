package com.hashpk.ewallet.services

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.util.Log
import android.widget.RemoteViews
import android.window.SplashScreen
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.hashpk.ewallet.R
import com.hashpk.ewallet.activities.authenticationActivities.SplashActivity
import com.hashpk.ewallet.helpers.AppPreferences


const val channelId = "E_Wallet_channel"
const val channelName= "EWallet"

@SuppressLint("MissingFirebaseInstanceTokenRefresh")
class FirebaseMessagingService : FirebaseMessagingService() {

    lateinit var notificationChannel: NotificationChannel
    lateinit var builder: Notification.Builder


    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d("myNotification", "Message received----")

        if(remoteMessage.notification != null
            && AppPreferences.isUserLoggedIn(applicationContext) ){

            Log.d("myNotification", "Im at remote view")

            generateNotification(remoteMessage.notification!!.title!!, remoteMessage.notification!!.body!!)


        }
    }

    @SuppressLint("RemoteViewLayout")
    fun getRemoteView(title: String, message: String): RemoteViews{
        val remoteView= RemoteViews(applicationContext.packageName, R.layout.notification_layout)

        remoteView.setTextViewText(R.id.titleInNotification, title)
        remoteView.setTextViewText(R.id.messageInNotification,message)
        remoteView.setImageViewResource(R.id.logoInNotification, R.drawable.wallet_logo)

        return remoteView
    }

    @SuppressLint("UnspecifiedImmutableFlag")
    private fun generateNotification(title: String, message: String){
        val intent= Intent(this, SplashActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)

        val pendingIntent= PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_ONE_SHOT)

        val builder: NotificationCompat.Builder = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.wallet_logo)
            .setAutoCancel(true)
            .setLights(Color.GREEN,100,100)
            .setVibrate(longArrayOf(1000,1000,1000,1000))
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingIntent)

        builder.setContent(getRemoteView(title, message))

        val notificationManager= getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            val notificationChannel= NotificationChannel(channelId, channelName,NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(notificationChannel)
        }

        val notificationID = (0..1000).random()

        notificationManager.notify(notificationID, builder.build())

        Log.d("myNotification", "Generating notification")


    }

}