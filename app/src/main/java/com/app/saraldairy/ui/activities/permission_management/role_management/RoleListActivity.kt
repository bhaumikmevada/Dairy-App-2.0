package com.app.saraldairy.ui.activities.permission_management.role_management

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityRoleListBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.RoleListAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils

class RoleListActivity : BaseActivity() {

    private lateinit var binding : ActivityRoleListBinding
    private lateinit var roleListAdapter: RoleListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoleListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        observeRoleList()

    }

    override fun onResume() {
        super.onResume()

        if(CommonUtils.checkInternet(this)){
            getRoleList()
        }else{
            ToastUtils.showNoInternetToast(this)
        }

    }

    private fun getRoleList(){

        val map = HashMap<String,String>()
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID)
        map["CompanyId"] = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID)
        rolesViewModel.getRoleList(this,map)
    }

    private fun observeRoleList(){
        rolesViewModel.roleListResult.observe(this){response->

            if(response.issuccessful){

                if(response.data.isNotEmpty()){
                    binding.rvRoleList.visibility = View.VISIBLE
                    binding.tvNoDataFound.visibility = View.GONE
                    roleListAdapter.setData(response.data)
                }else{
                    binding.rvRoleList.visibility = View.GONE
                    binding.tvNoDataFound.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.role_list)
        binding.layoutToolbar.ivAdd.visibility = View.VISIBLE
        binding.rvRoleList.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        roleListAdapter = RoleListAdapter(this)
        binding.rvRoleList.adapter = roleListAdapter
    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.layoutToolbar.ivAdd.setOnClickListener {
            startActivity(Intent(this,AddRoleActivity::class.java)
                .putExtra("type","add"))
        }

    }

}