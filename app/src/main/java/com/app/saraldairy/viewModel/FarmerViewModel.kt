package com.app.saraldairy.viewModel

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.saraldairy.models.BaseModel
import com.app.saraldairy.models.GetAllFarmerModel
import com.app.saraldairy.models.GetFarmerByIdModel
import com.app.saraldairy.models.GetFarmerDropDownModel
import com.app.saraldairy.repository.MainRepository
import com.app.saraldairy.ui.activities.farmers.model.ExportFarmerModel
import com.app.saraldairy.ui.activities.farmers.model.ImportFarmerModel
import com.app.saraldairy.ui.activities.farmers.model.RequestImportFarmerModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FarmerViewModel @Inject constructor(val mainRepository: MainRepository,
    val apiController: ApiController) : ViewModel() {

    private val _getAllFarmerList : MutableLiveData<GetAllFarmerModel> = MutableLiveData()
    var getAllFarmerListResult : LiveData<GetAllFarmerModel> = _getAllFarmerList

    private val _addFarmerList : MutableLiveData<BaseModel> = MutableLiveData()
    var addFarmerResult : LiveData<BaseModel> = _addFarmerList

    private val _updateFarmerList : MutableLiveData<BaseModel> = MutableLiveData()
    var updateFarmerResult : LiveData<BaseModel> = _updateFarmerList

    private val _getFarmerDropdownList : MutableLiveData<GetFarmerDropDownModel> = MutableLiveData()
    var getFarmerDropdownResult : LiveData<GetFarmerDropDownModel> = _getFarmerDropdownList

    private val _getFarmerByIdList : MutableLiveData<GetFarmerByIdModel> = MutableLiveData()
    var getFarmerByIdResult : LiveData<GetFarmerByIdModel> = _getFarmerByIdList

    private val _importFarmerList : MutableLiveData<ImportFarmerModel> = MutableLiveData()
    var importFarmerResult : LiveData<ImportFarmerModel> = _importFarmerList

    private val _exportFarmerList : MutableLiveData<ExportFarmerModel> = MutableLiveData()
    var exportFarmerResult : LiveData<ExportFarmerModel> = _exportFarmerList


    fun getAllFarmerList(context: AppCompatActivity, map: Map<String,String>){
        apiController.executeApiCall(context,viewModelScope,_getAllFarmerList){
            mainRepository.getAllFarmer(map)
        }
    }

    fun addFarmer(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_addFarmerList){
            mainRepository.addFarmer(map)
        }
    }

    fun updateFarmer(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_updateFarmerList){
            mainRepository.updateFarmer(map)
        }
    }

    fun getFarmerDropdown(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_getFarmerDropdownList){
            mainRepository.getFarmerDropdown(map)
        }
    }

    fun getFarmerById(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_getFarmerByIdList, isLoading = false){
            mainRepository.getFarmerById(map)
        }
    }

    fun importFarmer(context:AppCompatActivity,requestImportFarmerModel: RequestImportFarmerModel){
        apiController.executeApiCall(context,viewModelScope,_importFarmerList, isLoading = true){
            mainRepository.importFarmer(requestImportFarmerModel)
        }
    }

    fun exportFarmer(context:AppCompatActivity,map: Map<String, String>){
        apiController.executeApiCall(context,viewModelScope,_exportFarmerList, isLoading = true){
            mainRepository.exportFarmer(map)
        }
    }

}