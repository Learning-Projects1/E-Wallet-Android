package com.hashpk.ewallet.activities.profileActivities

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.hashpk.ewallet.R
import com.hashpk.ewallet.activities.authenticationActivities.LoginActivity
import com.hashpk.ewallet.api.RetrofitClient
import com.hashpk.ewallet.databinding.ActivityUpdateProfileBinding
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.helpers.ErrorBottomSheet
import com.hashpk.ewallet.helpers.LoadingDialog
import com.hashpk.ewallet.models.apiResponseModels.CommonStatusCodeMessageResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.util.*

class UpdateProfileActivity : AppCompatActivity() {

    private lateinit var binding : ActivityUpdateProfileBinding

    private var userDob : String ?=null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUpdateProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setDataToViews()

        setOnClickListeners()
    }

    private fun setDataToViews() {
        binding.apply {

            try{
                Glide.with(this@UpdateProfileActivity)
                    .load(AppPreferences.getUserProfileImage(this@UpdateProfileActivity))
                    .placeholder(R.color.grey_300)
                    .error(R.color.grey_300)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .skipMemoryCache(true)
                    .into(profileImage)
            }catch (e:Exception){}

            etFirstName.setText(AppPreferences.getUserFirstName(this@UpdateProfileActivity))
            etLastName.setText(AppPreferences.getUserLastName(this@UpdateProfileActivity))
            etCNIC.setText(AppPreferences.getUserCNIC(this@UpdateProfileActivity))
            tvDob.text = AppPreferences.getUserDob(this@UpdateProfileActivity)
            etAge.setText(AppPreferences.getUserAge(this@UpdateProfileActivity))
            etAboutMe.setText(AppPreferences.getUserAboutMeData(this@UpdateProfileActivity))
            etStreet.setText(AppPreferences.getUserStreet(this@UpdateProfileActivity))
            etCity.setText(AppPreferences.getUserCity(this@UpdateProfileActivity))
            etState.setText(AppPreferences.getUserState(this@UpdateProfileActivity))
            etZip.setText(AppPreferences.getUserZipCode(this@UpdateProfileActivity))
            etCountry.setText(AppPreferences.getUserCountry(this@UpdateProfileActivity))

        }
    }

    private fun setOnClickListeners() {
        binding.apply {

            tvDob.setOnClickListener {
                datePickerDialog(tvDob)
            }


            profileImageLayout.setOnClickListener {
                getProfileImage()
            }

            buttonUpdateProfile.setOnClickListener {
                updateProfileData()
            }

            buttonBack.setOnClickListener {
                onBackPressed()
            }

        }
    }

    private fun updateProfileData(){
        binding.apply{
            val loadingDialog = LoadingDialog(this@UpdateProfileActivity)

            if (
                etFirstName.text.isEmpty() ||
                etLastName.text.isEmpty() ||
                tvDob.text.isEmpty() ||
                etAge.text.isEmpty() ||
                etAboutMe.text.isEmpty() ||
                etStreet.text.isEmpty() ||
                etCity.text.isEmpty() ||
                etState.text.isEmpty() ||
                etCountry.text.isEmpty()
            ){
                ErrorBottomSheet.loadSheet(this@UpdateProfileActivity, "Please fill all the fields.")
                return
            }


            loadingDialog.showDialog()

            RetrofitClient.getClient(this@UpdateProfileActivity).updateUserProfile(
                etFirstName.text.toString(),
                etLastName.text.toString(),
                userDob.toString(),
                etAge.text.toString(),
                etAboutMe.text.toString(),
                "3345.3453",
                "34.53.4534534",
                etZip.text.toString(),
                etStreet.text.toString(),
                etCity.text.toString(),
                etState.text.toString(),
                etCountry.text.toString()
            ).enqueue(object : Callback<CommonStatusCodeMessageResponse> {
                override fun onResponse(
                    call: Call<CommonStatusCodeMessageResponse>,
                    response: Response<CommonStatusCodeMessageResponse>
                ) {

                    loadingDialog.dismissDialog()

                    if(response.isSuccessful && response.body()?.successful == true){

                        Toast.makeText(this@UpdateProfileActivity, "Profile updated successfully.", Toast.LENGTH_SHORT).show()
                        updatePreferences()
                    }else if(response.isSuccessful && response.body()?.code == "401"){
                        Toast.makeText(this@UpdateProfileActivity, "Session expired.", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this@UpdateProfileActivity, LoginActivity::class.java))
                        AppPreferences.clearLoginInfo(this@UpdateProfileActivity)
                        finishAffinity()
                    }else{
                        ErrorBottomSheet.loadSheet(this@UpdateProfileActivity, "Something went wrong.")
                    }
                }

                override fun onFailure(call: Call<CommonStatusCodeMessageResponse>, t: Throwable) {
                    ErrorBottomSheet.loadSheet(this@UpdateProfileActivity, "Server is not responding.")
                    loadingDialog.dismissDialog()
                }

            })
        }
    }

    private fun updatePreferences() {
        binding.apply{
            AppPreferences.updateProfile(this@UpdateProfileActivity,
                etFirstName.text.toString(),
                etLastName.text.toString(),
                tvDob.text.toString(),
                etAge.text.toString(),
                etAboutMe.text.toString(),
                etStreet.text.toString(),
                etState.text.toString(),
                etZip.text.toString(),
                etCountry.text.toString()
            )
        }
    }

    private fun getProfileImage(){
        if(this@UpdateProfileActivity.checkSelfPermission( Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED){
            getImageFromGallery()
        }
        else{
            requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    @SuppressLint("IntentReset")
    private fun getImageFromGallery() {
        val intent1 = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI)
        intent1.type = "image/*"
        intent1.putExtra("aspectX", 1)
        intent1.putExtra("aspectY", 1)
        galleryImagesResultLauncher.launch(intent1)
    }

    @SuppressLint("SetTextI18n")
    private fun datePickerDialog(setDate: TextView) {

        val dob = Calendar.getInstance()
        val currentDateTime = Calendar.getInstance()
        val startYear = currentDateTime.get(Calendar.YEAR)
        val startMonth = currentDateTime.get(Calendar.MONTH)
        val startDay = currentDateTime.get(Calendar.DAY_OF_MONTH)


        val datePicker = DatePickerDialog(
            this, { _, year, month, day ->


                var selectedMonth = (month + 1).toString()

                if ((month + 1) < 10) {
                    selectedMonth = "0$selectedMonth"
                }

                val mDay = if (day < 10) {
                    "0$day"
                } else {
                    "$day"
                }

                setDate.text = "$mDay-$selectedMonth-$year"
                userDob = "$mDay-$selectedMonth-$year"
                setDate.setTextColor(resources.getColor(R.color.grey_900, theme))


                dob.set(year, month, day)

                val age = currentDateTime[Calendar.YEAR] - dob[Calendar.YEAR]

                binding.etAge.setText("$age")



            },
            startYear, startMonth, startDay)


        val minDateLimiter = Calendar.getInstance()
        minDateLimiter.set(
            1950,
            1,
            1
        )

        val maxDateLimiter = Calendar.getInstance()
        maxDateLimiter.set(
            currentDateTime.get(Calendar.YEAR),
            currentDateTime.get(Calendar.MONTH),
            currentDateTime.get(Calendar.DAY_OF_MONTH)
        )


        datePicker.datePicker.minDate = minDateLimiter.timeInMillis
        datePicker.datePicker.maxDate = maxDateLimiter.timeInMillis

        datePicker.show()

    }


    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        if (isGranted) {
            getImageFromGallery()
        }
    }

    private val galleryImagesResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // There are no request codes
            if (result.data != null) {
                val data: Intent = result.data!!
                val imageURI = data.data!!


                /*binding.profileImage.visibility = View.VISIBLE
                binding.profileImage.setImageURI(data.data) // handle chosen image*/

                val profileBitmap = MediaStore.Images.Media.getBitmap(this.contentResolver, imageURI)


                var profileBytesArray : ByteArray ?= null

                if(profileBitmap!=null){
                    val bos = ByteArrayOutputStream()
                    profileBitmap.compress(Bitmap.CompressFormat.JPEG, 100, bos)
                    profileBytesArray = bos.toByteArray()
                }

                val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)

                profileBytesArray?.let { RequestBody.create(MultipartBody.FORM, it) }?.let {
                    requestBody.addFormDataPart("profile_image", "profileImage",
                        it
                    )
                }

                binding.progressProfileImage.visibility = View.VISIBLE

                RetrofitClient.getClient(this@UpdateProfileActivity).uploadProfileImage(requestBody.build())
                    .enqueue(object : Callback<CommonStatusCodeMessageResponse> {
                        override fun onResponse(
                            call: Call<CommonStatusCodeMessageResponse>,
                            response: Response<CommonStatusCodeMessageResponse>
                        ) {
                            binding.progressProfileImage.visibility = View.GONE

                            if(response.isSuccessful && response.body()?.successful == true){
                                binding.profileImage.visibility = View.VISIBLE
                                binding.profileImage.setImageURI(data.data) // handle chosen image
                            }else{
                                ErrorBottomSheet.loadSheet(this@UpdateProfileActivity, "Unable to upload profile image.")
                            }
                        }

                        override fun onFailure(
                            call: Call<CommonStatusCodeMessageResponse>,
                            t: Throwable
                        ) {
                            binding.progressProfileImage.visibility = View.GONE
                            ErrorBottomSheet.loadSheet(this@UpdateProfileActivity, "Server is not responding.")

                        }

                    })
            }
        }
    }

}