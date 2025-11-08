package com.app.saraldairy.ui.activities.center_info

import android.os.Bundle
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityAddExtraPaymentBinding
import com.app.saraldairy.ui.activities.BaseActivity

class AddExtraPaymentActivity : BaseActivity() {

    private lateinit var binding : ActivityAddExtraPaymentBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddExtraPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.add_extra_payment)
        binding.spinnerDeductionType.searchableSpinner.setTitle(getString(R.string.extra_payment))

    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.etAmount.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && binding.etAmount.text.toString() == getString(R.string.amount_hint_0)) {
                binding.etAmount.setText("") // Clear placeholder
            } else if (!hasFocus && binding.etAmount.text.toString().isEmpty()) {
                binding.etAmount.setText(getString(R.string.amount_hint_0)) // Reset placeholder
            }
        }

    }
}