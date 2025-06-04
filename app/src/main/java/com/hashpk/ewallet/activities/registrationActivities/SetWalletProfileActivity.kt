package com.hashpk.ewallet.activities.registrationActivities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import com.hashpk.ewallet.R
import com.hashpk.ewallet.activities.linkedCardActivities.AddNewCardActivity

class SetWalletProfileActivity : AppCompatActivity() {

    private var buttonNext : Button ?= null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_set_wallet_profile)

        initializeViews()

        setOnClickListeners()
    }

    private fun setOnClickListeners() {
        buttonNext?.setOnClickListener {
            startActivity(Intent(this@SetWalletProfileActivity, AddNewCardActivity::class.java))
        }
    }

    private fun initializeViews() {
        buttonNext = findViewById(R.id.buttonNextInSetWalletProfileActivity)
    }
}