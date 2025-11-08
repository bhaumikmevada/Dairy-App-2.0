package com.app.saraldairy.ui.activities.center_info

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivitySettingSmsdetailBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.SMSTypeSettingListRecyclerAdapter
import com.app.saraldairy.ui.adapters.SendSMSListRecyclerAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations

class SettingSMSDetailActivity : BaseActivity() {

    private lateinit var binding: ActivitySettingSmsdetailBinding
    private lateinit var type : String
    private var sendSMSForList = arrayListOf<GetAllDropDownSettingsModel.Data.SendSMSFor>()
    private var smsListType = arrayListOf<GetAllDropDownSettingsModel.Data.SmsType>()
    private var selectedSendSMSIds = ""
    private var selectedSMSTypeIds = ""
    private lateinit var sendSMSAdapter : SendSMSListRecyclerAdapter
    private lateinit var smsTypeAdapter : SMSTypeSettingListRecyclerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingSmsdetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){
            type = intent.getStringExtra(AppConstants.SETTING_SMS).toString()
            sendSMSForList = intent?.getSerializableExtra("sendSMSList") as? ArrayList<GetAllDropDownSettingsModel.Data.SendSMSFor> ?: arrayListOf()
            smsListType = intent?.getSerializableExtra("smsTypeList") as? ArrayList<GetAllDropDownSettingsModel.Data.SmsType> ?: arrayListOf()
            selectedSendSMSIds = intent?.getStringExtra("selected_send_sms_id").toString()
            selectedSMSTypeIds = intent?.getStringExtra("selected_sms_type_id").toString()
            Log.d("TAG", "onCreate selectedSendSMSIds : $selectedSendSMSIds")
            Log.d("TAG", "onCreate selectedSMSTypeIds : $selectedSMSTypeIds")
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

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.sms_settings)

        binding.rvSMSType.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.rvSendSMS.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)

        val selectedSendSMSIdsList = selectedSendSMSIds.split(",").map { it.trim() }
        sendSMSAdapter = SendSMSListRecyclerAdapter(this,sendSMSForList,selectedSendSMSIdsList)
        binding.rvSendSMS.adapter = sendSMSAdapter

        val selectedSMSTypeIdsList = selectedSMSTypeIds.split(",").map { it.trim() }
        smsTypeAdapter = SMSTypeSettingListRecyclerAdapter(this,smsListType,selectedSMSTypeIdsList)
        binding.rvSMSType.adapter = smsTypeAdapter

    }

    private fun visibilityLayout() {
        if(type == AppConstants.PREF_TYPE_SMS_TYPE){
            binding.llSMSType.visibility = View.VISIBLE
        }else if(type == AppConstants.PREF_TYPE_SMS_SEND) {
            binding.llSendSMS.visibility = View.VISIBLE
        }else if(type == AppConstants.PREF_TYPE_CENTER_NAME) {
            binding.llCenterNameSMS.visibility = View.VISIBLE
            if(intent != null){
                binding.etDairyCenterName.setText(intent.getStringExtra("center_name").toString())
            }
        }
        else{
            binding.llSMSType.visibility = View.GONE
            binding.llSendSMS.visibility = View.GONE
            binding.llCenterNameSMS.visibility = View.GONE
        }
    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.btnSave.setOnClickListener {

            Log.d("TAG", "setListeners smsTypeId : ${smsTypeAdapter.getSelectedIds()}")
            if(binding.llSendSMS.isVisible){
                if(sendSMSAdapter.getSelectedIds().isEmpty() || sendSMSAdapter.getSelectedIds() == "null"){
                    ToastUtils.errorToast(this@SettingSMSDetailActivity,
                        getString(R.string.validation_select_send_sms))
                }else{
                    settingsApiSet(binding.llSendSMS,"send_sms")
                }
            }
            else if(binding.llSMSType.isVisible){
                if(smsTypeAdapter.getSelectedIds().isEmpty() || smsTypeAdapter.getSelectedIds() == "null"){
                    ToastUtils.errorToast(this@SettingSMSDetailActivity,
                        getString(R.string.validation_select_sms_type))
                }else{
                    settingsApiSet(binding.llSMSType,"sms_type")
                }
            }
            else if(binding.llCenterNameSMS.isVisible){
                if(Validations.validateEmptyField(binding.etDairyCenterName,binding.tlCenterName,getString(R.string.validation_center_name))){
                    settingsApiSet(binding.llCenterNameSMS,"center_name")
                }
            }
        }
    }

    private fun settingsApiSet(view: View,type:String){
        val map = HashMap<String, String>()
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID) ?: ""

        if (type == "send_sms"){
            map["SendSMS"] = sendSMSAdapter.getSelectedIds().replace("null,","")
        }
        else if(type == "sms_type"){
            map["SMSType"] = smsTypeAdapter.getSelectedIds().replace("null,","")
        }

        else if(type == "center_name"){
            map["CenterNameSMS"] = binding.etDairyCenterName.text.toString()
        }
        if (view.isVisible){
            if(CommonUtils.checkInternet(this)){
                settingsViewModel.updateSettings(this@SettingSMSDetailActivity,map.toMap())
            }else{
                ToastUtils.showNoInternetToast(this)
            }
        }

    }


}