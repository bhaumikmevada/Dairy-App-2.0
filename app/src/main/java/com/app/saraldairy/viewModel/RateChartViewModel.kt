package com.app.saraldairy.viewModel

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.saraldairy.models.BaseModel
import com.app.saraldairy.models.LoginModel
import com.app.saraldairy.models.RateChartFormatDropDownModel
import com.app.saraldairy.repository.MainRepository
import com.app.saraldairy.ui.activities.rate_chart.model.GetRateChartHistoryModel
import com.app.saraldairy.ui.activities.rate_chart.model.GetRateChartModel
import com.app.saraldairy.ui.activities.rate_chart.model.RequestRateJsonModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RateChartViewModel @Inject constructor(private var mainRepository: MainRepository,
                                             private val apiController: ApiController) : ViewModel() {

    private var _rateChartDropDownFormat : MutableLiveData<RateChartFormatDropDownModel> = MutableLiveData()
    val rateChartDropdownResult : LiveData<RateChartFormatDropDownModel> get() = _rateChartDropDownFormat

    private var _addRateChartFormat : MutableLiveData<BaseModel> = MutableLiveData()
    val addRateChartResult : LiveData<BaseModel> get() = _addRateChartFormat

    private var _getRateChart : MutableLiveData<GetRateChartModel> = MutableLiveData()
    val getRateChartResult : LiveData<GetRateChartModel> get() = _getRateChart

    private var _getRateChartHistory : MutableLiveData<GetRateChartHistoryModel> = MutableLiveData()
    val getRateChartHistoryResult : LiveData<GetRateChartHistoryModel> get() = _getRateChartHistory

    private var _rateMapping : MutableLiveData<BaseModel> = MutableLiveData()
    val rateMappingResult : LiveData<BaseModel> get() = _rateMapping

    fun rateMapping(context: AppCompatActivity,map: Map<String,String>){
        apiController.executeApiCall(context,viewModelScope,_rateMapping,){
            mainRepository.rateMapping(map)
        }
    }

    fun getRateChartDropDownFormat(context: AppCompatActivity){
        apiController.executeApiCall(context,viewModelScope,_rateChartDropDownFormat,){
            mainRepository.rateChartDropDownFormat()
        }
    }

    fun addRateChart(context:AppCompatActivity,requestPayload: RequestRateJsonModel){
        apiController.executeApiCall(context,viewModelScope,_addRateChartFormat){
            mainRepository.addRateChart(requestPayload)
        }
    }

    fun getRateChart(context:AppCompatActivity,map: Map<String,String>){
        apiController.executeApiCall(context,viewModelScope,_getRateChart){
            mainRepository.getRateChart(map)
        }
    }

    fun getRateChartHistory(context:AppCompatActivity,map: Map<String,String>){
        apiController.executeApiCall(context,viewModelScope,_getRateChartHistory){
            mainRepository.getRateChartHistory(map)
        }
    }

}