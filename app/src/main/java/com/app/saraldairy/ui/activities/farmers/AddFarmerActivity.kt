package com.app.saraldairy.ui.activities.farmers

import android.content.Intent
import android.os.Bundle
import android.preference.Preference
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.core.view.isVisible
import com.app.saraldairy.DairyApp
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityAddFarmerBinding
import com.app.saraldairy.models.GetFarmerDropDownModel
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import com.app.saraldairy.ui.libraries.searchableSpinner.SearchableSpinner
import com.app.saraldairy.ui.libraries.switch_lib.SwitchButton
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.CommonUtils.upperCaseString
import com.app.saraldairy.utils.ContactPickerHelper
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations
import com.google.android.material.textfield.TextInputEditText

class AddFarmerActivity : BaseActivity() {

    private lateinit var binding:ActivityAddFarmerBinding
    lateinit var type : String
    private var isEdit : Boolean = false
    private var bankList : ArrayList<GetFarmerDropDownModel.Data.Bank> = arrayListOf()
    private var milkTypeList : ArrayList<GetFarmerDropDownModel.Data.MilkType> = arrayListOf()
    private var isActiveSwitch = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddFarmerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){
            type = intent.getStringExtra("farmer_type").toString()

        }

        Log.d("TAG", "onCreate Farmer Type : $type")

        initView()
        setListeners()
        observeGetFarmerDropDown()
        observeAddFarmer()
        observeUpdateFarmer()
        switchListener(binding.switchStatus,binding.tvStatusSwitchLbl)

        if(CommonUtils.checkInternet(this)){
            getFarmerDropDown()

            if(type == "update"){
                observeFarmerDetail()
                getFarmerDetail()
            }
        }else{
            ToastUtils.showNoInternetToast(this)
        }

    }

    private fun getFarmerDetail(){
        val map = HashMap<String,String>()
        map["FarmerId"] = intent.getStringExtra("farmer_id").toString()
        farmerViewModel.getFarmerById(this,map)
    }

    private fun observeFarmerDetail(){
        farmerViewModel.getFarmerByIdResult.observe(this){response->

            try {

                if(response.issuccessful){

                    binding.etFarmerCode.setText(response.data.FarmerCode)
                    binding.etFirstName.setText(response.data.FirstName)
                    binding.etLastName.setText(response.data.LastName)
                    binding.etMobileNo.setText(response.data.MobileNumber)

                    val selectedMilkId = milkTypeList.indexOfFirst { it.MilkTypeId == response.data.MilkTypeId }
                    binding.spinnerMilkType.searchableSpinner.setSelection(if (selectedMilkId != -1) selectedMilkId else 0)

                    val selectedBankId = bankList.indexOfFirst { it.BankId == response.data.BankId }
                    binding.spinnerBank.searchableSpinner.setSelection(if (selectedBankId != -1) selectedBankId else 0)

                    binding.etBankBranch.setText(response.data.BankBranch)
                    binding.etAccountNo.setText(response.data.AccountNo)
                    binding.etIFSCCode.setText(response.data.IFSCCode)

                    isActiveSwitch = response.data.IsActive

                    if(response.data.IsActive){
//                        binding.switchStatus.isChecked = true
                        binding.tvStatusSwitchLbl.text = upperCaseString(getString(R.string.on))
                    }else{
//                        binding.switchStatus.isChecked = false
                        binding.tvStatusSwitchLbl.text = upperCaseString(getString(R.string.off))
                    }

                    setEditable(binding.main, isEdit,response.data.IsActive)

                }else{
                    ToastUtils.errorToast(this,response.message)
                }

            }catch (ex : Exception){
                ex.printStackTrace()
            }
        }
    }

    private fun observeGetFarmerDropDown(){
        val map = HashMap<String,String>()
        farmerViewModel.getFarmerDropdown(this,map)
    }

    private fun getFarmerDropDown(){
        farmerViewModel.getFarmerDropdownResult.observe(this){
            response->

            try {

                if(response.issuccessful){

                    if(response.data != null){

                        if(response.data.banks.isNotEmpty()){
                            bankList.clear()
                            bankList.add(0, GetFarmerDropDownModel.Data.Bank(getString(R.string.validation_select_bank),-1))
                            bankList.addAll(response.data.banks)
                            val bankNameList : List<SearchableSpinnerModel> = bankList.map { it -> SearchableSpinnerModel(it.Bank) }
                            binding.spinnerBank.searchableSpinner.adapter = SpinnerAdapter(this, bankNameList)

                            val bankListMap = bankList.map { collec -> SearchableSpinnerModel(collec.Bank) }
                            binding.spinnerBank.searchableSpinner.adapter =  SpinnerAdapter(this,bankListMap)
                        }

                        if(response.data.milkTypes.isNotEmpty()){
                            milkTypeList.clear()
                            milkTypeList.add(0, GetFarmerDropDownModel.Data.MilkType(getString(R.string.validation_select_milk_type),-1))
                            milkTypeList.addAll(response.data.milkTypes)
                            val milkType = milkTypeList.map { collec -> SearchableSpinnerModel(collec.MilkType) }
                            binding.spinnerMilkType.searchableSpinner.adapter =  SpinnerAdapter(this,milkType)
                        }

                    }else{
                        ToastUtils.errorToast(this,response.message)
                    }

                }

            }catch (ex : Exception){
                ex.printStackTrace()
            }

        }
    }

    private fun initView(){

        val updateRights = DairyApp.appDatabase.menuRightDao().getMenuRights(getString(R.string.menu_right_farmer_update))
        val deleteRights = DairyApp.appDatabase.menuRightDao().getMenuRights(getString(R.string.menu_right_farmer_delete))


        if (type == "add"){
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.farmer_add)
            binding.layoutToolbar.ivEdit.visibility = View.GONE
            binding.llStatus.visibility = View.GONE
            binding.llExtraInfo.visibility = View.GONE
        }else{

            if(updateRights == "2"){
                binding.layoutToolbar.ivEdit.visibility = View.VISIBLE
            }

            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.farmer_update)
            binding.btnAddFarmer.visibility = View.INVISIBLE
            binding.llStatus.visibility = View.VISIBLE
            binding.llExtraInfo.visibility = View.VISIBLE

            binding.etFarmerCode.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s != null && s.isNotBlank()) {
                        binding.tlFarmerCode.error = null // Clear error text
                        binding.tlFarmerCode.isErrorEnabled = false // Remove error space
                    }
                }

                override fun afterTextChanged(s: Editable?) {}
            })
        }

    }

    private fun setEditable(parent: ViewGroup, isEditable: Boolean,isActive:Boolean){

        for (i in 0 until parent.childCount){

            val child = parent.getChildAt(i)

            when(child){

                is TextInputEditText -> {
                    child.isEnabled = isEditable
                    child.isFocusable = isEditable
                    child.isFocusableInTouchMode = isEditable
                }
                is Spinner -> {
                    child.isEnabled = isEditable
                    child.isFocusable = isEditable
                    child.isFocusableInTouchMode = isEditable
                }
                is ViewGroup -> {
                    setEditable(child,isEditable,isActive)
                }
                is SwitchButton -> {
                    child.isChecked = isActiveSwitch
                    child.isEnabled = isEditable
                }
            }
        }
    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.layoutToolbar.ivEdit.setOnClickListener {
            isEdit = !isEdit
            setEditable(binding.main, isEdit,isActiveSwitch)
            binding.layoutToolbar.ivEdit.visibility = View.GONE
            binding.btnAddFarmer.visibility = View.VISIBLE
            binding.llExtraInfo.visibility = View.GONE
            binding.etFarmerCode.isEnabled = false
            binding.etFarmerCode.isFocusable = false
            binding.etFarmerCode.isFocusableInTouchMode = false
        }

        binding.tvAdvanceDeduction.setOnClickListener {
            startActivity(Intent(this,FarmerExtraInfoActivity::class.java))
        }

        binding.ivContactBook.setOnClickListener {
            ContactPickerHelper.openContactPickerWithPermission(this)
        }

        binding.spinnerMilkType.searchableSpinner.onItemSelectedListener = object :AdapterView.OnItemSelectedListener{

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                binding.etFarmerCode.clearFocus()
                binding.etFirstName.clearFocus()
                binding.etLastName.clearFocus()
                binding.etMobileNo.clearFocus()
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }
        }

        binding.spinnerBank.searchableSpinner.onItemSelectedListener = object :AdapterView.OnItemSelectedListener{

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                binding.etFarmerCode.clearFocus()
                binding.etFirstName.clearFocus()
                binding.etLastName.clearFocus()
                binding.etMobileNo.clearFocus()
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }
        }

        binding.etFirstName.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                // Validate on focus lost
                val firstName = binding.etFirstName.text.toString()

                if (firstName.isEmpty()) {
                    // Show error message
                    binding.tlFirstName.error = getString(R.string.validation_first_name)
                    binding.tlFirstName.isErrorEnabled = true
                } else {
                    // Clear error and collapse space
                    binding.tlFirstName.error = null
                    binding.tlFirstName.isErrorEnabled = false
                }
            }
        }

//        binding.etBankBranch.addTextChangedListener(object : TextWatcher {
//            override fun beforeTextChanged(charSequence: CharSequence?, start: Int, count: Int, after: Int) {
//                // Optional: you can use this if needed
//            }
//
//            override fun onTextChanged(charSequence: CharSequence?, start: Int, before: Int, count: Int) {
//                // Convert text to uppercase as the user types
//                val formattedBranch = Validations.formatBankBranch(charSequence.toString())
//                binding.etBankBranch.setText(formattedBranch)
//                binding.etBankBranch.setSelection(formattedBranch.length) // Move cursor to the end
//            }
//
//            override fun afterTextChanged(editable: Editable?) {
//                // Optional: you can use this if needed
//            }
//        })

        binding.btnAddFarmer.setOnClickListener {

            if(Validations.validateEmptyField(binding.etFarmerCode,binding.tlFarmerCode,getString(R.string.validation_farmer_code)) &&
                Validations.validateEmptyField(binding.etFirstName,binding.tlFirstName, getString(R.string.validation_first_name)) &&
                Validations.validateEmptyField(binding.etLastName,binding.tlLastName,getString(R.string.validation_last_name)) &&
                Validations.validateMobileNumber(this,binding.etMobileNo,binding.tlMobileNo)){

                if(binding.spinnerMilkType.searchableSpinner.selectedItemPosition == 0){
                    ToastUtils.errorToast(this,getString(R.string.validation_select_milk_type))
                }else if(binding.spinnerBank.searchableSpinner.selectedItemPosition == 0){
                    ToastUtils.errorToast(this,getString(R.string.validation_select_bank))
                }else{

                    if(CommonUtils.checkInternet(this)){
                        addUpdateFarmer()
                    }else{
                        ToastUtils.showNoInternetToast(this)
                    }

                    /*if(Validations.validateEmptyField(binding.etBankBranch,binding.tlBankBranch,getString(R.string.validation_bank_branch)) &&
                        Validations.validateEmptyField(binding.etAccountNo,binding.tlAccountNo,getString(R.string.validation_enter_account_no)) &&
                        Validations.isValidAccountNumber(binding.etAccountNo,binding.tlAccountNo,getString(R.string.validation_invalid_account_no)) &&
                        Validations.validateEmptyField(binding.etIFSCCode,binding.tlIFSCCode,getString(R.string.validation_enter_ifsc_code)) &&
                        Validations.isValidIFSC(binding.etIFSCCode,binding.tlIFSCCode,getString(R.string.validation_invalid_enter_ifsc_code))){


                        if(CommonUtils.checkInternet(this)){
                            addUpdateFarmer()
                        }else{
                            ToastUtils.showNoInternetToast(this)
                        }
                    }*/

                }

            }
        }

    }
    private var isUserInteraction = false
    private fun switchListener(switchButton : SwitchButton, textView: TextView){

        switchButton.setOnTouchListener { view, motionEvent ->
            if(motionEvent.action == MotionEvent.ACTION_DOWN){
                isUserInteraction = true
            }
            false
        }

        switchButton.isChecked = true
        switchButton.setOnCheckedChangeListener(object : SwitchButton.OnCheckedChangeListener{
            override fun onCheckedChanged(view: SwitchButton, isChecked: Boolean) {

                if(isChecked){
                    textView.text = upperCaseString(getString(R.string.on))

                }else{
                    textView.text = upperCaseString(getString(R.string.off))

                }


            }
        })
    }

    fun clearFocusSpinner1(spinner: SearchableSpinner, editText: EditText){
        spinner.setOnTouchListener { _, _ ->
            editText.clearFocus()
            false
        }
    }

    private fun addUpdateFarmer() {

        val map = HashMap<String,String>()
        map["CompanyId"] = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID)
        map["UserId"] = PreferenceUtils.getString(AppConstants.PREF_USER_ID)
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID)

        map["FarmerCode"] = binding.etFarmerCode.text.toString()
        map["FirstName"] = binding.etFirstName.text.toString()
        map["LastName"] = binding.etLastName.text.toString()
        map["MobileNumber"] = binding.etMobileNo.text.toString()
        map["MilkTypeId"] = milkTypeList[binding.spinnerMilkType.searchableSpinner.selectedItemPosition].MilkTypeId.toString()
        map["BankId"] = bankList[binding.spinnerBank.searchableSpinner.selectedItemPosition].BankId.toString()
        map["BankBranch"] = binding.etBankBranch.text.toString()
        map["AccountNo"] = binding.etAccountNo.text.toString()
        map["IFSCCode"] = binding.etIFSCCode.text.toString()

        if(type == "add"){
            map["FarmerId"] = "0"
            farmerViewModel.addFarmer(this,map)
        }else{
            map["FarmerId"] = intent.getStringExtra("farmer_id").toString()
            map["IsActive"] = if(binding.switchStatus.isChecked)  "true" else "false"
            farmerViewModel.updateFarmer(this,map)
        }
    }

    private fun observeAddFarmer(){

        farmerViewModel.addFarmerResult.observe(this){response->

            try{
                if(response.issuccessful){
                    ToastUtils.successToast(this,response.message)
                    finish()
                }else{
                    ToastUtils.errorToast(this@AddFarmerActivity,response.message)
                }
            }catch (ex : Exception){
                ex.printStackTrace()
            }
        }
    }

    private fun observeUpdateFarmer(){

        farmerViewModel.updateFarmerResult.observe(this){response->

            try{
                if(response.issuccessful){
                    ToastUtils.successToast(this,response.message)
                    finish()
                }else{
                    ToastUtils.errorToast(this@AddFarmerActivity,response.message)
                }
            }catch (ex : Exception){
                ex.printStackTrace()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        ContactPickerHelper.handleContactResult(this,requestCode,resultCode,data,object : ContactPickerHelper.ContactPickerListener{
            override fun onContactSelected(contactName: String, contactNo: String) {
                Log.d("TAG", "onContactSelected : $contactName --> $contactNo")
                val formattedContactNo = contactNo.replace("\\s".toRegex(), "")
                    .replace("+91", "")

                binding.etMobileNo.setText(formattedContactNo)

            }

            override fun onContactPickerError(error: String) {
                Log.d("TAG", "onContactPickerError : $error")
            }
        })
    }

}