package com.app.saraldairy.ui.activities.permission_management.user_management

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.AdapterView
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityAddUserManagementBinding
import com.app.saraldairy.models.GetAllSocietyListModel
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.models.UserPermissionChild
import com.app.saraldairy.models.UserPermissionModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.LoginActivity
import com.app.saraldairy.ui.activities.center_info.CenterSelectionActivity
import com.app.saraldairy.ui.activities.farmers.model.RequestImportFarmerModel
import com.app.saraldairy.ui.activities.permission_management.role_management.model.GetRolesModel
import com.app.saraldairy.ui.activities.permission_management.user_management.model.GetDataAccessDropDownModel
import com.app.saraldairy.ui.activities.permission_management.user_management.model.RequestUserInsertRightsModel
import com.app.saraldairy.ui.activities.permission_management.user_management.model.Societies
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import com.app.saraldairy.ui.adapters.UserPermissionAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.ConfirmAlertDialogListener
import com.app.saraldairy.utils.ContactPickerHelper
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import java.lang.Thread.State

class AddUserManagementActivity : BaseActivity() {

    private lateinit var binding : ActivityAddUserManagementBinding
    private var type = ""
    private var listRole : ArrayList<GetRolesModel.Data> = arrayListOf()
    private var listDataAccess : ArrayList<GetDataAccessDropDownModel.Data> = arrayListOf()
    private var centerList : ArrayList<GetAllSocietyListModel.GetAllSocietyData> = ArrayList()
    private val REQUEST_CODE_SELECTED_CENTER = 1001
    private var centerIds : String = ""
    private lateinit var userPermissionAdapter: UserPermissionAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddUserManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){
            type = intent.getStringExtra("type").toString()
        }

        initView()
        setListeners()
        observeRoleList()
        observeGetAllMenu()
        observeGetDataAccessDropDown()
        observeInsertUserRights()
        observeGetUserWiseId()
        observeDeleteUserRights()

        if(CommonUtils.checkInternet(this)){
            getRoleList()
        }else{
            ToastUtils.showNoInternetToast(this)
        }

    }

    override fun onResume() {
        super.onResume()


    }

    private fun getUserWiseId(){
        var userId = ""
        if(intent != null){
            userId = intent.getStringExtra("user_id").toString()
        }else{
            userId = ""
        }

        val map = HashMap<String,String>()
        map["UserId"] = userId
        userViewModel.getUserRightsById(this,map)
    }

    private fun getRoleList(){

        val map = HashMap<String,String>()
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID)
        map["CompanyId"] = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID)
        rolesViewModel.getRoleList(this,map)
    }

    private fun observeDeleteUserRights(){

        userViewModel.deleteUserWiseRightsResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this@AddUserManagementActivity,response.message)
                finish()
            }else{
                ToastUtils.errorToast(this@AddUserManagementActivity,response.message)
            }
        }

    }

    private fun observeGetUserWiseId(){

        userViewModel.getUserWiseRightsResult.observe(this){response ->

            if(response.issuccessful){

                binding.etMobileNo.setText(response.data.userDetails.ContactNo.toString())
                val name = "${response.data.userDetails.FirstName} ${response.data.userDetails.LastName}"
                binding.etName.setText(name)
                val centerNames = response.data.societies.joinToString(", ") { it.SOciety }
                centerIds = response.data.societies.joinToString(", ") { it.SocietyId.toString() }
                binding.etCenter.setText(centerNames)
                centerList.clear()

                if(response.data.societies.isNotEmpty()){
                    centerList.clear()
                    response.data.societies.forEach {
                        centerList.add(
                            GetAllSocietyListModel.GetAllSocietyData(
                            SDId = it.SocietyId,
                            Society = it.SOciety,
                            StateId = 0,
                            StateName = "",
                            SubDistrictId = 0,
                            SubDistrict = "",
                            DistrictId = 0,
                            District = "",
                            VillageId = 0,
                            Village = "",
                            SubscriptionExpired = "",
                            IsSubscriptionExpired = 0
                        ))
                    }
                }

                val roleIndex = listRole.indexOfFirst {
                    it.RoleId == response.data.userDetails.RoleId
                }

                binding.spinnerRole.searchableSpinner.setSelection(roleIndex)

            }


        }
    }

    private fun observeInsertUserRights(){

        userViewModel.insertUserRightsResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }

        }
    }

    private fun observeGetDataAccessDropDown(){

        userViewModel.getDataAccessDropDownResult.observe(this){response->

            if(response.issuccessful){

                if(response.data.isNotEmpty()){

                    listDataAccess.clear()
                    listDataAccess.addAll(response.data)
                    val dataAccessList = listDataAccess.map { it -> SearchableSpinnerModel(name = it.DataAccess, id = it.DataAccessId) }
                    val dataAccessAdapter = SpinnerAdapter(this, dataAccessList)
                    binding.spinnerDataAccess.searchableSpinner.adapter = dataAccessAdapter

                }

            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }
    }

    private fun observeRoleList(){
        rolesViewModel.roleListResult.observe(this){response->

            if(response.issuccessful){

                if(response.data.isNotEmpty()){

                    listRole.clear()
                    listRole.add(GetRolesModel.Data(
                        CompanyId = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID).toInt(),
                        Role = getString(R.string.select_role),
                        SDID = PreferenceUtils.getString(AppConstants.PREF_SD_ID).toInt(),
                        TotalUsers = 0,
                        RoleId = 0
                    ))
                    listRole.addAll(response.data)
                    val roleArr = listRole.map { role -> SearchableSpinnerModel(role.Role, id = role.RoleId) }
                    val roleAdapter = SpinnerAdapter(this,roleArr)
                    binding.spinnerRole.searchableSpinner.adapter = roleAdapter

                    if(type == "update"){
                        getUserWiseId()
                    }

                }else{
//                   ToastUtils.errorToast(this,response.message)
                }
            }

            getDataAccessDropDown()

        }
    }

    private fun getDataAccessDropDown(){
        userViewModel.getDataAccessDropDownResult(this)
    }

    private fun initView(){

        if(type == "add"){
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.add_user)
            binding.btnSave.text = getString(R.string.save)
        }else{
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.update_user)
            binding.btnSave.text = getString(R.string.update)
            binding.layoutToolbar.ivDelete.visibility = View.VISIBLE
        }

        binding.rvUserPermission.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)
        binding.rvUserPermission.adapter = UserPermissionAdapter(this, emptyList())

        val statePlaceholder = listOf(SearchableSpinnerModel(getString(R.string.select_role), 0))
        val stateAdapter = SpinnerAdapter(this, statePlaceholder)
        binding.spinnerRole.searchableSpinner.adapter = stateAdapter

    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.ivContactBook.setOnClickListener {
            ContactPickerHelper.openContactPickerWithPermission(this)
        }

        binding.etCenter.setOnClickListener {
            val intent = Intent(this, CenterSelectionActivity::class.java)
            intent.putExtra("type", "center_selection")
            startActivityForResult(intent, REQUEST_CODE_SELECTED_CENTER)
        }

        binding.spinnerRole.searchableSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position != 0 ) {
                    if(CommonUtils.checkInternet(this@AddUserManagementActivity)){
                        getAllMenu(listRole[position].RoleId)
                    }else{
                        ToastUtils.showNoInternetToast(this@AddUserManagementActivity)
                    }
                }
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.layoutToolbar.ivDelete.setOnClickListener {


            CommonUtils.showCustomConfirmDialog(this, title = getString(R.string.delete_user_rights),
                getString(R.string.delete_user_rights_msg),
                cancelText = getString(R.string.yes),
                okText = getString(R.string.no), listener = object : ConfirmAlertDialogListener {
                    override fun onCancel() {

                        if(CommonUtils.checkInternet(this@AddUserManagementActivity)){

                            deleteUserRights()

                        }else{
                            ToastUtils.showNoInternetToast(this@AddUserManagementActivity)
                        }

                    }

                    override fun onOk() {

                    }
                })
        }

        binding.btnSave.setOnClickListener {

            if(Validations.validateMobileNumber(this,binding.etMobileNo,binding.tlMobileNo) &&
                Validations.validateEmptyField(binding.etName,binding.tlName,getString(R.string.validation_name))){

                if(Validations.validateEmptyField(binding.etCenter,binding.tlCenter,
                        getString(R.string.validation_select_center))){

                    if(binding.spinnerRole.searchableSpinner.selectedItemPosition == 0){
                        ToastUtils.errorToast(this, getString(R.string.validation_role))
                    }else{
                        if(CommonUtils.checkInternet(this)){

                            val selectedPermissions = userPermissionAdapter.getSelectedChildIds()
                            val selectedPermissionsString = selectedPermissions.joinToString(",")


                            val requestPayload = centerList.map { map->
                                Societies(
                                    societyId = map.SDId.toString()
                                )
                            }

                            val requestUserRights = RequestUserInsertRightsModel(
                                companyId =  PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID),
                                cUserId = PreferenceUtils.getString(AppConstants.PREF_USER_ID),
                                mobileNo = binding.etMobileNo.text.toString(),
                                RoleId = listRole[binding.spinnerRole.searchableSpinner.selectedItemPosition].RoleId.toString(),
                                firstName = binding.etName.text.toString(),
                                lastName = "",
                                menuIds = selectedPermissionsString,
                                sdid = PreferenceUtils.getString(AppConstants.PREF_SD_ID),
                                remark = "",
                                accessId = listDataAccess[binding.spinnerDataAccess.searchableSpinner.selectedItemPosition].DataAccessId.toString(),
                                fromDate = "",
                                toDate = "",
                                uT_Societies = requestPayload
                            )



                            userViewModel.insertUserRights(this,requestUserRights)


                        }else{
                            ToastUtils.showNoInternetToast(this)
                        }
                    }

                }


            }
        }

    }

    private fun deleteUserRights(){

        var userId = ""
        if(intent != null){
            userId = intent.getStringExtra("user_id").toString()
        }else{
            userId = ""
        }
        userViewModel.deleteUserRights(this,userId)

    }

    private fun getAllMenu(roleId : Int){

        val map = HashMap<String,String>()
        map["RoleId"] = roleId.toString()

        rolesViewModel.getAllMenu(this,map)

    }

    private fun observeGetAllMenu(){

        rolesViewModel.getAllMenuResult.observe(this){response->

            if(response.issuccessful){

                if(response.data.roleRight.isNotEmpty()){
                    userPermissionAdapter= UserPermissionAdapter(this,response.data.roleRight, isDisable = true)
                    binding.rvUserPermission.adapter = userPermissionAdapter
                }

            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if(requestCode == REQUEST_CODE_SELECTED_CENTER && resultCode == RESULT_OK){
            val selectedCenterJson = data?.getStringExtra("selected_centers")
            val isAllSelected = data?.getBooleanExtra("is_all_selected", false)

            val type = object : TypeToken<ArrayList<GetAllSocietyListModel.GetAllSocietyData>>() {}.type
            centerList = Gson().fromJson(selectedCenterJson,type)
            val centerNames = centerList.joinToString(", ") { it.Society }
            centerIds = centerList.joinToString(", ") { it.SDId.toString() }
            binding.etCenter.setText(centerNames)
            Log.d("TAG", "onActivityResult Center Name : $centerNames")
            Log.d("TAG", "onActivityResult : $selectedCenterJson")
            Log.d("TAG", "onActivityResult selectedCenterIds : $centerIds")
        }
        else{
            ContactPickerHelper.handleContactResult(this,requestCode,resultCode,data,object : ContactPickerHelper.ContactPickerListener{
                override fun onContactSelected(contactName: String, contactNo: String) {
                    Log.d("TAG", "onContactSelected : $contactName --> $contactNo")
                    var formattedContactNo = contactNo.replace("\\s".toRegex(), "")
                    formattedContactNo = formattedContactNo.replace(Regex("^\\+?91"), "")
                    binding.etName.setText(contactName)
                    binding.etMobileNo.setText(formattedContactNo)
                }

                override fun onContactPickerError(error: String) {
                    Log.d("TAG", "onContactPickerError : $error")
                }
            })
        }


    }

}