package com.app.saraldairy.ui.activities.reports

import android.content.Intent
import android.os.Bundle
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityReportBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.reports.collections.CollectionCenterWiseReportActivity
import com.app.saraldairy.ui.activities.reports.collections.CollectionDateWiseReportActivity
import com.app.saraldairy.ui.activities.reports.collections.CollectionFarmerWiseReportActivity
import com.app.saraldairy.ui.activities.reports.collections.DateCenterReportActivity
import com.app.saraldairy.ui.activities.reports.collections.ShiftReportActivity
import com.app.saraldairy.ui.activities.reports.masters.CenterListActivity
import com.app.saraldairy.ui.activities.reports.masters.FarmerListReportActivity
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.PreferenceUtils

class ReportActivity : BaseActivity() {

    private lateinit var binding : ActivityReportBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.report)
    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.tvShiftReport.setOnClickListener {
            startActivity(Intent(this,ShiftReportActivity::class.java))
        }

        binding.tvCollectionDateWise.setOnClickListener {
            startActivity(Intent(this, DateCenterReportActivity::class.java))
//            startActivity(Intent(this, CollectionDateWiseReportActivity::class.java))
        }
        binding.tvCollectionCenterWise.setOnClickListener {
            startActivity(Intent(this, CollectionCenterWiseReportActivity::class.java))
        }

        binding.tvCollectionFarmerWise.setOnClickListener {
            PreferenceUtils.removeKey(AppConstants.PREF_SELECTED_FARMER)
            PreferenceUtils.removeKey(AppConstants.PREF_SELECTED_FARMER_IS_ALL)
            startActivity(Intent(this,CollectionFarmerWiseReportActivity::class.java))
        }

        binding.tvCenterList.setOnClickListener {
            startActivity(Intent(this,CenterListActivity::class.java))
        }

        binding.tvFarmerList.setOnClickListener {
            startActivity(Intent(this,FarmerListReportActivity::class.java))
        }

    }

}