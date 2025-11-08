package com.app.saraldairy.ui.activities.farmers

import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityFarmerSelectorBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.FarmerListAdapter

class FarmerSelectorActivity : BaseActivity() {

    private lateinit var binding : ActivityFarmerSelectorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFarmerSelectorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.farmer_selector)
        binding.rvFarmerList.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)
    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
    }
}