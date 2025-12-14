package com.app.saraldairy.ui.activities.reports.masters

import android.content.Intent
import android.os.Bundle
import android.util.Log
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityFarmerListReportBinding
import com.app.saraldairy.models.GetAllSocietyListModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.center_info.CenterSelectionActivity
import com.google.common.reflect.TypeToken
import com.google.gson.Gson

class FarmerListReportActivity : BaseActivity() {

    private lateinit var binding : ActivityFarmerListReportBinding
    private val REQUEST_CODE_SELECTED_CENTER = 1001
    private var centerList : ArrayList<GetAllSocietyListModel.GetAllSocietyData> = ArrayList()
    private var centerIds : String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFarmerListReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.farmer_list)

    }

    private fun setListeners(){

        binding.tvCenters.setOnClickListener {
            val intent = Intent(this, CenterSelectionActivity::class.java)
            intent.putExtra("type","collection_report")
            startActivityForResult(intent,REQUEST_CODE_SELECTED_CENTER)
        }

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if(requestCode == REQUEST_CODE_SELECTED_CENTER && resultCode == RESULT_OK){
            val selectedCenterJson = data?.getStringExtra("selected_centers")
            val isAllSelected = data?.getBooleanExtra("is_all_selected", false)

            val type = object : TypeToken<ArrayList<GetAllSocietyListModel.GetAllSocietyData>>() {}.type
            centerList = Gson().fromJson(selectedCenterJson,type)
            val centerNames = centerList.joinToString(", ") { it.Society }
            centerIds = centerList.joinToString(", ") { it.SDId.toString() }
            binding.tvCenters.text = centerNames
            Log.d("TAG", "onActivityResult : $selectedCenterJson")
            Log.d("TAG", "onActivityResult selectedCenterIds : $centerIds")
        }
    }

}