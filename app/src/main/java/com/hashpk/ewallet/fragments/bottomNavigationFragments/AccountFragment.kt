package com.hashpk.ewallet.fragments.bottomNavigationFragments

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.hashpk.ewallet.R
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.activities.forgetPasswordActivities.ResetPasswordActivity
import com.hashpk.ewallet.activities.forgetWalletPinActivities.ResetWalletPinActivity
import com.hashpk.ewallet.activities.forgetWalletPinActivities.SendForgetWalletPinActivity
import com.hashpk.ewallet.activities.linkedCardActivities.LinkedCardMainActivity
import com.hashpk.ewallet.activities.profileActivities.UpdateProfileActivity
import com.hashpk.ewallet.activities.settingsActivities.AccountDetailsActivity
import com.hashpk.ewallet.activities.settingsActivities.FAQsTermsAndConditionsPlusHelpActivity
import com.hashpk.ewallet.databinding.DisplayQrCodeDialogLayoutBinding
import com.hashpk.ewallet.databinding.FragmentAccountBinding
import com.hashpk.ewallet.helpers.AppPreferences
import com.hashpk.ewallet.helpers.Constants
import com.hashpk.ewallet.helpers.VerifyWalletPinBottomSheet
import java.util.*
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import androidx.core.graphics.scale


class AccountFragment : Fragment() {

    private lateinit var binding : FragmentAccountBinding
    private lateinit var context : MainActivity

    override fun onAttach(context: Context) {
        super.onAttach(context)
        this.context = context as MainActivity
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentAccountBinding.inflate(layoutInflater,container,false)


        setDataToViews()

        setOnClickListeners()


        return binding.root
    }

    override fun onResume() {
        super.onResume()
        setDataToViews()
    }

    @SuppressLint("SetTextI18n")
    private fun setDataToViews() {
        binding.apply{
            try {
                Glide.with(this@AccountFragment)
                    .load(AppPreferences.getUserProfileImage(context))
                    .placeholder(R.drawable.ic_round_person_24)
                    .error(R.drawable.ic_round_person_24)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .skipMemoryCache(true)
                    .into(profileImage)
            }catch (e:Exception){}

            tvUserName.text = "${AppPreferences.getUserFirstName(context) ?: ""} ${AppPreferences.getUserLastName(context) ?: ""}"
            tvPhoneNumber.text = AppPreferences.getUserPhoneNumber(context)
        }
    }

    private fun setOnClickListeners() {
        binding.apply {

            buttonMenu.setOnClickListener {
                context.loadDrawer()
            }

            linkedCardLayout.setOnClickListener {
                startActivity(Intent(context, LinkedCardMainActivity::class.java))
            }

            profileCardLayout.setOnClickListener {
                startActivity(Intent(context, UpdateProfileActivity::class.java))
            }

            accountLayout.setOnClickListener{
                startActivity(Intent(context, AccountDetailsActivity::class.java))
            }

            buttonQRCode.setOnClickListener {
                generateQRCode()
            }

            changePasswordLayout.setOnClickListener {
                val intent = Intent(context, ResetPasswordActivity::class.java)
                intent.putExtra(Constants.isForSimpleResetPassword,true)
                startActivity(intent)
            }

            changeWalletPinLayout.setOnClickListener {
//                VerifyWalletPinBottomSheet.loadSheet(context) {
//                    startActivity(Intent(context,ResetWalletPinActivity::class.java))
//                }
                val intent = Intent(context, SendForgetWalletPinActivity::class.java)
                intent.putExtra(Constants.isSimpleResetWallet, true)
                startActivity(intent)
            }

            faqsLayout.setOnClickListener {
                val intent = Intent(context, FAQsTermsAndConditionsPlusHelpActivity::class.java)
                intent.putExtra(Constants.isForFAQS,true)
                startActivity(intent)
            }

            termsAndConditionsLayout.setOnClickListener {
                val intent = Intent(context, FAQsTermsAndConditionsPlusHelpActivity::class.java)
                intent.putExtra(Constants.isForTAndC,true)
                startActivity(intent)
            }

            helpLayout.setOnClickListener {
                val intent = Intent(context, FAQsTermsAndConditionsPlusHelpActivity::class.java)
                intent.putExtra(Constants.isForHelp,true)
                startActivity(intent)
            }



        }
    }

    private fun generateQRCode() {
        if(!AppPreferences.getUserPhoneNumber(context).isNullOrEmpty()){
            val content = AppPreferences.getUserPhoneNumber(context)

            val hintMap: Hashtable<EncodeHintType, ErrorCorrectionLevel> = Hashtable<EncodeHintType, ErrorCorrectionLevel>()
            hintMap[EncodeHintType.ERROR_CORRECTION] = ErrorCorrectionLevel.H // H = 30% damage

            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, 512, 512,hintMap)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val qrBitmap = createBitmap(width, height, Bitmap.Config.RGB_565)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    qrBitmap[x, y] = if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE
                }
            }



            /**Merging QR bitmap with logo*/
            val logoBitmap =ContextCompat.getDrawable(context,R.drawable.logo_with_white_circle)!!.toBitmap(width, height)
            /*val combined = Bitmap.createBitmap(512, 512, Bitmap.Config.RGB_565)
            val canvas = Canvas(combined)
            val canvasWidth = canvas.width
            val canvasHeight = canvas.height
            canvas.drawBitmap(qrBitmap, Matrix(), null)

            val resizeLogo = Bitmap.createScaledBitmap(logoBitmap, 512 / 5, 512 / 5, true)
            val centreX = ((canvasWidth - resizeLogo.width) / 2).toFloat()
            val centreY = ((canvasHeight - resizeLogo.height) / 2).toFloat()
            canvas.drawBitmap(resizeLogo, centreX, centreY, null)*/

            val combined = Bitmap.createBitmap(qrBitmap.width, qrBitmap.height, qrBitmap.config ?: Bitmap.Config.ARGB_8888)
            val canvas = Canvas(combined)
            val canvasWidth = canvas.width
            val canvasHeight = canvas.height
            canvas.drawBitmap(qrBitmap, Matrix(), null)

            val resizeLogo =
                logoBitmap.scale(canvasWidth / 5, canvasHeight / 5)
            val centreX = ((canvasWidth - resizeLogo.width) / 2).toFloat()
            val centreY = ((canvasHeight - resizeLogo.height) / 2).toFloat()
            canvas.drawBitmap(resizeLogo, centreX, centreY, null)

            showQRCodeDialog(combined)
        }
    }

    private fun showQRCodeDialog(bitmap: Bitmap) {
        val binding = DisplayQrCodeDialogLayoutBinding.inflate(LayoutInflater.from(context))
        val dialog = Dialog(context)
        dialog.setContentView(binding.root)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setCancelable(true)

        val width = (resources.displayMetrics.widthPixels * (7/2)) /4

        val params = LinearLayout.LayoutParams(width,width)
        binding.imageQRCode.layoutParams = params
        binding.imageQRCode.setImageBitmap(bitmap)

        dialog.show()
    }

}