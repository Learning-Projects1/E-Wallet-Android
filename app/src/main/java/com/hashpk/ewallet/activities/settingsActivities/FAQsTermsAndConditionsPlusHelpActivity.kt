package com.hashpk.ewallet.activities.settingsActivities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import com.hashpk.ewallet.R
import com.hashpk.ewallet.databinding.ActivityFaqsTermsAndConditionsPlusHelpBinding
import com.hashpk.ewallet.helpers.Constants

class FAQsTermsAndConditionsPlusHelpActivity : AppCompatActivity() {

    private lateinit var binding : ActivityFaqsTermsAndConditionsPlusHelpBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFaqsTermsAndConditionsPlusHelpBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setDataToViews()

        setOnClickListeners()
    }

    private fun setDataToViews() {
        binding.apply{
            if (intent.getBooleanExtra(Constants.isForFAQS, false)) {
                tvActivityHeading.text = "FAQs"
                faqsLayout.visibility = View.VISIBLE
            }else if(intent.getBooleanExtra(Constants.isForTAndC, false)){
                tvActivityHeading.text = "Terms & Conditions"
                termsAndConditionsLayout.visibility = View.VISIBLE
            }else if(intent.getBooleanExtra(Constants.isForHelp, false)){
                tvActivityHeading.text = "Help"
                helpLayout.visibility = View.VISIBLE
            }
        }
    }

    private fun setOnClickListeners() {
        binding.apply {
            buttonBack.setOnClickListener {
                onBackPressed()
            }
        }
    }
}