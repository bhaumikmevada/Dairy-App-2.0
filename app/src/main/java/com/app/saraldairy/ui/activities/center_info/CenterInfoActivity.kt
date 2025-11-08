package com.app.saraldairy.ui.activities.center_info

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.view.animation.DecelerateInterpolator
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.DairyApp
import com.app.saraldairy.R
import com.app.saraldairy.database.entities.settings.CollectionSettingEntity
import com.app.saraldairy.database.entities.settings.InvoicePrintSettingEntity
import com.app.saraldairy.database.entities.settings.MilkSaleBillPrintSettingEntity
import com.app.saraldairy.database.entities.settings.PaymentRegisterSettingEntity
import com.app.saraldairy.database.entities.settings.SettingsEntity
import com.app.saraldairy.databinding.ActivityCenterInfoBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.models.GetSettingsModel
import com.app.saraldairy.models.GetSocietyCenterByIdModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.permission_management.user_management.AddUserManagementActivity
import com.app.saraldairy.ui.adapters.CenterUsersAdapter
import com.app.saraldairy.ui.adapters.DeductionAdapter
import com.app.saraldairy.ui.adapters.ExtraPaymentAdapter
import com.app.saraldairy.ui.libraries.switch_lib.SwitchButton
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

class CenterInfoActivity : BaseActivity() {

    private lateinit var binding:ActivityCenterInfoBinding
    private var type = ""

    private var collectionTypeList = arrayListOf<GetAllDropDownSettingsModel.Data.CollectionType>()
    private var milkTypeList = arrayListOf<GetAllDropDownSettingsModel.Data.MilkType>()
    private var collectionInputList = arrayListOf<GetAllDropDownSettingsModel.Data.CollectionInput>()
    private var previousCollectionList = arrayListOf<GetAllDropDownSettingsModel.Data.PreviousCollection>()
    private var collectionShiftList = arrayListOf<GetAllDropDownSettingsModel.Data.CollectionShift>()
    private var smsTypeList = arrayListOf<GetAllDropDownSettingsModel.Data.SmsType>()
    private var sendSMSFor = arrayListOf<GetAllDropDownSettingsModel.Data.SendSMSFor>()
    private var paymentPeriodList = arrayListOf<GetAllDropDownSettingsModel.Data.PaymentMethod>()
    private var billingPeriodList = arrayListOf<GetAllDropDownSettingsModel.Data.PaymentMethod>()
    private var farmerWiseList = arrayListOf<GetAllDropDownSettingsModel.Data.FarmerWiseRate>()
    private var weighingScaleList = arrayListOf<GetAllDropDownSettingsModel.Data.WeighingScale>()
    private var fatFormatList = arrayListOf<GetAllDropDownSettingsModel.Data.FatFormat>()
    private var snfFormatList = arrayListOf<GetAllDropDownSettingsModel.Data.SnfFormat>()
    private var clrFormatList = arrayListOf<GetAllDropDownSettingsModel.Data.ClrFormat>()
    private var printLanguageList = arrayListOf<GetAllDropDownSettingsModel.Data.PrintLanguage>()
    private var invoiceItemList = arrayListOf<GetAllDropDownSettingsModel.Data.InvoiceItem>()
    private var invoiceColumnList = arrayListOf<GetAllDropDownSettingsModel.Data.InvoiceColumn>()
    private var printerTypeList = arrayListOf<GetAllDropDownSettingsModel.Data.PrinterType>()
    private var receiptPrintingList = arrayListOf<GetAllDropDownSettingsModel.Data.ReceiptPrinting>()

    private var settingDataModel : GetSettingsModel.Data? = null
    private var centerDataModel : GetSocietyCenterByIdModel.Data? = null

    private var centerSdId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCenterInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent != null){
            type = intent.getStringExtra(AppConstants.TYPE_COLLECTION_SETTING_POPUP).toString()
        }
        Log.d("TAG", "onCreate type : $type")


        initView()
        setListeners()
        observeGetAllDropDownSettings()
        observeUpdateSettings()
        observeCenterGetById()
        setSwitchListeners()

    }

    override fun onResume() {
        super.onResume()

        observeGetAllSettings()

        if(CommonUtils.checkInternet(this)){
            getAllDropDownSettings()
        }
        else{
            ToastUtils.showNoInternetToast(this)
        }
    }

    @SuppressLint("Recycle")
    private fun initView(){

        if(intent != null){
            val title = intent.getStringExtra("title")
            binding.layoutToolbar.tvToolbarTitle.text = title
        }

        if(type == "collection_popup"){
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.center_info)
            binding.nestedScroll.post {
//                binding.nestedScroll.fullScroll(View.FOCUS_DOWN)
//                binding.llSettings.top
//                binding.nestedScroll.scrollTo(0,binding.llSettings.top - 10)

                val startY = binding.nestedScroll.scrollY
                val targetY = binding.llSettings.top - 10

                val animator = ValueAnimator.ofInt(startY,targetY)
                animator.duration = 800
                animator.interpolator = DecelerateInterpolator()
                animator.addUpdateListener {animation ->
                    val animatedValue = animation.animatedValue as Int
                    binding.nestedScroll.scrollTo(0,animatedValue)
                }
                animator.start()

            }
        }else if(type == "rate_chart_popup"){
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.center_info)
            binding.nestedScroll.post {

                val startY = binding.nestedScroll.scrollY
                val targetY = binding.llSettings.top * 2 + 40

                val animator = ValueAnimator.ofInt(startY,targetY)
                animator.duration = 800
                animator.interpolator = DecelerateInterpolator()
                animator.addUpdateListener {animation ->
                    val animatedValue = animation.animatedValue as Int
                    binding.nestedScroll.scrollTo(0,animatedValue)
                }
                animator.start()
            }
        }else if(type == "invoice_popup"){
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.invoice_settings)
            binding.nestedScroll.post{

                val startY = binding.nestedScroll.scrollY
                val targetY = binding.llSettings.top * 1 + 300 * 8
                val animator = ValueAnimator.ofInt(startY,targetY)
                animator.duration = 800
                animator.interpolator = DecelerateInterpolator()
                animator.addUpdateListener {animation ->
                    val animatedValue = animation.animatedValue as Int
                    binding.nestedScroll.scrollTo(0,animatedValue)
                }
                animator.start()
            }
        }

        binding.rvDeduction.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.rvDeduction.adapter = DeductionAdapter(this)

        binding.rvExtraPayment.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.rvExtraPayment.adapter = ExtraPaymentAdapter(this)

        binding.rvUsers.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)


    }

    private fun observeCenterGetById(){
        settingsViewModel.getSocietyCenterByIdResult.observe(this){response->

            if(response.issuccessful){

                centerDataModel = response.data
                binding.tvUniqueId.text = response.data.SocietyId.toString()
                binding.tvCenterCode.text = response.data.OtherCode.toString()
                binding.tvSocietyName.text = response.data.Society.toString()
                binding.tvCenterAddress.text = response.data.Address.toString()

            }else{
                ToastUtils.errorToast(this@CenterInfoActivity,response.message)
            }
        }
    }

    private fun observeGetAllDropDownSettings() {
        settingsViewModel.getAllDropDownSettings.observe(this@CenterInfoActivity){response->

            try{
                if(response.issuccessful){
                    collectionTypeList.clear()
                    collectionTypeList.addAll(response.data.collectionTypes)
                    milkTypeList.clear()
                    milkTypeList.addAll(response.data.milkTypes)
                    previousCollectionList.clear()
                    previousCollectionList.addAll(response.data.previousCollections)
                    collectionInputList.clear()
                    collectionInputList.addAll(response.data.collectionInput)
                    collectionShiftList.clear()
                    collectionShiftList.addAll(response.data.collectionShifts)
                    smsTypeList.clear()
                    smsTypeList.addAll(response.data.smsTypes)
                    sendSMSFor.clear()
                    sendSMSFor.addAll(response.data.sendSMSFor)
                    paymentPeriodList.clear()
                    paymentPeriodList.addAll(response.data.paymentMethods)
                    billingPeriodList.clear()
                    billingPeriodList.addAll(response.data.paymentMethods)
                    farmerWiseList.clear()
                    farmerWiseList.addAll(response.data.farmerWiseRates)
                    weighingScaleList.clear()
                    weighingScaleList.addAll(response.data.weighingScales)
                    fatFormatList.clear()
                    fatFormatList.addAll(response.data.fatFormats)
                    snfFormatList.clear()
                    snfFormatList.addAll(response.data.snfFormats)
                    clrFormatList.clear()
                    clrFormatList.addAll(response.data.clrFormats)
                    printLanguageList.clear()
                    printLanguageList.addAll(response.data.printLanguages)
                    invoiceItemList.clear()
                    invoiceItemList.addAll(response.data.invoiceItem)
                    invoiceColumnList.clear()
                    invoiceColumnList.addAll(response.data.invoiceColumns)
                    printerTypeList.clear()
                    printerTypeList.addAll(response.data.printerType)
                    receiptPrintingList.clear()
                    receiptPrintingList.addAll(response.data.receiptPrintings)

                }else{
                    ToastUtils.errorToast(this@CenterInfoActivity,response.message)
                }
            }catch (exception : Exception){
                exception.printStackTrace()
                Log.d("TAG", "GetAllDropDown Exception :${exception.message} ")
            }

            getAllSettings()

        }
    }

    @SuppressLint("SetTextI18n")
    private fun observeGetAllSettings(){
        settingsViewModel.getAllSettingResult.observe(this){response->

            if(response.issuccessful){

                Log.d("TAG", "observeGetAllSettings : ${response.data.settings}")

                try {

                    settingDataModel = response.data

                    if(response.data.settings != null){
                        Log.d("TAG", "observeGetAllSettings : ${response.data.settings}")


                        binding.tvCollectionType.text = response.data.settings.CollectionTypeName
                        binding.tvMilkType.text = response.data.settings.MilkTypeName
                        binding.tvCollectionInput.text = response.data.settings.CollectionInputName
                        binding.tvCollectionPrevious.text = response.data.settings.ShowPreviousCollectionName
                        binding.tvCollectionShift.text = response.data.settings.CollectionShiftName
                        binding.tvSMSType.text = response.data.settings.SMSTypeName
                        binding.tvSendSms.text = response.data.settings.SendSMSName
                        binding.tvFarmerWiseRate.text = response.data.settings.FarmerWiseRateName
                        binding.tvBillingPeriod.text = response.data.settings.BillingPeriodName
                        binding.tvMilkSaleBillPrintSetting.text = "${response.data.milkSaleBillPrintSetting.PrinterName} - ${response.data.milkSaleBillPrintSetting.MilkSaleFormat}"
                        binding.tvWeighingScaleFormat.text = response.data.settings.WeighingScaleFormatName
                        binding.tvFatFormat.text = response.data.settings.FatFormatName
                        binding.tvSNFFormat.text = response.data.settings.SNFFormatName
                        binding.tvCLRLActoFormat.text = response.data.settings.CLRFormatName
                        binding.tvPaymentPeriod.text = response.data.settings.PaymentPeriodName
                        binding.tvInvoicePrintSetting.text = "${response.data.invoicePrintSetting.InvoicePrinterName} - ${response.data.invoicePrintSetting.InvoiceFormat}"
                        binding.tvCenterLogo.text = response.data.settings.CenterLogo.substringAfterLast("/")

                        binding.tvShiftWiseRate.text = "${getString(R.string.morning)} ${response.data.settings.MorningShiftRateChart} |" +
                                "${getString(R.string.evening)} ${response.data.settings.EveningShiftRateChart}"

                        val updatedCollectionType = collectionTypeList.map { item->
                            item.copy(isSelected = (item.CollectionTypeId == response.data.settings.CollectionType))
                        }
                        val updatedMilkType = milkTypeList.map { item->
                            item.copy(isSelected = (item.MilkTypeId == response.data.settings.MilkType))
                        }
                        val updatedCollectionInputType = collectionInputList.map { item->
                            item.copy(isSelected = (item.CollectionInputId == response.data.settings.CollectionInput))
                        }
                        val updatedPreviousCollectionType = previousCollectionList.map { item->
                            item.copy(isSelected = (item.PreviousCollectionId == response.data.settings.ShowPreviousCollection))
                        }
                        val updatedCollectionShiftType = collectionShiftList.map { item->
                            item.copy(isSelected = (item.CollectionShiftId == response.data.settings.CollectionShift))
                        }

                        val updatedPaymentPeriodType = paymentPeriodList.map { item->
                            item.copy(isSelected = (item.PaymentMethodId == response.data.settings.PaymentPeriodId))
                        }
                        val updatedFarmerWiseRateType = farmerWiseList.map { item->
                            item.copy(isSelected = (item.FarmerWiseRateId == response.data.settings.FarmerWiseRate))
                        }

                        val updatedBillingPeriodType = billingPeriodList.map { item->
                            item.copy(isSelected = (item.PaymentMethodId == response.data.settings.BillingPeriod))
                        }
                        val updatedWeighingScaleType = weighingScaleList.map { item->
                            item.copy(isSelected = (item.WeighingScaleId == response.data.settings.WeighingScaleFormat))
                        }

                        val updatedFatFormatType = fatFormatList.map { item->
                            item.copy(isSelected = (item.FATFormatId == response.data.settings.FatFormat))
                        }
                        val updatedSNFFormatType = snfFormatList.map { item->
                            item.copy(isSelected = (item.SNFFormatId == response.data.settings.SNFFormat))
                        }
                        val updatedCLRFormatType = clrFormatList.map { item->
                            item.copy(isSelected = (item.CLRFormatId == response.data.settings.CLRFormat))
                        }

                        collectionTypeList.clear()
                        collectionTypeList.addAll(updatedCollectionType)
                        milkTypeList.clear()
                        milkTypeList.addAll(updatedMilkType)
                        previousCollectionList.clear()
                        previousCollectionList.addAll(updatedPreviousCollectionType)
                        collectionInputList.clear()
                        collectionInputList.addAll(updatedCollectionInputType)
                        collectionShiftList.clear()
                        collectionShiftList.addAll(updatedCollectionShiftType)
                        paymentPeriodList.clear()
                        paymentPeriodList.addAll(updatedPaymentPeriodType)
                        billingPeriodList.clear()
                        billingPeriodList.addAll(updatedBillingPeriodType)
                        farmerWiseList.clear()
                        farmerWiseList.addAll(updatedFarmerWiseRateType)
                        weighingScaleList.clear()
                        weighingScaleList.addAll(updatedWeighingScaleType)
                        fatFormatList.clear()
                        fatFormatList.addAll(updatedFatFormatType)
                        snfFormatList.clear()
                        snfFormatList.addAll(updatedSNFFormatType)
                        clrFormatList.clear()
                        clrFormatList.addAll(updatedCLRFormatType)


                        if(response.data.settings.AllowOfflineCollection){
                            binding.tvOfflineSwitchLbl.text = upperCaseString(getString(R.string.on))
                            binding.switchOffline.isChecked = true
                        }else{
                            binding.tvOfflineSwitchLbl.text = upperCaseString(getString(R.string.off))
                            binding.switchOffline.isChecked = false
                        }

                        binding.tvMorningShift.text = "${CommonUtils.getFormattedDate(
                            response.data.settings.MorningStartTime,"HH:mm:ss","hh:mm:ss"
                        )} - ${CommonUtils.getFormattedDate(
                            response.data.settings.MorningEndTime,"hh:mm:ss","hh:mm:ss"
                        )}"

                        binding.tvEveningShift.text = "${CommonUtils.getFormattedDate(
                            response.data.settings.EveningStartTime,"HH:mm:ss","hh:mm:ss"
                        )} - ${CommonUtils.getFormattedDate(
                            response.data.settings.EveningEndTime,"hh:mm:ss","hh:mm:ss"
                        )}"

                        if(response.data.settings.AllowFarmerSMSLinkInAPP){
                            binding.tvFarmerSMSSwitchLbl.text = upperCaseString(getString(R.string.on))
                            binding.switchFarmerLinkSMS.isChecked = true
                        }else{
                            binding.tvFarmerSMSSwitchLbl.text = upperCaseString(getString(R.string.off))
                            binding.switchFarmerLinkSMS.isChecked = false
                        }

                        if(response.data.settings.AllowTotalInCollectionSMS){
                            binding.tvTotalCollectionSwitchLbl.text = upperCaseString(getString(R.string.on))
                            binding.switchInTotalCollectionSms.isChecked = true
                        }else{
                            binding.tvTotalCollectionSwitchLbl.text = upperCaseString(getString(R.string.off))
                            binding.switchInTotalCollectionSms.isChecked = false
                        }

                        if(response.data.settings.AllowRateChartSettings){
                            binding.tvRateChart.text = upperCaseString(getString(R.string.on))
                            binding.switchRatechart.isChecked = true
                        }else{
                            binding.tvRateChart.text = upperCaseString(getString(R.string.off))
                            binding.switchRatechart.isChecked = false
                        }

                        if(response.data.usersList.isNotEmpty()){
                            binding.rvUsers.adapter = CenterUsersAdapter(this,response.data.usersList)
                        }

                        binding.tvCenterNameSMS.text = response.data.settings.CenterNameSMS

                        binding.tvCollectionPrintFormat.text = response.data.collectionSetting.PrintFormat
                        binding.tvPaymentRegisterPrintSetting.text = response.data.paymentRegisterSetting.PrintFormat
                        binding.tvContactDetails.text="${response.data.settings.ContactPerson} \n${response.data.settings.ContactNumber}"
                        binding.tvCenterLogo.text= response.data.settings.CenterLogo

                        if(response.data.settings.AllowShowAdvanceloanIntresetRate){
                            binding.tvSwitchShowAdvanceLoan.text = upperCaseString(getString(R.string.on))
                            binding.switchShowAdvanceLoan.isChecked = true
                        }else{
                            binding.tvSwitchShowAdvanceLoan.text = upperCaseString(getString(R.string.off))
                            binding.switchShowAdvanceLoan.isChecked = false
                        }

                        if(response.data.settings.AllowShowRateChart){
                            binding.tvShowRateChartLbl.text = upperCaseString(getString(R.string.on))
                            binding.switchShowRateChart.isChecked = true
                        }else{
                            binding.tvShowRateChartLbl.text = upperCaseString(getString(R.string.off))
                            binding.switchShowRateChart.isChecked = false
                        }

                        if(response.data.settings.AllowShowCollectionAfterInovice){
                            binding.tvSwitchShowCollectionAfterInvoiceSaveLbl.text = upperCaseString(getString(R.string.on))
                            binding.switchShowCollectionAfterInvoiceSave.isChecked = true
                        }else{
                            binding.tvSwitchShowCollectionAfterInvoiceSaveLbl.text = upperCaseString(getString(R.string.off))
                            binding.switchShowCollectionAfterInvoiceSave.isChecked = false
                        }

                        if(response.data.settings.AllowShowCollectionAfterShift){
                            binding.tvSwitchShowCollectionAfterShiftFinishLbl.text = upperCaseString(getString(R.string.on))
                            binding.switchShowCollectionAfterShiftFinish.isChecked = true
                        }else{
                            binding.tvSwitchShowCollectionAfterShiftFinishLbl.text = upperCaseString(getString(R.string.off))
                            binding.switchShowCollectionAfterShiftFinish.isChecked = false
                        }

                        if(response.data.settings.AllowHideCollectionRate){
                            binding.tvSwitchHideCollectionRate.text = upperCaseString(getString(R.string.on))
                            binding.switchHideCollectionRate.isChecked = true
                        }else{
                            binding.tvSwitchHideCollectionRate.text = upperCaseString(getString(R.string.off))
                            binding.switchHideCollectionRate.isChecked = false
                        }

                        if(response.data.settings.AllowBankDetails){
                            binding.tvSwitchBankDetailsLbl.text = upperCaseString(getString(R.string.on))
                            binding.switchBankDetails.isChecked = true
                        }else{
                            binding.tvSwitchBankDetailsLbl.text = upperCaseString(getString(R.string.off))
                            binding.switchBankDetails.isChecked = false
                        }

                        if(response.data.settings.AllowComputerLogin){
                            binding.tvSwitchComputerLoginLbl.text = upperCaseString(getString(R.string.on))
                            binding.switchComputerLogin.isChecked = true
                        }else{
                            binding.tvSwitchComputerLoginLbl.text = upperCaseString(getString(R.string.off))
                            binding.switchComputerLogin.isChecked = false
                        }


                        lifecycleScope.launch (Dispatchers.IO){

                            DairyApp.appDatabase.settingsDao().deleteAllSettings()

                            DairyApp.appDatabase.settingsDao().insertSettings(
                                settingsEntity = SettingsEntity(
                                    SettingId = "",
                                    SDId = PreferenceUtils.getString(AppConstants.PREF_SD_ID),
                                    CenterLogo = response.data.settings.CenterLogo,
                                    CenterNameSMS = response.data.settings.CenterNameSMS,
                                    CollectionInput = response.data.settings.CollectionInput.toString(),
                                    CollectionInputName = response.data.settings.CollectionInputName.toString(),
                                    MorningShiftRateChart = response.data.settings.MorningShiftRateChart.toString(),
                                    EveningShiftRateChart = response.data.settings.EveningShiftRateChart.toString(),
                                    AllowShowCollectionAfterInovice = response.data.settings.AllowShowCollectionAfterInovice.toString(),
                                    AllowRateChartSettings = response.data.settings.AllowRateChartSettings.toString(),
                                    AllowBankDetails = response.data.settings.AllowBankDetails.toString(),
                                    MilkTypeName = response.data.settings.MilkTypeName.toString(),
                                    CDate = "",
                                    MDate = "",
                                    CUserId = PreferenceUtils.getString(AppConstants.PREF_USER_ID),
                                    MUserId = PreferenceUtils.getString(AppConstants.PREF_USER_ID),
                                    AllowOfflineCollection = response.data.settings.AllowOfflineCollection.toString(),
                                    MorningStartTime = response.data.settings.MorningStartTime.toString(),
                                    EveningStartTime = response.data.settings.EveningStartTime.toString(),
                                    ShowPreviousCollection = response.data.settings.ShowPreviousCollection.toString(),
                                    AllowFarmerSMSLinkInAPP = response.data.settings.AllowFarmerSMSLinkInAPP.toString(),
                                    CollectionShiftName = response.data.settings.CollectionShiftName.toString(),
                                    WeighingScaleFormat = response.data.settings.WeighingScaleFormat.toString(),
                                    WeighingScaleFormatName = response.data.settings.WeighingScaleFormatName.toString(),
                                    SendSMS = response.data.settings.SendSMS.toString(),
                                    CollectionType = response.data.settings.CollectionType.toString(),
                                    MorningEndTime = response.data.settings.MorningEndTime.toString(),
                                    EveningEndTime = response.data.settings.EveningEndTime.toString(),
                                    FarmerWiseRate = response.data.settings.FarmerWiseRate.toString(),
                                    FarmerWiseRateName = response.data.settings.FarmerWiseRateName.toString(),
                                    BillingPeriodName = response.data.settings.BillingPeriodName.toString(),
                                    PaymentPeriodId = response.data.settings.PaymentPeriodId.toString(),
                                    PaymentPeriodName = response.data.settings.PaymentPeriodName.toString(),
                                    AllowComputerLogin = response.data.settings.AllowComputerLogin.toString(),
                                    AllowShowRateChart = response.data.settings.AllowShowRateChart.toString(),
                                    CollectionTypeName = response.data.settings.CollectionTypeName.toString(),
                                    CLRFormat = response.data.settings.CLRFormat.toString(),
                                    SMSType = response.data.settings.SMSType.toString(),
                                    MilkType = response.data.settings.MilkType.toString(),
                                    FatFormat = response.data.settings.FatFormat.toString(),
                                    SNFFormat = response.data.settings.SNFFormat.toString(),
                                    CollectionShift = response.data.settings.CollectionShift.toString(),
                                    BillingPeriod = response.data.settings.BillingPeriod.toString(),
                                    CLRFormatName = response.data.settings.CLRFormatName.toString(),
                                    ContactNumber = response.data.settings.ContactNumber.toString(),
                                    ContactPerson = response.data.settings.ContactPerson,
                                    FatFormatName = response.data.settings.FatFormatName.toString(),
                                    SNFFormatName = response.data.settings.SNFFormatName.toString(),
                                    SMSTypeName = response.data.settings.SMSTypeName.toString(),
                                    AllowHideCollectionRate = response.data.settings.AllowHideCollectionRate.toString(),
                                    AllowTotalInCollectionSMS = response.data.settings.AllowTotalInCollectionSMS.toString(),
                                    ShowPreviousCollectionName = response.data.settings.ShowPreviousCollectionName,
                                    AllowShowAdvanceloanIntresetRate = response.data.settings.AllowShowAdvanceloanIntresetRate.toString(),
                                    AllowShowCollectionAfterShift = response.data.settings.AllowShowCollectionAfterShift.toString()
                                )
                            )

                            DairyApp.appDatabase.collectionSettingDao().deleteAllCollectionSettings()
                            DairyApp.appDatabase.collectionSettingDao().insertCollectionSetting(
                                CollectionSettingEntity(
                                    SDId = PreferenceUtils.getString(AppConstants.PREF_SD_ID),
                                    MUserId = "",
                                    CUserId = PreferenceUtils.getString(AppConstants.PREF_USER_ID),
                                    CDate = "",
                                    MDate = "",
                                    CollectionSetting = "",
                                    AllowCenterLogo = response.data.collectionSetting.AllowCenterLogo.toString(),
                                    AllowNumberInLanguage = response.data.collectionSetting.AllowNumberInLanguage.toString(),
                                    Notes = response.data.collectionSetting.Notes,
                                    PrintFormat = response.data.collectionSetting.PrintFormat,
                                    ReceiptPrinting = response.data.collectionSetting.ReceiptPrinting,
                                    PrintLanguage = response.data.collectionSetting.PrintLanguage.toString(),
                                    PrintLanguageName = response.data.collectionSetting.PrintLanguageName
                                )
                            )

                            DairyApp.appDatabase.paymentRegisterSettingDao().deleteAllPaymentSettings()
                            DairyApp.appDatabase.paymentRegisterSettingDao().insertPaymentSetting(
                                PaymentRegisterSettingEntity(
                                    CUserId = PreferenceUtils.getString(AppConstants.PREF_USER_ID),
                                    MUserId = "",
                                    CDate = "",
                                    MDate = "",
                                    Notes = "",
                                    PrintFormat = response.data.paymentRegisterSetting.PrintFormat,
                                    ZeroAmountColumn = response.data.paymentRegisterSetting.ZeroAmountColumn.toString(),
                                    AllowSingleColumn = response.data.paymentRegisterSetting.AllowSingleColumn.toString(),
                                    SDId = PreferenceUtils.getString(AppConstants.PREF_SD_ID)
                                )
                            )

                            DairyApp.appDatabase.invoicePrintSettingDao().deleteAllInvoiceSettings()
                            DairyApp.appDatabase.invoicePrintSettingDao().insertInvoicePrint(
                                InvoicePrintSettingEntity(
                                    CUserId = PreferenceUtils.getString(AppConstants.PREF_USER_ID),
                                    MUserId = "",
                                    CDate = "",
                                    MDate = "",
                                    Notes = response.data.invoicePrintSetting.Notes,
                                    SDId = PreferenceUtils.getString(AppConstants.PREF_SD_ID),
                                    AllowNumberOfLanguage = response.data.invoicePrintSetting.AllowNumberOfLanguage.toString(),
                                    AllowCowBuffaloSeprate = response.data.invoicePrintSetting.AllowCowBuffaloSeprate.toString(),
                                    AllowFeedDetails = response.data.invoicePrintSetting.AllowFeedDetails.toString(),
                                    InvoiceAutomatic = response.data.invoicePrintSetting.InvoiceAutomatic.toString(),
                                    InvoiceAutomaticName = response.data.invoicePrintSetting.InvoiceAutomaticName.toString(),
                                    AllowAverageInvoice = response.data.invoicePrintSetting.AllowAverageInvoice.toString(),
                                    InvoicePrinter = response.data.invoicePrintSetting.InvoicePrinter.toString(),
                                    InvoicePrinterName = response.data.invoicePrintSetting.InvoicePrinterName,
                                    Language = response.data.invoicePrintSetting.Language.toString(),
                                    AllowRateColumn = response.data.invoicePrintSetting.AllowRateColumn.toString(),
                                    InvoiceFormat = response.data.invoicePrintSetting.InvoiceFormat,
                                    InvoiceItem = response.data.invoicePrintSetting.InvoiceItem.toString()
                                )
                            )

                            DairyApp.appDatabase.milkSaleBillPrintSettingDao().deleteAllMilkSaleSetting()
                            DairyApp.appDatabase.milkSaleBillPrintSettingDao().insertMilkPrintSetting(
                                MilkSaleBillPrintSettingEntity(
                                    CUserId = PreferenceUtils.getString(AppConstants.PREF_USER_ID),
                                    MUserId = "",
                                    CDate = "",
                                    MDate = "",
                                    Notes = response.data.invoicePrintSetting.Notes,
                                    SDId = PreferenceUtils.getString(AppConstants.PREF_SD_ID),
                                    AllowNumberOfLanguage = response.data.milkSaleBillPrintSetting.AllowNumberOfLanguage.toString(),
                                    Language = response.data.milkSaleBillPrintSetting.Language.toString(),
                                    MilkSaleFormat = response.data.milkSaleBillPrintSetting.MilkSaleFormat.toString(),
                                    Printer = response.data.milkSaleBillPrintSetting.Printer.toString(),
                                    PrinterName = response.data.milkSaleBillPrintSetting.PrinterName.toString()
                                )
                            )

                        }

                    }

                }catch (ex : Exception){
                    Log.d("TAG", "observeGetAllSettings Ex : ${ex.message}")
                }

            }else{

            }

            if(CommonUtils.checkInternet(this)){

                getSocietyCenterById()

            }else{
                ToastUtils.showNoInternetToast(this)
            }


        }
    }

    private fun getSocietyCenterById(){
        val map = HashMap<String,String>()

        if(intent != null){
            map["SocietyId"] = intent.getStringExtra("center_sd_id").toString()
        }else{
            map["SocietyId"] = ""
        }

        settingsViewModel.getSocietyCenterById(this,map)
    }

    private fun getAllSettings(){
        val map = HashMap<String,String>()
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID).toString()
        settingsViewModel.getSettingById(this,map)
    }

    private fun getAllDropDownSettings(){
       settingsViewModel.getAllDropDownSettings(this)
    }

    private fun setSwitchListeners(){

        switchListener(binding.switchOffline,binding.tvOfflineSwitchLbl,"collection_setting")
        switchListener(binding.switchFarmerLinkSMS,binding.tvFarmerSMSSwitchLbl,"farmer_sms")
        switchListener(binding.switchInTotalCollectionSms,binding.tvTotalCollectionSwitchLbl,"total_collection_sms")
        switchListener(binding.switchRatechart,binding.tvRateChart,"rate_chart")
        switchListener(binding.switchShowAdvanceLoan,binding.tvSwitchShowAdvanceLoan,"show_advance_loan")
        switchListener(binding.switchShowRateChart,binding.tvShowRateChartLbl,"show_rate_chart")
        switchListener(binding.switchShowCollectionAfterInvoiceSave,binding.tvSwitchShowCollectionAfterInvoiceSaveLbl,"collection_invoice_save")
        switchListener(binding.switchShowCollectionAfterShiftFinish,binding.tvSwitchShowCollectionAfterShiftFinishLbl,"collection_after_shift_finish")
        switchListener(binding.switchHideCollectionRate,binding.tvSwitchHideCollectionRate,"hide_collection")
        switchListener(binding.switchBankDetails,binding.tvSwitchBankDetailsLbl,"bank_details")
        switchListener(binding.switchComputerLogin,binding.tvSwitchComputerLoginLbl,"computer_login")

    }
    private var isUserInteraction = false
    @SuppressLint("ClickableViewAccessibility")
    private fun switchListener(switchButton : SwitchButton, textView:TextView, type:String){

        switchButton.setOnTouchListener { view, motionEvent ->
            if(motionEvent.action == MotionEvent.ACTION_DOWN){
                isUserInteraction = true
            }
            false
        }

        switchButton.isChecked = true
        switchButton.setOnCheckedChangeListener(object : SwitchButton.OnCheckedChangeListener{
            override fun onCheckedChanged(view: SwitchButton, isChecked: Boolean) {

                if(isChecked){
                    textView.text = upperCaseString(getString(R.string.on))
                }else{
                    textView.text = upperCaseString(getString(R.string.off))
                }

                if(type == "collection_setting"){
                    DairyApp.appDatabase.settingsDao()
                        .updateOfflineCollection(PreferenceUtils.getString(AppConstants.PREF_SD_ID),isChecked.toString())
                }

                if(isUserInteraction){
                    updateSettings(type,isChecked)
                    isUserInteraction = false
                }

            }
        })
    }

    private fun updateSettings(type:String,isChecked : Boolean){

        val map = HashMap<String,String>()
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID).toString()
        if(type == "collection_setting"){
            map["AllowOfflineCollection"] = if(isChecked)  "true" else "false"
        }
        else if(type == "farmer_sms"){
            map["AllowFarmerSMSLinkInAPP"] = if(isChecked)  "true" else "false"
        }
        else if(type == "total_collection_sms"){
            map["AllowTotalInCollectionSMS"] = if(isChecked)  "true" else "false"
        }else if(type == "rate_chart"){
            map["AllowRateChartSettings"] = if(isChecked)  "true" else "false"
        }else if(type == "show_advance_loan"){
            map["AllowShowAdvanceloanIntresetRate"] = if(isChecked)  "true" else "false"
        }else if(type == "show_rate_chart"){
            map["AllowShowRateChart"] = if(isChecked)  "true" else "false"
        }else if(type == "collection_invoice_save"){
            map["AllowShowCollectionAfterInovice"] = if(isChecked)  "true" else "false"
        }else if(type == "collection_after_shift_finish"){
            map["AllowShowCollectionAfterShift"] = if(isChecked)  "true" else "false"
        }else if(type == "hide_collection"){
            map["AllowHideCollectionRate"] = if(isChecked)  "true" else "false"
        }else if(type == "bank_details"){
            map["AllowBankDetails"] = if(isChecked)  "true" else "false"
        }else if(type == "computer_login"){
            map["AllowComputerLogin"] = if(isChecked)  "true" else "false"
        }

        settingsViewModel.updateSettings(this@CenterInfoActivity,map)

    }

    private fun upperCaseString(value : String) : String{
       return value.toUpperCase(Locale.ROOT)
    }
    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.tvEditCenter.setOnClickListener {
            startActivity(Intent(this@CenterInfoActivity,AddCenterActivity::class.java)
                .putExtra("type","update")
                .putExtra("center_data_list",centerDataModel)
                .putExtra("center_sd_id",intent.getStringExtra("center_sd_id").toString()))
        }
        binding.tvSubscriptionHistory.setOnClickListener {
            startActivity(Intent(this@CenterInfoActivity,SubscriptionHistoryActivity::class.java)
                .putExtra("center_sd_id",intent.getStringExtra("center_sd_id").toString()))
        }

        binding.tvEditBillingInfo.setOnClickListener {
            startActivity(Intent(this,BillingInfoUpdateActivity::class.java))
        }

        binding.tvAddDeduction.setOnClickListener {
            startActivity(Intent(this,AddDeductionActivity::class.java))
        }

        binding.tvAddExtraPayment.setOnClickListener {
            startActivity(Intent(this,AddExtraPaymentActivity::class.java))
        }

        binding.tvCollectionType.setOnClickListener {
            startActivity(Intent(this,SettingCollectionDetailActivity::class.java)
                .putExtra(AppConstants.SETTING_TYPE,AppConstants.PREF_TYPE_SETTING_COLLECTION_TYPE)
                .putExtra("collectionList",collectionTypeList))
        }

        binding.tvMilkType.setOnClickListener {
            startActivity(Intent(this,SettingCollectionDetailActivity::class.java)
                .putExtra(AppConstants.SETTING_TYPE,AppConstants.PREF_TYPE_SETTING_MILK_TYPE)
                .putExtra("milkTypeList",milkTypeList))
        }

        binding.tvCollectionInput.setOnClickListener {
            startActivity(Intent(this,SettingCollectionDetailActivity::class.java)
                .putExtra(AppConstants.SETTING_TYPE,AppConstants.PREF_TYPE_SETTING_COLLECTION_INPUT)
                .putExtra("collectionInputList",collectionInputList))
        }

        binding.tvCollectionPrevious.setOnClickListener {
            startActivity(Intent(this,SettingCollectionDetailActivity::class.java)
                .putExtra(AppConstants.SETTING_TYPE,AppConstants.PREF_TYPE_SETTING_PREVIOUS_COLLECTION)
                .putExtra("previousCollectionList",previousCollectionList))
        }

        binding.tvCollectionShift.setOnClickListener {
            startActivity(Intent(this,SettingCollectionDetailActivity::class.java)
                .putExtra(AppConstants.SETTING_TYPE,AppConstants.PREF_TYPE_SETTING_COLLECTION_SHIFT)
                .putExtra("collectionShiftList",collectionShiftList))
        }

        binding.tvMorningShift.setOnClickListener {
            startActivity(Intent(this,SettingCollectionDetailActivity::class.java)
                .putExtra(AppConstants.SETTING_TYPE,AppConstants.PREF_TYPE_SETTING_MORNING_SHIFT)
                .putExtra("morning_startTime",settingDataModel!!.settings!!.MorningStartTime)
                .putExtra("morning_endTime",settingDataModel!!.settings!!.MorningEndTime))
        }
        binding.tvEveningShift.setOnClickListener {
            startActivity(Intent(this,SettingCollectionDetailActivity::class.java)
                .putExtra(AppConstants.SETTING_TYPE,AppConstants.PREF_TYPE_SETTING_EVENING_SHIFT)
                .putExtra("evening_startTime",settingDataModel!!.settings!!.EveningStartTime)
                .putExtra("evening_endTime",settingDataModel!!.settings!!.EveningEndTime))
        }
        binding.tvCollectionPrintFormat.setOnClickListener {
            startActivity(Intent(this,SettingCollectionDetailActivity::class.java)
                .putExtra(AppConstants.SETTING_TYPE,AppConstants.PREF_TYPE_SETTING_PRINT_FORMAT)
                .putExtra("receipt_printing",receiptPrintingList)
                .putExtra("printLanguageId",printLanguageList)
                .putExtra("collection_data",settingDataModel!!.collectionSetting))
        }
        binding.tvSMSType.setOnClickListener {
            startActivity(Intent(this,SettingSMSDetailActivity::class.java)
                .putExtra(AppConstants.SETTING_SMS,AppConstants.PREF_TYPE_SMS_TYPE)
                .putExtra("smsTypeList",smsTypeList)
                .putExtra("selected_sms_type_id",settingDataModel!!.settings!!.SMSType))
        }
        binding.tvSendSms.setOnClickListener {
            startActivity(Intent(this,SettingSMSDetailActivity::class.java)
                .putExtra(AppConstants.SETTING_SMS,AppConstants.PREF_TYPE_SMS_SEND)
                .putExtra("sendSMSList",sendSMSFor)
                .putExtra("selected_send_sms_id",settingDataModel!!.settings!!.SendSMS))
        }
        binding.tvCenterNameSMS.setOnClickListener {
            startActivity(Intent(this,SettingSMSDetailActivity::class.java)
                .putExtra(AppConstants.SETTING_SMS,AppConstants.PREF_TYPE_CENTER_NAME)
                .putExtra("center_name",settingDataModel!!.settings!!.CenterNameSMS))

        }
        binding.tvPaymentPeriod.setOnClickListener {
            startActivity(Intent(this,InvoiceSettingDetailActivity::class.java)
                .putExtra(AppConstants.PREF_INVOICE_SETTING,AppConstants.PREF_TYPE_PAYMENT_PERIOD)
                .putExtra("paymentPeriodList",paymentPeriodList))
        }
        binding.tvPaymentRegisterPrintSetting.setOnClickListener {
            startActivity(Intent(this,InvoiceSettingDetailActivity::class.java)
                .putExtra(AppConstants.PREF_INVOICE_SETTING,AppConstants.PREF_TYPE_PAYMENT_REGISTER_PRINT)
                .putExtra("payment_register_data",settingDataModel!!.paymentRegisterSetting))
        }
        binding.tvInvoicePrintSetting.setOnClickListener {
            startActivity(Intent(this,InvoiceSettingDetailActivity::class.java)
                .putExtra(AppConstants.PREF_INVOICE_SETTING,AppConstants.PREF_TYPE_INVOICE_PRINT)
                .putExtra("printLanguageId",printLanguageList)
                .putExtra("invoice_item_list",invoiceItemList)
                .putExtra("invoice_column_list",invoiceColumnList)
                .putExtra("printer_type_list",printerTypeList)
                .putExtra("invoice_setting_data",settingDataModel!!.invoicePrintSetting)
            )
        }
        binding.tvShiftWiseRate.setOnClickListener {
            startActivity(Intent(this,RateChartSettingDetailActivity::class.java)
                .putExtra(AppConstants.PREF_RATE_CHART_SETTING,AppConstants.PREF_TYPE_RATE_SHIFT_WISE_RATE)
                .putExtra("morning_rate",settingDataModel!!.settings!!.MorningShiftRateChart.toString())
                .putExtra("evening_rate",settingDataModel!!.settings!!.EveningShiftRateChart.toString()))
        }
        binding.tvFarmerWiseRate.setOnClickListener {
            startActivity(Intent(this,RateChartSettingDetailActivity::class.java)
                .putExtra(AppConstants.PREF_RATE_CHART_SETTING,AppConstants.PREF_TYPE_RATE_FARMER_WISE_RATE)
                .putExtra("farmerWiseList",farmerWiseList))
        }
        binding.tvBillingPeriod.setOnClickListener {
            startActivity(Intent(this,MilkSaleSettingDetailActivity::class.java)
                .putExtra(AppConstants.PREF_MILK_SALE_SETTING,AppConstants.PREF_TYPE_MILK_SALE_BILLING_PERIOD)
                .putExtra("billingPeriodList",billingPeriodList))
        }
        binding.tvMilkSaleBillPrintSetting.setOnClickListener {
            startActivity(Intent(this,MilkSaleSettingDetailActivity::class.java)
                .putExtra(AppConstants.PREF_MILK_SALE_SETTING,AppConstants.PREF_TYPE_MILK_SALE_BILL_PRINT_SETTING)
                .putExtra("milk_sale_data",settingDataModel!!.milkSaleBillPrintSetting)
                .putExtra("print_language_list",printLanguageList)
                .putExtra("printer_type_list",printerTypeList))
        }
        binding.tvWeighingScaleFormat.setOnClickListener {
            startActivity(Intent(this,OtherSettingDetailsActivity::class.java)
                .putExtra(AppConstants.OTHER_SETTING,AppConstants.TYPE_OTHER_WEIGHING_SCALE_FORMAT)
                .putExtra("weighingFormatList",weighingScaleList))
        }
        binding.tvFatFormat.setOnClickListener {
            startActivity(Intent(this,OtherSettingDetailsActivity::class.java)
                .putExtra(AppConstants.OTHER_SETTING,AppConstants.TYPE_OTHER_FAT_FORMAT)
                .putExtra("fatFormatList",fatFormatList))
        }
        binding.tvSNFFormat.setOnClickListener {
            startActivity(Intent(this,OtherSettingDetailsActivity::class.java)
                .putExtra(AppConstants.OTHER_SETTING,AppConstants.TYPE_OTHER_SNF_FORMAT)
                .putExtra("snfFormatList",snfFormatList))
        }
        binding.tvCLRLActoFormat.setOnClickListener {
            startActivity(Intent(this,OtherSettingDetailsActivity::class.java)
                .putExtra(AppConstants.OTHER_SETTING,AppConstants.TYPE_OTHER_CLR_FORMAT)
                .putExtra("clrFormatList",clrFormatList))
        }
        binding.tvContactDetails.setOnClickListener {
            startActivity(Intent(this,OtherSettingDetailsActivity::class.java)
                .putExtra(AppConstants.OTHER_SETTING,AppConstants.TYPE_OTHER_CONTACT_DETAIL)
                .putExtra("contact_name",settingDataModel!!.settings!!.ContactPerson)
                .putExtra("contact_no",settingDataModel!!.settings!!.ContactNumber))
        }
        binding.tvCenterLogo.setOnClickListener {
            startActivity(Intent(this,OtherSettingDetailsActivity::class.java)
                .putExtra(AppConstants.OTHER_SETTING,AppConstants.TYPE_OTHER_CENTER_LOGO))
        }
        binding.tvAddUser.setOnClickListener {
            startActivity(Intent(this,AddUserManagementActivity::class.java)
                .putExtra("type","add"))
        }

    }

    private fun observeUpdateSettings(){
        settingsViewModel.updateSettingsResult.observe(this){response->

            if(response.issuccessful){

                Log.d("TAG", "observeUpdateSettings : ${response.message}")
            }
            else{
                ToastUtils.errorToast(this@CenterInfoActivity,response.message)
            }
        }

    }


}