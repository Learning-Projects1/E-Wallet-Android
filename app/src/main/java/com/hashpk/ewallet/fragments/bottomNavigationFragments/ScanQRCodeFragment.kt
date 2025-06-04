package com.hashpk.ewallet.fragments.bottomNavigationFragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
//import com.budiyev.android.codescanner.CodeScanner
import com.hashpk.ewallet.activities.MainActivity
import com.hashpk.ewallet.activities.walletTransferActivities.GettingReceiverAccountNumberActivity
import com.hashpk.ewallet.activities.walletTransferActivities.ScanQRCodeActivity
import com.hashpk.ewallet.databinding.FragmentScanQRCodeBinding

class ScanQRCodeFragment : Fragment() {

    private lateinit var binding : FragmentScanQRCodeBinding
    private lateinit var context : MainActivity


    override fun onAttach(context: Context) {
        super.onAttach(context)
        this.context = context as MainActivity
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentScanQRCodeBinding.inflate(layoutInflater)

        setOnClickListeners()

        return binding.root
    }

    private fun setOnClickListeners(){
        binding.apply {
            buttonScan.setOnClickListener {
                context.startActivity(Intent(context, ScanQRCodeActivity::class.java))
            }
            buttonEnterAccountNumber.setOnClickListener {
                context.startActivity(Intent(context, GettingReceiverAccountNumberActivity::class.java))
            }
            binding.buttonMenu.setOnClickListener {
                context.loadDrawer()
            }
        }
    }
}