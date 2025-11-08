package com.app.saraldairy.ui.activities.permission_management.role_management

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityRoleUserListBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.RoleUserListAdapter

class RoleUserListActivity : BaseActivity() {

    private lateinit var binding : ActivityRoleUserListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoleUserListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.user_list)
        binding.rvRoleUserList.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.rvRoleUserList.adapter = RoleUserListAdapter(this)

    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

    }

}