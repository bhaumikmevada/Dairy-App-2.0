package com.app.saraldairy.ui.activities

import android.Manifest
import android.app.NotificationManager
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.preference.Preference
import android.provider.Settings
import android.text.Spannable
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.app.saraldairy.DairyApp
import com.app.saraldairy.R
import com.app.saraldairy.database.entities.MenuRightEntity
import com.app.saraldairy.database.entities.download_settings.DownloadCollectionSettingEntity
import com.app.saraldairy.database.entities.download_settings.DownloadInvoicePrintSettingEntity
import com.app.saraldairy.database.entities.download_settings.DownloadMachineSettingEntity
import com.app.saraldairy.database.entities.download_settings.DownloadMilkSaleSettingEntity
import com.app.saraldairy.database.entities.download_settings.DownloadPaymentRegisterSettingEntity
import com.app.saraldairy.database.entities.download_settings.DownloadPropertiesSettingEntity
import com.app.saraldairy.database.entities.download_settings.DownloadSettingsEntity
import com.app.saraldairy.database.entities.settings.CollectionSettingEntity
import com.app.saraldairy.database.entities.settings.InvoicePrintSettingEntity
import com.app.saraldairy.database.entities.settings.MilkSaleBillPrintSettingEntity
import com.app.saraldairy.database.entities.settings.PaymentRegisterSettingEntity
import com.app.saraldairy.database.entities.settings.SettingsEntity
import com.app.saraldairy.databinding.ActivityLoginBinding
import com.app.saraldairy.models.GetSettingsModel
import com.app.saraldairy.services.MyFirebaseMessagingService.Companion.TAG
import com.app.saraldairy.ui.adapters.CenterUsersAdapter
import com.app.saraldairy.utils.AlertDialogListener
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_NAME
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.LocationSettingsResponse
import com.google.android.gms.location.SettingsClient
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import es.dmoral.toasty.Toasty
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : BaseActivity() {

    private lateinit var binding : ActivityLoginBinding

    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    companion object{
        private const val PERMISSION_REQUEST_ACCESS_LOCATION = 100
        private const val PERMISSION_REQUEST_NOTIFICATION = 101
    }

    private var latitude = "0.0"
    private var longitude = "0.0"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)

        initView()
        setListeners()
        requestNotificationPermission() // Add this to request notification permission early
        getCurrentLocation()
        observeLoginApi()
//        observeDownloadSettingApi()
        observeGetAllSettings()

        Log.d("TAG", "onCreate: ")

    }

    override fun onResume() {
        super.onResume()
        getCurrentLocation()
        retrieveFCMToken()
    }

    // Add this new method to handle notification permission request
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), PERMISSION_REQUEST_NOTIFICATION)
            }
        }
        // For versions below Android 13, notifications are enabled by default (no runtime permission needed)
    }

    private fun getCurrentLocation(){

        if(checkLocationPermission()){

            /*if(isLocationEnabled()){

                fusedLocationProviderClient.lastLocation.addOnCompleteListener { task->
                    Log.d("TAG", "getCurrentLocation task : latitude : ${task.result.latitude} , longitude : ${task.result.longitude}")
                    latitude = task.result.latitude.toString()
                    longitude = task.result.longitude.toString()
                }
            }else{
                CommonUtils.showApiAlertDialog(this, getString(R.string.location_turn_on), object : AlertDialogListener{
                    override fun onOk() {
                        startActivity(Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                    }
                })
            }*/

            val locationRequest = LocationRequest.create().apply {
                priority = LocationRequest.PRIORITY_HIGH_ACCURACY
                interval = 10000 // Update interval in milliseconds
                fastestInterval = 5000 // Fastest update interval in milliseconds
            }

            val builder = LocationSettingsRequest.Builder().addLocationRequest(locationRequest)
                .setAlwaysShow(true)
            val settingsClient: SettingsClient = LocationServices.getSettingsClient(this)
            val task: Task<LocationSettingsResponse> = settingsClient.checkLocationSettings(builder.build())

            task.addOnSuccessListener { locationSettingsResponse ->
                Log.d("TAG", "addOnSuccessListener")

                fusedLocationProviderClient.requestLocationUpdates(
                    LocationRequest.create().apply {
                        priority = LocationRequest.PRIORITY_HIGH_ACCURACY
                        interval = 1000 // Update interval in milliseconds
                        fastestInterval = 500 // Fastest update interval in milliseconds
                    },
                    object : LocationCallback() {
                        override fun onLocationResult(locationResult: LocationResult) {
                            super.onLocationResult(locationResult)
                            val location: Location? = locationResult.lastLocation
                            if (location != null) {
                                latitude = location.latitude.toString()
                                longitude = location.longitude.toString()
                                Log.d("TAG", "Updated Location: Latitude = $latitude, Longitude = $longitude")
                                // Stop updates if you don't need continuous location tracking
                                fusedLocationProviderClient.removeLocationUpdates(this)
                            }
                        }
                    },null
                )
                // All location settings are satisfied. You can initialize location requests here.
//                fusedLocationProviderClient.lastLocation.addOnCompleteListener { task ->
//                    val location: Location? = task.result
//                    if (location != null) {
//                        latitude = location.latitude.toString()
//                        longitude = location.longitude.toString()
//                        Log.d("TAG", "getCurrentLocation: latitude: $latitude, longitude: $longitude")
//                    }
//                }
            }.addOnFailureListener { exception ->
                if (exception is ResolvableApiException) {
                    // Location settings are not satisfied, but this can be fixed by showing the user a dialog.
                    try {
                        // Show the dialog by calling startResolutionForResult(), and check the result in onActivityResult().
                        exception.startResolutionForResult(this, PERMISSION_REQUEST_ACCESS_LOCATION)
                    } catch (sendEx: IntentSender.SendIntentException) {
                        // Ignore the error.
                        Log.e("TAG", "Error showing location dialog: ${sendEx.message}")
                    }
                }
            }
        }else{
            requestLocationPermission()
        }
    }

    private fun isLocationEnabled() : Boolean{
        val locationManager : LocationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(
            LocationManager.NETWORK_PROVIDER
        )
    }

    private fun checkLocationPermission() : Boolean{

        if(ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED){
            return true
        }
        return false
    }

    private fun requestLocationPermission(){
        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION), PERMISSION_REQUEST_ACCESS_LOCATION)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if(requestCode == PERMISSION_REQUEST_ACCESS_LOCATION){

            if(grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED){

            }else{
                Log.d("TAG", "onRequestPermissionsResult: ")
            }
        } else if (requestCode == PERMISSION_REQUEST_NOTIFICATION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Notification permission granted")
                // Optionally, you can now ensure FCM token is refreshed or proceed with notification setup
                retrieveFCMToken()
            } else {
                Log.d(TAG, "Notification permission denied")
                // Optionally, show a toast or dialog explaining why notifications are useful
                Toast.makeText(this, "Notifications are recommended for app updates and alerts.", Toast.LENGTH_SHORT).show()
                // You can still proceed, but notifications won't work until user enables them in settings
            }
        }
    }
    private fun initView(){

        binding.layoutToolbar.ivBack.visibility = View.GONE
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.login)

        val fullText = getString(R.string.don_t_have_an_account)
        val spannableString = SpannableString(fullText)
        val registerStart = fullText.indexOf("Register")
        val registerEnd = registerStart + "Register".length
        spannableString.setSpan(
            StyleSpan(Typeface.BOLD),
            registerStart,
            registerEnd,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableString.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(this,R.color.primary)),
            registerStart,
            registerEnd,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableString.setSpan(
            object : ClickableSpan() {
                override fun onClick(widget: View) {
                    startActivity(Intent(this@LoginActivity, RegisterActivity::class.java))
                }

                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.isUnderlineText = false // Remove the default underline for clickable text
                }
            },
            registerStart,
            registerEnd,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        binding.tvNoAccount.text = spannableString
        binding.tvNoAccount.movementMethod = LinkMovementMethod.getInstance() // Enable click handling
        binding.tvNoAccount.highlightColor = Color.TRANSPARENT
    }

    private fun setListeners(){


        binding.btnLogin.setOnClickListener {
            if(Validations.validateMobileNumber(this,binding.etMobileNo,binding.tlMobileNo)
                && Validations.validatePassword(this,binding.etPassword,binding.tlPassword)){

                Log.d("TAG", "getCurrentLocation: latitude: $latitude, longitude: $longitude")

                if(CommonUtils.checkInternet(this)){
                    getLogin()
                }else{
                    ToastUtils.showNoInternetToast(this)
                }

            }

        }

        binding.btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvForgot.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }

    private fun observeDownloadSettingApi(){
        authViewModel.downloadSettingResult.observe(this){response->
            CommonUtils.hideLoadingDialog()
            response.let {

                if(it.issuccessful){

                    Log.d("TAG", "observeDownloadSettingApi : ${it.data}")


                    lifecycleScope.launch (Dispatchers.IO){

                        if(it.data.properties.isNotEmpty()){
                            DairyApp.appDatabase.downloadPropertiesDao().deleteAllPropertiesSettings()

                            it.data.properties.forEach { it ->
                                DairyApp.appDatabase.downloadPropertiesDao().insertDownloadProperties(
                                    DownloadPropertiesSettingEntity(
                                        propertyId = it.PropertyId.toString(),
                                        property =  it.Property.toString(),
                                        propertyType = it.PropertyType.toString()
                                    )
                                )
                            }
                        }

                        if(it.data.settings.isNotEmpty()){

                            DairyApp.appDatabase.downloadSettingsDao().deleteAllDownloadSettings()

                            Log.d("TAG", "observeDownloadSettingApi : ${it.data.settings.size}")

                            it.data.settings.forEach { it ->
                                DairyApp.appDatabase.downloadSettingsDao().insertDownloadSettings(
                                    DownloadSettingsEntity(
                                        settingId = it.SettingId.toString(),
                                        sDID = it.SDId.toString(),
                                        collectionType = it.CollectionType.toString(),
                                        paymentPeriodId = it.PaymentPeriodId.toString(),
                                        collectionInput = it.CollectionInput.toString(),
                                        showPreviousCollection = it.ShowPreviousCollection.toString(),
                                        allowOfflineCollection = it.AllowOfflineCollection.toString(),
                                        morningStartTime = it.MorningStartTime.toString(),
                                        morningEndTime = it.MorningEndTime.toString(),
                                        eveningStartTime = it.EveningStartTime.toString(),
                                        eveningEndTime = it.EveningEndTime.toString(),
                                        sMSType = it.SMSType.toString(),
                                        sendSMS = it.SendSMS.toString(),
                                        allowFarmerSMSLinkInAPP = it.AllowFarmerSMSLinkInAPP.toString(),
                                        centerNameSMS = it.CenterNameSMS.toString(),
                                        allowTotalInCollectionSMS = it.AllowTotalInCollectionSMS.toString(),
                                        allowRateChartSettings = it.AllowRateChartSettings.toString(),
                                        morningShiftRateChart = it.MorningShiftRateChart.toString(),
                                        eveningShiftRateChart = it.EveningShiftRateChart.toString(),
                                        farmerWiseRate = it.FarmerWiseRate.toString(),
                                        allowShowAdvanceLoanIInterestRate = it.AllowShowAdvanceloanIntresetRate.toString(),
                                        allowShowRateChart = it.AllowShowRateChart.toString(),
                                        allowShowCollectionAfterInvoice = it.AllowShowCollectionAfterInovice.toString(),
                                        allowShowCollectionAfterShift = it.AllowShowCollectionAfterShift.toString(),
                                        allowHideCollectionRate = it.AllowHideCollectionRate.toString(),
                                        billingPeriod = it.BillingPeriod.toString(),
                                        allowBankDetails = it.AllowBankDetails.toString(),
                                        weighingScaleFormat = it.WeighingScaleFormat.toString(),
                                        fatFormat = it.FatFormat.toString(),
                                        sNFFormat = it.SNFFormat.toString(),
                                        cLRFormat = it.CLRFormat.toString(),
                                        centerLogo = it.CenterLogo.toString(),
                                        allowComputerLogin = it.AllowComputerLogin.toString(),
                                        contactPerson = it.ContactPerson.toString(),
                                        contactNumber = it.ContactNumber.toString(),
                                        cDate = it.CDate.toString(),
                                        cUserId = it.CUserId.toString(),
                                        mDate = it.MDate.toString(),
                                        mUserId = it.MUserId.toString(),
                                        collectionShift = it.CollectionShift.toString(),
                                        milkType = it.MilkType.toString()
                                    )
                                )
                            }
                        }

                        if(it.data.paymentRegisterSetting.isNotEmpty()){

                            DairyApp.appDatabase.downloadPaymentRegisterSettingDao().deleteAllDownloadPaymentRegister()

                            it.data.paymentRegisterSetting.forEach {it->

                                DairyApp.appDatabase.downloadPaymentRegisterSettingDao().insertDownloadPaymentRegisterSetting(
                                    DownloadPaymentRegisterSettingEntity(
                                        allowSingleColumn = it.AllowSingleColumn.toString(),
                                        zeroAmountColumn = it.ZeroAmountColumn.toString(),
                                        printFormat = it.PrintFormat.toString(),
                                        sDId = it.SDId.toString(),
                                        notes = it.Notes.toString(),
                                        cDate = it.CDate.toString(),
                                        cUserId = it.CUserId.toString(),
                                        mDate = it.MDate.toString(),
                                        mUserId = it.MUserId.toString()
                                    )
                                )
                            }
                        }

                        if(it.data.invoicePrintSetting.isNotEmpty()){

                            DairyApp.appDatabase.downloadInvoicePrintSettingDao().deleteAllDownloadInvoicePrintSetting()

                            it.data.invoicePrintSetting.forEach { it->

                                DairyApp.appDatabase.downloadInvoicePrintSettingDao().insertDownloadInvoicePrintSetting(
                                    DownloadInvoicePrintSettingEntity(
                                        language = it.Language.toString(),
                                        invoiceItem = it.InvoiceItem.toString(),
                                        invoiceAutomatic = it.InvoiceAutomatic.toString(),
                                        allowFeedDetails = it.AllowFeedDetails.toString(),
                                        allowAverageInvoice = it.AllowAverageInvoice.toString(),
                                        allowCowBuffaloSeparate = it.AllowCowBuffaloSeprate.toString(),
                                        allowNumberOfLanguage = it.AllowNumberOfLanguage.toString(),
                                        allowRateColumn = it.AllowRateColumn.toString(),
                                        invoicePrinter = it.InvoicePrinter.toString(),
                                        sDId = it.SDId.toString(),
                                        notes = it.Notes.toString(),
                                        cDate = it.CDate.toString(),
                                        cUserId = it.CUserId.toString(),
                                        mDate = it.MDate.toString(),
                                        mUserId = it.MUserId.toString(),
                                        invoiceFormat = it.InvoiceFormat.toString(),
                                    )
                                )

                            }
                        }

                        if(it.data.milkSaleBillPrintSetting.isNotEmpty()){

                            DairyApp.appDatabase.downloadMilkSaleSettingDao().deleteAllMilkSaleSetting()

                            it.data.milkSaleBillPrintSetting.forEach { it->

                                DairyApp.appDatabase.downloadMilkSaleSettingDao().insertDownloadMilkSaleSettings(
                                    DownloadMilkSaleSettingEntity(
                                        language = it.Language.toString(),
                                        allowNumberOfLanguage = it.AllowNumberOfLanguage.toString(),
                                        printer = it.Printer.toString(),
                                        milkSaleFormat = it.MilkSaleFormat.toString(),
                                        sDId = it.SDId.toString(),
                                        notes = it.Notes.toString(),
                                        cDate = it.CDate.toString(),
                                        cUserId = it.CUserId.toString(),
                                        mDate = it.MDate.toString(),
                                        mUserId = it.MUserId.toString()
                                    )
                                )
                            }
                        }

                        if(it.data.collectionSetting.isNotEmpty()){

                            DairyApp.appDatabase.downloadCollectionSettingDao().deleteAllDownloadCollectionSetting()

                            it.data.collectionSetting.forEach {  it->

                                DairyApp.appDatabase.downloadCollectionSettingDao().insertCollectionSetting(
                                    DownloadCollectionSettingEntity(
                                        printLanguage = it.PrintLanguage.toString(),
                                        receiptPrinting = it.ReceiptPrinting.toString(),
                                        allowCenterLogo = it.AllowCenterLogo.toString(),
                                        allowNumberInLanguage = it.AllowNumberInLanguage.toString(),
                                        printFormat = it.PrintFormat.toString(),
                                        sDId = it.SDId.toString(),
                                        notes = it.Notes.toString(),
                                        collectionSetting = it.CollectionSetting.toString(),
                                        cUserId = it.CollectionSetting.toString(),
                                        mDate = it.MDate.toString(),
                                        mUserId = it.MUserId.toString(),
                                        cDate = it.CDate.toString()
                                    )
                                )
                            }
                        }

                        if(it.data.machineSettings.isNotEmpty()){

                            DairyApp.appDatabase.downloadMachineSettingDao().deleteAllDownloadMachineSetting()

                            it.data.machineSettings.forEach { it->

                                DairyApp.appDatabase.downloadMachineSettingDao().insertDownloadMachineSetting(
                                    DownloadMachineSettingEntity(
                                        machineSettingId = it.MachineSettingId.toString(),
                                        machineId = it.MachineId.toString(),
                                        autoInput = it.AutoInput.toString(),
                                        bluetooth = it.Bluetooth.toString(),
                                        machineTypeId = it.MachineTypeId.toString(),
                                        lineEnding = it.LineEnding.toString(),
                                        cId = it.CId.toString(),
                                        cDateTime = it.CDateTime.toString(),
                                        mId = it.MId.toString(),
                                        mDateTime = it.MDateTime.toString(),
                                        thermalPrinterType = it.ThermalPrinterType.toString(),
                                        printerFormat = it.PrinterFormat.toString(),
                                        displayData = it.DisplayData.toString(),
                                        sDID = it.SDID.toString(),
                                        companyId = it.CompanyId.toString()
                                    )
                                )
                            }
                        }

                        withContext(Dispatchers.Main){
                            CommonUtils.hideLoadingDialog()
                            if(PreferenceUtils.getString(AppConstants.PREF_IS_OTP_VERIFIED) == "TRUE"){
                                startActivity(Intent(this@LoginActivity, DashboardActivity::class.java))
                                finish()
                            }else{
                                startActivity(Intent(this@LoginActivity, OTPActivity::class.java)
                                    .putExtra("type","login")
                                    .putExtra("mobile",PreferenceUtils.getString(PREF_USER_NAME)))

                            }
                        }


                    }

                }else{
                    ToastUtils.errorToast(this,response.message)
                }

            }
        }
    }

    private fun observeLoginApi(){

        authViewModel.loginResult.observe(this){response ->

            response.let {
                if(it.issuccessful){
//                    ToastUtils.successToast(this@LoginActivity,it.message)
                    PreferenceUtils.saveLoginInfo(it)

                    CoroutineScope(Dispatchers.IO).launch {

                        if(it.data.userRights.isNotEmpty()){
                            try {
                                DairyApp.appDatabase.menuRightDao().deleteAllMenuRights()

                                it.data.menu.map { e->
                                    DairyApp.appDatabase.menuRightDao().insertMenuRights(
                                        MenuRightEntity(
                                            MenuId = e.MenuId.toString(),
                                            Menu = e.Menu.toString(),
                                            ModuleRights = e.ModuleRights.toString(),
                                            Abbreviation = e.Abbreviation,
                                            IsPermission = e.IsPermission.toString()
                                        )
                                    )
                                }
                            }catch (e : Exception){
                                Log.d(TAG, "observeLoginApi Exception : ${e.message}")
                            }
                        }

                    }

                    CommonUtils.showLoadingDialog(this,"Download data")
//                    val map = HashMap<String,String>()
//                    map["CompanyId"] = it.data.data[0].CompanyId.toString()
//                    map["SocietyId"] = it.data.data[0].SDId.toString()
//                    authViewModel.downloadSettings(this,map)
                    val map = HashMap<String,String>()
                    map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID).toString()
                    settingsViewModel.getSettingById(this,map)

                }else{
                    ToastUtils.errorToast(this@LoginActivity,it.message)
                }
            }
        }
    }

    private fun observeGetAllSettings(){
        settingsViewModel.getAllSettingResult.observe(this){response->

            if(response.issuccessful){

                Log.d("TAG", "observeGetAllSettings : ${response.data.settings}")

                try {
                    if(response.data.settings != null){
                        Log.d("TAG", "observeGetAllSettings : ${response.data.settings}")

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

                            withContext(Dispatchers.Main){
                                CommonUtils.hideLoadingDialog()
                                if(PreferenceUtils.getString(AppConstants.PREF_IS_OTP_VERIFIED) == "TRUE"){
                                    startActivity(Intent(this@LoginActivity, DashboardActivity::class.java))
                                    finish()
                                }else{
                                    startActivity(Intent(this@LoginActivity, OTPActivity::class.java)
                                        .putExtra("type","login")
                                        .putExtra("mobile",PreferenceUtils.getString(PREF_USER_NAME)))

                                }

                            }

                        }


                    }


                }catch (ex : Exception){
                    Log.d("TAG", "observeGetAllSettings Ex : ${ex.message}")
                }

            }else{

            }
        }
    }



    private fun getLogin() {

        val map = HashMap<String,String>()
        map["UserName"] = binding.etMobileNo.text.toString()
        map["Password"] = binding.etPassword.text.toString()
        map["IPAddress"] = ""
        map["Latitude"] = latitude
        map["Longitude"] = longitude
        map["DeviceInformation"] = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID).toString()
        map["DeviceToken"] = PreferenceUtils.getString(AppConstants.PREF_FIREBASE_TOKEN).toString()

        authViewModel.getLogin(this,map)

    }

    fun retrieveFCMToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "Token fetch failed", task.exception)
                return@addOnCompleteListener
            }
            val token = task.result
            Log.d(TAG, "FCM Token: $token")
            PreferenceUtils.saveString(AppConstants.PREF_FIREBASE_TOKEN,token)

        }
    }
}