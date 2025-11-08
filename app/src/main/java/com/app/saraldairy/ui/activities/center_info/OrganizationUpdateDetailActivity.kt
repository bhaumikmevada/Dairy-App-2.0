package com.app.saraldairy.ui.activities.center_info

import android.os.Bundle
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityOrganizationUpdateDetailBinding
import com.app.saraldairy.ui.activities.BaseActivity

class OrganizationUpdateDetailActivity : BaseActivity() {

    private lateinit var binding : ActivityOrganizationUpdateDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrganizationUpdateDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.edit_organisation_details)
    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
    }

}