package com.app.saraldairy.ui.activities.center_info

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityRateChartSettingDetailBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.FarmerWiseListSettingsAdapter
import com.app.saraldairy.ui.adapters.RadioRecyclerAdapter
import com.app.saraldairy.ui.adapters.listeners.RadioListeners
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations

class RateChartSettingDetailActivity : BaseActivity() {

    private lateinit var binding: ActivityRateChartSettingDetailBinding
    private lateinit var type : String
    private var farmerWiseList = arrayListOf<GetAllDropDownSettingsModel.Data.FarmerWiseRate>()
    private var selectedFarmerId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRateChartSettingDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){
            type = intent.getStringExtra(AppConstants.PREF_RATE_CHART_SETTING).toString()
            farmerWiseList = intent?.getSerializableExtra("farmerWiseList") as? ArrayList<GetAllDropDownSettingsModel.Data.FarmerWiseRate> ?: arrayListOf()

            binding.etMorningRate.setText(intent?.getStringExtra("morning_rate").toString())
            binding.etEveningRate.setText(intent?.getStringExtra("evening_rate").toString())

        }

        initView()
        visibilityLayout()
        setListeners()
        observeUpdateSettingApi()
    }

    private fun observeUpdateSettingApi() {

        settingsViewModel.updateSettingsResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }

    }

    private fun visibilityLayout() {
        if(type == AppConstants.PREF_TYPE_RATE_SHIFT_WISE_RATE){
            binding.llShiftWiseRate.visibility = View.VISIBLE
        }else if(type == AppConstants.PREF_TYPE_RATE_FARMER_WISE_RATE) {
            binding.llFarmerWiseRate.visibility = View.VISIBLE
            farmerWiseList.withIndex().forEach { (index, e) ->
                if (e.isSelected) {
                    selectedFarmerId = e.FarmerWiseRateId
                }
            }
        }
        else{
            binding.llShiftWiseRate.visibility = View.GONE
            binding.llFarmerWiseRate.visibility = View.GONE
        }
    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.rate_chart_setting)

        binding.rvFarmerWiseRate.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)

        binding.rvFarmerWiseRate.adapter = FarmerWiseListSettingsAdapter(this,farmerWiseList,
            object : RadioListeners{
                override fun onRadioSelect(position: Int) {
                    selectedFarmerId = farmerWiseList[position].FarmerWiseRateId
                }
            })

    }

    private fun setListeners(){

        CommonUtils.showEditTextHint(binding.etMorningRate,
            getString(R.string.rate_chart_amount_hint))
        CommonUtils.showEditTextHint(binding.etEveningRate,
            getString(R.string.rate_chart_amount_hint))

        binding.btnSave.setOnClickListener {

            if (binding.llFarmerWiseRate.isVisible){

                if(selectedFarmerId == -1){

                    ToastUtils.errorToast(this@RateChartSettingDetailActivity,
                        getString(R.string.validation_farmer_wise_rate))

                }else{

                    if(CommonUtils.checkInternet(this)){
                        val map = HashMap<String, String>()
                        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID) ?: ""
                        map["FarmerWiseRate"] = selectedFarmerId.toString()

                        settingsViewModel.updateSettings(this@RateChartSettingDetailActivity,map)
                    }else{
                        ToastUtils.showNoInternetToast(this)
                    }
                }
            }else if(binding.llShiftWiseRate.isVisible){

                if(binding.etMorningRate.text.toString() == getString(R.string.rate_chart_amount_hint)){
                    ToastUtils.errorToast(this,getString(R.string.validation_morning_rate))
                }else if(binding.etEveningRate.text.toString() == getString(R.string.rate_chart_amount_hint)){
                    ToastUtils.errorToast(this,getString(R.string.validation_evening_rate))
                }else{
                    if(CommonUtils.checkInternet(this)){

                        updateSetting()

                    }else{
                        ToastUtils.showNoInternetToast(this)
                    }
                }

            }

        }

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.etMorningRate.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && binding.etMorningRate.text.toString() == getString(R.string.rate_chart_amount_hint)) {
                binding.etMorningRate.setText("") // Clear placeholder
            } else if (!hasFocus && binding.etMorningRate.text.toString().isEmpty()) {
                binding.etMorningRate.setText(getString(R.string.rate_chart_amount_hint)) // Reset placeholder
            }
        }

        binding.etEveningRate.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && binding.etEveningRate.text.toString() == getString(R.string.rate_chart_amount_hint)) {
                binding.etEveningRate.setText("") // Clear placeholder
            } else if (!hasFocus && binding.etEveningRate.text.toString().isEmpty()) {
                binding.etEveningRate.setText(getString(R.string.rate_chart_amount_hint)) // Reset placeholder
            }
        }
    }
    private fun updateSetting(){
        val map = HashMap<String, String>()
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID) ?: ""
        map["MorningShiftRateChart"] = binding.etMorningRate.text.toString()
        map["EveningShiftRateChart"] = binding.etEveningRate.text.toString()

        settingsViewModel.updateSettings(this@RateChartSettingDetailActivity,map)

    }


}