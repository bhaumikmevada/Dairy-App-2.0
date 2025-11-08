package com.app.saraldairy.ui.activities.farmers

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityFarmerSelectBinding
import com.app.saraldairy.models.GetAllFarmerModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.FarmerListAdapter
import com.app.saraldairy.ui.adapters.FarmerListSelectAdapter
import com.app.saraldairy.ui.adapters.FarmerSelectAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.google.gson.Gson


class FarmerSelectActivity : BaseActivity() {

    private lateinit var binding : ActivityFarmerSelectBinding
    private var farmerList = arrayListOf<GetAllFarmerModel.Data.FarmersList>()
    private lateinit var farmerAdapter : FarmerListSelectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFarmerSelectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        observeAllFarmerListApi()

        if(CommonUtils.checkInternet(this)){
            getAllFarmerList()
        }else{
            ToastUtils.showNoInternetToast(this)
        }

    }

    private fun observeAllFarmerListApi(){
        farmerViewModel.getAllFarmerListResult.observe(this) { response ->
            if (response.issuccessful) {

                if(response.data.farmersList.isNotEmpty()){
                    farmerList.clear()
                    farmerList.addAll(response.data.farmersList)
                    binding.tvSelectTotal.text = "${response.data.farmersCount.TotalFarmer.toString()}/0"
                    binding.rvFarmSelect.visibility = View.VISIBLE
                    binding.tvNoDataFound.visibility = View.GONE
                    farmerAdapter = FarmerListSelectAdapter(this,farmerList){count,selectedFarmers->
                        binding.tvSelectTotal.text = "${response.data.farmersCount.TotalFarmer}/$count"
                    }
                    binding.rvFarmSelect.adapter = farmerAdapter
                }else {
                    binding.rvFarmSelect.visibility = View.GONE
                    binding.tvNoDataFound.visibility = View.VISIBLE
                }
            } else {
                ToastUtils.errorToast(this, response.message)
            }
        }
    }

    private fun getAllFarmerList(){
        var map = HashMap<String,String>()
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID)
        farmerViewModel.getAllFarmerList(this,map)
    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.select_farmers)
        binding.rvFarmSelect.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.rvFarmSelect.adapter = FarmerSelectAdapter(this)
    }

    private fun setListeners(){

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                farmerAdapter.filterList(s.toString())
            }

            override fun onTextChanged(char: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if(char.toString().isNotEmpty()){
                    binding.etSearch.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.ic_search,0,R.drawable.ic_close,0
                    )
                }else{
                    binding.etSearch.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.ic_search,0,0,0
                    )
                }
            }
        })

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.tvSelect.setOnClickListener {
            farmerAdapter.selectAll()
            PreferenceUtils.saveBoolean(AppConstants.PREF_SELECTED_FARMER_IS_ALL,true)

        }

        binding.tvClearAll.setOnClickListener {
            farmerAdapter.clearAll()
        }

        binding.btnSubmit.setOnClickListener {
            if(farmerAdapter.getSelectedFarmers().isEmpty()){
                ToastUtils.errorToast(this, getString(R.string.please_select_at_least_one_farmer))
            }else{
                val selectedFarmer = Gson().toJson(farmerAdapter.getSelectedFarmers())
                PreferenceUtils.saveString(AppConstants.PREF_SELECTED_FARMER,selectedFarmer)
                if(farmerList.size == farmerAdapter.getSelectedFarmers().size){
                    PreferenceUtils.saveBoolean(AppConstants.PREF_SELECTED_FARMER_IS_ALL,true)
                }else{
                    PreferenceUtils.saveBoolean(AppConstants.PREF_SELECTED_FARMER_IS_ALL,false)
                }
                finish()
            }
        }

    }



}