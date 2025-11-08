package com.app.saraldairy.ui.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.SpannableStringBuilder
import android.text.method.LinkMovementMethod
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.EditText
import android.widget.TextView
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityDairyCenterDetailBinding
import com.app.saraldairy.models.GetVillageModel
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.models.UserDropDownModel
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import com.app.saraldairy.ui.libraries.searchableSpinner.SearchableSpinner
import com.app.saraldairy.utils.AppConstants.Companion.PREF_FIRST_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_LAST_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_PASSWORD
import com.app.saraldairy.utils.AppConstants.Companion.PREF_POLICY_URL
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SOCIETY_CODE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SOCIETY_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_TERMS_CONDITION_URL
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_NAME
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations
import timber.log.Timber


class DairyCenterDetailActivity : BaseActivity() {

    private lateinit var binding : ActivityDairyCenterDetailBinding
    private var stateList = arrayListOf<UserDropDownModel.UserDropDownData.State>()
    private var districtList = arrayListOf<UserDropDownModel.UserDropDownData.District>()
    private var talukaList = arrayListOf<UserDropDownModel.UserDropDownData.SubDistricts>()
    private var villageList = arrayListOf<GetVillageModel.Data>()
    private var collectionTypeList = arrayListOf<UserDropDownModel.UserDropDownData.CollectionType>()
    private var milkTypeList = arrayListOf<UserDropDownModel.UserDropDownData.MilkType>()
    private var collectionShiftList = arrayListOf<UserDropDownModel.UserDropDownData.CollectionShift>()
    private var paymentPeriodList = arrayListOf<UserDropDownModel.UserDropDownData.PaymentMethod>()
    private var selectedDistrictList: List<SearchableSpinnerModel> = emptyList()
    private var selectedTalukaList: List<SearchableSpinnerModel> = emptyList()
    private var selectedVillageId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDairyCenterDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        spinnerListeners()
        initializeDropdowns()


        observeDropDownApi()
        observeRegisterApi()
        observeGetVillageApi()

        if(CommonUtils.checkInternet(this)){
            getDropDownApi()
        }else{
            ToastUtils.showNoInternetToast(this)
        }
    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.dairy_center_info)


    }


    private fun setListeners(){

        val textAgree = SpannableStringBuilder(getString(R.string.agreed_terms))
        CommonUtils.spannableString(textAgree,
            textAgree.length - 39,
            textAgree.length - 19,
            R.color.primary,
            object : CommonUtils.stringSpanListener {
                override fun onClick() {
//                    Toast.makeText(this@RegisterActivity, "Clicked terms", Toast.LENGTH_SHORT)
//                        .show()
                    PreferenceUtils.saveString(PREF_TERMS_CONDITION_URL,"https://policy.saraldairy.in/policy.html")
                    startActivity(Intent(this@DairyCenterDetailActivity,WebViewActivity::class.java)
                        .putExtra("title",getString(R.string.terms_condition)))
                }
            })

        CommonUtils.spannableString(textAgree,
            textAgree.length - 14,
            textAgree.length,
            R.color.primary,
            object : CommonUtils.stringSpanListener {
                override fun onClick() {
                    PreferenceUtils.saveString(PREF_POLICY_URL,"https://policy.saraldairy.in/policy.html")
                    startActivity(Intent(this@DairyCenterDetailActivity,WebViewActivity::class.java)
                        .putExtra("title",getString(R.string.privacy_policy)))
                }
            })

        binding.tvTermsPrivacy.setText(textAgree, TextView.BufferType.SPANNABLE)
        binding.tvTermsPrivacy.movementMethod = LinkMovementMethod.getInstance()

        binding.etDairyName.setOnFocusChangeListener { v, hasFocus ->
            if (!hasFocus) {
                CommonUtils.hideKeyboard(this,v)
            }
        }

        binding.btnRegister.setOnClickListener {

            if(Validations.validateEmptyField(binding.etDairyName,binding.tlDairyName,getString(R.string.validation_dairy_name))){

                if(binding.spinnerState.searchableSpinner.selectedItemPosition == 0){
                    ToastUtils.errorToast(this@DairyCenterDetailActivity,getString(R.string.select_state))
                }else if(binding.spinnerDistinct.searchableSpinner.selectedItemPosition == 0){
                    ToastUtils.errorToast(this@DairyCenterDetailActivity,getString(R.string.select_district))
                }else if(binding.spinnerTaluka.searchableSpinner.selectedItemPosition == 0){
                    ToastUtils.errorToast(this@DairyCenterDetailActivity,getString(R.string.select_taluka))
                }else if(binding.spinnerVillage.searchableSpinner.selectedItemPosition == 0){
                    ToastUtils.errorToast(this@DairyCenterDetailActivity,getString(R.string.select_village))
                }else if(binding.spinnerCollectionType.searchableSpinner.selectedItemPosition == 0){
                    ToastUtils.errorToast(this@DairyCenterDetailActivity,getString(R.string.select_collection_type))
                }else if(binding.spinnerMilkType.searchableSpinner.selectedItemPosition == 0){
                    ToastUtils.errorToast(this@DairyCenterDetailActivity,getString(R.string.select_milk_type))
                }else if(binding.spinnerCollectionShift.searchableSpinner.selectedItemPosition == 0){
                    ToastUtils.errorToast(this@DairyCenterDetailActivity,getString(R.string.select_collection_shift))
                }else if(binding.spinnerPaymentPeriod.searchableSpinner.selectedItemPosition == 0){
                    ToastUtils.errorToast(this@DairyCenterDetailActivity,getString(R.string.select_payment_period))
                }else{

                    if (!binding.agreeCheckbox.isChecked) {

                        ToastUtils.errorToast(this@DairyCenterDetailActivity,getString(R.string.validation_agree_terms_condition))
                    }else{

                        if (CommonUtils.checkInternet(this)) {
                            getRegister()
                        } else {
                            ToastUtils.showNoInternetToast(this)
                        }
                    }

                }
            }




        }

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun initializeDropdowns() {

        val districtPlaceholder = listOf(SearchableSpinnerModel(getString(R.string.select_district)))
        val districtAdapter = SpinnerAdapter(this, districtPlaceholder)
        binding.spinnerDistinct.searchableSpinner.setTitle(getString(R.string.select_district))
        binding.spinnerDistinct.searchableSpinner.adapter = districtAdapter


        val talukaPlaceholder = listOf(SearchableSpinnerModel(getString(R.string.select_taluka)))
        val talukaAdapter = SpinnerAdapter(this, talukaPlaceholder)
        binding.spinnerTaluka.searchableSpinner.setTitle(getString(R.string.select_taluka))
        binding.spinnerTaluka.searchableSpinner.adapter = talukaAdapter


        val villagePlaceholder = listOf(SearchableSpinnerModel(getString(R.string.select_village)))
        val villageAdapter = SpinnerAdapter(this, villagePlaceholder)
        binding.spinnerVillage.searchableSpinner.setTitle(getString(R.string.select_village))
        binding.spinnerVillage.searchableSpinner.adapter = villageAdapter

    }

    private fun spinnerListeners(){

        binding.spinnerState.searchableSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                if(position != 0){
                    val selectedStateId = stateList[position].StateId
                    binding.etDairyName.clearFocus()
                    getDistrictDropDown(selectedStateId)
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }
        }

        binding.spinnerDistinct.searchableSpinner.onItemSelectedListener = object :AdapterView.OnItemSelectedListener{

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {


                if(position != 0 && position< selectedDistrictList.size){
                    binding.etDairyName.clearFocus()
                    val selectedDistrict = selectedDistrictList[position]
                    val selectedId = selectedDistrict.id
                    val selectedName = selectedDistrict.name
                    Log.d("TAG", "Selected District Name : $selectedName, ID: $selectedId")

                    getTalukaDropDown(selectedId)
                }
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }


        }

        binding.spinnerTaluka.searchableSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                if(position != 0 && position < selectedDistrictList.size){
                    binding.etDairyName.clearFocus()

                    val selectedTaluka = selectedTalukaList[position]
                    val selectedId = selectedTaluka.id
                    val selectedName = selectedTaluka.name
                    Log.d("TAG", "Selected Taluka Name : $selectedName, ID: $selectedId")


                    if(CommonUtils.checkInternet(this@DairyCenterDetailActivity)){

                        getVillageApi(selectedId)
                    }else{
                        ToastUtils.showNoInternetToast(this@DairyCenterDetailActivity)
                    }
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }
        }

        setOnItemSelectedSpinner(binding.spinnerVillage.searchableSpinner)
        setOnItemSelectedSpinner(binding.spinnerCollectionType.searchableSpinner)
        setOnItemSelectedSpinner(binding.spinnerMilkType.searchableSpinner)
        setOnItemSelectedSpinner(binding.spinnerCollectionShift.searchableSpinner)
        setOnItemSelectedSpinner(binding.spinnerPaymentPeriod.searchableSpinner)
    }

    private fun setOnItemSelectedSpinner(spinner: SearchableSpinner){
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                if(position != 0){
                    binding.etDairyName.clearFocus()
                }
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }
        }
    }

    private fun getVillageApi(subDistrictId: Int) {

        val map = HashMap<String, String>()
        map["SubDistrictId"] = subDistrictId.toString()

        authViewModel.getVillage(this,map)

    }


    private fun getDistrictDropDown(stateId : Int){
        val filterDistrict = districtList.filter { it.StateId == stateId }
//        val districtList = mutableListOf(UserDropDownModel.UserDropDownData.District(0,getString(R.string.select_district),0,0))
//        districtList.addAll(filterDistrict)
        selectedDistrictList = mutableListOf<SearchableSpinnerModel>().apply {
            add(SearchableSpinnerModel(getString(R.string.select_district), 0))
            addAll(filterDistrict.map { SearchableSpinnerModel(it.District, it.DistrictId) })
        }

//        val district = districtList.map { district -> SearchableSpinnerModel(district.District,district.DistrictId) }
        val districtAdapter = SpinnerAdapter(this,selectedDistrictList)
        binding.spinnerDistinct.searchableSpinner.adapter = districtAdapter

    }

    private fun getTalukaDropDown(districtId : Int){
        val filterSubDistrict = talukaList.filter { it.DistrictId == districtId }
//        val talukaLists = mutableListOf(UserDropDownModel.UserDropDownData.SubDistricts(0,getString(R.string.select_taluka),0))
//        talukaLists.addAll(filterSubDistrict)
        selectedTalukaList = mutableListOf<SearchableSpinnerModel>().apply {
            add(SearchableSpinnerModel(getString(R.string.select_taluka), 0))
            addAll(filterSubDistrict.map { SearchableSpinnerModel(it.SubDistrict, it.SubDistrictId) })
        }
//        val taluka = selectedTalukaList.map { taluka -> SearchableSpinnerModel(taluka.SubDistrict) }
        val talukaAdapter = SpinnerAdapter(this,selectedTalukaList)
        binding.spinnerTaluka.searchableSpinner.adapter = talukaAdapter

    }

    private fun observeGetVillageApi(){
        authViewModel.villageListResult.observe(this){response ->
            response.let {
                if(it.issuccessful){
                    val village = mutableListOf(SearchableSpinnerModel(getString(R.string.select_village)))
                    village.addAll(it.data.map { villages -> SearchableSpinnerModel(villages.Village) })
                    villageList.clear()
                    villageList.addAll(it.data)
                    val villageAdapter = SpinnerAdapter(this,village)
                    binding.spinnerVillage.searchableSpinner.adapter = villageAdapter
                }else{
                    Log.d("TAG", "observeGetVillageApi: ${it.message}")
                    ToastUtils.errorToast(this@DairyCenterDetailActivity,it.message)
                }
            }
        }
    }
    private fun observeDropDownApi(){
        authViewModel.userDropDownListResult.observe(this){response ->

            response.let {

                try{
                    if(it.issuccessful){

                        stateList.clear()
                        stateList.add(0, UserDropDownModel.UserDropDownData.State(0,getString(R.string.select_state),0))
                        stateList.addAll(it.data.states)

                        districtList.clear()
                        districtList.addAll(it.data.districts)

                        talukaList.clear()
                        talukaList.addAll(it.data.subDistricts)

                        val state = stateList.map { state -> SearchableSpinnerModel(state.State) }
                        val stateAdapter = SpinnerAdapter(this,state)
                        binding.spinnerState.searchableSpinner.adapter = stateAdapter

                        collectionTypeList.clear()
                        collectionTypeList.add(0, UserDropDownModel.UserDropDownData.CollectionType(getString(R.string.select_collection_type),0))
                        collectionTypeList.addAll(it.data.collectionType)
                        val collection = collectionTypeList.map { collec -> SearchableSpinnerModel(collec.CollectionType) }
                        binding.spinnerCollectionType.searchableSpinner.adapter =  SpinnerAdapter(this,collection)

                        milkTypeList.clear()
                        milkTypeList.add(0, UserDropDownModel.UserDropDownData.MilkType(getString(R.string.select_milk_type),0))
                        milkTypeList.addAll(it.data.milkType)
                        val milkType = milkTypeList.map { collec -> SearchableSpinnerModel(collec.MilkType) }
                        binding.spinnerMilkType.searchableSpinner.adapter =  SpinnerAdapter(this,milkType)


                        collectionShiftList.clear()
                        collectionShiftList.add(0, UserDropDownModel.UserDropDownData.CollectionShift(getString(R.string.select_collection_shift),0))
                        collectionShiftList.addAll(it.data.collectionShift)
                        val collectionShift = collectionShiftList.map { collec -> SearchableSpinnerModel(collec.CollectionShift) }
                        binding.spinnerCollectionShift.searchableSpinner.adapter =  SpinnerAdapter(this,collectionShift)

                        paymentPeriodList.clear()
                        paymentPeriodList.add(0, UserDropDownModel.UserDropDownData.PaymentMethod(0,getString(R.string.select_payment_period)))
                        paymentPeriodList.addAll(it.data.paymentMethod)
                        val paymentPeriod = paymentPeriodList.map { collec -> SearchableSpinnerModel(collec.PaymentMethod) }
                        binding.spinnerPaymentPeriod.searchableSpinner.adapter =  SpinnerAdapter(this,paymentPeriod)


                    }else{
                        Log.d("TAG", "observeDropDownApi : ${it.message}")
                        ToastUtils.errorToast(this@DairyCenterDetailActivity,it.message)
                    }
                }catch (exception : Exception){
                    exception.printStackTrace()
                }
            }
        }
    }

    private fun getDropDownApi(){
        authViewModel.getUserDropdown(this)
    }

    private fun observeRegisterApi() {

        authViewModel.registerResult.observe(this) { response ->

            response.let {

                if (it.issuccessful) {
                    ToastUtils.successToast(this@DairyCenterDetailActivity, it.message)
                    startActivity(Intent(this@DairyCenterDetailActivity, OTPActivity::class.java)
                        .putExtra("type","register")
                        .putExtra("mobile",PreferenceUtils.getString(PREF_USER_NAME)))
//                    finish()
//                    finishAffinity()
                } else {
                    ToastUtils.errorToast(this@DairyCenterDetailActivity, it.message)
                }
            }
        }

    }

    private fun getRegister() {

        val map = HashMap<String, String>()
        map["FirstName"] = PreferenceUtils.getString(PREF_FIRST_NAME).toString()
        map["LastName"] = PreferenceUtils.getString(PREF_LAST_NAME).toString()
        map["UserName"] = PreferenceUtils.getString(PREF_USER_NAME).toString()
        map["Password"] = PreferenceUtils.getString(PREF_PASSWORD).toString()
        map["Society"] = PreferenceUtils.getString(PREF_SOCIETY_NAME).toString()
        map["SocietyCode"] = PreferenceUtils.getString(PREF_SOCIETY_CODE).toString()
        map["CountryId"] = "1"
        map["StateId"] = stateList[binding.spinnerState.searchableSpinner.selectedItemPosition].StateId.toString()
        map["DistrictId"] = selectedDistrictList[binding.spinnerDistinct.searchableSpinner.selectedItemPosition].id.toString()
        map["SubDistrictId"] = selectedTalukaList[binding.spinnerTaluka.searchableSpinner.selectedItemPosition].id.toString()
        map["VillageId"] = villageList[binding.spinnerVillage.searchableSpinner.selectedItemPosition - 1].VillageId.toString()
        map["CollectionTypeId"] = collectionTypeList[binding.spinnerCollectionType.searchableSpinner.selectedItemPosition].TypeId.toString()
        map["MilkTypeId"] = milkTypeList[binding.spinnerMilkType.searchableSpinner.selectedItemPosition].MilkTypeId.toString()
        map["CollectionShiftId"] = collectionShiftList[binding.spinnerCollectionShift.searchableSpinner.selectedItemPosition].ShiftId.toString()
        map["PaymentPeriodId"] = paymentPeriodList[binding.spinnerPaymentPeriod.searchableSpinner.selectedItemPosition].MethodId.toString()

        authViewModel.getRegister(this,map)
    }

}