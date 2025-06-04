package com.hashpk.ewallet.activities.walletTransferActivities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
//import com.budiyev.android.codescanner.AutoFocusMode
//import com.budiyev.android.codescanner.CodeScanner
//import com.budiyev.android.codescanner.DecodeCallback
//import com.budiyev.android.codescanner.ErrorCallback
//import com.budiyev.android.codescanner.ScanMode
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityScanQrcodeBinding
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.ExpireTheSession
import com.hashpk.ewallet.helpers.LoadingDialog
import com.hashpk.ewallet.models.apiResponseModels.SyncContactsResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ScanQRCodeActivity : AppCompatActivity() {

    private lateinit var binding : ActivityScanQrcodeBinding

//    private lateinit var codeScanner: CodeScanner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanQrcodeBinding.inflate(layoutInflater)
        setContentView(binding.root)


        if (ContextCompat.checkSelfPermission(this@ScanQRCodeActivity, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            cameraRequestPermissionLauncher.launch(Manifest.permission.CAMERA)
        } else {
//            startScanning()
        }

        setOnClickListeners()

    }

    private fun setOnClickListeners(){
        binding.apply {
            buttonBack.setOnClickListener {
                onBackPressed()
            }
        }
    }

//    private fun startScanning() {
//        // Parameters (default values)
//
//        codeScanner = CodeScanner(this@ScanQRCodeActivity, binding.scannerView)
//        codeScanner.camera = CodeScanner.CAMERA_BACK // or CAMERA_FRONT or specific camera id
//        codeScanner.formats = CodeScanner.ALL_FORMATS // list of type BarcodeFormat,
//        // ex. listOf(BarcodeFormat.QR_CODE)
//        codeScanner.autoFocusMode = AutoFocusMode.SAFE // or CONTINUOUS
//        codeScanner.scanMode = ScanMode.SINGLE // or CONTINUOUS or PREVIEW
//        codeScanner.isAutoFocusEnabled = true // Whether to enable auto focus or not
//        codeScanner.isFlashEnabled = false // Whether to enable flash or not
//
//        // Callbacks
//        codeScanner.decodeCallback = DecodeCallback {
//            runOnUiThread {
//                syncSingleContact(it.text)
//            }
//        }
//        codeScanner.errorCallback = ErrorCallback { // or ErrorCallback.SUPPRESS
//            runOnUiThread {
//                Toast.makeText(this@ScanQRCodeActivity, "Camera initialization error: ${it.message}",
//                    Toast.LENGTH_LONG).show()
//            }
//        }
//
//        binding.scannerView.setOnClickListener {
//            codeScanner.startPreview()
//        }
//    }

//    override fun onResume() {
//        super.onResume()
//        if(::codeScanner.isInitialized) {
//            codeScanner.startPreview()
//        }
//    }
//
//    override fun onPause() {
//        if(::codeScanner.isInitialized) {
//            codeScanner.releaseResources()
//        }
//        super.onPause()
//    }

    private fun syncSingleContact(accountNumber : String){
        val loadingDialog = LoadingDialog(this@ScanQRCodeActivity)
        binding.apply {

            if(!accountNumber.startsWith("+92") && accountNumber.length < 13){
                ErrorBottomSheet.loadSheet(this@ScanQRCodeActivity, "Invalid QR Code.")
                return
            }

            val contact = arrayListOf<String>()
            contact.add(accountNumber)

            val contacts = HashMap<String, ArrayList<String>>()
            contacts["contacts"] = contact


            loadingDialog.showDialog()

            RetrofitClient.getClient(this@ScanQRCodeActivity).syncContact(contacts)
                .enqueue(object : Callback<SyncContactsResponse> {
                    override fun onResponse(
                        call: Call<SyncContactsResponse>,
                        response: Response<SyncContactsResponse>
                    ) {
                        loadingDialog.dismissDialog()

                        if(response.isSuccessful && response.body()?.code == 200 && !response.body()?.data.isNullOrEmpty()){

                            startActivity(Intent(this@ScanQRCodeActivity, WalletTransferGetAmountActivity::class.java))

                            GettingReceiverAccountNumberActivity.receiverFullName = "${response.body()?.data?.get(0)?.profile?.firstName ?: ""} ${response.body()?.data?.get(0)?.profile?.lastName ?: ""}"
                            GettingReceiverAccountNumberActivity.receiverAccountNumber = response.body()?.data?.get(0)?.profile?.phoneNumber
                            GettingReceiverAccountNumberActivity.receiverImageURL = response.body()?.data?.get(0)?.profile?.profileImage

                        }else if(response.isSuccessful && response.body()?.code == 200 && response.body()?.data.isNullOrEmpty()){
                            ErrorBottomSheet.loadSheet(this@ScanQRCodeActivity, "No wallet account exist against this phone number.")
                        } else if(response.isSuccessful && response.body()?.code == 401){
                            ExpireTheSession.make(this@ScanQRCodeActivity)
                        }
                        else{
                            ErrorBottomSheet.loadSheet(this@ScanQRCodeActivity, "Something went wrong.")
                        }
                    }

                    override fun onFailure(call: Call<SyncContactsResponse>, t: Throwable) {
                        ErrorBottomSheet.loadSheet(this@ScanQRCodeActivity, "Server is not responding.")
                        loadingDialog.dismissDialog()
                    }

                })
        }
    }

    private val cameraRequestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        if (isGranted) {
//            startScanning()
        }else{
            Toast.makeText(this@ScanQRCodeActivity, "Camera permission is required.", Toast.LENGTH_SHORT).show()
        }
    }

}