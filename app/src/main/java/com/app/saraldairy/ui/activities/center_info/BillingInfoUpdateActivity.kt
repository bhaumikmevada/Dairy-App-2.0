package com.app.saraldairy.ui.activities.center_info

import android.os.Bundle
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityBillingInfoUpdateBinding
import com.app.saraldairy.ui.activities.BaseActivity

class BillingInfoUpdateActivity : BaseActivity() {

    private lateinit var binding : ActivityBillingInfoUpdateBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBillingInfoUpdateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.update_billing_info)
    }
    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
    }
}