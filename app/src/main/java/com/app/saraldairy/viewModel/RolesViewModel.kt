package com.app.saraldairy.viewModel

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.saraldairy.models.BaseModel
import com.app.saraldairy.repository.MainRepository
import com.app.saraldairy.ui.activities.permission_management.role_management.model.GetAllMenuModel
import com.app.saraldairy.ui.activities.permission_management.role_management.model.GetRolesModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RolesViewModel @Inject constructor(val mainRepository: MainRepository,
    val apiController: ApiController) : ViewModel() {

    private val _roleList = MutableLiveData<GetRolesModel>()
    val roleListResult : MutableLiveData<GetRolesModel> get() = _roleList

    private val _getAllMenu = MutableLiveData<GetAllMenuModel>()
    val getAllMenuResult : MutableLiveData<GetAllMenuModel> get() = _getAllMenu

    private val _insertRole = MutableLiveData<BaseModel>()
    val insertRoleResult : MutableLiveData<BaseModel> get() = _insertRole

    private val _updateRole = MutableLiveData<BaseModel>()
    val updateRoleResult : MutableLiveData<BaseModel> get() = _updateRole

    private val _deleteRole = MutableLiveData<BaseModel>()
    val deleteRoleResult : MutableLiveData<BaseModel> get() = _deleteRole


    fun getRoleList(activity : AppCompatActivity,map: Map<String,String>) {
        apiController.executeApiCall(activity,viewModelScope,roleListResult,isLoading = true){
            mainRepository.getRoles(map)
        }
    }

    fun getAllMenu(activity : AppCompatActivity,map: Map<String,String>) {
        apiController.executeApiCall(activity,viewModelScope,getAllMenuResult,isLoading = true){
            mainRepository.getAllMenu(map)
        }
    }

    fun insertRole(activity: AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(activity,viewModelScope,insertRoleResult){
            mainRepository.insertRole(map)
        }
    }

    fun updateRole(activity: AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(activity,viewModelScope,updateRoleResult){
            mainRepository.updateRole(map)
        }
    }

    fun deleteRole(activity: AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(activity,viewModelScope,deleteRoleResult){
            mainRepository.deleteRole(map)
        }
    }
}