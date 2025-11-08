package com.app.saraldairy.ui.activities.permission_management.user_management

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityUserListBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.permission_management.user_management.model.GetUserRightsModel
import com.app.saraldairy.ui.adapters.UserManagementListAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils

class UserListActivity : BaseActivity() {

    private lateinit var binding : ActivityUserListBinding
    private lateinit var adapter: UserManagementListAdapter
    private var list : ArrayList<GetUserRightsModel.Data.UserRight> = arrayListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        observeGetUserRights()

    }

    override fun onResume() {
        super.onResume()

        if(CommonUtils.checkInternet(this)){
            getUserRights()
        }else{
            ToastUtils.showNoInternetToast(this)
        }
    }

    private fun getUserRights(){
        userViewModel.getUserRights(this,
            PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID))
    }

    private fun observeGetUserRights(){
        userViewModel.getUserRightsResult.observe(this){response->

            if(response.issuccessful){

                if(response.data.userRights.isNotEmpty()){

                    list.clear()
                    list.addAll(response.data.userRights)
                    binding.rvUserList.visibility = View.VISIBLE
                    binding.tvNoDataFound.visibility = View.GONE
                    adapter = UserManagementListAdapter(this,list)
                    binding.rvUserList.adapter = adapter

                }else{
                    binding.rvUserList.visibility = View.GONE
                    binding.tvNoDataFound.visibility = View.VISIBLE
                }

            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }
    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.user_management)
        binding.layoutToolbar.ivAdd.visibility = View.VISIBLE
        binding.rvUserList.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)

    }

    private fun setListeners(){

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                adapter.filterList(s.toString())
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }
        })

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.layoutToolbar.ivAdd.setOnClickListener {
            startActivity(Intent(this,AddUserManagementActivity::class.java)
                .putExtra("type","add")
                .putExtra("user_id",""))
        }
    }
}