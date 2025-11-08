package com.app.saraldairy.ui.activities.center_info

import android.os.Bundle
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityCenterUpdateBinding
import com.app.saraldairy.ui.activities.BaseActivity

class CenterUpdateActivity : BaseActivity() {

    private lateinit var binding : ActivityCenterUpdateBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCenterUpdateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.update_center_details)
    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

    }
}