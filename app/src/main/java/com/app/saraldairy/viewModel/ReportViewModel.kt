package com.app.saraldairy.viewModel

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.saraldairy.repository.MainRepository
import com.app.saraldairy.ui.activities.reports.collections.model.CenterWiseSummaryReportModel
import com.app.saraldairy.ui.activities.reports.collections.model.DateCenterReportModel
import com.app.saraldairy.ui.activities.reports.collections.model.DateWiseReportModel
import com.app.saraldairy.ui.activities.reports.collections.model.DayWiseReportModel
import com.app.saraldairy.ui.activities.reports.collections.model.FarmerWiseReportModel
import com.app.saraldairy.ui.activities.reports.collections.model.GetReportURLModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(val mainRepository: MainRepository,
    val apiController: ApiController) : ViewModel() {

    private val _dateWiseReportList : MutableLiveData<DateWiseReportModel> = MutableLiveData()
    val dateWiseReportList : MutableLiveData<DateWiseReportModel> get() = _dateWiseReportList

    private val _dayWiseReportList : MutableLiveData<DayWiseReportModel> = MutableLiveData()
    val dayWiseReportList : MutableLiveData<DayWiseReportModel> get() = _dayWiseReportList


    private val _farmerWiseReportList : MutableLiveData<FarmerWiseReportModel> = MutableLiveData()
    val farmerWiseReportList : MutableLiveData<FarmerWiseReportModel> get() = _farmerWiseReportList

    private val _centerWiseReportList : MutableLiveData<CenterWiseSummaryReportModel> = MutableLiveData()
    val centerWiseReportList : MutableLiveData<CenterWiseSummaryReportModel> get() = _centerWiseReportList

    private val _dateCenterReportList : MutableLiveData<DateCenterReportModel> = MutableLiveData()
    val dateCenterReportList : MutableLiveData<DateCenterReportModel> get() = _dateCenterReportList

    private val _getReportPdfList : MutableLiveData<GetReportURLModel> = MutableLiveData()
    val getReportPdfList : MutableLiveData<GetReportURLModel> get() = _getReportPdfList

    fun getReportPdf(activity : AppCompatActivity,map: Map<String,String>){
        apiController.executeApiCall(activity,viewModelScope,getReportPdfList){
            mainRepository.getReportPdf(map)
        }
    }

    fun dateCenterReportList(activity : AppCompatActivity,map: Map<String,String>){
        apiController.executeApiCall(activity,viewModelScope,dateCenterReportList){
            mainRepository.dateCenterReport(map)
        }
    }

    fun dateWiseReportList(activity : AppCompatActivity,map: Map<String,String>){
        apiController.executeApiCall(activity,viewModelScope,_dateWiseReportList){
            mainRepository.dateWiseReportList(map)
        }
    }

    fun farmerWiseReportList(activity : AppCompatActivity,map: Map<String,String>){
        apiController.executeApiCall(activity,viewModelScope,_farmerWiseReportList){
            mainRepository.farmerWiseReportList(map)
        }
    }

    fun centerWiseReportList(activity : AppCompatActivity,map: Map<String,String>){
        apiController.executeApiCall(activity,viewModelScope,_centerWiseReportList){
            mainRepository.centerWiseReportList(map)
        }
    }

    fun dayWiseReportList(activity : AppCompatActivity,map: Map<String,String>){
        apiController.executeApiCall(activity,viewModelScope,_dayWiseReportList){
            mainRepository.dayWiseReportList(map)
        }
    }
}