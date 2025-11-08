package com.app.saraldairy.ui.activities.permission_management.role_management

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityAddRoleBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.LoginActivity
import com.app.saraldairy.ui.adapters.UserPermissionAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.ConfirmAlertDialogListener
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations
import com.google.android.material.textfield.TextInputEditText

class AddRoleActivity : BaseActivity() {

    lateinit var binding : ActivityAddRoleBinding

//    val listUserPermission = listOf(
//        UserPermissionModel("Center Level", children = listOf(
//            UserPermissionChild("Collection View"),
//            UserPermissionChild("Collection Add"),
//            UserPermissionChild("Collection Update"),
//            UserPermissionChild("Collection Delete"),
//            UserPermissionChild("Bulk Delete"),
//            UserPermissionChild("Shift Time Restrictions")
//        )),
//        UserPermissionModel("Farmer", children = listOf(
//            UserPermissionChild("Farmer View"),
//            UserPermissionChild("Farmer Add"),
//            UserPermissionChild("Farmer Update")
//        ))
//    )


    var type : String = ""
    var roleId : String = ""
    private lateinit var userPermissionAdapter: UserPermissionAdapter
    private var isEdit : Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddRoleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){
            type = intent.getStringExtra("type").toString()
            roleId = intent.getStringExtra("role_id").toString()
            Log.d("TAG", "onCreate : $roleId")
        }

        initView()
        setListeners()
        observeGetAllMenu()
        observeInsertRole()
        observeUpdateRole()
        observeDeleteRole()

        if(CommonUtils.checkInternet(this)){
            getAllMenu()
        }else{
            ToastUtils.showNoInternetToast(this)
        }

    }

    private fun getAllMenu(){

        val map = HashMap<String,String>()
        if(type == "add"){
            map["RoleId"] = "0"
        }else{
            map["RoleId"] = roleId
        }

        rolesViewModel.getAllMenu(this,map)

    }

    private fun observeGetAllMenu(){

        rolesViewModel.getAllMenuResult.observe(this){response->

            if(response.issuccessful){

                if(response.data.roleRight.isNotEmpty()){
                    userPermissionAdapter= UserPermissionAdapter(this,response.data.roleRight)
                    binding.rvUserPermission.adapter = userPermissionAdapter
                }

                if(type == "update"){
                    binding.etRoleName.setText(response.data.roles.Role)
                }

            }
        }
    }

    private fun observeInsertRole(){

        rolesViewModel.insertRoleResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }

        }
    }

    private fun observeDeleteRole(){

        rolesViewModel.deleteRoleResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }

        }
    }

    private fun observeUpdateRole(){

        rolesViewModel.updateRoleResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }

        }
    }

    private fun initView(){

        if(type == "add"){
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.add_role)
            binding.btnSave.text = getString(R.string.save)
        }else {
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.update_role)
            binding.layoutToolbar.ivDelete.visibility = View.VISIBLE
            binding.btnSave.text = getString(R.string.update)
        }

        binding.rvUserPermission.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)

    }


    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.layoutToolbar.ivDelete.setOnClickListener {
            CommonUtils.showCustomConfirmDialog(this, title = getString(R.string.delete_role),
                getString(R.string.delete_role_msg),
                cancelText = getString(R.string.yes),
                okText = getString(R.string.no), listener = object : ConfirmAlertDialogListener {
                    override fun onCancel() {

                        if(CommonUtils.checkInternet(this@AddRoleActivity)){

                            val map = HashMap<String,String>()
                            map["RoleId"] = roleId
                            rolesViewModel.deleteRole(this@AddRoleActivity,map)

                        }else{
                            ToastUtils.showNoInternetToast(this@AddRoleActivity)
                        }

                    }

                    override fun onOk() {

                    }
                })
        }

        binding.btnSave.setOnClickListener {
            val selectedPermissions = userPermissionAdapter.getSelectedChildIds()
            val selectedPermissionsString = selectedPermissions.joinToString(",")

            if(Validations.validateEmptyField(binding.etRoleName,binding.tlRoleName,
                    getString(R.string.validation_role_name))){

                if(selectedPermissions.isEmpty()){
                    ToastUtils.errorToast(this,
                        getString(R.string.validation_select_role_permission))
                }else{

                    val map = HashMap<String,String>()
                    map["Role"] = binding.etRoleName.text.toString()
                    map["MenuIds"] = selectedPermissionsString
                    map["UserId"] = PreferenceUtils.getString(AppConstants.PREF_USER_ID)
                    map["SDID"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID)
                    map["CompanyId"] = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID)

                    if(type == "add"){
                        map["RoleId"] = "0"
                        rolesViewModel.insertRole(this,map)
                    }else{
                        map["RoleId"] = roleId
                        rolesViewModel.updateRole(this,map)
                    }

                }
            }

        }

    }

}
