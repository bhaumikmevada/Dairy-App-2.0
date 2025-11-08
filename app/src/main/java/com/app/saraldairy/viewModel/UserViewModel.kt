package com.app.saraldairy.viewModel

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.saraldairy.models.BaseModel
import com.app.saraldairy.repository.MainRepository
import com.app.saraldairy.ui.activities.permission_management.user_management.model.GetDataAccessDropDownModel
import com.app.saraldairy.ui.activities.permission_management.user_management.model.GetUserRightsModel
import com.app.saraldairy.ui.activities.permission_management.user_management.model.GetUserWiseRightsModel
import com.app.saraldairy.ui.activities.permission_management.user_management.model.RequestUserInsertRightsModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(var apiController: ApiController,
    var mainRepository: MainRepository) : ViewModel(){

    private var _getDataAccessDropDown : MutableLiveData<GetDataAccessDropDownModel> = MutableLiveData()
    val getDataAccessDropDownResult : LiveData<GetDataAccessDropDownModel> get() = _getDataAccessDropDown

    private var _insertUserRights : MutableLiveData<BaseModel> = MutableLiveData()
    val insertUserRightsResult : LiveData<BaseModel> get() = _insertUserRights

    private var _getUserRights : MutableLiveData<GetUserRightsModel> = MutableLiveData()
    val getUserRightsResult : LiveData<GetUserRightsModel> get() = _getUserRights

    private var _getUserWiseRights : MutableLiveData<GetUserWiseRightsModel> = MutableLiveData()
    val getUserWiseRightsResult : LiveData<GetUserWiseRightsModel> get() = _getUserWiseRights

    private var _deleteUserWiseRights : MutableLiveData<BaseModel> = MutableLiveData()
    val deleteUserWiseRightsResult : LiveData<BaseModel> get() = _deleteUserWiseRights

    fun deleteUserRights(context: AppCompatActivity,userId : String){
        apiController.executeApiCall(context,viewModelScope,_deleteUserWiseRights){
            mainRepository.deleteUserRights(userId)
        }
    }

    fun getUserRightsById(context: AppCompatActivity,map: Map<String,String>){
        apiController.executeApiCall(context,viewModelScope,_getUserWiseRights,isLoading = false){
            mainRepository.getUserRightsById(map)
        }
    }

    fun getUserRights(context: AppCompatActivity,companyId : String){
        apiController.executeApiCall(context,viewModelScope,_getUserRights){
            mainRepository.getUserRights(companyId)
        }
    }

    fun getDataAccessDropDownResult(context: AppCompatActivity){
        apiController.executeApiCall(context,viewModelScope,_getDataAccessDropDown,){
            mainRepository.getDataAccessDropdown()
        }
    }

    fun insertUserRights(context: AppCompatActivity,requestUserInsertRightsModel: RequestUserInsertRightsModel){
        apiController.executeApiCall(context,viewModelScope,_insertUserRights,){
            mainRepository.insertUserRights(requestUserInsertRightsModel)
        }
    }
}