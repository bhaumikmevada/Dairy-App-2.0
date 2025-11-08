package com.app.saraldairy.viewModel

import android.app.Activity
import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.saraldairy.models.BaseModel
import com.app.saraldairy.models.DownloadSettingsModel
import com.app.saraldairy.models.GetUserByIdModel
import com.app.saraldairy.models.GetVillageModel
import com.app.saraldairy.models.LoginModel
import com.app.saraldairy.models.UserDropDownModel
import com.app.saraldairy.repository.MainRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import okhttp3.MultipartBody
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(private var mainRepository: MainRepository,
    private val apiController: ApiController) : ViewModel(){

    private var _loginList : MutableLiveData<LoginModel> = MutableLiveData()
    val loginResult : LiveData<LoginModel> get() = _loginList

    private var _registerList : MutableLiveData<BaseModel> = MutableLiveData()
    val registerResult : LiveData<BaseModel> get() = _registerList

    private val _forgotPasswordList  = MutableLiveData<BaseModel>()
    val forgotPasswordResult : LiveData<BaseModel> get() = _forgotPasswordList

    private var _verifyOtpList : MutableLiveData<BaseModel> = MutableLiveData()
    val verifyOtpResult : LiveData<BaseModel> get() = _verifyOtpList

    private var _resetPasswordList : MutableLiveData<BaseModel> = MutableLiveData()
    val resetPasswordResult : LiveData<BaseModel> get() = _resetPasswordList

    private var _userDropDownList : MutableLiveData<UserDropDownModel> = MutableLiveData()
    val userDropDownListResult : LiveData<UserDropDownModel> get() = _userDropDownList

    private var _villageList : MutableLiveData<GetVillageModel> = MutableLiveData()
    val villageListResult : LiveData<GetVillageModel> get() = _villageList

    private var _verifyUserList : MutableLiveData<BaseModel> = MutableLiveData()
    val verifyUserListResult : LiveData<BaseModel> get() = _verifyUserList

    private var _getUserByIdList : MutableLiveData<GetUserByIdModel> = MutableLiveData()
    val getUserByIdListResult : LiveData<GetUserByIdModel> get() = _getUserByIdList

    private var _updateUserList : MutableLiveData<BaseModel> = MutableLiveData()
    val updateUserListResult : LiveData<BaseModel> get() = _updateUserList

    private var _downloadSettingList : MutableLiveData<DownloadSettingsModel> = MutableLiveData()
    val downloadSettingResult : LiveData<DownloadSettingsModel> get() = _downloadSettingList

    private var _uploadUserProfile : MutableLiveData<BaseModel> = MutableLiveData()
    val uploadUserProfileResult : LiveData<BaseModel> = _uploadUserProfile

    fun uploadUserProfile(context: AppCompatActivity, userId : MultipartBody.Part, profilePic : MultipartBody.Part){
        apiController.executeApiCall(context,viewModelScope,_uploadUserProfile){
            mainRepository.uploadUserProfile(userId,profilePic)
        }
    }

    fun getLogin(context: AppCompatActivity, map: Map<String,String>){
        apiController.executeApiCall(context,viewModelScope,_loginList,){
            mainRepository.getLogin(map)
        }
    }

    fun getRegister(context: AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_registerList){
            mainRepository.getRegister(map)
        }
    }

    fun getForgotPassword(context: AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_forgotPasswordList){
            mainRepository.getForgotPassword(map)
        }
    }

    fun getVerifyOtp(context: AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_verifyOtpList){
            mainRepository.getVerifyOtp(map)
        }
    }

    fun resetPassword(context: AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_resetPasswordList){
            mainRepository.resetPassword(map)
        }
    }
    fun getUserDropdown(context: AppCompatActivity){
        apiController.executeApiCall(context,viewModelScope,_userDropDownList){
            mainRepository.getUserDropdown()
        }
    }

    fun getVillage(context: AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_villageList, isLoading = false){
            mainRepository.getVillage(map)
        }
    }

    fun verifyUser(context: AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_verifyUserList){
            mainRepository.verifyUser(map)

        }
    }

    fun getUserById(context: AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_getUserByIdList,isLoading = false) {
            mainRepository.getUserById(map)
        }
    }

    fun updateUser(context: AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_updateUserList){
            mainRepository.updateUser(map)
        }
    }

    fun downloadSettings(context: AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_downloadSettingList, isLoading = false){
            mainRepository.downloadSettings(map)
        }
    }
}