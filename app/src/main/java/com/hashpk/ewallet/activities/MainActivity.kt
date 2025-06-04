package com.hashpk.ewallet.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.google.android.material.bottomnavigation.BottomNavigationItemView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hashpk.ewallet.R
import com.hashpk.ewallet.activities.authenticationActivities.LoginActivity
import com.hashpk.ewallet.databinding.ActivityMainBinding
import com.hashpk.ewallet.databinding.NavHeaderMainLayoutBinding
import com.hashpk.ewallet.fragments.bottomNavigationFragments.*
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.helpers.Constants
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.models.socket.ChatRoomsResponse
import com.hashpk.ewallet.socket.SocketHandler
import com.hashpk.ewallet.socket.SocketHandler.mSocket
import com.hashpk.ewallet.socket.emitModels.Delivered
import com.hashpk.ewallet.socket.receiveModels.NewMessageModel
import org.json.JSONObject


class MainActivity : AppCompatActivity() {

    private lateinit var binding : ActivityMainBinding

    private var isChatFragmentLoaded : Boolean = false
    private var unReadCount : Int = 0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        connectToSocket()

        setDataToNavHeader()

        bottomNav()

        sideNavigationDrawerListeners()


        if(intent.getBooleanExtra(Constants.isLoadQRFragment,false)){
            loadQRCodeFragment()
        }

    }

    override fun onResume() {
        super.onResume()
        setDataToNavHeader()
    }

    private fun connectToSocket(){
        SocketHandler.setSocket()
        SocketHandler.establishConnection()
        setSocketListeners()
    }

    private fun setSocketListeners(){

        mSocket.on("new_message") { args ->

                runOnUiThread{
                    try {
                        val gson = Gson()
                        val message = gson.fromJson(args[0].toString(), NewMessageModel::class.java)

                        if (message.senderId.equals(AppPreferences.getUserID(this))) {
                            for(chat in EChatFragment.chatRoomsResponse.chatRooms){
                                if(message.roomId == chat.roomId){
                                    for(msg in chat.chat){
                                        if(message.tempId.equals(msg.tempId)){
                                            msg.send = true
                                            msg.message_id = message.messageId
                                            break
                                        }
                                    }
                                    break
                                }
                            }
                        }
                        else {
                            val deliverObject = JSONObject(Gson().toJson(Delivered(message.messageId!!)))
                            mSocket.emit("delivered", deliverObject)
                            if(!this.isChatFragmentLoaded){
                                unReadCount++
                                showBadge()
                            }
                        }

                    } catch (e: Exception) {
                    }
                }
        }

        mSocket.on("chatRooms") { args ->
            if (args[0] != null) {
                runOnUiThread {
                    try{
                        val gson = Gson()
                        EChatFragment.chatRoomsResponse = gson.fromJson(args[0].toString(), ChatRoomsResponse::class.java)
                    }catch (e:Exception){
                    }
                }
            }
        }

        mSocket.on("message_seen"){ args ->
            if(args[0] != null){
                runOnUiThread {
                    try {
                        val gson = Gson()
                        val message = gson.fromJson(args[0].toString(), NewMessageModel::class.java)
                        for(room in EChatFragment.chatRoomsResponse.chatRooms){
                            if(room.roomId == message.roomId){
                                for(msg in room.chat){
                                    if(msg.message_id == message.messageId){
                                        msg.seen = true
                                        msg.delivered = true
                                        msg.send = true
                                        break
                                    }
                                }
                                break
                            }
                        }

                    }catch (e :Exception){ }
                }
            }
        }

        mSocket.on("message_delivered"){ args ->
            if(args[0] != null){
                runOnUiThread {
                    try {
                        val gson = Gson()
                        val message = gson.fromJson(args[0].toString(), NewMessageModel::class.java)
                        for(room in EChatFragment.chatRoomsResponse.chatRooms){
                            if(room.roomId == message.roomId){
                                for(msg in room.chat){
                                    if(msg.message_id == message.messageId){
                                        msg.delivered = true
                                        msg.send = true
                                        break
                                    }
                                }
                                break
                            }
                        }

                    }catch (e :Exception){ }
                }
            }
        }

        mSocket.on("online" ){ args ->
            if(args[0] != null){
                runOnUiThread {
                    try {
                        EChatFragment.onlineIds = Gson().fromJson(
                            args[0].toString(),
                            object : TypeToken<List<String?>?>() {}.type
                        )
                    }catch (e :Exception){ }
                }
            }
        }

        mSocket.on("message_deleted" ){ args ->
            if(args[0] != null){
                runOnUiThread {
                    try {
                        val messageIds : ArrayList<String> = Gson().fromJson(
                            args[0].toString(),
                            object : TypeToken<ArrayList<String?>?>() {}.type
                        )

                        for(chatRoom in EChatFragment.chatRoomsResponse.chatRooms){
                            chatRoom.chat.removeAll { messageIds.contains(it.message_id)  }
                        }

                    }catch (e :Exception){ }
                }
            }
        }

        val data = JSONObject("""{"user_id":"${AppPreferences.getUserID(this)}"}""")
        mSocket.emit("new_connection", data)

    }


    @SuppressLint("SetTextI18n")
    private fun setDataToNavHeader(){
        val navHeaderBinding = NavHeaderMainLayoutBinding.bind(binding.drawerNavView.getHeaderView(0))

        navHeaderBinding.apply{
            Glide.with(this@MainActivity)
                .load(AppPreferences.getUserProfileImage(this@MainActivity))
                .placeholder(R.drawable.ic_round_person_24)
                .error(R.drawable.ic_round_person_24)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .skipMemoryCache(true)
                .into(profileImage)

            tvUserName.text = "${AppPreferences.getUserFirstName(this@MainActivity) ?: ""} ${AppPreferences.getUserLastName(this@MainActivity) ?: ""}"
            tvEmail.text = AppPreferences.getUserEmail(this@MainActivity)
            buttonSocial.setOnClickListener {
                ErrorBottomSheet.loadSheet(this@MainActivity, "Coming Soon...")
            }

            buttonWallet.setOnClickListener {
                binding.drawerLayout.close()
            }
        }
    }

    private fun bottomNav() {

        val walletFragment = WalletFragment()
        val transactionFragment = TransactionsFragment()
        val scanQRCodeFragment = ScanQRCodeFragment()
        val eChatFragment = EChatFragment()
        val accountFragment = AccountFragment()

        setCurrentFragment(walletFragment)

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            this.isChatFragmentLoaded = false
            when(item.itemId){
                R.id.wallet -> setCurrentFragment(walletFragment)
                R.id.transactions -> setCurrentFragment(transactionFragment)
                R.id.scanQRCode -> setCurrentFragment(scanQRCodeFragment)
                R.id.eChat -> {
                    setCurrentFragment(eChatFragment)
                    this.isChatFragmentLoaded = true
                    this.unReadCount = 0
                    this.removeBadge()
                }
                R.id.account -> setCurrentFragment(accountFragment)
            }
            true
        }
    }

    private fun setCurrentFragment(fragment: Fragment){
        supportFragmentManager.beginTransaction().apply {
            replace(R.id.fragmentContainerInMainActivity,fragment)
            commit()
        }
    }

    private fun showBadge() {
        try{
//            removeBadge()
//            val itemView: BottomNavigationItemView = binding.bottomNavigation.findViewById(R.id.eChat)
//            val badge: View = LayoutInflater.from(this)
//                .inflate(R.layout.message_badge,binding.bottomNavigation , false)
//            val text: TextView = badge.findViewById(R.id.message_badge_bn)
//            text.text = if(unReadCount > 99){
//                  "99+"
//            }
//            else{
//                 unReadCount.toString()
//            }
//            itemView.addView(badge)
        }
        catch (e : Exception){

        }

    }





    private fun removeBadge() {
        try{
//            val itemView: BottomNavigationItemView =
//                binding.bottomNavigation.findViewById(R.id.eChat)
//            if (itemView.childCount == 3) {
//                itemView.removeViewAt(2)
//            }
        }
        catch (e: Exception){

        }
    }

    private fun sideNavigationDrawerListeners(){
        binding.apply{
            drawerNavView.setNavigationItemSelectedListener { menuItem ->
                when (menuItem.itemId) {

                    R.id.nav_e_wallet ->{
                        loadWalletFragment()
                        drawerLayout.close()
                        true
                    }

                    R.id.nav_notifications ->{
                        startActivity(Intent(this@MainActivity, NotificationsActivity::class.java))
                        drawerLayout.close()
                        true
                    }

                    R.id.nav_transactions ->{
                        loadTransactionsFragment()
                        drawerLayout.close()
                        false
                    }

                    R.id.nav_account_settings ->{
                        loadAccountFragment()
                        drawerLayout.close()
                        false
                    }

                    R.id.nav_chat ->{
                        loadChatFragment()
                        drawerLayout.close()
                        false
                    }

                    R.id.nav_qr_scan ->{
                        loadQRCodeFragment()
                        drawerLayout.close()
                        false
                    }

                    R.id.nav_logout ->{
                        startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                        AppPreferences.clearLoginInfo(this@MainActivity)
                        finishAffinity()
                        drawerLayout.close()
                        false
                    }else ->{
                        false
                    }
                }
            }
        }
    }


    private fun loadQRCodeFragment(){
        binding.bottomNavigation.selectedItemId = R.id.scanQRCode
    }

    private fun loadWalletFragment(){
        binding.bottomNavigation.selectedItemId = R.id.wallet
    }

    private fun loadChatFragment(){
        binding.bottomNavigation.selectedItemId = R.id.eChat
    }

    fun loadTransactionsFragment(){
        binding.bottomNavigation.selectedItemId = R.id.transactions
    }

    private fun loadAccountFragment(){
        binding.bottomNavigation.selectedItemId = R.id.account
    }

    fun loadDrawer(){
        binding.drawerLayout.openDrawer(GravityCompat.START)
    }

    override fun onBackPressed() {
        if(binding.bottomNavigation.selectedItemId == R.id.wallet){
        super.onBackPressed()
        }else{
            binding.bottomNavigation.selectedItemId = R.id.wallet
        }
    }

}