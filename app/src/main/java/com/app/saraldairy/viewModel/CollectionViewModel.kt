package com.app.saraldairy.viewModel

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.saraldairy.models.BaseModel
import com.app.saraldairy.repository.MainRepository
import com.app.saraldairy.ui.activities.collections.model.CollectionAdjustmentModel
import com.app.saraldairy.ui.activities.collections.model.CollectionRateDownloadModel
import com.app.saraldairy.ui.activities.collections.model.GetCollectionByIdModel
import com.app.saraldairy.ui.activities.collections.model.GetFarmerCollectionModel
import com.app.saraldairy.ui.activities.collections.model.GetFarmerListCollectionModel
import com.app.saraldairy.ui.activities.collections.model.GetMachineDetailModel
import com.app.saraldairy.ui.activities.collections.model.GetMachineDropdownModel
import com.app.saraldairy.ui.activities.collections.model.InsertFarmerCollectionModel
import com.app.saraldairy.ui.activities.collections.model.RequestImportCollectionFarmer
import com.app.saraldairy.ui.activities.farmers.model.RequestImportFarmerModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CollectionViewModel @Inject constructor(private var mainRepository: MainRepository,
                                              private val apiController: ApiController) : ViewModel() {

    private val _collectionDownloadRateList = MutableLiveData<CollectionRateDownloadModel>()
    val collectionDownloadRateResult : LiveData<CollectionRateDownloadModel> = _collectionDownloadRateList

    private val _getFarmerCollectionList = MutableLiveData<GetFarmerCollectionModel>()
    val getFarmerCollectionList : LiveData<GetFarmerCollectionModel> = _getFarmerCollectionList

    private val _getFarmerListCollectionList = MutableLiveData<GetFarmerListCollectionModel>()
    val getFarmerListCollectionList : LiveData<GetFarmerListCollectionModel> = _getFarmerListCollectionList

    private val _insertManualFarmerCollectionList = MutableLiveData<InsertFarmerCollectionModel>()
    val insertManualFarmerCollectionList : LiveData<InsertFarmerCollectionModel> = _insertManualFarmerCollectionList

    private val _importFarmerCollectionList = MutableLiveData<BaseModel>()
    val importFarmerCollectionResult : LiveData<BaseModel> = _importFarmerCollectionList

    private val _getFarmerCollectionByIdList = MutableLiveData<GetCollectionByIdModel>()
    val getFarmerCollectionByIdResult : LiveData<GetCollectionByIdModel> = _getFarmerCollectionByIdList

    private val _updateFarmerCollectionList = MutableLiveData<BaseModel>()
    val updateFarmerCollectionListResult : LiveData<BaseModel> = _updateFarmerCollectionList

    private val _deleteFarmerCollectionList = MutableLiveData<BaseModel>()
    val deleteFarmerCollectionListResult : LiveData<BaseModel> = _deleteFarmerCollectionList

    private val _getMachineDropdown = MutableLiveData<GetMachineDropdownModel>()
    val getMachineDropdownResult : LiveData<GetMachineDropdownModel> = _getMachineDropdown

    private val _getMachineDetails = MutableLiveData<GetMachineDetailModel>()
    val getMachineDetailsResult : LiveData<GetMachineDetailModel> = _getMachineDetails

    private val _addUpdateMilkAnalyzer = MutableLiveData<BaseModel>()
    val addUpdateMilkAnalyzerResult : LiveData<BaseModel> = _addUpdateMilkAnalyzer

    private val _addUpdateReceiptPrinter = MutableLiveData<BaseModel>()
    val addUpdateReceiptResult : LiveData<BaseModel> = _addUpdateReceiptPrinter

    private val _addUpdateWeightScale = MutableLiveData<BaseModel>()
    val addUpdateWeightScaleResult : LiveData<BaseModel> = _addUpdateWeightScale

    private val _collectionAdjustment = MutableLiveData<CollectionAdjustmentModel>()
    val collectionAdjustmentResult : LiveData<CollectionAdjustmentModel> = _collectionAdjustment

    private val _rateReCalculation = MutableLiveData<BaseModel>()
    val rateReCalculationResult : LiveData<BaseModel> = _rateReCalculation

//    fun checkIfCollectionsMatch(downloadCol: String, collectionCol: String) {
//        viewModelScope.launch {
//            val result = collectionRepository.hasMatchingCollections(downloadCol, collectionCol)
//            _matchResult.postValue(result)
//        }
//    }

    fun rateRecCalculation(context:AppCompatActivity,map: HashMap<String,String>){
        apiController.executeApiCall(context,viewModelScope,_rateReCalculation){
            mainRepository.rateReCalculation(map)
        }
    }

    fun collectionDownloadRate(context:AppCompatActivity,map: HashMap<String,String>){
        apiController.executeApiCall(context,viewModelScope,_collectionDownloadRateList,isLoading = false){
            mainRepository.collectionRateDownload(map)
        }
    }

    fun getFarmerCollection(context:AppCompatActivity,map: HashMap<String, String>) {
        apiController.executeApiCall(context,viewModelScope,_getFarmerCollectionList){
            mainRepository.getFarmerCollection(map)
        }
    }

    fun getFarmerListCollection(context:AppCompatActivity,map: HashMap<String, String>) {
        apiController.executeApiCall(context,viewModelScope,_getFarmerListCollectionList, isLoading = false){
            mainRepository.getFarmerListCollection(map)
        }
    }

    fun insertManualFarmerCollection(context:AppCompatActivity,map: HashMap<String, String>) {
        apiController.executeApiCall(context,viewModelScope,_insertManualFarmerCollectionList, isLoading = true){
            mainRepository.insertManualFarmerCollection(map)
        }
    }

    fun importFarmerCollection(context:AppCompatActivity,requestImportFarmerModel: RequestImportCollectionFarmer){
        apiController.executeApiCall(context,viewModelScope,_importFarmerCollectionList,isLoading = false){
            mainRepository.importFarmerCollection(requestImportFarmerModel)
        }
    }

    fun getFarmerCollectionById(context:AppCompatActivity,map: HashMap<String, String>){
        apiController.executeApiCall(context,viewModelScope,_getFarmerCollectionByIdList, isLoading = false){
            mainRepository.getFarmerCollectionById(map)
        }
    }

    fun updateFarmerCollection(context: AppCompatActivity, map: HashMap<String, String>){
        apiController.executeApiCall(context,viewModelScope,_updateFarmerCollectionList){
            mainRepository.updateFarmerCollection(map)
        }
    }

    fun deleteFarmerCollection(context:AppCompatActivity,map: HashMap<String, String>){
        apiController.executeApiCall(context,viewModelScope,_deleteFarmerCollectionList){
            mainRepository.deleteFarmerCollection(map)
        }
    }

    fun getMachineDropdown(context:AppCompatActivity,map: HashMap<String, String>){
        apiController.executeApiCall(context,viewModelScope,_getMachineDropdown){
            mainRepository.getMachineFarmerDropDown(map)
        }
    }

    fun getMachineDetails(context:AppCompatActivity,map: HashMap<String, String>){
        apiController.executeApiCall(context,viewModelScope,_getMachineDetails){
            mainRepository.getMachineDetails(map)
        }
    }

    fun addUpdateMilkAnalyzer(context:AppCompatActivity,map: HashMap<String, String>){
        apiController.executeApiCall(context,viewModelScope,_addUpdateMilkAnalyzer){
            mainRepository.addUpdateMilkAnalyzer(map)
        }
    }

    fun addUpdateWeightScale(context:AppCompatActivity,map: HashMap<String, String>){
        apiController.executeApiCall(context,viewModelScope,_addUpdateWeightScale){
            mainRepository.addUpdateWeightScale(map)
        }
    }

    fun addUpdatReceiptPrinter(context:AppCompatActivity,map: HashMap<String, String>){
        apiController.executeApiCall(context,viewModelScope,_addUpdateReceiptPrinter){
            mainRepository.addUpdateReceiptPrinter(map)
        }
    }

    fun collectionAdjustment(context:AppCompatActivity,map: HashMap<String, String>){
        apiController.executeApiCall(context,viewModelScope,_collectionAdjustment,isLoading = false){
            mainRepository.collectionAdjustment(map)
        }
    }



}