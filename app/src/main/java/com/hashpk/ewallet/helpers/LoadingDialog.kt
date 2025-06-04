package com.hashpk.ewallet.helpers

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import com.hashpk.ewallet.R

class LoadingDialog(context: Context) : Dialog(context, R.style.loadingDialogStyle) {

    private val context1 = context as Activity

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.progress_loader_dialog)
        setCancelable(false)


    }

    fun dismissDialog(){
        if(this.isShowing && !this.context1.isFinishing){
            try{
                this.dismiss()
            }catch (e:Exception){}
        }
    }

    fun showDialog(){
        if(!this.isShowing && !this.context1.isFinishing){
            try{
                this.show()
            }catch (e:Exception){ }
        }
    }

}