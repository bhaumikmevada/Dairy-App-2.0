package com.app.saraldairy.api

import com.app.saraldairy.models.BaseModel
import com.app.saraldairy.models.DownloadSettingsModel
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.models.GetAllFarmerModel
import com.app.saraldairy.models.GetAllSocietyListModel
import com.app.saraldairy.models.GetCenterSocietyDropDownModel
import com.app.saraldairy.models.GetFarmerByIdModel
import com.app.saraldairy.models.GetFarmerDropDownModel
import com.app.saraldairy.models.GetSettingsModel
import com.app.saraldairy.models.GetSocietyCenterByIdModel
import com.app.saraldairy.models.GetUserByIdModel
import com.app.saraldairy.models.GetVillageModel
import com.app.saraldairy.models.LoginModel
import com.app.saraldairy.models.RateChartFormatDropDownModel
import com.app.saraldairy.models.SubScriptionListModel
import com.app.saraldairy.models.UpdateSettingsModel
import com.app.saraldairy.models.UserDropDownModel
import com.app.saraldairy.ui.activities.collections.model.CollectionAdjustmentModel
import com.app.saraldairy.ui.activities.collections.model.CollectionRateDownloadModel
import com.app.saraldairy.ui.activities.collections.model.GetCollectionByIdModel
import com.app.saraldairy.ui.activities.collections.model.GetFarmerCollectionModel
import com.app.saraldairy.ui.activities.collections.model.GetFarmerListCollectionModel
import com.app.saraldairy.ui.activities.collections.model.GetMachineDetailModel
import com.app.saraldairy.ui.activities.collections.model.GetMachineDropdownModel
import com.app.saraldairy.ui.activities.collections.model.InsertFarmerCollectionModel
import com.app.saraldairy.ui.activities.collections.model.RequestImportCollectionFarmer
import com.app.saraldairy.ui.activities.farmers.model.ExportFarmerModel
import com.app.saraldairy.ui.activities.rate_chart.model.GetRateChartHistoryModel
import com.app.saraldairy.ui.activities.rate_chart.model.GetRateChartModel
import com.app.saraldairy.ui.activities.farmers.model.ImportFarmerModel
import com.app.saraldairy.ui.activities.farmers.model.RequestImportFarmerModel
import com.app.saraldairy.ui.activities.permission_management.role_management.model.GetAllMenuModel
import com.app.saraldairy.ui.activities.permission_management.role_management.model.GetRolesModel
import com.app.saraldairy.ui.activities.permission_management.user_management.model.GetDataAccessDropDownModel
import com.app.saraldairy.ui.activities.permission_management.user_management.model.GetUserRightsModel
import com.app.saraldairy.ui.activities.permission_management.user_management.model.GetUserWiseRightsModel
import com.app.saraldairy.ui.activities.permission_management.user_management.model.RequestUserInsertRightsModel
import com.app.saraldairy.ui.activities.rate_chart.model.RequestRateJsonModel
import com.app.saraldairy.ui.activities.reports.collections.model.CenterWiseSummaryReportModel
import com.app.saraldairy.ui.activities.reports.collections.model.DateCenterReportModel
import com.app.saraldairy.ui.activities.reports.collections.model.DateWiseReportModel
import com.app.saraldairy.ui.activities.reports.collections.model.DayWiseReportModel
import com.app.saraldairy.ui.activities.reports.collections.model.FarmerWiseReportModel
import com.app.saraldairy.ui.activities.reports.collections.model.GetReportURLModel
import com.app.saraldairy.utils.AppConstants
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query
import java.io.File

interface ApiInterface {


    @POST(AppConstants.LOGIN_URL)
    suspend fun getLogin(@Body map : Map<String,String>) : Response<LoginModel>

    @POST(AppConstants.REGISTER_URL)
    suspend fun getRegister(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.FORGOT_PASSWORD_URL)
    suspend fun getForgotPassword(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.VERIFY_OTP_URL)
    suspend fun getVerifyOtp(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.USER_DROPDOWN_URL)
    suspend fun getUserDropdown() : Response<UserDropDownModel>

    @POST(AppConstants.RESET_PASSWORD_URL)
    suspend fun resetPassword(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.GET_VILLAGE_URL)
    suspend fun getVillage(@Body map: Map<String, String>) : Response<GetVillageModel>

    @POST(AppConstants.GET_ALL_DROPDOWN_SETTINGS)
    suspend fun getAllDropDownSettings() : Response<GetAllDropDownSettingsModel>

    @POST(AppConstants.GET_ALL_SOCIETY_NAME)
    suspend fun getAllSocietyName(@Body map: Map<String, String>) : Response<GetAllSocietyListModel>

    @POST(AppConstants.UPDATE_SETTINGS_URL)
    suspend fun updateSettings(@Body map: Map<String, String>) : Response<UpdateSettingsModel>

    @POST(AppConstants.GET_SETTINGS_BY_ID)
    suspend fun getSettingsById(@Body map: Map<String, String>) : Response<GetSettingsModel>

    @POST(AppConstants.PAYMENT_REGISTER_SETTING)
    suspend fun paymentRegisterSetting(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.COLLECTION_SETTING)
    suspend fun collectionSetting(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.MILK_SALE_BILL_PRINT_SETTING)
    suspend fun milkSaleBillPrintSetting(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.INVOICE_SETTING)
    suspend fun invoiceSetting(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.ADD_CENTER)
    suspend fun addCenter(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.UPDATE_CENTER)
    suspend fun updateCenter(@Body map: Map<String, String>) : Response<BaseModel>


    @POST(AppConstants.GET_CENTER_SOCIETY_DROPDOWN)
    suspend fun getCenterSocietyDropdown(@Body map: Map<String, String>) : Response<GetCenterSocietyDropDownModel>

    @POST(AppConstants.GET_CENTER_SOCIETY_BY_ID)
    suspend fun getCenterSocietyById(@Body map: Map<String, String>) : Response<GetSocietyCenterByIdModel>

    @POST(AppConstants.SUBSCRIPTION_LIST_URL)
    suspend fun subscriptionList(@Body map: Map<String, String>) : Response<SubScriptionListModel>

    @POST(AppConstants.VERIFY_USER_URL)
    suspend fun verifyUser(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.ADD_FARMER_URL)
    suspend fun addFarmer(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.UPDATE_FARMER_URL)
    suspend fun updateFarmer(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.GET_FARMER_DROPDOWN_URL)
    suspend fun getFarmerDropdown(@Body map: Map<String, String>) : Response<GetFarmerDropDownModel>

    @POST(AppConstants.GET_FARMER_BY_ID_URL)
    suspend fun getFarmerById(@Body map: Map<String, String>) : Response<GetFarmerByIdModel>

    @POST(AppConstants.GET_ALL_FARMER_URL)
    suspend fun getAllFarmer(@Body map: Map<String, String>) : Response<GetAllFarmerModel>

    @POST(AppConstants.GET_USER_BY_ID)
    suspend fun getUserById(@Body map: Map<String, String>) : Response<GetUserByIdModel>

    @POST(AppConstants.UPDATE_USER_BY_ID)
    suspend fun updateUser(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.RATE_CHART_DROPDOWN_URL)
    suspend fun rateChartDropdownFormat() : Response<RateChartFormatDropDownModel>

    @POST(AppConstants.ADD_RATE_CHART_URL)
    suspend fun addRateChart(@Body requestPayload: RequestRateJsonModel) : Response<BaseModel>

    @POST(AppConstants.GET_RATE_CHART_URL)
    suspend fun getRateChart(@Body map: Map<String, String>) : Response<GetRateChartModel>

    @POST(AppConstants.GET_HISTORY_RATE_CHART_URL)
    suspend fun getRateChartHistory(@Body map: Map<String, String>) : Response<GetRateChartHistoryModel>

    @POST(AppConstants.IMPORT_FARMER_URL)
    suspend fun importFarmer(@Body requestImportFarmerModel: RequestImportFarmerModel) : Response<ImportFarmerModel>

    @POST(AppConstants.COLLECTION_RATE_DOWNLOAD_URL)
    suspend fun collectionRateDownload(@Body map: Map<String, String>) : Response<CollectionRateDownloadModel>

    @POST(AppConstants.EXPORT_FARMER_URL)
    suspend fun exportFarmer(@Body map: Map<String, String>) : Response<ExportFarmerModel>

    @POST(AppConstants.GET_FARMER_COLLECTION_URL)
    suspend fun getFarmerCollection(@Body map: Map<String, String>) : Response<GetFarmerCollectionModel>

    @POST(AppConstants.GET_FARMER_LIST_COLLECTION_URL)
    suspend fun getFarmerListCollection(@Body map: Map<String, String>) : Response<GetFarmerListCollectionModel>

    @POST(AppConstants.INSERT_MANUAL_FARMER_COLLECTION_URL)
    suspend fun insertManualFarmerCollection(@Body map: Map<String, String>) : Response<InsertFarmerCollectionModel>

    @POST(AppConstants.IMPORT_FARMER_COLLECTION_URL)
    suspend fun importFarmerCollection(@Body requestImportFarmerModel: RequestImportCollectionFarmer) : Response<BaseModel>

    @POST(AppConstants.GET_FARMER_COLLECTION_BY_ID_URL)
    suspend fun getFarmerCollectionById(@Body map: Map<String, String>) : Response<GetCollectionByIdModel>

    @POST(AppConstants.UPDATE_FARMER_COLLECTION_URL)
    suspend fun updateFarmerCollection(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.DELETE_FARMER_COLLECTION_URL)
    suspend fun deleteFarmerCollection(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.GET_MACHINE_DROPDOWN_URL)
    suspend fun getMachineFarmerDropDown(@Body map: Map<String, String>) : Response<GetMachineDropdownModel>

    @POST(AppConstants.GET_MACHINE_DETAILS_URL)
    suspend fun getMachineDetails(@Body map: Map<String, String>) : Response<GetMachineDetailModel>

    @POST(AppConstants.ADD_UPDATE_MILK_ANALYZER_URL)
    suspend fun addUpdateMilkAnalyzer(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.ADD_UPDATE_RECEIPT_PRINTER_URL)
    suspend fun addUpdateReceiptPrinter(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.ADD_UPDATE_WEIGHT_SCALE_URL)
    suspend fun addUpdateWeightScale(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.DATE_WISE_REPORT_URL)
    suspend fun dateWiseReport(@Body map: Map<String, String>) : Response<DateWiseReportModel>

    @POST(AppConstants.DAY_WISE_REPORT_URL)
    suspend fun dayWiseReport(@Body map: Map<String, String>) : Response<DayWiseReportModel>

    @POST(AppConstants.FARMER_WISE_REPORT_URL)
    suspend fun farmerWiseReport(@Body map: Map<String, String>) : Response<FarmerWiseReportModel>

    @POST(AppConstants.CENTER_WISE_REPORT_URL)
    suspend fun centerWiseReport(@Body map: Map<String, String>) : Response<CenterWiseSummaryReportModel>

    @POST(AppConstants.COLLECTION_ADJUSTMENT_URL)
    suspend fun collectionAdjustment(@Body map: Map<String, String>) : Response<CollectionAdjustmentModel>

    @POST(AppConstants.GET_ROLES_URL)
    suspend fun getRoles(@Body map: Map<String, String>) : Response<GetRolesModel>

    @POST(AppConstants.GET_ALL_MENU_URL)
    suspend fun getAllMenu(@Body map: Map<String, String>) : Response<GetAllMenuModel>

    @POST(AppConstants.INSERT_ROLE_URL)
    suspend fun insertRole(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.UPDATE_ROLE_URL)
    suspend fun updateRole(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.DELETE_ROLE_URL)
    suspend fun deleteRole(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.GET_DATA_ACCESS_DROPDOWN_URL)
    suspend fun getDataAccessDropdown() : Response<GetDataAccessDropDownModel>

    @POST(AppConstants.INSERT_USER_RIGHTS_URL)
    suspend fun insertUserRights(@Body requestUserInsertRightsModel: RequestUserInsertRightsModel) : Response<BaseModel>

    @GET(AppConstants.GET_USER_RIGHTS_URL)
    suspend fun getUserRights(@Query("CompanyId") companyId : String) : Response<GetUserRightsModel>

    @POST(AppConstants.DOWNLOAD_SETTING_URL)
    suspend fun downloadSettings(@Body map: Map<String, String>) : Response<DownloadSettingsModel>

    @Multipart
    @POST(AppConstants.UPLOAD_LOGO_URL)
    suspend fun uploadCenterLogo(@Part sdId: MultipartBody.Part,@Part centerLogo: MultipartBody.Part) : Response<BaseModel>

    @Multipart
    @POST(AppConstants.UPLOAD_USER_PROFILE_URL)
    suspend fun uploadUserProfile(@Part userId: MultipartBody.Part,@Part profilePic: MultipartBody.Part) : Response<BaseModel>

    @POST(AppConstants.GET_USER_RIGHTS_BY_ID_URL)
    suspend fun getUserRightsById(@Body map: Map<String, String>) : Response<GetUserWiseRightsModel>

    @POST(AppConstants.DELETE_USER_RIGHTS_URL)
    suspend fun deleteUserRights(@Query("UserId") userId : String) : Response<BaseModel>

    @POST(AppConstants.RATE_RECALCULATION_URL)
    suspend fun rateRecalculation(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.DATE_WISE_REPORT_CENTER_URL)
    suspend fun dateWiseCenterReport(@Body map: Map<String, String>) : Response<DateCenterReportModel>

    @POST(AppConstants.RATE_MAPPING_URL)
    suspend fun rateMapping(@Body map: Map<String, String>) : Response<BaseModel>

    @POST(AppConstants.GET_REPORT_PDF_URL)
    suspend fun getReportPdf(@Body map: Map<String, String>) : Response<GetReportURLModel>

}