package com.app.saraldairy.ui.activities.center_info

import android.os.Bundle
import android.view.View
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityUpdateExtraPaymentBinding
import com.app.saraldairy.ui.activities.BaseActivity

class UpdateExtraPaymentActivity : BaseActivity() {

    private lateinit var binding : ActivityUpdateExtraPaymentBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUpdateExtraPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.update_extra_payment)
        binding.layoutToolbar.ivDelete.visibility = View.VISIBLE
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