package com.app.saraldairy.repository

import com.app.saraldairy.api.ApiInterface
import com.app.saraldairy.ui.activities.collections.model.RequestImportCollectionFarmer
import com.app.saraldairy.ui.activities.farmers.model.RequestImportFarmerModel
import com.app.saraldairy.ui.activities.permission_management.user_management.model.RequestUserInsertRightsModel
import com.app.saraldairy.ui.activities.rate_chart.model.RequestRateJsonModel
import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.Part
import javax.inject.Inject

class MainRepository @Inject constructor(val apiInterface: ApiInterface)  {

    suspend fun getLogin(map: Map<String,String>) = apiInterface.getLogin(map)
    suspend fun getRegister(map: Map<String, String>) = apiInterface.getRegister(map)
    suspend fun getForgotPassword(map: Map<String, String>) = apiInterface.getForgotPassword(map)
    suspend fun getVerifyOtp(map: Map<String, String>) = apiInterface.getVerifyOtp(map)
    suspend fun getUserDropdown() = apiInterface.getUserDropdown()
    suspend fun resetPassword(map: Map<String, String>) = apiInterface.resetPassword(map)
    suspend fun getVillage(map: Map<String, String>) = apiInterface.getVillage(map)
    suspend fun getAllSettingsDropDown() = apiInterface.getAllDropDownSettings()
    suspend fun getAllSocietyName(map: Map<String, String>) = apiInterface.getAllSocietyName(map)
    suspend fun updateSettings(map: Map<String, String>) = apiInterface.updateSettings(map)
    suspend fun getSettingsById(map: Map<String, String>) = apiInterface.getSettingsById(map)
    suspend fun paymentRegisterSetting(map: Map<String, String>) = apiInterface.paymentRegisterSetting(map)
    suspend fun collectionSetting(map: Map<String, String>) = apiInterface.collectionSetting(map)
    suspend fun milkSaleBillPrintSetting(map: Map<String, String>) = apiInterface.milkSaleBillPrintSetting(map)
    suspend fun invoiceSetting(map: Map<String, String>) = apiInterface.invoiceSetting(map)
    suspend fun addCenter(map: Map<String, String>) = apiInterface.addCenter(map)
    suspend fun updateCenter(map: Map<String, String>) = apiInterface.updateCenter(map)
    suspend fun getCenterSocietyDropdown(map: Map<String, String>) = apiInterface.getCenterSocietyDropdown(map)
    suspend fun getSocietyCenterById(map: Map<String, String>) = apiInterface.getCenterSocietyById(map)
    suspend fun subscriptionList(map: Map<String, String>) = apiInterface.subscriptionList(map)
    suspend fun verifyUser(map: Map<String, String>) = apiInterface.verifyUser(map)
    suspend fun getAllFarmer(map: Map<String, String>) = apiInterface.getAllFarmer(map)
    suspend fun addFarmer(map: Map<String, String>) = apiInterface.addFarmer(map)
    suspend fun updateFarmer(map: Map<String, String>) = apiInterface.updateFarmer(map)
    suspend fun getFarmerDropdown(map: Map<String, String>) = apiInterface.getFarmerDropdown(map)
    suspend fun getFarmerById(map: Map<String, String>) = apiInterface.getFarmerById(map)
    suspend fun getUserById(map: Map<String, String>) = apiInterface.getUserById(map)
    suspend fun updateUser(map: Map<String, String>) = apiInterface.updateUser(map)
    suspend fun rateChartDropDownFormat() = apiInterface.rateChartDropdownFormat()
    suspend fun addRateChart(requestPayload: RequestRateJsonModel) = apiInterface.addRateChart(requestPayload)
    suspend fun getRateChart(map: Map<String, String>) = apiInterface.getRateChart(map)
    suspend fun getRateChartHistory(map: Map<String, String>) = apiInterface.getRateChartHistory(map)
    suspend fun importFarmer(requestImportFarmerModel: RequestImportFarmerModel) = apiInterface.importFarmer(requestImportFarmerModel)
    suspend fun collectionRateDownload(map: Map<String, String>) = apiInterface.collectionRateDownload(map)
    suspend fun exportFarmer(map: Map<String, String>) = apiInterface.exportFarmer(map)
    suspend fun getFarmerCollection(map: Map<String, String>) = apiInterface.getFarmerCollection(map)
    suspend fun getFarmerListCollection(map: Map<String, String>) = apiInterface.getFarmerListCollection(map)
    suspend fun insertManualFarmerCollection(map: Map<String, String>) = apiInterface.insertManualFarmerCollection(map)
    suspend fun importFarmerCollection(requestImportFarmerModel: RequestImportCollectionFarmer) = apiInterface.importFarmerCollection(requestImportFarmerModel)
    suspend fun getFarmerCollectionById(map: Map<String, String>) = apiInterface.getFarmerCollectionById(map)
    suspend fun updateFarmerCollection(map: Map<String, String>) = apiInterface.updateFarmerCollection(map)
    suspend fun deleteFarmerCollection(map: Map<String, String>) = apiInterface.deleteFarmerCollection(map)
    suspend fun getMachineFarmerDropDown(map: Map<String, String>) = apiInterface.getMachineFarmerDropDown(map)
    suspend fun getMachineDetails(map: Map<String, String>) = apiInterface.getMachineDetails(map)
    suspend fun addUpdateMilkAnalyzer(map: Map<String, String>) = apiInterface.addUpdateMilkAnalyzer(map)
    suspend fun addUpdateWeightScale(map: Map<String, String>) = apiInterface.addUpdateWeightScale(map)
    suspend fun addUpdateReceiptPrinter(map: Map<String, String>) = apiInterface.addUpdateReceiptPrinter(map)
    suspend fun dateWiseReportList(map: Map<String, String>) = apiInterface.dateWiseReport(map)
    suspend fun dayWiseReportList(map: Map<String, String>) = apiInterface.dayWiseReport(map)
    suspend fun farmerWiseReportList(map: Map<String, String>) = apiInterface.farmerWiseReport(map)
    suspend fun centerWiseReportList(map: Map<String, String>) = apiInterface.centerWiseReport(map)
    suspend fun collectionAdjustment(map: Map<String, String>) = apiInterface.collectionAdjustment(map)
    suspend fun getRoles(map: Map<String, String>) = apiInterface.getRoles(map)
    suspend fun getAllMenu(map: Map<String, String>) = apiInterface.getAllMenu(map)
    suspend fun insertRole(map: Map<String, String>) = apiInterface.insertRole(map)
    suspend fun updateRole(map: Map<String, String>) = apiInterface.updateRole(map)
    suspend fun deleteRole(map: Map<String, String>) = apiInterface.deleteRole(map)
    suspend fun getDataAccessDropdown() = apiInterface.getDataAccessDropdown()
    suspend fun insertUserRights(requestUserInsertRightsModel: RequestUserInsertRightsModel) = apiInterface.insertUserRights(requestUserInsertRightsModel)
    suspend fun getUserRights(companyId : String) = apiInterface.getUserRights(companyId)
    suspend fun downloadSettings(map: Map<String, String>) = apiInterface.downloadSettings(map)
    suspend fun uploadCenterLogo(@Part sdId: MultipartBody.Part,@Part centerLogo: MultipartBody.Part) = apiInterface.uploadCenterLogo(sdId,centerLogo)
    suspend fun uploadUserProfile(@Part userId: MultipartBody.Part,@Part profilePic: MultipartBody.Part) = apiInterface.uploadUserProfile(userId,profilePic)
    suspend fun getUserRightsById(map: Map<String, String>) = apiInterface.getUserRightsById(map)
    suspend fun deleteUserRights(userId : String) = apiInterface.deleteUserRights(userId)
    suspend fun rateReCalculation(map: Map<String, String>) = apiInterface.rateRecalculation(map)
    suspend fun dateCenterReport(map: Map<String, String>) = apiInterface.dateWiseCenterReport(map)
    suspend fun rateMapping(map: Map<String, String>) = apiInterface.rateMapping(map)

}