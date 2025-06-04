package com.hashpk.ewallet.helpers

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.view.LayoutInflater
import android.widget.ImageButton
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.hashpk.ewallet.R

object ErrorBottomSheet {

    @SuppressLint("InflateParams")
    fun loadSheet(context: Context, message: String){

        val context1 = context as Activity
       if(!context1.isFinishing || !context1.isDestroyed) {
            val dialog = BottomSheetDialog(context, R.style.BottomSheetDialogTheme)
            val view =
                LayoutInflater.from(context).inflate(R.layout.error_bottom_sheet_layout, null)
            val btnClose = view.findViewById<ImageButton>(R.id.idBtnDismiss)
            val tvText = view.findViewById<TextView>(R.id.tvErrorTextInBottomSheet)

            tvText.text = message

            btnClose.setOnClickListener {
                dialog.dismiss()
            }
            dialog.setCancelable(true)
            dialog.setContentView(view)
            dialog.show()
        }
    }
}