package com.app.saraldairy.ui.activities.center_info

import android.content.Intent
import android.os.Bundle
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityOrganizationInfoBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.permission_management.role_management.RoleListActivity
import com.app.saraldairy.ui.activities.permission_management.user_management.UserListActivity

class OrganizationInfoActivity : BaseActivity() {

    private lateinit var binding : ActivityOrganizationInfoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrganizationInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.organisation)
    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.llUserManagement.setOnClickListener {
            startActivity(Intent(this,UserListActivity::class.java))
        }
        binding.llRoleManagement.setOnClickListener {
            startActivity(Intent(this,RoleListActivity::class.java))
        }

        binding.tvEditOrganisation.setOnClickListener {
            startActivity(Intent(this,OrganizationUpdateDetailActivity :: class.java))
        }

        binding.tvEditBillingInfo.setOnClickListener {
            startActivity(Intent(this,BillingInfoUpdateActivity::class.java))
        }

    }
}