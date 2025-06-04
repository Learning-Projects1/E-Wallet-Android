package com.hashpk.ewallet.activities.walletTransferActivities

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.os.Bundle
import android.provider.ContactsContract
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.adapters.walletTransferActivitiesAdapters.SyncedContactsAdapter
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityGettingReceiverAccountNumberBinding
import com.hashpk.ewallet.helpers.Constants
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.ExpireTheSession
import com.hashpk.ewallet.helpers.LoadingDialog
import com.hashpk.ewallet.models.apiResponseModels.SyncContactsDataModel
import com.hashpk.ewallet.models.apiResponseModels.SyncContactsResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class GettingReceiverAccountNumberActivity : AppCompatActivity() {

    private lateinit var binding : ActivityGettingReceiverAccountNumberBinding

    var phoneNumbersList = arrayListOf(String())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGettingReceiverAccountNumberBinding.inflate(layoutInflater)
        setContentView(binding.root)



        setOnClickListeners()

        if(this@GettingReceiverAccountNumberActivity.checkSelfPermission( Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED){
            getPhoneNumbers()
            syncContacts()
        }
        else{
            contactRequestPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    companion object{
        var receiverImageURL : String ?= null
        var receiverFullName : String ?= null
        var receiverAccountNumber : String ?= null
    }

    private fun setOnClickListeners() {
        binding.apply {

            buttonBack.setOnClickListener {
                onBackPressed()
            }

            buttonProceed.setOnClickListener {
                syncSingleContact()
            }

            buttonScanQRCode.setOnClickListener {
                val intent = Intent(this@GettingReceiverAccountNumberActivity, ScanQRCodeActivity::class.java)
                startActivity(intent)
                finish()
            }

            buttonGetContacts.setOnClickListener {
                if(this@GettingReceiverAccountNumberActivity.checkSelfPermission( Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED){
                    getPhoneNumbers()
                    syncContacts()
                }
                else{
                    contactRequestPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                }
            }

        }
    }

    @SuppressLint("Range")
    private fun getPhoneNumbers() {
        val phones: Cursor? = contentResolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null, null, null, null)

        // Loop Through All The Numbers
        while (phones?.moveToNext() == true) {
            var phoneNumber: String = phones.getString(phones.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER))

            // Cleanup the phone number
            phoneNumber = phoneNumber.replace("[()\\s-]+".toRegex(), "")

            if(phoneNumber.startsWith("+92") || phoneNumber.startsWith("03")){
                if(phoneNumber.startsWith("03")){
                    phoneNumbersList.add(phoneNumber.replaceRange(0,1,"+92"))
                }else{
                    phoneNumbersList.add(phoneNumber)
                }
            }
        }
        phones?.close()
    }


    private fun syncContacts(){
        binding.apply {
            if(phoneNumbersList.isNotEmpty()){

                val contacts = HashMap<String, ArrayList<String>>()
                contacts["contacts"] = phoneNumbersList

                binding.fetchContactsProgressBar.visibility = View.VISIBLE

                RetrofitClient.getClient(this@GettingReceiverAccountNumberActivity).syncContact(contacts)
                    .enqueue(object : Callback<SyncContactsResponse>{
                        override fun onResponse(
                            call: Call<SyncContactsResponse>,
                            response: Response<SyncContactsResponse>
                        ) {

                            binding.fetchContactsProgressBar.visibility = View.GONE

                            if(response.isSuccessful && response.body()?.code == 200){

                                setDataToRecyclerview(response.body()?.data!!)

                            }else if(response.isSuccessful && response.body()?.code == 401){
                                ExpireTheSession.make(this@GettingReceiverAccountNumberActivity)
                            }else if(response.isSuccessful && response.body()?.code == 404){
                                ErrorBottomSheet.loadSheet(this@GettingReceiverAccountNumberActivity, "Accounts not found in your contact list.")
                            }
                            else{
                                ErrorBottomSheet.loadSheet(this@GettingReceiverAccountNumberActivity, "Something went wrong.")
                            }
                        }

                        override fun onFailure(call: Call<SyncContactsResponse>, t: Throwable) {
                            ErrorBottomSheet.loadSheet(this@GettingReceiverAccountNumberActivity, "Server is not responding.")
                            binding.fetchContactsProgressBar.visibility = View.GONE
                        }

                    })
            }
        }
    }

    private fun syncSingleContact(){
        val loadingDialog = LoadingDialog(this@GettingReceiverAccountNumberActivity)
        binding.apply {

            if(etPhoneNumber.text.isEmpty()){
                ErrorBottomSheet.loadSheet(this@GettingReceiverAccountNumberActivity, "Please enter receiver wallet account number.")
                return
            }else if(etPhoneNumber.text.length < 10){
                ErrorBottomSheet.loadSheet(this@GettingReceiverAccountNumberActivity, "Invalid account number.")
                return
            }

            val contact = arrayListOf<String>()
            contact.add("+92${etPhoneNumber.text}")

            val contacts = HashMap<String, ArrayList<String>>()
            contacts["contacts"] = contact


            loadingDialog.showDialog()

            RetrofitClient.getClient(this@GettingReceiverAccountNumberActivity).syncContact(contacts)
                .enqueue(object : Callback<SyncContactsResponse>{
                    override fun onResponse(
                        call: Call<SyncContactsResponse>,
                        response: Response<SyncContactsResponse>
                    ) {
                        loadingDialog.dismissDialog()

                        if(response.isSuccessful && response.body()?.code == 200 && !response.body()?.data.isNullOrEmpty()){

                            startActivity(Intent(this@GettingReceiverAccountNumberActivity, WalletTransferGetAmountActivity::class.java))

                            receiverFullName = "${response.body()?.data?.get(0)?.profile?.firstName ?: ""} ${response.body()?.data?.get(0)?.profile?.lastName ?: ""}"
                            receiverAccountNumber = response.body()?.data?.get(0)?.profile?.phoneNumber
                            receiverImageURL = response.body()?.data?.get(0)?.profile?.profileImage

                        }else if(response.isSuccessful && response.body()?.code == 200 && response.body()?.data.isNullOrEmpty()){
                            ErrorBottomSheet.loadSheet(this@GettingReceiverAccountNumberActivity, "No wallet account exist against this phone number.")
                        } else if(response.isSuccessful && response.body()?.code == 401){
                            ExpireTheSession.make(this@GettingReceiverAccountNumberActivity)
                        }
                        else{
                            ErrorBottomSheet.loadSheet(this@GettingReceiverAccountNumberActivity, "Something went wrong.")
                        }
                    }

                    override fun onFailure(call: Call<SyncContactsResponse>, t: Throwable) {
                        ErrorBottomSheet.loadSheet(this@GettingReceiverAccountNumberActivity, "Server is not responding.")
                        loadingDialog.dismissDialog()
                    }

                })
        }
    }

    private fun setDataToRecyclerview(data: ArrayList<SyncContactsDataModel>) {
        binding.apply {
            contactRecyclerview.layoutManager = LinearLayoutManager(this@GettingReceiverAccountNumberActivity)
            contactRecyclerview.adapter = SyncedContactsAdapter(this@GettingReceiverAccountNumberActivity, data)
        }
    }


    private val contactRequestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        if (isGranted) {
            getPhoneNumbers()
            syncContacts()
        }else{
            Toast.makeText(this@GettingReceiverAccountNumberActivity, "Contacts permission is required.", Toast.LENGTH_SHORT).show()
        }
    }
}