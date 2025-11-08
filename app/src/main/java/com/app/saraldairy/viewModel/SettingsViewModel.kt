package com.app.saraldairy.viewModel

import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.saraldairy.api.ApiInterface
import com.app.saraldairy.models.BaseModel
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.models.GetAllSocietyListModel
import com.app.saraldairy.models.GetCenterSocietyDropDownModel
import com.app.saraldairy.models.GetSettingsModel
import com.app.saraldairy.models.GetSocietyCenterByIdModel
import com.app.saraldairy.models.SubScriptionListModel
import com.app.saraldairy.models.UpdateSettingsModel
import com.app.saraldairy.repository.MainRepository
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_NAME
import com.app.saraldairy.utils.PreferenceUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import okhttp3.MultipartBody
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(val mainRepository: MainRepository,
                                            private val apiController: ApiController) : ViewModel() {

    private var _getAllDropDownSettings : MutableLiveData<GetAllDropDownSettingsModel> = MutableLiveData()
    val getAllDropDownSettings : LiveData<GetAllDropDownSettingsModel> get() = _getAllDropDownSettings

    private var _getAllSocietyList : MutableLiveData<GetAllSocietyListModel> = MutableLiveData()
    val getAllSocietyResult : LiveData<GetAllSocietyListModel> = _getAllSocietyList

    private var _updateSettingsList : MutableLiveData<UpdateSettingsModel> = MutableLiveData()
    val updateSettingsResult : LiveData<UpdateSettingsModel> = _updateSettingsList

    private var _getAllSettingsList : MutableLiveData<GetSettingsModel> = MutableLiveData()
    val getAllSettingResult : LiveData<GetSettingsModel> = _getAllSettingsList

    private var _paymentRegisterSettingList : MutableLiveData<BaseModel> = MutableLiveData()
    val paymentRegisterSettingResult : LiveData<BaseModel> = _paymentRegisterSettingList

    private var _collectionSettingList : MutableLiveData<BaseModel> = MutableLiveData()
    val collectionSettingResult : LiveData<BaseModel> = _collectionSettingList

    private var _milkSaleBillPrintSettingList : MutableLiveData<BaseModel> = MutableLiveData()
    val milkSaleBillPrintSettingResult : LiveData<BaseModel> = _milkSaleBillPrintSettingList

    private var _invoiceSettingList : MutableLiveData<BaseModel> = MutableLiveData()
    val invoiceSettingListResult : LiveData<BaseModel> = _invoiceSettingList

    private var _addCenterList : MutableLiveData<BaseModel> = MutableLiveData()
    val addCenterListResult : LiveData<BaseModel> = _addCenterList

    private var _updateCenterList : MutableLiveData<BaseModel> = MutableLiveData()
    val updateCenterListResult : LiveData<BaseModel> = _updateCenterList

    private var _getCenterDropdownList : MutableLiveData<GetCenterSocietyDropDownModel> = MutableLiveData()
    val getCenterDropDownListResult : LiveData<GetCenterSocietyDropDownModel> = _getCenterDropdownList

    private var _getSocietyCenterByIdList : MutableLiveData<GetSocietyCenterByIdModel> = MutableLiveData()
    val getSocietyCenterByIdResult : LiveData<GetSocietyCenterByIdModel> = _getSocietyCenterByIdList

    private var _subscriptionList : MutableLiveData<SubScriptionListModel> = MutableLiveData()
    val subscriptionListResult : LiveData<SubScriptionListModel> = _subscriptionList

    private var _uploadCenterLogo : MutableLiveData<BaseModel> = MutableLiveData()
    val uploadCenterLogoResult : LiveData<BaseModel> = _uploadCenterLogo

    fun uploadCenterImage(context: AppCompatActivity,sdId: MultipartBody.Part,centerLogo: MultipartBody.Part){
        apiController.executeApiCall(context,viewModelScope,_uploadCenterLogo){
            mainRepository.uploadCenterLogo(sdId,centerLogo)
        }
    }

    fun getAllDropDownSettings(context: AppCompatActivity){
        apiController.executeApiCall(context,viewModelScope,_getAllDropDownSettings){
            mainRepository.getAllSettingsDropDown()
        }
    }

    fun getAllSocietyList(context:AppCompatActivity){
        apiController.executeApiCall(context,viewModelScope,_getAllSocietyList){
            val map = HashMap<String, String>()
            map["UserName"] = PreferenceUtils.getString(PREF_USER_NAME)
            mainRepository.getAllSocietyName(map)
        }
    }

    fun updateSettings(context:AppCompatActivity, map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_updateSettingsList){
            Log.d("TAG", "updateSettings params : $map")
            mainRepository.updateSettings(map)
        }
    }

    fun getSettingById(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_getAllSettingsList){
            mainRepository.getSettingsById(map)
        }
    }

    fun paymentRegisterSetting(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_paymentRegisterSettingList){
            mainRepository.paymentRegisterSetting(map)
        }
    }

    fun collectionSetting(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_collectionSettingList){
            mainRepository.collectionSetting(map)
        }
    }

    fun milkSaleBillPrintSetting(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_milkSaleBillPrintSettingList){
            mainRepository.milkSaleBillPrintSetting(map)
        }
    }

    fun invoiceSetting(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_invoiceSettingList){
            mainRepository.invoiceSetting(map)
        }
    }

    fun addCenter(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_addCenterList){
            mainRepository.addCenter(map)
        }
    }

    fun updateCenter(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_updateCenterList){
            mainRepository.updateCenter(map)
        }
    }

    fun getCenterDropDown(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_getCenterDropdownList){
            mainRepository.getCenterSocietyDropdown(map)
        }
    }

    fun getSocietyCenterById(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_getSocietyCenterByIdList,
            isLoading = false){
            mainRepository.getSocietyCenterById(map)
        }
    }

    fun subscriptionList(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_subscriptionList){
            mainRepository.subscriptionList(map)
        }
    }
}