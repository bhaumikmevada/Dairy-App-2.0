package com.app.saraldairy.ui.activities.center_info

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityAddCenter2Binding
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.models.GetCenterSocietyDropDownModel
import com.app.saraldairy.models.GetSocietyCenterByIdModel
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.models.UserDropDownModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.DashboardActivity
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import com.app.saraldairy.utils.AppConstants.Companion.PREF_CENTER_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_MCC_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_PLANT_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_NAME
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations

class AddCenter2Activity : BaseActivity() {

    private lateinit var binding : ActivityAddCenter2Binding
    private var centerType = ""
    private var societyName = ""
    private var societyCode = ""
    private var stateId = ""
    private var districtId = ""
    private var talukaId = ""
    private var villageId = ""
    private var collectionTypeList = arrayListOf<UserDropDownModel.UserDropDownData.CollectionType>()
    private var milkTypeList = arrayListOf<UserDropDownModel.UserDropDownData.MilkType>()
    private var collectionShiftList = arrayListOf<UserDropDownModel.UserDropDownData.CollectionShift>()
    private var paymentPeriodList = arrayListOf<UserDropDownModel.UserDropDownData.PaymentMethod>()

    private var mccIdList = arrayListOf<GetCenterSocietyDropDownModel.Data.Mcc>()
    private var plantIdList = arrayListOf<GetCenterSocietyDropDownModel.Data.Plant>()
    private var routeIdList = arrayListOf<GetCenterSocietyDropDownModel.Data.Routes>()
    private var countryList = arrayListOf<GetCenterSocietyDropDownModel.Data.Country>()
    private var bankList = arrayListOf<GetCenterSocietyDropDownModel.Data.Bank>()
    private var type : String = ""
    private var centerDataModel : GetSocietyCenterByIdModel.Data? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCenter2Binding.inflate(layoutInflater)
        setContentView(binding.root)

        intentData()
        initView()
        setListeners()
        observeGetCenterDropDown()
        observeAddCenter()
        observeUpdateCenter()

        if(CommonUtils.checkInternet(this)){
            getCenterDropDown()
        }else{
            ToastUtils.showNoInternetToast(this)
        }
    }

    private fun getCenterDropDown(){

        val map = HashMap<String,String>()
        map["companyId"] = PreferenceUtils.getString(PREF_COMPANY_ID)

        settingsViewModel.getCenterDropDown(this,map)
    }

    private fun observeAddCenter(){
        settingsViewModel.addCenterListResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                startActivity(Intent(this@AddCenter2Activity, CollectionCenterListActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK))
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }
    }
    private fun observeUpdateCenter(){
        settingsViewModel.updateCenterListResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                startActivity(Intent(this@AddCenter2Activity, CollectionCenterListActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK))
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }
    }

    private fun observeGetCenterDropDown(){

        settingsViewModel.getCenterDropDownListResult.observe(this){response->

            try {
                if(response.issuccessful){

                    mccIdList.clear()
                    mccIdList.add(0,
                        GetCenterSocietyDropDownModel.Data.Mcc(getString(R.string.validation_select_mcc_id),-1))
                    mccIdList.addAll(response.data.mccs)

                    plantIdList.clear()
                    plantIdList.add(0,
                        GetCenterSocietyDropDownModel.Data.Plant(getString(R.string.validation_select_plant_id),-1))
                    plantIdList.addAll(response.data.plants)

                    routeIdList.clear()
                    routeIdList.add(0,
                        GetCenterSocietyDropDownModel.Data.Routes(getString(R.string.validation_select_route_id),0))
                    routeIdList.addAll(response.data.routes)


                    bankList.clear()
                    bankList.add(0,
                        GetCenterSocietyDropDownModel.Data.Bank(getString(R.string.validation_select_bank),0))
                    bankList.addAll(response.data.banks)

                    val mccId : List<SearchableSpinnerModel> = mccIdList.map { it -> SearchableSpinnerModel(it.MCC) }
                    binding.spinnerMCC.searchableSpinner.adapter = SpinnerAdapter(this, mccId)
                    binding.spinnerMCC.searchableSpinner.isEnabled = false
                    val selectedMCCId = mccIdList.indexOfFirst { it.MCCId == PreferenceUtils.getString(PREF_MCC_ID).toInt() }
                    if(selectedMCCId != -1){
                        binding.spinnerMCC.searchableSpinner.setSelection(selectedMCCId)
                    }else{
                        binding.spinnerMCC.searchableSpinner.setSelection(0)
                    }


                    val plantId : List<SearchableSpinnerModel> = plantIdList.map { it -> SearchableSpinnerModel(it.Plant) }
                    binding.spinnerPlant.searchableSpinner.adapter = SpinnerAdapter(this, plantId)
                    binding.spinnerPlant.searchableSpinner.isEnabled = false
                    val selectedPlantId = plantIdList.indexOfFirst { it.PlantId == PreferenceUtils.getString(
                        PREF_PLANT_ID).toInt() }
                    if(selectedMCCId != -1){
                        binding.spinnerPlant.searchableSpinner.setSelection(selectedPlantId)
                    }else{
                        binding.spinnerPlant.searchableSpinner.setSelection(0)
                    }

                    val routeId : List<SearchableSpinnerModel> = routeIdList.map { it -> SearchableSpinnerModel(it.Route) }
                    binding.spinnerRoute.searchableSpinner.adapter = SpinnerAdapter(this, routeId)
//                    binding.spinnerRoute.searchableSpinner.isEnabled = true
//                    val selectedMCCId = routeIdList.indexOfFirst { it.RouteId == PreferenceUtils.getString(PREF).toInt() }
//                    if(selectedMCCId != -1){
//                        binding.spinnerMCC.searchableSpinner.setSelection(selectedMCCId)
//                    }else{
//                        binding.spinnerMCC.searchableSpinner.setSelection(0)
//                    }

                    val bankNameList : List<SearchableSpinnerModel> = bankList.map { it -> SearchableSpinnerModel(it.Bank) }
                    binding.spinnerBank.searchableSpinner.adapter = SpinnerAdapter(this, bankNameList)


                    if(type == "update"){
                        if(intent != null && centerDataModel != null){
                            val selectedRouteId = routeIdList.indexOfFirst { it.RouteId == centerDataModel!!.RouteId }
                            binding.spinnerRoute.searchableSpinner.setSelection(if (selectedRouteId != -1) selectedRouteId else 0)
                            val selectedBankId = bankList.indexOfFirst { it.BankId == centerDataModel!!.BankId }
                            binding.spinnerBank.searchableSpinner.setSelection(if (selectedBankId != -1) selectedBankId else 0)
                            binding.etAccountNo.setText(centerDataModel!!.AccountNo)
                            binding.etIFSCCode.setText(centerDataModel!!.IFSC)
                            binding.etAccountName.setText(centerDataModel!!.AccountName)
                            binding.etAadhaarNo.setText(centerDataModel!!.AadharNo)
                            binding.etPanNo.setText(centerDataModel!!.PANNo)
                            binding.etContactPerson.setText(centerDataModel!!.ContactPerson)
                            binding.etContactNo.setText(centerDataModel!!.ContactNo)
                            binding.etAddress.setText(centerDataModel!!.Address)
                        }
                    }

                }else{
                    ToastUtils.errorToast(this,response.message)
                }
            }catch (ex : Exception){
                ex.printStackTrace()
            }
        }
    }

    private fun intentData(){

        if(intent != null){
            centerType = intent.getStringExtra("center_type").toString()
            societyName = intent.getStringExtra("society_name").toString()
            societyCode = intent.getStringExtra("society_code").toString()
            stateId = intent.getStringExtra("state_id").toString()
            districtId = intent.getStringExtra("district_id").toString()
            talukaId = intent.getStringExtra("taluka_id").toString()
            villageId = intent.getStringExtra("village_id").toString()
            collectionTypeList = intent.getSerializableExtra("collection_type_list") as ArrayList<UserDropDownModel.UserDropDownData.CollectionType>
            milkTypeList = intent.getSerializableExtra("milk_type_list") as ArrayList<UserDropDownModel.UserDropDownData.MilkType>
            collectionShiftList = intent.getSerializableExtra("collection_shift_list") as ArrayList<UserDropDownModel.UserDropDownData.CollectionShift>
            paymentPeriodList = intent.getSerializableExtra("payment_period_list") as ArrayList<UserDropDownModel.UserDropDownData.PaymentMethod>

            if(collectionTypeList.isNotEmpty()){
                val collection = collectionTypeList.map { collec -> SearchableSpinnerModel(collec.CollectionType) }
                binding.spinnerCollectionType.searchableSpinner.adapter =  SpinnerAdapter(this,collection)
            }

            if(milkTypeList.isNotEmpty()){
                val milkType = milkTypeList.map { collec -> SearchableSpinnerModel(collec.MilkType) }
                binding.spinnerMilkType.searchableSpinner.adapter =  SpinnerAdapter(this,milkType)
            }

            if(collectionShiftList.isNotEmpty()) {
                val collectionShift =
                    collectionShiftList.map { collec -> SearchableSpinnerModel(collec.CollectionShift) }
                binding.spinnerCollectionShift.searchableSpinner.adapter =
                    SpinnerAdapter(this, collectionShift)
            }

            if(paymentPeriodList.isNotEmpty()) {
                val paymentPeriod =
                    paymentPeriodList.map { collec -> SearchableSpinnerModel(collec.PaymentMethod) }
                binding.spinnerPaymentPeriod.searchableSpinner.adapter =
                    SpinnerAdapter(this, paymentPeriod)
            }

            type = intent.getStringExtra("type").toString()
            if(type == "update"){
                centerDataModel = intent.getSerializableExtra("center_data_list") as GetSocietyCenterByIdModel.Data?
                binding.btnSubmit.text = getString(R.string.update)
                binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.update_center_details)

            }
        }

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.add_center)
    }

    private fun setListeners() {

        binding.etAccountName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(editable: Editable?) {
                val text = editable.toString()
                val filteredText = text.replace("[^a-zA-Z ]".toRegex(), "") // Allows only letters and spaces
                if (text != filteredText) {
                    binding.etAccountName.setText(filteredText)
                    binding.etAccountName.setSelection(filteredText.length) // Move cursor to end
                }
            }
        })

        binding.etPanNo.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val updatedText = s.toString().uppercase()
                if (updatedText != s.toString()) {
                    binding.etPanNo.setText(updatedText)
                    binding.etPanNo.setSelection(updatedText.length)  // Keep cursor at the end
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        binding.etAadhaarNo.addTextChangedListener(object : TextWatcher {
            private var isEditing = false

            override fun afterTextChanged(editable: Editable?) {
                if (isEditing || editable.isNullOrEmpty()) return

                isEditing = true

                val digitsOnly = editable.toString().replace("-", "")

                // Format based on length
                val formatted = when {
                    digitsOnly.length > 8 -> {
                        "${digitsOnly.substring(0, 4)}-${digitsOnly.substring(4, 8)}-${digitsOnly.substring(8)}"
                    }
                    digitsOnly.length > 4 -> {
                        "${digitsOnly.substring(0, 4)}-${digitsOnly.substring(4)}"
                    }
                    else -> digitsOnly
                }
                binding.etAadhaarNo.setText(formatted)
                binding.etAadhaarNo.setSelection(formatted.length)

                isEditing = false
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
        binding.btnSubmit.setOnClickListener {

            if(binding.spinnerRoute.searchableSpinner.selectedItemPosition == 0){
                ToastUtils.errorToast(this@AddCenter2Activity,getString(R.string.validation_select_route_id))
            }else if(binding.spinnerBank.searchableSpinner.selectedItemPosition == 0){
                ToastUtils.errorToast(this@AddCenter2Activity,getString(R.string.validation_select_bank))
            }
            else {

                var isValid = true

                val accountNo = binding.etAccountNo.text.toString().trim()
                val ifscCode = binding.etIFSCCode.text.toString().trim()
                val accountName = binding.etAccountName.text.toString().trim()
                val aadhaarNo = binding.etAadhaarNo.text.toString().trim().replace("-", "")
                val panNo = binding.etPanNo.text.toString().trim()


                if (accountNo.isNotEmpty()) {
                    if (!Validations.isValidAccountNumber(
                            binding.etAccountNo,
                            binding.tlAccountNo,
                            getString(R.string.validation_enter_account_no)
                        )
                    ) isValid = false
                }
                if (ifscCode.isNotEmpty()) {
                    if (!Validations.isValidIFSC(
                            binding.etIFSCCode,
                            binding.tlIFSCCode,
                            getString(R.string.validation_invalid_enter_ifsc_code)
                        )
                    ) isValid = false
                }

                if (accountName.isNotEmpty()) {
                    if (!Validations.validateEmptyField(
                            binding.etAccountName,
                            binding.tlAccountName,
                            getString(R.string.validation_account_name)
                        )
                    ) isValid = false
                }

                if (aadhaarNo.isNotEmpty()) {
                    if (!Validations.isValidAadhaar(
                            binding.etAadhaarNo,
                            binding.tlAdhaarNo,
                            getString(R.string.validation_aadhaar_no)
                        )
                    ) isValid = false
                }

                if (panNo.isNotEmpty()) {
                    if (!Validations.isValidPAN(
                            binding.etPanNo,
                            binding.tlPANNo,
                            getString(R.string.validation_enter_pan_no)
                        )
                    ) isValid = false
                }
                if (!Validations.validateEmptyField(
                        binding.etContactPerson,
                        binding.tlContactPerson,
                        getString(R.string.validation_enter_contact_person)
                    )
                ) isValid = false
                if (!Validations.validateEmptyField(
                        binding.etContactNo,
                        binding.tlContactNo,
                        getString(R.string.validation_enter_contact_no)
                    )
                ) isValid = false
                if (!Validations.validateEmptyField(
                        binding.etAddress,
                        binding.tlAddress,
                        getString(R.string.validation_enter_address)
                    )
                ) isValid = false

                if (isValid && CommonUtils.checkInternet(this)) {

                    val map = HashMap<String, String>()
                    map["companyId"] = PreferenceUtils.getString(PREF_COMPANY_ID)
                    map["userName"] = PreferenceUtils.getString(PREF_USER_NAME)
                    map["plantId"] =
                        plantIdList[binding.spinnerPlant.searchableSpinner.selectedItemPosition].PlantId.toString()
                    map["mccId"] =
                        mccIdList[binding.spinnerMCC.searchableSpinner.selectedItemPosition].MCCId.toString()
                    map["centerId"] = PreferenceUtils.getString(PREF_CENTER_ID)
                    map["collectionType"] = centerType
                    map["countryId"] = "1"
                    map["stateId"] = stateId
                    map["districtId"] = districtId
                    map["subDistrictId"] = talukaId
                    map["villageId"] = villageId
                    map["userId"] = PreferenceUtils.getString(PREF_USER_ID)
                    map["society"] = societyName
                    map["societyCode"] = societyCode
                    map["routeId"] =
                        routeIdList[binding.spinnerRoute.searchableSpinner.selectedItemPosition].RouteId.toString()
                    map["bankId"] =
                        bankList[binding.spinnerBank.searchableSpinner.selectedItemPosition].BankId.toString()
                    map["accountNo"] = binding.etAccountNo.text.toString()
                    map["ifsc"] = binding.etIFSCCode.text.toString()
                    map["accountName"] = binding.etAccountName.text.toString()
                    map["aadharNo"] = binding.etAadhaarNo.text.toString().replace("-", "")
                    map["panNo"] = binding.etPanNo.text.toString()
                    map["contactPerson"] = binding.etContactPerson.text.toString()
                    map["contactNo"] = binding.etContactNo.text.toString()
                    map["Address"] = binding.etAddress.text.toString()

                    if (type == "update") {
                        map["societyId"] = intent.getStringExtra("center_sd_id").toString()
                        settingsViewModel.updateCenter(this, map)
                    } else {
                        map["societyId"] = PreferenceUtils.getString(PREF_SD_ID)
                        settingsViewModel.addCenter(this, map)
                    }

                } else if (!CommonUtils.checkInternet(this)) {
                    ToastUtils.showNoInternetToast(this)
                }
            }

//                if(Validations.validateEmptyField(binding.etAccountNo,binding.tlAccountNo,
//                        getString(R.string.validation_enter_account_no)) &&Validations.isValidAccountNumber(binding.etAccountNo,binding.tlAccountNo,
//                        getString(R.string.validation_enter_account_no)) &&
//                    Validations.validateEmptyField(binding.etIFSCCode,binding.tlIFSCCode,
//                        getString(R.string.validation_enter_ifsc_code)) &&
//                    Validations.isValidIFSC(binding.etIFSCCode,binding.tlIFSCCode,getString(R.string.validation_invalid_enter_ifsc_code))
//                    && Validations.validateEmptyField(binding.etAccountName,
//                            binding.tlAccountName, getString(R.string.validation_account_name)) && Validations.validateEmptyField(binding.etAadhaarNo,
//                        binding.tlAdhaarNo, getString(R.string.validation_aadhaar_no)) && Validations.isValidAadhaar(binding.etAadhaarNo,
//                        binding.tlAdhaarNo, getString(R.string.validation_aadhaar_no)) && Validations.validateEmptyField(binding.etPanNo,
//                        binding.tlPANNo, getString(R.string.validation_enter_pan_no)) && Validations.isValidPAN(binding.etPanNo,
//                        binding.tlPANNo, getString(R.string.validation_enter_pan_no))  && Validations.validateEmptyField(binding.etContactPerson,
//                        binding.tlContactPerson, getString(R.string.validation_enter_contact_person)) && Validations.validateEmptyField(binding.etContactNo,
//                        binding.tlContactNo, getString(R.string.validation_enter_contact_no)) && Validations.validateEmptyField(binding.etAddress,
//                        binding.tlAddress, getString(R.string.validation_enter_address)))
//
//
//            }

        }
    }

}