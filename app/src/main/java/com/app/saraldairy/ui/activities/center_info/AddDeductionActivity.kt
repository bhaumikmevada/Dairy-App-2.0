package com.app.saraldairy.ui.activities.center_info

import android.os.Bundle
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityAddDeductionBinding
import com.app.saraldairy.ui.activities.BaseActivity

class AddDeductionActivity : BaseActivity() {

    private lateinit var binding : ActivityAddDeductionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddDeductionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.add_deduction)
        binding.spinnerDeductionType.searchableSpinner.setTitle(getString(R.string.deduction_type))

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