package com.app.saraldairy.ui.activities.center_info

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.RadioButton
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityAddCenterBinding
import com.app.saraldairy.models.GetSocietyCenterByIdModel
import com.app.saraldairy.models.GetVillageModel
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.models.UserDropDownModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations
import timber.log.Timber
import kotlin.math.log

class AddCenterActivity : BaseActivity() {

    private lateinit var binding : ActivityAddCenterBinding
    private var stateList = arrayListOf<UserDropDownModel.UserDropDownData.State>()
    private var districtList = arrayListOf<UserDropDownModel.UserDropDownData.District>()
    private var talukaList = arrayListOf<UserDropDownModel.UserDropDownData.SubDistricts>()
    private var villageList = arrayListOf<GetVillageModel.Data>()
    private var collectionTypeList = arrayListOf<UserDropDownModel.UserDropDownData.CollectionType>()
    private var milkTypeList = arrayListOf<UserDropDownModel.UserDropDownData.MilkType>()
    private var collectionShiftList = arrayListOf<UserDropDownModel.UserDropDownData.CollectionShift>()
    private var paymentPeriodList = arrayListOf<UserDropDownModel.UserDropDownData.PaymentMethod>()

    private var selectedCenterType = ""
    private var type : String = ""
    private var centerDataModel : GetSocietyCenterByIdModel.Data? = null

    private var selectedDistrictList: List<SearchableSpinnerModel> = emptyList()
    private var selectedTalukaList: List<SearchableSpinnerModel> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCenterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){

            type = intent.getStringExtra("type").toString()

            if(type == "update"){
                try{
                    centerDataModel = intent.getSerializableExtra("center_data_list") as GetSocietyCenterByIdModel.Data?
                    if (centerDataModel != null){
                        binding.etSocietyName.setText(centerDataModel!!.Society)
                        binding.etSocietyCode.setText(centerDataModel!!.OtherCode)

                        if(centerDataModel!!.CollectionType == "VLCC"){
                            binding.rbVLC.isChecked = true
                            binding.rbBMC.isChecked = false
                            selectedCenterType = binding.rbVLC.text.toString()
                        }
                        else {
                            binding.rbVLC.isChecked = false
                            binding.rbBMC.isChecked = true
                            selectedCenterType = binding.rbBMC.text.toString()
                        }
                    }
                }catch (ex:Exception){
                    ex.printStackTrace()
                }
            }

        }


        initView()
        setListeners()
        spinnerListeners()

        observeDropDownApi()
        observeGetVillageApi()

        if(CommonUtils.checkInternet(this)){
            getDropDownApi()
        }else{
            ToastUtils.showNoInternetToast(this)
        }

    }

    private fun initView(){
        if(type == "add"){
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.add_center)
        }else{
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.update_center_details)

        }

        inputTextChangeValidation(binding.etSocietyName,binding.tlSocietyName,getString(R.string.validation_society_name))
        inputTextChangeValidation(binding.etSocietyCode,binding.tlSocietyCode,getString(R.string.validation_society_code))

    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.rgCenterType.setOnCheckedChangeListener { radioGroup, it ->

            val selectedId = radioGroup.checkedRadioButtonId

            if (selectedId != -1) {
                // Find the selected RadioButton
                val selectedRadioButton = findViewById<RadioButton>(selectedId)
                selectedCenterType = selectedRadioButton.text.toString()

            }
        }

        binding.btnNext.setOnClickListener {

            if(binding.rgCenterType.checkedRadioButtonId == -1) {
                ToastUtils.errorToast(this, getString(R.string.validation_select_center_type))
            }else if(Validations.validateEmptyField(binding.etSocietyName,
                    binding.tlSocietyName, getString(R.string.validation_society_name)) &&
                Validations.validateEmptyField(binding.etSocietyCode,binding.tlSocietyCode,
                    getString(R.string.validation_society_code))){

                if(binding.spinnerState.searchableSpinner.selectedItemPosition == 0){
                    ToastUtils.errorToast(this@AddCenterActivity,getString(R.string.select_state))
                }else if(binding.spinnerDistinct.searchableSpinner.selectedItemPosition == 0){
                    ToastUtils.errorToast(this@AddCenterActivity,getString(R.string.select_district))
                }else if(binding.spinnerTaluka.searchableSpinner.selectedItemPosition == 0){
                    ToastUtils.errorToast(this@AddCenterActivity,getString(R.string.select_taluka))
                }else if(binding.spinnerVillage.searchableSpinner.selectedItemPosition == 0){
                    ToastUtils.errorToast(this@AddCenterActivity,getString(R.string.select_village))
                }else{
                    startActivity(Intent(this, AddCenter2Activity::class.java)
                        .putExtra("center_type",selectedCenterType)
                        .putExtra("society_name",binding.etSocietyName.text.toString())
                        .putExtra("society_code",binding.etSocietyCode.text.toString())
                        .putExtra("state_id",stateList[binding.spinnerState.searchableSpinner.selectedItemPosition].StateId.toString())
                        .putExtra("district_id",selectedDistrictList[binding.spinnerDistinct.searchableSpinner.selectedItemPosition].id.toString())
                        .putExtra("taluka_id",selectedTalukaList[binding.spinnerTaluka.searchableSpinner.selectedItemPosition].id.toString())
                        .putExtra("village_id",villageList[binding.spinnerVillage.searchableSpinner.selectedItemPosition - 1].VillageId.toString())
                        .putExtra("collection_type_list",collectionTypeList)
                        .putExtra("milk_type_list",milkTypeList)
                        .putExtra("collection_shift_list",collectionShiftList)
                        .putExtra("payment_period_list",paymentPeriodList)
                        .putExtra("center_sd_id",intent.getStringExtra("center_sd_id").toString())
                        .putExtra("type",type)
                        .putExtra("center_data_list",centerDataModel)
                    )

                }

            }


        }
    }

    private fun spinnerListeners(){

        binding.spinnerState.searchableSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                if(position != 0){
                    val selectedStateId = stateList[position].StateId
                    binding.etSocietyCode.clearFocus()
                    binding.etSocietyName.clearFocus()
                    getDistrictDropDown(selectedStateId)
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }
        }

        binding.spinnerDistinct.searchableSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {


                if(position != 0 && position< selectedDistrictList.size){
                    binding.etSocietyCode.clearFocus()
                    binding.etSocietyName.clearFocus()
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
                    binding.etSocietyCode.clearFocus()
                    binding.etSocietyName.clearFocus()
                    val selectedTaluka = selectedTalukaList[position]
                    val selectedId = selectedTaluka.id
                    val selectedName = selectedTaluka.name
                    Log.d("TAG", "Selected Taluka Name : $selectedName, ID: $selectedId")


                    if(CommonUtils.checkInternet(this@AddCenterActivity)){

                        getVillageApi(selectedId)
                    }else{
                        ToastUtils.showNoInternetToast(this@AddCenterActivity)
                    }
                }
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }
        }

        binding.spinnerVillage.searchableSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if(position != 0) {
                    binding.etSocietyCode.clearFocus()
                    binding.etSocietyName.clearFocus()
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
        if(intent != null && centerDataModel != null){
            val selectedDistrictIndex = selectedDistrictList.indexOfFirst { it.id == centerDataModel!!.DistrictId }
            binding.spinnerDistinct.searchableSpinner.setSelection(if (selectedDistrictIndex != -1) selectedDistrictIndex else 0)
            getTalukaDropDown(centerDataModel!!.DistrictId)
        }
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
        if(intent != null && centerDataModel != null){
            val selectedTalukaIndex = selectedTalukaList.indexOfFirst { it.id == centerDataModel!!.SubDistrictId }
            binding.spinnerTaluka.searchableSpinner.setSelection(if (selectedTalukaIndex != -1) selectedTalukaIndex else 0)
            getVillageApi(centerDataModel!!.SubDistrictId)
        }
    }

    private fun observeGetVillageApi(){
        authViewModel.villageListResult.observe(this){response ->
            response.let {
                try {
                    if(it.issuccessful){
                        val village = mutableListOf(SearchableSpinnerModel(getString(R.string.select_village)))
                        village.addAll(it.data.map { villages -> SearchableSpinnerModel(villages.Village) })
                        villageList.clear()
                        villageList.addAll(it.data)
                        val villageAdapter = SpinnerAdapter(this,village)
                        binding.spinnerVillage.searchableSpinner.adapter = villageAdapter

                        if(intent != null && centerDataModel != null){
                            val selectedVillage = villageList.indexOfFirst { it.VillageId == centerDataModel!!.VillageId }
                            binding.spinnerVillage.searchableSpinner.setSelection(if (selectedVillage != -1) selectedVillage + 1 else 0)

                        }

                    }else{
                        Log.d("TAG", "observeGetVillageApi: ${it.message}")
                        ToastUtils.errorToast(this@AddCenterActivity,it.message)
                    }
                }catch (exception : Exception){
                    exception.printStackTrace()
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

                        val state = stateList.map { state -> SearchableSpinnerModel(state.State,state.StateId) }
                        val stateAdapter = SpinnerAdapter(this,state)
                        binding.spinnerState.searchableSpinner.adapter = stateAdapter

                        collectionTypeList.clear()
                        collectionTypeList.add(0, UserDropDownModel.UserDropDownData.CollectionType(getString(R.string.select_collection_type),0))
                        collectionTypeList.addAll(it.data.collectionType)

                        milkTypeList.clear()
                        milkTypeList.add(0, UserDropDownModel.UserDropDownData.MilkType(getString(R.string.select_milk_type),0))
                        milkTypeList.addAll(it.data.milkType)


                        collectionShiftList.clear()
                        collectionShiftList.add(0, UserDropDownModel.UserDropDownData.CollectionShift(getString(R.string.select_collection_shift),0))
                        collectionShiftList.addAll(it.data.collectionShift)

                        paymentPeriodList.clear()
                        paymentPeriodList.add(0, UserDropDownModel.UserDropDownData.PaymentMethod(0,getString(R.string.select_payment_period)))
                        paymentPeriodList.addAll(it.data.paymentMethod)

                        if(intent != null){
                            if(centerDataModel != null){
                                try {

                                    val selectedStateIndex = stateList.indexOfFirst { it.StateId == centerDataModel!!.StateId }
                                    binding.spinnerState.searchableSpinner.setSelection(if (selectedStateIndex != -1) selectedStateIndex else 0)

                                    if (CommonUtils.checkInternet(this)) {
                                        getDistrictDropDown(centerDataModel!!.StateId)
                                    } else {
                                        ToastUtils.showNoInternetToast(this)
                                    }


                                }catch (ex : Exception){
                                    ex.printStackTrace()
                                }
                            }
                        }

                    }else{
                        Log.d("TAG", "observeDropDownApi : ${it.message}")
                        ToastUtils.errorToast(this@AddCenterActivity,it.message)
                    }
                }catch (ex : Exception){
                    ex.printStackTrace()
                }
            }
        }
    }

    private fun getDropDownApi(){
        authViewModel.getUserDropdown(this)
    }

}