package com.app.saraldairy.ui.activities.rate_chart

import android.app.ComponentCaller
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityRateChartDropDownBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.rate_chart.model.GetRateChartHistoryModel
import com.app.saraldairy.ui.adapters.PaymentPeriodSettingsAdapter
import com.app.saraldairy.ui.adapters.RateChartDropDownAdapter
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import com.app.saraldairy.ui.adapters.listeners.RadioListeners
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils

class RateChartDropDownActivity : BaseActivity() {

    private lateinit var binding: ActivityRateChartDropDownBinding
    private var selectedRateType = -1
    private var selectedRateTypeTitle = ""
    private var getRateChartHistoryList = arrayListOf<GetRateChartHistoryModel.Data>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRateChartDropDownBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        observeGetRateChart()
        setListeners()

    }

    override fun onResume() {
        super.onResume()

        if(CommonUtils.checkInternet(this)){
            getRateChartHistory()
        }else{
            ToastUtils.showNoInternetToast(this)
        }
    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.rate_chart_history)

        binding.rvRateTypeDropdDown.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)


        binding.rvRateTypeDropdDown.adapter = RateChartDropDownAdapter(this,getRateChartHistoryList,object : RadioListeners {
            override fun onRadioSelect(position: Int) {
                selectedRateType = getRateChartHistoryList[position].RateCode
                selectedRateTypeTitle = getRateChartHistoryList[position].Rates
                Log.d("TAG", "onRadioSelect : ${selectedRateType}")
            }
        })

    }

    private fun getRateChartHistory(){
        val map = HashMap<String,String>()
        map["SocietyId"] = PreferenceUtils.getString(PREF_SD_ID)
        rateChartViewModel.getRateChartHistory(this,map)
    }

    private fun observeGetRateChart(){
        rateChartViewModel.getRateChartHistoryResult.observe(this){response->

            if(response.issuccessful){

                if(response.data.isNotEmpty()){
//                    ToastUtils.successToast(this,response.message)
                    getRateChartHistoryList.clear()
                    getRateChartHistoryList.addAll(response.data)
                    binding.rvRateTypeDropdDown.adapter?.notifyDataSetChanged()
                }

            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }
    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.btnSave.setOnClickListener {
            if(selectedRateType == -1){
                ToastUtils.errorToast(this@RateChartDropDownActivity,
                    getString(R.string.validation_rate_chart_history))
            }else{
                PreferenceUtils.saveString(AppConstants.PREF_RATE_TYPE_DD_ID,selectedRateType.toString())
                PreferenceUtils.saveString(AppConstants.PREF_RATE_TYPE_DD_NAME,selectedRateTypeTitle.toString())
                finish()
            }
        }
    }


}