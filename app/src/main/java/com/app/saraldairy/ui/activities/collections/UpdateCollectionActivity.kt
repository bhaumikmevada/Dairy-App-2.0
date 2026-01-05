package com.app.saraldairy.ui.activities.collections

import BluetoothHelper
import android.Manifest
import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.PopupMenu
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.app.saraldairy.DairyApp
import com.app.saraldairy.R
import com.app.saraldairy.config.isOfflineCollection
import com.app.saraldairy.config.settingDbCollectionShiftConfig
import com.app.saraldairy.config.settingDbCollectionTypeVisibility
import com.app.saraldairy.config.settingDbMilkTypeConfig
import com.app.saraldairy.database.entities.collection_entities.RateDetailsEntity
import com.app.saraldairy.database.entities.collection_entities.RateHeadersEntity
import com.app.saraldairy.database.entities.collection_entities.RateMappingEntity
import com.app.saraldairy.database.entities.collection_entities.RateTypesEntity
import com.app.saraldairy.database.entities.master.CollectionMasterEntity
import com.app.saraldairy.database.entities.master.FarmerMasterEntity
import com.app.saraldairy.database.hasMatchingSettings
import com.app.saraldairy.databinding.ActivityUpdateCollectionBinding
import com.app.saraldairy.models.GetAllFarmerModel
import com.app.saraldairy.models.MinMaxFatSNF
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.collections.model.CollectionAdjustmentModel
import com.app.saraldairy.ui.activities.collections.model.CollectionRateDownloadModel
import com.app.saraldairy.ui.activities.collections.model.GetFarmerListCollectionModel
import com.app.saraldairy.ui.adapters.FarmerListAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.PREF_ANALYZER_AUTO_INPUT
import com.app.saraldairy.utils.AppConstants.Companion.PREF_ANALYZER_CONNECT_CLICKED
import com.app.saraldairy.utils.AppConstants.Companion.PREF_ANALYZER_FORMAT_SELECTED
import com.app.saraldairy.utils.AppConstants.Companion.PREF_ANALYZER_SCALE_DEVICE_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_ANALYZER_SCALE_SAVE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_CATEL_TYPE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COLLECTION_DATA_ACCESS
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SHIFT_TYPE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_THERMAL_PRINTER_AUTO_ON
import com.app.saraldairy.utils.AppConstants.Companion.PREF_THERMAL_PRINTER_DEVICE_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_TYPE_UPDATE_COLLECTION_POPUP
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_WEIGHING_AUTO_INPUT
import com.app.saraldairy.utils.AppConstants.Companion.PREF_WEIGHING_CONNECT_CLICKED
import com.app.saraldairy.utils.AppConstants.Companion.PREF_WEIGHING_SCALE_DEVICE_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_WEIGHING_SCALE_SAVE
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.ConfirmAlertDialogListener
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ReceiptPrintFormatter
import com.app.saraldairy.utils.ToastUtils
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Calendar

class UpdateCollectionActivity : BaseActivity() {

    private lateinit var binding: ActivityUpdateCollectionBinding
    private var isEdit: Boolean = false
    private var type: String = ""
    var selectedDate = ""
    var rateMappingEntity: RateMappingEntity? = null
    private var rateDetailsCache = emptyList<RateDetailsEntity>()
    private var job: Job? = null
    private val debouncePeriod = 500L
    private var farmerList: ArrayList<GetFarmerListCollectionModel.Data> = arrayListOf()
    private var farmerAllList: ArrayList<GetAllFarmerModel.Data.FarmersList> = arrayListOf()
    private var farmerId = ""
    private lateinit var bluetoothHelper: BluetoothHelper
    private var collectionId = ""
    private var farmerCode = ""
    private var farmerName = ""
    private var analyzerFormat = "Format3-SL30"

    private var collectionDownloadModel: CollectionRateDownloadModel? = null
    private var collectionModel: CollectionAdjustmentModel.Data.CollectionAdjustment.Collection? =
        null

    private var totalAmount = 0.0
    private var totalWeight = 0.0

    // NEW: Simple vars for FAT/SNF validation (computed from RateDetails list)
    private var minFat: Double? = null
    private var maxFat: Double? = null
    private var minSNF: Double? = null
    private var maxSNF: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUpdateCollectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent != null) {
            type = intent.getStringExtra("type").toString()
            if (type == "update") {
                collectionId = intent.getStringExtra("collection_id").toString()
            }
        }

//        binding.etFat.setText("10.256")
//        binding.etSNF.setText("15.264")

        initBluetooth()
        initView()
        setListeners()
        inputFilterEditText(binding.etFat)
        inputFilterEditText(binding.etSNF)
        observeCollectionDownloadRate()
        observeFarmerListCollection()
        observeInsertManualFarmerCollection()
        observeUpdateFarmerCollection()
        observeDeleteFarmerCollection()
        observeAllFarmerListApi()


        // Observe result
        val result = hasMatchingSettings("collectionType","collectionType")
        Log.d("TAG", "onCreate : $result")

        if (CommonUtils.checkInternet(this)) {
            collectionDownloadRate()
            getFarmerListCollection()
            getAllFarmerList()
        } else {
            ToastUtils.errorToast(this, getString(R.string.no_internet))

            getAllFarmerListOffline()

        }

        if (type == "update") {
            setEditable(binding.main, isEdit)

            if (CommonUtils.checkInternet(this)) {

                observeFarmerCollectionById()
                getFarmerCollectionById()

            } else {
                ToastUtils.showNoInternetToast(this)
            }

        } else {
            setPopupMenu()
        }

    }

    private fun getAllFarmerListOffline(){

        var listOfflineFarmer : List<FarmerMasterEntity> = arrayListOf()
        var listFarmer : ArrayList<GetAllFarmerModel.Data.FarmersList> = arrayListOf()
        listOfflineFarmer = DairyApp.appDatabase.farmerMasterDao().getAllFarmers()

        if(listOfflineFarmer.isNotEmpty()){
            listOfflineFarmer.forEach {
                listFarmer.addAll(
                    listOf(
                        GetAllFarmerModel.Data.FarmersList(
                            FarmerId = it.farmerId.toInt(),
                            FarmerCode = it.farmerCode,
                            FirstName =  it.farmerName,
                            MilkType = it.milkType,
                            MobileNumber = it.mobileNo,
                            Bank = "",
                            IFSCCode = "",
                            LastName = "",
                            AccountNo = "",
                            CompanyId = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID).toInt(),
                            BankBranch = "",
                            isSelected = false,

                            )
                    )
                )
            }
        }

        farmerAllList = listFarmer

    }

    private fun applyFATRounding(value: String,): String {
        if (value.isEmpty() || value.toDoubleOrNull() == null) return value

        val number = value.toDouble()

        val settings = DairyApp.appDatabase.settingsDao().getAllSettings(PreferenceUtils.getString(
            PREF_SD_ID))
        val type = settings.firstOrNull()?.FatFormat


        return when (type) {
            "1075" -> { // Round
                String.format("%.1f", Math.round(number * 10.0) / 10.0)
            }
            "1076" -> { // Round Up
                String.format("%.1f", Math.ceil(number * 10.0) / 10.0)
            }
            "1077" -> { // Round Down
                String.format("%.1f", Math.floor(number * 10.0) / 10.0)
            }
            "1078" -> { // Round Half Down
                val rounded = Math.round(number * 10.0) / 10.0
                val decimalPart = number - number.toInt()
                if (decimalPart >= 0.5) {
                    String.format("%.1f", Math.floor(number * 10.0) / 10.0)
                } else {
                    String.format("%.1f", Math.ceil(number * 10.0) / 10.0)
                }
            }
            else -> String.format("%.1f", number) // Default to basic rounding
        }
    }

    private fun applySNFRounding(value: String,): String {
        if (value.isEmpty() || value.toDoubleOrNull() == null) return value

        val number = value.toDouble()

        val settings = DairyApp.appDatabase.settingsDao().getAllSettings(PreferenceUtils.getString(
            PREF_SD_ID))
        val type = settings.firstOrNull()?.SNFFormat


        return when (type) {
            "1079" -> { // Round
                String.format("%.1f", Math.round(number * 10.0) / 10.0)
            }
            "1080" -> { // Round Up
                String.format("%.1f", Math.ceil(number * 10.0) / 10.0)
            }
            "1081" -> { // Round Down
                String.format("%.1f", Math.floor(number * 10.0) / 10.0)
            }
            "1074" -> { // Round Half Down
                val rounded = Math.round(number * 10.0) / 10.0
                val decimalPart = number - number.toInt()
                if (decimalPart >= 0.5) {
                    String.format("%.1f", Math.floor(number * 10.0) / 10.0)
                } else {
                    String.format("%.1f", Math.ceil(number * 10.0) / 10.0)
                }
            }
            else -> String.format("%.1f", number) // Default to basic rounding
        }
    }

    private fun initBluetooth() {

        bluetoothHelper = BluetoothHelper(this, object : BluetoothHelper.BluetoothListener {
            override fun onDeviceSelected(device: BluetoothDevice) {

                if (ActivityCompat.checkSelfPermission(
                        this@UpdateCollectionActivity,
                        Manifest.permission.BLUETOOTH_CONNECT
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    return
                }
                Log.d("TAG", "onDeviceSelected: ${device.name}")
            }

            override fun onDataReceivedAnalyzer(device: BluetoothDevice, data: String) {


            }

            @SuppressLint("MissingPermission")
            override fun onDataReceived(device: BluetoothDevice, data: String) {
//                Log.d("TAG", "onDataReceived from ${device.name}: $data")

                when (device.address) {
                    PreferenceUtils.getString(PREF_WEIGHING_SCALE_DEVICE_ID) -> {

                        //                        val sanitizedData: String? = "L 001.55".trim().split("\\s+".toRegex()).getOrNull(0)
//                                && sanitizedData.all { it.isDigit() }
                        //0008.70,L 001.55,00190

                        val sanitizedData: String? = data.trim()
                        if (!sanitizedData.isNullOrEmpty() ) {

                            try {

                                val hasDecimal = sanitizedData.contains(".")


                                val parts = sanitizedData.split(".", limit = 2)
                                val beforeDot = parts[0].replace("[^0-9]".toRegex(), "")
                                val afterDot = parts.getOrNull(1)?.replace("[^0-9]".toRegex(), "") ?: ""
                                val numericValue = if (afterDot.isEmpty()) beforeDot else "$beforeDot.$afterDot"

                                Log.d("Analyzer", "Numeric Value after replace: $numericValue")

                                if (numericValue.isEmpty()) {
                                    throw NumberFormatException("No numeric data found after processing")
                                }

                                val weightValue = numericValue.toDouble()

                                var weight = if (hasDecimal) weightValue else weightValue / 1000
                                Log.d("Analyzer", "Weight after initial processing: $weight")

                                val density = 1.0
                                if (sanitizedData.startsWith("L")) {
                                    weight *= density
                                    Log.d("Analyzer", "Weight after unit conversion (liters to kg): $weight")
                                }


                                val formattedWeight = if (hasDecimal) {
                                    val decimalPlaces = afterDot.length.coerceAtMost(2)
                                    String.format("%.${decimalPlaces}f", weight)
                                } else {
                                    String.format("%.3f", weight)
                                }
                                Log.d("Analyzer", "Formatted Weight: $formattedWeight")
                                runOnUiThread {
                                    binding.tlLiter.hint = ""
                                    binding.etLiter.setText(formattedWeight.toString())
                                }
                            } catch (ex: NumberFormatException) {
                                Log.e("Analyzer", "Invalid weight data received: $sanitizedData", ex)
                                ToastUtils.errorToast(this@UpdateCollectionActivity,ex.toString())

                            }

                            return
                        } else {
                            Log.e("Analyzer", "Received invalid or empty data: $sanitizedData")
                        }

                    }

                    PreferenceUtils.getString(PREF_ANALYZER_SCALE_DEVICE_ID) -> {

                        analyzerFormat = PreferenceUtils.getString(PREF_ANALYZER_FORMAT_SELECTED)
                        Log.d("TAG", "analyzerFormat : $analyzerFormat")
                        Log.d(
                            "TAG", "PRef Analyzer FOrmat : ${
                                PreferenceUtils.getString(
                                    PREF_ANALYZER_FORMAT_SELECTED
                                )
                            }"
                        )


                        // Essae Format For Analyzer
                        /*if ("Essae" == analyzerFormat) {
                            val regex = """F=([\d.]+),S=([\d.]+),W=(\d+)""".toRegex()
                            regex.find(data)?.let { matchResult ->
                                val (fat, snf, weight) = matchResult.destructured

                                Log.d("Analyzer", "Extracted Fat=$fat, SNF=$snf, Weight=$weight")

                                runOnUiThread {
                                    binding.tlFat.hint = ""
                                    binding.tlSNF.hint = ""

                                    binding.etFat.setText(
                                        formatToTwoOneDigit(
                                            CommonUtils.removeLeadingZeros(
                                                fat
                                            )
                                        )
                                    )
                                    binding.etSNF.setText(
                                        formatToTwoOneDigit(
                                            CommonUtils.removeLeadingZeros(
                                                snf
                                            )
                                        )
                                    )
                                    val splitValues = data.trim().split("\\s+".toRegex())
                                    val rawFatValue = CommonUtils.removeLeadingZeros(splitValues[0].replace("#", ""))
                                    val roundedFat = applyFATRounding(rawFatValue)
                                    binding.etFat.setText(roundedFat)


                                    val rawSnfValue = CommonUtils.removeLeadingZeros(splitValues[1])
                                    val roundedSnf = applySNFRounding(rawSnfValue)
                                    binding.etSNF.setText(roundedSnf)


                                }
                            } ?: Log.e("Analyzer", "Failed to extract data using regex")
                        }*/

                        if ("Essae" == analyzerFormat) {
                            val regex = """F=([\d.]+),S=([\d.]+),W=(\d+)""".toRegex()
                            regex.find(data)?.let { matchResult ->
                                val (fat, snf, weight) = matchResult.destructured

                                Log.d("Analyzer", "Extracted Fat=$fat, SNF=$snf, Weight=$weight")

                                runOnUiThread {
                                    binding.tlFat.hint = ""
                                    binding.tlSNF.hint = ""

                                    // Use the regex-extracted fat value
                                    val rawFatValue = CommonUtils.removeLeadingZeros(fat)
                                    val roundedFat = applyFATRounding(rawFatValue)
                                    binding.etFat.setText(
                                        formatToTwoOneDigit(rawFatValue)
                                    )
                                    binding.etFat.setText(roundedFat)

                                    // Use the regex-extracted snf value
                                    val rawSnfValue = CommonUtils.removeLeadingZeros(snf)
                                    val roundedSnf = applySNFRounding(rawSnfValue)
                                    binding.etSNF.setText(
                                        formatToTwoOneDigit(rawSnfValue)
                                    )
                                    binding.etSNF.setText(roundedSnf)
                                }
                            } ?: run {
                                Log.e("Analyzer", "Failed to extract data using regex. Raw data: $data")
                                runOnUiThread {
                                    // Fallback: Clear fields or set default values
                                    binding.etFat.setText("")
                                    binding.etSNF.setText("")
                                }
                            }
                        }
                        else if ("Ekomilk Ultra" == analyzerFormat) {
                            val receivedBCDData = byteArrayOf(
                                0x04,
                                0x47,
                                0x08,
                                0x12,
                                0x30,
                                0x00,
                                0x03,
                                0x42,
                                0x00,
                                0x00,
                                0x02,
                                0x34
                            )
                            // Example BCD Data
                            val numericValue = CommonUtils.bcdToDecimal(data.toByteArray())
                            println("Decoded BCD Value: $numericValue")

                            val processBCD = CommonUtils.processBCDData(numericValue)
                            if (processBCD.size >= 2) {
                                val fat = processBCD[0]
                                val snf = processBCD[1]

                                Timber.v("TAG", "BCD : Fat : $fat, SNF : $snf")
                                runOnUiThread {
                                    binding.tlFat.hint = ""
                                    binding.tlSNF.hint = ""

                                    binding.etFat.setText(
                                        formatToTwoOneDigit(
                                            CommonUtils.removeLeadingZeros(
                                                fat
                                            )
                                        )
                                    )
                                    binding.etSNF.setText(
                                        formatToTwoOneDigit(
                                            CommonUtils.removeLeadingZeros(
                                                snf
                                            )
                                        )
                                    )
                                }
                            }
                        } else if ("Ekomilk Ultra Pro" == analyzerFormat && data.startsWith("(") && data.endsWith(
                                ")"
                            )
                        ) {
                            val (fat, snf) = processReceivedData(data)
                            println("Fat: $fat")
                            println("SNF: $snf")
                            runOnUiThread {
                                binding.tlFat.hint = ""
                                binding.tlSNF.hint = ""

                                binding.etFat.setText(
                                    formatToTwoOneDigit(
                                        CommonUtils.removeLeadingZeros(
                                            fat
                                        )
                                    )
                                )
                                binding.etSNF.setText(
                                    formatToTwoOneDigit(
                                        CommonUtils.removeLeadingZeros(
                                            snf
                                        )
                                    )
                                )
                            }
                        } else if ("Lactoscan SL30" == analyzerFormat) {


                            try {
                                val splitValues = data.trim().split("\\s+".toRegex())
                                if (splitValues.size >= 2) { //>=3
                                    Log.d("Analyzer", "Analyzing Fat: ${splitValues[0]}")
                                    Log.d("Analyzer", "Analyzing SNF: ${splitValues[1]}")
//                            Log.d("Analyzer", "Analyzing C: ${splitValues[2]}")

                                    runOnUiThread {
                                        binding.tlFat.hint = ""
                                        binding.tlSNF.hint = ""

                                        binding.etFat.setText(
                                            formatToTwoOneDigit(
                                                CommonUtils.removeLeadingZeros(
                                                    splitValues[0].replace("#", "")
                                                )
                                            )

                                        )

                                        binding.etSNF.setText(
                                            formatToTwoOneDigit(
                                                CommonUtils.removeLeadingZeros(
                                                    splitValues[1]
                                                )
                                            )
                                        )
                                    }
                                } else {
                                    Log.e(
                                        "Analyzer",
                                        "Received data does not contain enough values: $data"
                                    )
                                }
                            } catch (ex: Exception) {
                                Log.e("Analyzer", "onDataReceived Exception: ${ex.message}", ex)
                            }
                        } else {
                            binding.etFat.setText("")
                            binding.etSNF.setText("")
                        }

                    }
                }

            }

            @SuppressLint("MissingPermission")
            override fun onConnectionStatusChanged(device: BluetoothDevice?, connected: Boolean) {
                Log.d(
                    "TAG",
                    "Connection status changed: ${device!!.name} is ${if (connected) "Connected" else "Disconnected"}"
                )

                if (PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "weighing_scale") {

                    runOnUiThread {
                        binding.llWeighingScale.visibility = View.VISIBLE
                        Handler().postDelayed(Runnable {
                            runOnUiThread {
                                binding.ivWeightIndicator.setImageResource(R.drawable.red_circle)
//                                binding.tvWeighingScaleDesc.text = "Weighing Scale : Connecting..."
                            }
                        }, 200)

                        if (connected) binding.ivWeightIndicator.setImageResource(R.drawable.green_circle)
                        else binding.ivWeightIndicator.setImageResource(R.drawable.red_circle)
//                        binding.tvWeighingScaleDesc.text =
//                            "Weighing Scale : ${if (connected) "Connected" else "Disconnected"}"
                        Handler().postDelayed(Runnable {
                            runOnUiThread {
                                if (connected) {
                                    binding.llWeighingScale.visibility = View.VISIBLE
                                    PreferenceUtils.removeKey(PREF_WEIGHING_CONNECT_CLICKED)
                                    binding.tvZeroTare.visibility = View.VISIBLE
                                    binding.ivWeightIndicator.setImageResource(R.drawable.green_circle)
//                                    binding.tvWeighingConnect.visibility =View.INVISIBLE
//                                    binding.tvWeighingScaleDesc.text = "Weighing Scale : ${if (connected) "Connected" else "Disconnected"}"
//                                    binding.tvWeighingClose.visibility =View.VISIBLE
                                    setEnableDisable(binding.etLiter, false)
                                    setEditTextColor(binding.etLiter, R.color.statusBarColor)
                                } else {
                                    binding.llWeighingScale.visibility = View.VISIBLE
                                    binding.ivWeightIndicator.setImageResource(R.drawable.red_circle)
//                                    binding.tvWeighingConnect.visibility =View.VISIBLE
//                                    binding.tvWeighingClose.visibility =View.VISIBLE
//                                    binding.tvZeroTare.visibility = View.GONE
                                    setEnableDisable(binding.etLiter, true)
                                    setEditTextColor(binding.etLiter, R.color.black)
                                }
                            }
                        }, 200)
                    }

                } else {
                    if (PreferenceUtils.getBoolean(PREF_WEIGHING_AUTO_INPUT)) {
                        runOnUiThread {
                            binding.llWeighingScale.visibility = View.VISIBLE
                            if (connected) binding.ivWeightIndicator.setImageResource(R.drawable.green_circle)
                            else binding.ivWeightIndicator.setImageResource(R.drawable.red_circle)
//                            binding.tvWeighingScaleDesc.text =
//                                "Weighing Scale : ${if (connected) "Connected" else "Disconnected"}"
                            if (connected) {
                                binding.llWeighingScale.visibility = View.VISIBLE
                                PreferenceUtils.removeKey(PREF_WEIGHING_CONNECT_CLICKED)
                                binding.tvZeroTare.visibility = View.VISIBLE
                                binding.ivWeightIndicator.setImageResource(R.drawable.green_circle)
//                                binding.tvWeighingConnect.visibility =View.INVISIBLE
//                                binding.tvWeighingScaleDesc.text = "Weighing Scale : ${if (connected) "Connected" else "Disconnected"}"
//                                binding.tvWeighingClose.visibility =View.VISIBLE
                                setEnableDisable(binding.etLiter, false)
                                setEditTextColor(binding.etLiter, R.color.statusBarColor)
                            } else {
                                binding.llWeighingScale.visibility = View.VISIBLE
//                                binding.tvWeighingConnect.visibility =View.VISIBLE
//                                binding.tvWeighingClose.visibility =View.VISIBLE
                                binding.ivWeightIndicator.setImageResource(R.drawable.red_circle)
                                binding.tvZeroTare.visibility = View.GONE
                                setEnableDisable(binding.etLiter, true)
                                setEditTextColor(binding.etLiter, R.color.black)
                            }
                        }
                    } else {
                        runOnUiThread {
                            binding.llWeighingScale.visibility = View.GONE
                        }
                    }
                }

                if (PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "milk_analyzer") {

                    runOnUiThread {
//                        binding.llAnalyzerScale.visibility = View.VISIBLE
                        binding.llMilkAnalyzer.visibility = View.VISIBLE
                        Handler().postDelayed(Runnable {
                            runOnUiThread {
//                                binding.tvAnalyzerDesc.text = "Milk Analyzer : Connecting..."
                                binding.ivAnalyzerIndicator.setImageResource(R.drawable.red_circle)

                            }
                        }, 200)

                        if (connected) binding.ivAnalyzerIndicator.setImageResource(R.drawable.green_circle)
                        else binding.ivAnalyzerIndicator.setImageResource(R.drawable.red_circle)
//                        binding.tvAnalyzerDesc.text =
//                            "Milk Analyzer  : ${if (connected) "Connected" else "Disconnected"}"
                        Handler().postDelayed(Runnable {
                            runOnUiThread {
                                if (connected) {
                                    binding.llMilkAnalyzer.visibility = View.VISIBLE
                                    PreferenceUtils.removeKey(PREF_ANALYZER_CONNECT_CLICKED)
                                    binding.tvZeroTare.visibility = View.VISIBLE
//                                    binding.tvAnalyzerConnect.visibility = View.INVISIBLE
//                                    binding.tvAnalyzerDesc.text = "Milk Analyzer : ${if (connected) "Connected" else "Disconnected"}"
//                                    binding.tvAnalyzerClose.visibility = View.VISIBLE
                                    binding.ivAnalyzerIndicator.setImageResource(R.drawable.green_circle)
                                    setDisableWithColorInputAnalyzer()

                                } else {
                                    binding.llMilkAnalyzer.visibility = View.VISIBLE
//                                    binding.llAnalyzerScale.visibility = View.VISIBLE
                                    binding.ivWeightIndicator.setImageResource(R.drawable.red_circle)
                                    binding.tvZeroTare.visibility = View.GONE
//                                    binding.tvAnalyzerConnect.visibility = View.VISIBLE
//                                    binding.tvAnalyzerClose.visibility = View.VISIBLE
                                    setEnableWithColorInputAnalyzer()
                                }
                            }
                        }, 200)
                    }

                } else {
                    if (PreferenceUtils.getBoolean(PREF_ANALYZER_AUTO_INPUT)) {
                        runOnUiThread {

//                            binding.tvAnalyzerDesc.text =
//                                "Milk Analyzer  : ${if (connected) "Connected" else "Disconnected"}"
                            if (connected) binding.ivAnalyzerIndicator.setImageResource(R.drawable.green_circle)
                            else binding.ivAnalyzerIndicator.setImageResource(R.drawable.red_circle)

                            if (connected) {
//                                binding.llAnalyzerScale.visibility = View.VISIBLE
                                binding.llMilkAnalyzer.visibility = View.VISIBLE
                                PreferenceUtils.removeKey(PREF_ANALYZER_CONNECT_CLICKED)
                                binding.tvZeroTare.visibility = View.VISIBLE
//                                binding.tvAnalyzerConnect.visibility = View.INVISIBLE
//                                binding.tvAnalyzerDesc.text = "Milk Analyzer : ${if (connected) "Connected" else "Disconnected"}"
//                                binding.tvAnalyzerClose.visibility = View.VISIBLE
                                binding.ivAnalyzerIndicator.setImageResource(R.drawable.green_circle)
                                setDisableWithColorInputAnalyzer()
                            } else {
//                                binding.llAnalyzerScale.visibility = View.VISIBLE
                                binding.llMilkAnalyzer.visibility = View.VISIBLE
                                binding.tvZeroTare.visibility = View.INVISIBLE
//                                binding.tvAnalyzerConnect.visibility = View.VISIBLE
//                                binding.tvAnalyzerClose.visibility = View.VISIBLE
                                binding.ivAnalyzerIndicator.setImageResource(R.drawable.red_circle)
                                setEnableWithColorInputAnalyzer()
                            }
                        }
                    } else {
//                        binding.llAnalyzerScale.visibility = View.GONE
                        runOnUiThread {
                            binding.llMilkAnalyzer.visibility = View.GONE
                        }
                    }
                }

            }
        })

        bluetoothHelper.registerReceiver()

        bluetoothHelper.connectToDevices(true)

//        bluetoothHelper.stopReadingDataForAllDevices()

        bluetoothHelper.requestBluetoothPermissions(this)

    }

    fun processReceivedData(data: String): Pair<String, String> {
        if (data.isEmpty()) return Pair("0.0", "0.0") // If empty, return default values

        // Remove parentheses
        var cleanedData = data.replace("[()]".toRegex(), "")

        // Remove leading zeroes from each 2-digit chunk
        val pairs = cleanedData.chunked(2).map { it.trimStart('0') }

        // Remove empty values after trimming
        val filteredValues = pairs.filter { it.isNotEmpty() }

        // Ensure we have at least 4 valid numbers
        if (filteredValues.size < 4) {
            return Pair("0.0", "0.0")
        }

        // Extract first two valid values as Fat (with decimal point)
        val fat = "${filteredValues[0]}.${filteredValues[1]}"

        // Extract next two valid values as SNF (with decimal point)
        val snf = "${filteredValues[2]}.${filteredValues[3]}"

        // Return the FAT & SNF as Pair
        return Pair(fat, snf)
    }

    @SuppressLint("MissingPermission")
    override fun onResume() {
        super.onResume()
//        bluetoothHelper.autoConnectStoredDevice()

        bluetoothHelper.registerReceiver()

// Connect to multiple devices
        bluetoothHelper.connectToDevices(true)
//        bluetoothHelper.registerReceiver()
//        val lastDeviceAddress = PreferenceUtils.getString("last_connected_device")
//        bluetoothHelper.connectToDevice(true)
//        if(!bluetoothHelper.isConnected && lastDeviceAddress != null){
//            reconnectToLastDevice(lastDeviceAddress)
//        }

        Log.d(
            "TAG", "onResume pref AutoInput : ${
                PreferenceUtils.getBoolean(
                    PREF_WEIGHING_AUTO_INPUT
                )
            }"
        )
        Log.d(
            "TAG", "onResume pref weighing scale save : ${
                PreferenceUtils.getBoolean(
                    PREF_WEIGHING_SCALE_SAVE
                )
            }"
        )

        if (PreferenceUtils.getBoolean(PREF_THERMAL_PRINTER_AUTO_ON)) {
            binding.btnUpdate.text = getString(R.string.save_print)
            BluetoothHelper.connectToPrinter(this, PreferenceUtils.getString(
                PREF_THERMAL_PRINTER_DEVICE_NAME
            ), false, object : BluetoothHelper.BluetoothListener {

                override fun onDeviceSelected(device: BluetoothDevice) {

                }

                override fun onConnectionStatusChanged(
                    device: BluetoothDevice?,
                    connected: Boolean
                ) {

                }

                override fun onDataReceivedAnalyzer(device: BluetoothDevice, data: String) {

                }

                override fun onDataReceived(device: BluetoothDevice, data: String) {

                }
            })

//            val deviceName = PreferenceUtils.getString(PREF_THERMAL_PRINTER_DEVICE_NAME)
//            val pairedDevices: Set<BluetoothDevice>? = bluetoothHelper.bluetoothAdapter?.bondedDevices
//            val printerDevice: BluetoothDevice? = pairedDevices?.find { it.name == deviceName }
//
//            if (printerDevice != null) {
//                bluetoothHelper.connectToPrinter(printerDevice, isShowDialog = true)
//            } else {
//                ToastUtils.errorToast(this, "Printer not found. Pair it first!")
//            }

        } else {
            if (type != "update_collection_adjustment") {
                binding.btnUpdate.text = getString(R.string.save)
            }
        }

        if (PreferenceUtils.getBoolean(PREF_WEIGHING_AUTO_INPUT)) {
            binding.llWeighingScale.visibility = View.VISIBLE
            PreferenceUtils.saveStringSet(
                "deviceAddresses", setOf(
                    PreferenceUtils.getString(PREF_WEIGHING_SCALE_DEVICE_ID),
                )
            )
            setEnableDisable(binding.etLiter, false)
            setEditTextColor(binding.etLiter, R.color.statusBarColor)
            binding.etSearch.imeOptions = EditorInfo.IME_ACTION_NEXT
        } else {
            PreferenceUtils.removeKey("deviceAddresses")
            setEnableDisable(binding.etLiter, true)
            setEditTextColor(binding.etLiter, R.color.black)
            binding.etSearch.imeOptions = EditorInfo.IME_ACTION_NEXT
        }

        if (PreferenceUtils.getBoolean(PREF_ANALYZER_AUTO_INPUT)) {
//            binding.llAnalyzerScale.visibility = View.VISIBLE
            binding.llMilkAnalyzer.visibility = View.VISIBLE
            PreferenceUtils.saveStringSet(
                "deviceAddresses", setOf(
                    PreferenceUtils.getString(PREF_ANALYZER_SCALE_DEVICE_ID),
                )
            )

            setDisableWithColorInputAnalyzer()


        } else {
            PreferenceUtils.removeKey("deviceAddresses")
            setEnableWithColorInputAnalyzer()
        }

        if (PreferenceUtils.getBoolean(PREF_WEIGHING_AUTO_INPUT) &&
            PreferenceUtils.getBoolean(PREF_ANALYZER_AUTO_INPUT)
        ) {
            binding.etSearch.imeOptions = EditorInfo.IME_ACTION_DONE
        }


        /// handle bloothooth autoconnection
        try {
            bluetoothHelper.autoConnectStoredDevices()

        } catch (e: Exception) {
            Log.d("bluethooth auto Connectin Error: ", e.message.toString())
        }

        if (bluetoothHelper.isBluetoothAvailable()) {
            if (PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "weighing_scale") {

                if (PreferenceUtils.getBoolean(PREF_WEIGHING_SCALE_SAVE) && PreferenceUtils.getBoolean(
                        PREF_WEIGHING_AUTO_INPUT
                    )
                ) {
                    binding.llWeighingScale.visibility = View.VISIBLE
//                    binding.etLiter.isEnabled = true
//                    binding.etLiter.isFocusable = true
//                    binding.etLiter.isFocusableInTouchMode = true
                    val storedDeviceAddress =
                        PreferenceUtils.getString(PREF_WEIGHING_SCALE_DEVICE_ID)
                    if (!storedDeviceAddress.isNullOrEmpty() &&
                        !bluetoothHelper.isConnected()
                    ) {
//                    binding.tvWeighingConnect.isEnabled = false

                        bluetoothHelper.connectToStoreDevice(storedDeviceAddress)
                    }
                } else {
                    if (PreferenceUtils.getBoolean(PREF_WEIGHING_SCALE_SAVE) == false &&
                        PreferenceUtils.getBoolean(PREF_WEIGHING_AUTO_INPUT)
                    ) {
                        binding.llWeighingScale.visibility = View.VISIBLE
                    } else {
                        binding.llWeighingScale.visibility = View.GONE
                        PreferenceUtils.removeKey(PREF_WEIGHING_CONNECT_CLICKED)
                    }
                }

            } else {
                val storedDeviceAddress = PreferenceUtils.getString(PREF_WEIGHING_SCALE_DEVICE_ID)
                if (!storedDeviceAddress.isNullOrEmpty() &&
                    !bluetoothHelper.isConnected()
                ) {
                    bluetoothHelper.connectToStoreDevice(storedDeviceAddress)
                }
            }
        } else {
            setEnableDisable(binding.etLiter, true)
            setEnableWithColorInputAnalyzer()
        }

        if (PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "milk_analyzer") {

            if (PreferenceUtils.getBoolean(PREF_ANALYZER_SCALE_SAVE) &&
                PreferenceUtils.getBoolean(PREF_ANALYZER_AUTO_INPUT)
            ) {
//                binding.llAnalyzerScale.visibility = View.VISIBLE
                binding.llMilkAnalyzer.visibility = View.VISIBLE
                val storedDeviceAddress = PreferenceUtils.getString(PREF_ANALYZER_SCALE_DEVICE_ID)
                if (!storedDeviceAddress.isNullOrEmpty() && !bluetoothHelper.isConnected()) {
//                    binding.tvAnalyzerConnect.isEnabled = false
                    bluetoothHelper.connectToStoreDevice(storedDeviceAddress)
                }
            } else {
                if (PreferenceUtils.getBoolean(PREF_ANALYZER_SCALE_SAVE) == false &&
                    PreferenceUtils.getBoolean(PREF_ANALYZER_AUTO_INPUT)
                ) {
//                    binding.llAnalyzerScale.visibility = View.VISIBLE
                    binding.llMilkAnalyzer.visibility = View.VISIBLE
                } else {
//                    binding.llAnalyzerScale.visibility = View.GONE
                    binding.llMilkAnalyzer.visibility = View.GONE
                    PreferenceUtils.removeKey(PREF_ANALYZER_CONNECT_CLICKED)
                }
            }

        } else {
            try {
                val storedDeviceAddress = PreferenceUtils.getString(PREF_ANALYZER_SCALE_DEVICE_ID)
                if (!storedDeviceAddress.isNullOrEmpty() && !bluetoothHelper.isConnected()) {
                    bluetoothHelper.connectToStoreDevice(storedDeviceAddress)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

    }

    fun setDisableWithColorInputAnalyzer() {
        setEnableDisable(binding.etFat, false)
        setEnableDisable(binding.etSNF, false)
        setEditTextColor(binding.etFat, R.color.statusBarColor)
        setEditTextColor(binding.etSNF, R.color.statusBarColor)
        setEditTextColor(binding.etRate, R.color.statusBarColor)

    }

    fun setEnableWithColorInputAnalyzer() {
        setEnableDisable(binding.etFat, true)
        setEnableDisable(binding.etSNF, true)
        setEditTextColor(binding.etFat, R.color.black)
        setEditTextColor(binding.etSNF, R.color.black)
        setEditTextColor(binding.etRate, R.color.black)
    }

    @SuppressLint("MissingPermission")
//    private fun reconnectToLastDevice(deviceAddress : String){
////        val bluetoothAdapter = (getSystemService(Context.BLUETOOTH_SERVICE) as android.bluetooth.BluetoothManager).adapter
//        val lastDeviceAddress = PreferenceUtils.getString("last_connected_device")
//        if (lastDeviceAddress.isNullOrEmpty() || !BluetoothAdapter.checkBluetoothAddress(lastDeviceAddress)) {
//            Log.e("BluetoothHelper", "Invalid Bluetooth address: $lastDeviceAddress")
//            return
//        }
//
//        val bluetoothAdapter = (getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter
//        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
//            Log.e("BluetoothHelper", "Bluetooth is disabled or not available")
//            return
//        }
//
//        val bondedDevices = bluetoothAdapter.bondedDevices
//        val device = bondedDevices.find { it.address == deviceAddress } ?: bluetoothAdapter.getRemoteDevice(deviceAddress)
//        if(device != null){
//            bluetoothHelper.selectedDevice = device
//            bluetoothHelper.connectToDevice(false)
//            Log.d("BluetoothHelper", "Reconnecting to device: ${device.name} - ${device.address}")
//        }else{
//            Log.e("BluetoothHelper", "Device not found!")
//        }
//
//    }

    override fun onDestroy() {
        super.onDestroy()
        bluetoothHelper.unregisterReceiver()
        bluetoothHelper.stopReadingDataForAllDevices()

//        bluetoothHelper.stopReadingData()
    }

    private fun observeFarmerCollectionById() {

        collectionViewModel.getFarmerCollectionByIdResult.observe(this) { response ->
            if (response.issuccessful) {

                if (response.data.isNotEmpty()) {

                    if (response.data[0].Shift == "M") {
                        setEffectiveShiftSelected(binding.llMorningFilter, binding.tvMorning, true)
                        setEffectiveShiftSelected(binding.llEveningFilter, binding.tvEvening, false)
                    } else {
                        setEffectiveShiftSelected(binding.llMorningFilter, binding.tvMorning, false)
                        setEffectiveShiftSelected(binding.llEveningFilter, binding.tvEvening, true)
                    }

                    if (response.data[0].CattelType == "C") {
                        setMilkTypeSelected(binding.llCow, binding.tvCow, true)
                        setMilkTypeSelected(binding.llBuffaloFilter, binding.tvBuffalo, false)
                    } else {
                        setMilkTypeSelected(binding.llCow, binding.tvCow, false)
                        setMilkTypeSelected(binding.llBuffaloFilter, binding.tvBuffalo, true)
                    }
                    binding.etLiter.setText(response.data[0].Weight.toString())
                    binding.etFat.setText(formatToTwoOneDigit(response.data[0].Fat.toString()))
                    binding.etSNF.setText(formatToTwoOneDigit(response.data[0].SNF.toString()))
                    binding.tvDate.text = CommonUtils.getFormattedDate(
                        response.data[0].DumpDate,
                        "yyyy-MM-dd",
                        "dd-MM-yyyy"
                    )
                    binding.etRate.setText(response.data[0].Rate.toString())
                    farmerId = response.data[0].FarmerId.toString()
                    farmerName = response.data[0].FarmerName
                    binding.etSearch.setText(response.data[0].FarmerCode)
                    binding.tvFarmerSearch.text =
                        "${response.data[0].FarmerName} \n${response.data[0].MobileNumber}"

                    totalAmount = response.data[0].TotalAmount
                    totalWeight = response.data[0].weightLiter

                }
            } else {
                ToastUtils.errorToast(this, response.message)
            }
        }
    }

    private fun getFarmerCollectionById() {
        var map = HashMap<String, String>()
        map["FarmerCollectionId"] = collectionId
        collectionViewModel.getFarmerCollectionById(this, map)
    }

    private fun createReceiptBitmap(printData: ReceiptPrintFormatter.PrintData): Bitmap {
        // Adjustable parameters
        val lineHeight = 60           // Increased for larger text
        val padding = 40              // Padding from edges
        val headerTextSize = 40f      // Header font size
        val itemTextSize = 50f        // Larger font size for items and footer
        val bitmapWidth = 1200        // Increased width for larger text

        // Calculate total lines for height
        val headerLines = 3           // Center name, date, shift + cattle type
        val bodyLines = 7             // Name, FAT, SNF, CLR, Rate, Liter, Amount
        val footerLines = 2           // Separator + Thank You
        val totalLines = headerLines + bodyLines + footerLines
        val contentHeight = totalLines * lineHeight
        val bitmapHeight = contentHeight + (padding * 2)

        // Create bitmap and canvas
        val bitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        // Paint for header
        val headerPaint = Paint().apply {
            color = Color.BLACK
            textSize = headerTextSize
            typeface = Typeface.MONOSPACE
        }

        // Paint for items and footer (larger text)
        val itemPaint = Paint().apply {
            color = Color.BLACK
            textSize = itemTextSize
            typeface = Typeface.MONOSPACE
        }

        // Calculate starting yOffset to center content vertically
        val verticalPadding = (bitmapHeight - contentHeight) / 2
        var yOffset = verticalPadding.toFloat()

        // Helper function to center text horizontally
        fun drawCenteredText(text: String, y: Float, paint: Paint) {
            val textWidth = paint.measureText(text)
            val x = (bitmapWidth - textWidth) / 2
            canvas.drawText(text, x, y, paint)
        }

        // Header
        drawCenteredText(printData.farmerName ?: PreferenceUtils.getString(PREF_COMPANY_NAME), yOffset, headerPaint)
        yOffset += lineHeight
//        drawCenteredText(printData.dateTime, yOffset, headerPaint)
        yOffset += lineHeight
        drawCenteredText("${printData.shift}  ${printData.cattleType}", yOffset, headerPaint)
        yOffset += lineHeight

        // Separator
        drawCenteredText("-".repeat(35), yOffset, itemPaint)
        yOffset += lineHeight

        // Body
        drawCenteredText("Name: ${printData.farmerName}", yOffset, itemPaint)
        yOffset += lineHeight
        drawCenteredText("FAT: ${String.format("%.1f", printData.fat.toDouble())}", yOffset, itemPaint)
        yOffset += lineHeight
        drawCenteredText("SNF: ${String.format("%.1f", printData.snf.toDouble())}", yOffset, itemPaint)
        yOffset += lineHeight
        drawCenteredText("CLR: ${String.format("%.1f", printData.clr.toDouble())}", yOffset, itemPaint)
        yOffset += lineHeight
        drawCenteredText("Rate: ${String.format("%.2f", printData.rate.toDouble())}", yOffset, itemPaint)
        yOffset += lineHeight
        drawCenteredText("Total Liter: ${String.format("%.2f", printData.liter.toDouble())} L", yOffset, itemPaint)
        yOffset += lineHeight
        drawCenteredText("Total Amount: ${String.format("%.2f", printData.amount.toDouble())} ₹", yOffset, itemPaint)
        yOffset += lineHeight

        // Footer
        drawCenteredText("-".repeat(35), yOffset, itemPaint)
        yOffset += lineHeight
        drawCenteredText("THANK YOU!", yOffset, itemPaint)

        return bitmap
    }


    private fun saveImage(bitmap: Bitmap): String {
        val filename = "Receipt_${System.currentTimeMillis()}.png"
        val directory = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Receipts")

        if (!directory.exists()) {
            directory.mkdirs()
        }

        val file = File(directory, filename)
        return try {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            file.absolutePath
        } catch (e: IOException) {
            e.printStackTrace()
            ""
        }
    }

    @SuppressLint("MissingPermission")
    private fun observeInsertManualFarmerCollection() {
        collectionViewModel.insertManualFarmerCollectionList.observe(this) { response ->
            if (response.issuccessful) {

                if (binding.btnUpdate.text == getString(R.string.save_print)) {

                    lifecycleScope.launch(Dispatchers.IO) {

                        val printData = getPrintData(response.data.summary.weightLiter,response.data.summary.TotalAmount)
//                        val bitmap = createReceiptBitmap(printData)
//                        val imagePath = saveImage(bitmap)
//                        val reportData = ReceiptPrintFormatter.generatePrintFormat1Data(printData)
//                        BluetoothHelper.sendTextToPrinter(reportData)

                        withContext(Dispatchers.Main){
                            BluetoothHelper.connectToPrinter(
                                this@UpdateCollectionActivity,
                                PreferenceUtils.getString(PREF_THERMAL_PRINTER_DEVICE_NAME),
                                isShowDialog = false,
                                object : BluetoothHelper.BluetoothListener {
                                    override fun onDeviceSelected(device: BluetoothDevice) {}

                                    override fun onConnectionStatusChanged(device: BluetoothDevice?, connected: Boolean) {
                                        if (connected) {



                                        } else {
                                            ToastUtils.errorToast(this@UpdateCollectionActivity, "Printer not connected")
                                        }
                                    }

                                    override fun onDataReceivedAnalyzer(device: BluetoothDevice, data: String) {}

                                    override fun onDataReceived(device: BluetoothDevice, data: String) {}
                                }
                            )

                            val format = DairyApp.appDatabase.collectionSettingDao().getPrintFormat(
                                PreferenceUtils.getString(PREF_SD_ID)
                            )

                            try{
                                if(format == null){
                                    val reportData = ReceiptPrintFormatter.generatePrintFormat1Data(printData)
                                    BluetoothHelper.sendTextToPrinter(reportData)
                                }else{
                                    when (format) {
                                        getString(R.string.format_1) -> {
                                            val printFormat1Data = ReceiptPrintFormatter.generatePrintFormat1Data(printData = printData)
                                            BluetoothHelper.sendTextToPrinter(printFormat1Data)
                                        }
                                        getString(R.string.format_2) -> {
                                            val printFormatData2 = ReceiptPrintFormatter.generatePrintFormat2Data(printData = printData)
                                            BluetoothHelper.sendTextToPrinter(printFormatData2)
                                        }
                                        getString(R.string.format_3) -> {
                                            val printFormatData3 = ReceiptPrintFormatter.generatePrintFormat3Data(printData = getPrintData(
                                                response.data.summary.weightLiter,
                                                response.data.summary.TotalAmount
                                            )
                                            )
                                            BluetoothHelper.sendTextToPrinter(printFormatData3)
                                        }
                                    }
                                }
                            }catch (ex : Exception){
                                ex.printStackTrace()
                                val reportData = ReceiptPrintFormatter.generatePrintFormat1Data(printData)
                                BluetoothHelper.sendTextToPrinter(reportData)
                            }


                            binding.etLiter.setText("")
                            binding.etFat.setText("")
                            binding.etSearch.setText("")
                            binding.etRate.setText("")
                            binding.tvFarmerSearch.setText("")
                            binding.etSNF.setText("")
                            binding.etCLR.setText("")

                            for (device in bluetoothHelper.selectedDevices) {
                                Log.d("TAG", "Tair Device 837 : ${device.name}")
                                bluetoothHelper.sendData(device, "Z")
                            }
                        }
                    }

//                    BluetoothHelper.connectToPrinter(this@UpdateCollectionActivity,
//                        PreferenceUtils.getString(PREF_THERMAL_PRINTER_DEVICE_NAME),
//                        isShowDialog = false,
//                        object : BluetoothHelper.BluetoothListener {
//
//                            override fun onDeviceSelected(device: BluetoothDevice) {
//
//                            }
//
//                            override fun onConnectionStatusChanged(
//                                device: BluetoothDevice?,
//                                connected: Boolean
//                            ) {
//
//                            }
//
//                            override fun onDataReceivedAnalyzer(
//                                device: BluetoothDevice,
//                                data: String
//                            ) {
//
//                            }
//
//                            override fun onDataReceived(device: BluetoothDevice, data: String) {
//
//                            }
//                        })



//                    ToastUtils.successToast(this, response.message)
                } else {
                    ToastUtils.successToast(this, response.message)

                    if (type == "update_collection_adjustment") {
                        finish()
                    } else {

                        BluetoothHelper.connectToPrinter(this@UpdateCollectionActivity,
                            PreferenceUtils.getString(PREF_WEIGHING_SCALE_DEVICE_ID),
                            isShowDialog = false,
                            object : BluetoothHelper.BluetoothListener {

                                override fun onDeviceSelected(device: BluetoothDevice) {

                                }

                                override fun onConnectionStatusChanged(
                                    device: BluetoothDevice?,
                                    connected: Boolean
                                ) {

                                }

                                override fun onDataReceivedAnalyzer(
                                    device: BluetoothDevice,
                                    data: String
                                ) {

                                }

                                override fun onDataReceived(device: BluetoothDevice, data: String) {

                                }
                            })

                        binding.etLiter.setText("")
                        binding.etFat.setText("")
                        binding.etSearch.setText("")
                        binding.etRate.setText("")
                        binding.tvFarmerSearch.text = ""
                        binding.etSNF.setText("")
                        binding.etCLR.setText("")

                        for (device in bluetoothHelper.selectedDevices) {
                            Log.d("TAG", "Tair Device 856 : ${device.name}")
                            bluetoothHelper.sendData(device, "Z")
                        }


                    }

                    binding.etSearch.requestFocus()

                }
                // finish()
            } else {
                ToastUtils.errorToast(this, response.message)
            }
        }
    }

    private fun observeUpdateFarmerCollection() {
        collectionViewModel.updateFarmerCollectionListResult.observe(this) { response ->
            if (response.issuccessful) {

                if (binding.btnUpdate.text == getString(R.string.save_print)) {

                    BluetoothHelper.connectToPrinter(this@UpdateCollectionActivity,
                        PreferenceUtils.getString(PREF_THERMAL_PRINTER_DEVICE_NAME),
                        isShowDialog = false,
                        object : BluetoothHelper.BluetoothListener {

                            override fun onDeviceSelected(device: BluetoothDevice) {

                            }

                            override fun onConnectionStatusChanged(
                                device: BluetoothDevice?,
                                connected: Boolean
                            ) {

                            }

                            override fun onDataReceivedAnalyzer(
                                device: BluetoothDevice,
                                data: String
                            ) {

                            }

                            override fun onDataReceived(device: BluetoothDevice, data: String) {

                            }
                        })

//                    val deviceName = PreferenceUtils.getString(PREF_THERMAL_PRINTER_DEVICE_NAME)
//                    val pairedDevices: Set<BluetoothDevice>? = bluetoothHelper.bluetoothAdapter?.bondedDevices
//                    val printerDevice: BluetoothDevice? = pairedDevices?.find { it.name == deviceName }
//
//                    if (printerDevice != null) {
//                        bluetoothHelper.connectToPrinter(printerDevice, isShowDialog = true)
//                    } else {
//                        ToastUtils.errorToast(this, "Printer not found. Pair it first!")
//                    }



//                    val printFormat1Data = ReceiptPrintFormatter.generatePrintFormat1Data(printData = getPrintData())

//                    val printFormat1Data = generatePrintFormat2Data()
//                    val printFormat1Data = generatePrintFormat3Data()

//                    BluetoothHelper.sendTextToPrinter(printFormat1Data)
//                    bluetoothHelper.sendTextToPrinter(printFormat1Data)

                    val format = DairyApp.appDatabase.collectionSettingDao().getPrintFormat(
                        PreferenceUtils.getString(PREF_SD_ID)
                    )

                    when (format) {
                        getString(R.string.format_1) -> {
                            val printFormat1Data = ReceiptPrintFormatter.generatePrintFormat1Data(printData = getPrintData(
                                totalAmount,
                                totalWeight
                            )
                            )
                            BluetoothHelper.sendTextToPrinter(printFormat1Data)
                        }
                        getString(R.string.format_2) -> {
                            val printFormatData2 = ReceiptPrintFormatter.generatePrintFormat2Data(printData = getPrintData(
                                totalAmount,
                                totalWeight
                            )
                            )
                            BluetoothHelper.sendTextToPrinter(printFormatData2)
                        }
                        getString(R.string.format_3) -> {
                            val printFormatData3 = ReceiptPrintFormatter.generatePrintFormat3Data(printData = getPrintData(
                                totalAmount,
                                totalWeight
                                )
                            )
                            BluetoothHelper.sendTextToPrinter(printFormatData3)
                        }
                    }

                    for (device in bluetoothHelper.selectedDevices) {

                        bluetoothHelper.sendData(device, "Z")
                    }
//                    ToastUtils.successToast(this, response.message)
                    ToastUtils.successToast(this, response.message)
                    finish()
                } else {
                    ToastUtils.successToast(this, response.message)
                    finish()
                }


            } else {
                ToastUtils.errorToast(this, response.message)
            }
        }
    }

    fun getPrintData(weightLiter: Double, totalAmount: Double): ReceiptPrintFormatter.PrintData{

        val shift = if (PreferenceUtils.getString(PREF_SHIFT_TYPE) == "M") "MORNING"
        else if (PreferenceUtils.getString(PREF_SHIFT_TYPE) == "B") "EVENING" else ""
        val cattleType = if (PreferenceUtils.getString(PREF_CATEL_TYPE) == "C") "COW"
        else if (PreferenceUtils.getString(PREF_CATEL_TYPE) == "B") "BUFFALO" else ""

        val liters = CommonUtils.mathRound(binding.etLiter.text.toString()).toDouble()
//        val liters = binding.etLiter.text.toString().toDouble() ?: "0.0".toDouble()
        val rates = try{CommonUtils.mathRound(binding.etRate.text.toString()).toDouble()}catch (e : Exception){ 0.0 }
//        val rates = binding.etRate.text.toString().toDouble()
        val totalAmt = liters * rates

        val name = farmerName
        val fat = binding.etFat.text.toString()
        val snf = binding.etSNF.text.toString()
        val clr = "0.0"
        val amount = totalAmt.toString()

        val printData = ReceiptPrintFormatter.PrintData(
            farmerName = name,
            fat = fat,
            snf = snf,
            clr = clr,
            rate = rates.toString(),
            liter = liters.toString(),
            amount = amount,
            shift = shift,
            cattleType = cattleType,
            totalAmount = totalAmount.toString(),
            totalLiter = weightLiter.toString(),
            dateTime = CommonUtils.getCurrentDateTime("dd MMMM yyyy hh:mm:ss a")
        )

        return printData
    }

    private fun observeAllFarmerListApi(){
        farmerViewModel.getAllFarmerListResult.observe(this) { response ->
            if (response.issuccessful) {

                if(response.data.farmersList.isNotEmpty()){
                    farmerAllList.clear()
                    farmerAllList.addAll(response.data.farmersList)

                    val sortedList = response.data.farmersList.sortedBy { farmer ->
                        farmer.FarmerCode.toIntOrNull() ?: 0
                    }

                    if(farmerList.isNotEmpty()){

                        CoroutineScope(Dispatchers.IO).launch {

                            DairyApp.appDatabase.farmerMasterDao().deleteAllFarmer()

                            farmerAllList.map { e ->
                                DairyApp.appDatabase.farmerMasterDao().insertFarmer(
                                    FarmerMasterEntity(
                                        farmerId = e.FarmerId.toString(),
                                        farmerName = "${e.FirstName} ${e.LastName}",
                                        farmerCode = e.FarmerCode,
                                        milkType = e.MilkType,
                                        mobileNo = e.MobileNumber
                                    )
                                )
                            }

                        }
                    }

                }else {
                }
            } else {
                ToastUtils.errorToast(this, response.message)
            }
        }
    }

    private fun getAllFarmerList(){
        var map = HashMap<String,String>()
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID)
        farmerViewModel.getAllFarmerList(this,map)
    }

    private fun observeDeleteFarmerCollection() {
        collectionViewModel.deleteFarmerCollectionListResult.observe(this) { response ->
            if (response.issuccessful) {
                ToastUtils.successToast(this, response.message)
                finish()
            } else {
                ToastUtils.errorToast(this, response.message)
            }
        }
    }

    private fun observeFarmerListCollection() {
        collectionViewModel.getFarmerListCollectionList.observe(this) { response ->
            if (response.issuccessful) {
                if (response.data.isNotEmpty()) {
                    lifecycleScope.launch(Dispatchers.IO) {
                        farmerList.clear()
                        farmerList.addAll(response.data)
                        if (type == "update_collection_adjustment") {
                            if (collectionModel != null) {
                                val farmer =
                                    farmerList.find { it.FarmerId == collectionModel?.farmerId }
                                if (farmer != null) {
                                    withContext(Dispatchers.Main) {
                                        binding.tvFarmerSearch.text =
                                            "${farmer.Farmer} \n${farmer.MobileNumber}"
                                        farmerId = farmer.FarmerId.toString()
                                        farmerName = farmer.Farmer.toString()
                                        binding.etSearch.setText(farmer.FarmerCode)
                                    }
                                }
                            }
                        }
                    }


                }
            }

        }
    }

    private fun observeCollectionDownloadRate() {
        collectionViewModel.collectionDownloadRateResult.observe(this) { response ->

            if (response.issuccessful) {

                collectionDownloadModel = response

                downloadFromLocalDatabase(response)

            } else {
                ToastUtils.errorToast(this, response.message)
                collectionDownloadModel = response
            }


        }
    }

    private fun getFarmerListCollection() {
        var map = HashMap<String, String>()
        map["SDID"] = PreferenceUtils.getString(PREF_SD_ID)
        collectionViewModel.getFarmerListCollection(this, map)
    }

    private fun insertManualFarmerCollection() {
        val liter = binding.etLiter.text.toString().toDouble()
        val rate = binding.etRate.text.toString().toDouble()
        val totalAmt = liter * rate

        val map = HashMap<String, String>()
        map["UserId"] = PreferenceUtils.getString(PREF_USER_ID)
        map["SDID"] = PreferenceUtils.getString(PREF_SD_ID)
        map["companyId"] = PreferenceUtils.getString(PREF_COMPANY_ID)
        map["CollectionDate"] =
            CommonUtils.getFormattedDate(binding.tvDate.text.toString(), "dd-MM-yyyy", "yyyy-MM-dd")
        map["CollectionShift"] = PreferenceUtils.getString(PREF_SHIFT_TYPE)
        map["FarmerId"] = farmerId
        map["CattelType"] = PreferenceUtils.getString(PREF_CATEL_TYPE)
        map["Weight"] = binding.etLiter.text.toString()
        map["Fat"] = binding.etFat.text.toString()
        map["LR"] = "0.0"
        map["SNF"] = binding.etSNF.text.toString()
        map["Rate"] = binding.etRate.text.toString()
        map["TotalAmount"] = totalAmt.toString()
        map["PublicIp"] = ""
        map["DockNo"] = "1"

        if (type == "update") {
            map["FarmerCollectionId"] = collectionId.toString()
            collectionViewModel.updateFarmerCollection(this, map)
        } else if (type == "update_collection_adjustment") {

            if (collectionModel?.farmerCollectionId == 0) {
                collectionViewModel.insertManualFarmerCollection(this, map)
            } else {
                map["FarmerCollectionId"] = collectionModel?.farmerCollectionId.toString()
                collectionViewModel.updateFarmerCollection(this, map)
            }

        } else {
            collectionViewModel.insertManualFarmerCollection(this, map)
        }

    }

    private fun downloadFromLocalDatabase(response: CollectionRateDownloadModel) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database = DairyApp.appDatabase
                //Rate Headers
                val existingRateHeaders = database.rateHeadersDao().getAllRateHeaders()
                if (existingRateHeaders.isEmpty()) {
                    val newEntries = response.data.rateHeaders.map {
                        RateHeadersEntity(
                            rateId = it.RateId.toString(),
                            description = it.Description.toString(),
                            cId = it.CId.toString(),
                            cDate = it.Cdate.toString()
                        )
                    }
                    database.rateHeadersDao().insertRateHeaders(newEntries)
                    Timber.d("Database", "Inserted all API data into RateHeaders table")
                } else {

                    val newEntries = response.data.rateHeaders.filter { apiData ->
                        existingRateHeaders.none { dbItem -> dbItem.rateId == apiData.RateId.toString() }
                    }.map {
                        RateHeadersEntity(
                            rateId = it.RateId.toString(),
                            description = it.Description.toString(),
                            cId = it.CId.toString(),
                            cDate = it.Cdate.toString()
                        )
                    }

                    if (newEntries.isNotEmpty()) {
                        database.rateHeadersDao().insertRateHeaders(newEntries)
                        Timber.d("Database", "Inserted new RateHeaders records")
                    }
                }

                //Buffalo Rate Headers Type
                if (existingRateHeaders.isEmpty()) {
                    val newEntries = response.data.buffaloRateHeaders.map {
                        RateHeadersEntity(
                            rateId = it.RateId.toString(),
                            description = it.Description.toString(),
                            cId = it.CId.toString(),
                            cDate = it.Cdate.toString()
                        )
                    }
                    database.rateHeadersDao().insertRateHeaders(newEntries)
                    Timber.d("Database", "Inserted all API data into BuffaloRateHeaders table")
                } else {

                    val newEntries = response.data.buffaloRateHeaders.filter { apiData ->
                        existingRateHeaders.none { dbItem -> dbItem.rateId == apiData.RateId.toString() }
                    }.map {
                        RateHeadersEntity(
                            rateId = it.RateId.toString(),
                            description = it.Description.toString(),
                            cId = it.CId.toString(),
                            cDate = it.Cdate.toString()
                        )
                    }

                    if (newEntries.isNotEmpty()) {
                        database.rateHeadersDao().insertRateHeaders(newEntries)
                        Timber.d("Database", "Inserted new RateHeaders records")
                    }
                }

                // ========================= Rate Types =========================
                val existingRateTypes = database.rateTypesDao().getAllRateTypes()
                if (existingRateTypes.isEmpty()) {
                    val newEntries = response.data.rateTypes.map {
                        RateTypesEntity(
                            rateId = it.RateId.toString(),
                            rateTypeId = it.RateTypeId.toString(),
                            description = it.Description.toString(),
                            cId = it.CId.toString(),
                            cDate = it.CDate.toString(),
                            mId = it.MId.toString(),
                            mDate = it.MDate.toString(),
                            isDelete = it.IsDelete.toString(),
                            rateStructure = it.RateStructure.toString()
                        )
                    }
                    database.rateTypesDao().insertAllRateTypes(newEntries)
                    Timber.d("Database", "Inserted all API data into RateTypes table")
                } else {
                    val recordsToUpdate = existingRateTypes.filter { dbItem ->
                        response.data.rateTypes.any { apiData ->
                            dbItem.rateId != apiData.RateId.toString()
                        }
                    }
                    recordsToUpdate.forEach { record ->
                        database.rateTypesDao().updateRateType(record.rateId)
                        Timber.d(
                            "Database",
                            "Updated record in RateTypes: RateId = ${record.rateId}"
                        )
                    }

                    val newEntries = response.data.rateTypes.filter { apiData ->
                        existingRateTypes.none { dbItem -> dbItem.rateId == apiData.RateId.toString() }
                    }.map {
                        RateTypesEntity(
                            rateId = it.RateId.toString(),
                            rateTypeId = it.RateTypeId.toString(),
                            description = it.Description.toString(),
                            cId = it.CId.toString(),
                            cDate = it.CDate.toString(),
                            mId = it.MId.toString(),
                            mDate = it.MDate.toString(),
                            isDelete = it.IsDelete.toString(),
                            rateStructure = it.RateStructure.toString()
                        )
                    }

                    if (newEntries.isNotEmpty()) {
                        database.rateTypesDao().insertAllRateTypes(newEntries)
                        Timber.d("Database", "Inserted new RateTypes records")
                    }
                }

                //Buffalo Rate Type
                if (existingRateTypes.isEmpty()) {
                    val newEntries = response.data.buffaloRateTypes.map {
                        RateTypesEntity(
                            rateId = it.RateId.toString(),
                            rateTypeId = it.RateTypeId.toString(),
                            description = it.Description.toString(),
                            cId = it.CId.toString(),
                            cDate = it.CDate.toString(),
                            mId = it.MId.toString(),
                            mDate = it.MDate.toString(),
                            isDelete = it.IsDelete.toString(),
                            rateStructure = it.RateStructure.toString()
                        )
                    }
                    database.rateTypesDao().insertAllRateTypes(newEntries)
                    Timber.d("Database", "Inserted all API data into RateTypes table")
                } else {
                    val recordsToUpdate = existingRateTypes.filter { dbItem ->
                        response.data.buffaloRateTypes.any { apiData ->
                            dbItem.rateId != apiData.RateId.toString()
                        }
                    }
                    recordsToUpdate.forEach { record ->
                        database.rateTypesDao().updateRateType(record.rateId)
                        Timber.d(
                            "Database",
                            "Updated record in RateTypes: RateId = ${record.rateId}"
                        )
                    }

                    val newEntries = response.data.buffaloRateTypes.filter { apiData ->
                        existingRateTypes.none { dbItem -> dbItem.rateId == apiData.RateId.toString() }
                    }.map {
                        RateTypesEntity(
                            rateId = it.RateId.toString(),
                            rateTypeId = it.RateTypeId.toString(),
                            description = it.Description.toString(),
                            cId = it.CId.toString(),
                            cDate = it.CDate.toString(),
                            mId = it.MId.toString(),
                            mDate = it.MDate.toString(),
                            isDelete = it.IsDelete.toString(),
                            rateStructure = it.RateStructure.toString()
                        )
                    }

                    if (newEntries.isNotEmpty()) {
                        database.rateTypesDao().insertAllRateTypes(newEntries)
                        Timber.d("Database", "Inserted new RateTypes records")
                    }
                }

                // ========================= Rate Mappings =========================
                val existingRateMappings = database.rateMappingDao().getAllRateMapping()
                if (existingRateMappings.isEmpty()) {
                    val newEntries = response.data.rateMappings.map {
                        RateMappingEntity(
                            rateId = it.RateId.toString(),
                            rateTypeId = it.RateTypeId.toString(),
                            cId = it.CId.toString(),
                            cDate = it.CDate.toString(),
                            effectiveDate = it.EffectiveDate.toString(),
                            effectiveShift = it.EffectiveShift.toString(),
                            isDelete = "0",
                            mId = it.MId.toString(),
                            mDate = it.MDate.toString(),
                            catelType = it.CattelType.toString(),
                            sdId = it.SDID.toString(),
                            rowId = it.RowId.toString()
                        )
                    }
                    database.rateMappingDao().insertAllRateMapping(newEntries)
                    Timber.d("Database", "Inserted all API data into RateMappings table")
                } else {
                    val recordsToUpdate = existingRateMappings.filter { dbItem ->
                        response.data.rateMappings.any { apiData ->
                            dbItem.effectiveDate == apiData.EffectiveDate &&
                                    dbItem.effectiveShift == apiData.EffectiveShift &&
                                    dbItem.catelType == apiData.CattelType &&
                                    dbItem.sdId == apiData.SDID.toString() &&
                                    dbItem.rateId != apiData.RateId.toString()
                            //isDelete = 0
                        }


                    }

                    recordsToUpdate.forEach { record ->
                        database.rateMappingDao().updateRateMapping(record.rateId, "1")
                        Timber.d(
                            "Database",
                            "Updated RateMapping: rateId ${record.rateId} -> isDelete = 1"
                        )
                    }

                    val newEntries = response.data.rateMappings.filter { apiData ->
                        existingRateMappings.none { dbItem -> dbItem.rateId == apiData.RateId.toString() }
                    }.map {
                        RateMappingEntity(
                            rateId = it.RateId.toString(),
                            rateTypeId = it.RateTypeId.toString(),
                            cId = it.CId.toString(),
                            cDate = it.CDate.toString(),
                            effectiveDate = it.EffectiveDate.toString(),
                            effectiveShift = it.EffectiveShift.toString(),
                            isDelete = "0",
                            mId = it.MId.toString(),
                            mDate = it.MDate.toString(),
                            catelType = it.CattelType.toString(),
                            sdId = it.SDID.toString(),
                            rowId = it.RowId.toString()
                        )
                    }

                    if (newEntries.isNotEmpty()) {
                        database.rateMappingDao().insertAllRateMapping(newEntries)
                        Timber.d("Database", "Inserted new RateMapping records")
                    }
                }

                //Buffalo Rate Mapping
                if (existingRateMappings.isEmpty()) {
                    val newEntries = response.data.buffaloRateMappings.map {
                        RateMappingEntity(
                            rateId = it.RateId.toString(),
                            rateTypeId = it.RateTypeId.toString(),
                            cId = it.CId.toString(),
                            cDate = it.CDate.toString(),
                            effectiveDate = it.EffectiveDate.toString(),
                            effectiveShift = it.EffectiveShift.toString(),
                            isDelete = "0",
                            mId = it.MId.toString(),
                            mDate = it.MDate.toString(),
                            catelType = it.CattelType.toString(),
                            sdId = it.SDID.toString(),
                            rowId = it.RowId.toString()
                        )
                    }
                    database.rateMappingDao().insertAllRateMapping(newEntries)
                    Timber.d("Database", "Inserted all API data into RateMappings table")
                } else {
                    val recordsToUpdate = existingRateMappings.filter { dbItem ->
                        response.data.buffaloRateMappings.any { apiData ->
                            dbItem.effectiveDate == apiData.EffectiveDate &&
                                    dbItem.effectiveShift == apiData.EffectiveShift &&
                                    dbItem.catelType == apiData.CattelType &&
                                    dbItem.sdId == apiData.SDID.toString() &&
                                    dbItem.rateId != apiData.RateId.toString()
                            //isDelete = 0
                        }


                    }

                    recordsToUpdate.forEach { record ->
                        database.rateMappingDao().updateRateMapping(record.rateId, "1")
                        Timber.d(
                            "Database",
                            "Updated RateMapping: rateId ${record.rateId} -> isDelete = 1"
                        )
                    }

                    val newEntries = response.data.buffaloRateMappings.filter { apiData ->
                        existingRateMappings.none { dbItem -> dbItem.rateId == apiData.RateId.toString() }
                    }.map {
                        RateMappingEntity(
                            rateId = it.RateId.toString(),
                            rateTypeId = it.RateTypeId.toString(),
                            cId = it.CId.toString(),
                            cDate = it.CDate.toString(),
                            effectiveDate = it.EffectiveDate.toString(),
                            effectiveShift = it.EffectiveShift.toString(),
                            isDelete = "0",
                            mId = it.MId.toString(),
                            mDate = it.MDate.toString(),
                            catelType = it.CattelType.toString(),
                            sdId = it.SDID.toString(),
                            rowId = it.RowId.toString()
                        )
                    }

                    if (newEntries.isNotEmpty()) {
                        database.rateMappingDao().insertAllRateMapping(newEntries)
                        Timber.d("Database", "Inserted new RateMapping records")
                    }
                }


                // ========================= Rate Details =========================
                val existingRateDetails = database.rateDetailsDao().getAllRateDetails()
                if (existingRateDetails.isEmpty()) {
                    val newEntries = response.data.rateDetails.map {
                        RateDetailsEntity(
                            rowId = it.RowId.toString(),
                            RateId = it.RateId.toString(),
                            fat = it.Fat.toString(),
                            snf = it.SNF.toString(),
                            LR = it.LR.toString(),
                            rate = it.Rate.toString(),
                            type = it.Type.toString(),
                            isDelete = it.IsDelete.toString(),
                            rateTypeId = it.RateTypeId.toString(),
                            cId = it.CId.toString(),
                            cDate = it.CDate.toString(),
                            ipAddress = it.IpAddress.toString(),
                            shift = it.Shift.toString(),
                            mId = it.MId.toString(),
                            mDate = it.MDate.toString()
                        )
                    }
                    database.rateDetailsDao().insertAllRateDetails(newEntries)
                    Timber.d("Database", "Inserted all API data into RateDetails table")
                } else {

//                    val recordsToUpdate = existingRateDetails.filter { dbItem ->
//                        response.data.rateDetails.any { apiData ->
//                            dbItem.RateId != apiData.RateId.toString() &&
//                            dbItem.shift !=  apiData.Shift.toString()
//
//                        }
//                    }
//
//                    recordsToUpdate.forEach { record ->
//                        database.rateDetailsDao().updateRateDetails(record.RateId)
//                        Timber.d("Database", "Updated RateDetails: rateId ${record.RateId} -> isDelete = ${record.isDelete}")
//                    }

                    val newEntries = response.data.rateDetails.filter { apiData ->
                        existingRateMappings.none { dbItem -> dbItem.rateId == apiData.RateId.toString() }
                    }.map {
                        RateDetailsEntity(
                            rowId = it.RowId.toString(),
                            RateId = it.RateId.toString(),
                            fat = it.Fat.toString(),
                            snf = it.SNF.toString(),
                            LR = it.LR.toString(),
                            rate = it.Rate.toString(),
                            type = it.Type.toString(),
                            isDelete = it.IsDelete.toString(),
                            rateTypeId = it.RateTypeId.toString(),
                            cId = it.CId.toString(),
                            cDate = it.CDate.toString(),
                            ipAddress = it.IpAddress.toString(),
                            shift = it.Shift.toString(),
                            mId = it.MId.toString(),
                            mDate = it.MDate.toString()
                        )
                    }

                    if (newEntries.isNotEmpty()) {
                        database.rateDetailsDao().insertAllRateDetails(newEntries)
                        Timber.d("Database", "Inserted new RateDetails records")
                    }
                }

                // Buffalo Rate Details
                if (existingRateDetails.isEmpty()) {
                    val newEntries = response.data.buffaloRateDetails.map {
                        RateDetailsEntity(
                            rowId = it.RowId.toString(),
                            RateId = it.RateId.toString(),
                            fat = it.Fat.toString(),
                            snf = it.SNF.toString(),
                            LR = it.LR.toString(),
                            rate = it.Rate.toString(),
                            type = it.Type.toString(),
                            isDelete = it.IsDelete.toString(),
                            rateTypeId = it.RateTypeId.toString(),
                            cId = it.CId.toString(),
                            cDate = it.CDate.toString(),
                            ipAddress = it.IpAddress.toString(),
                            shift = it.Shift.toString(),
                            mId = it.MId.toString(),
                            mDate = it.MDate.toString()
                        )
                    }
                    database.rateDetailsDao().insertAllRateDetails(newEntries)
                    Timber.d("Database", "Inserted all API data into RateDetails table")
                } else {

//                    val recordsToUpdate = existingRateDetails.filter { dbItem ->
//                        response.data.rateDetails.any { apiData ->
//                            dbItem.RateId != apiData.RateId.toString() &&
//                            dbItem.shift !=  apiData.Shift.toString()
//
//                        }
//                    }
//
//                    recordsToUpdate.forEach { record ->
//                        database.rateDetailsDao().updateRateDetails(record.RateId)
//                        Timber.d("Database", "Updated RateDetails: rateId ${record.RateId} -> isDelete = ${record.isDelete}")
//                    }

                    val newEntries = response.data.buffaloRateDetails.filter { apiData ->
                        existingRateMappings.none { dbItem -> dbItem.rateId == apiData.RateId.toString() }
                    }.map {
                        RateDetailsEntity(
                            rowId = it.RowId.toString(),
                            RateId = it.RateId.toString(),
                            fat = it.Fat.toString(),
                            snf = it.SNF.toString(),
                            LR = it.LR.toString(),
                            rate = it.Rate.toString(),
                            type = it.Type.toString(),
                            isDelete = it.IsDelete.toString(),
                            rateTypeId = it.RateTypeId.toString(),
                            cId = it.CId.toString(),
                            cDate = it.CDate.toString(),
                            ipAddress = it.IpAddress.toString(),
                            shift = it.Shift.toString(),
                            mId = it.MId.toString(),
                            mDate = it.MDate.toString()
                        )
                    }

                    if (newEntries.isNotEmpty()) {
                        database.rateDetailsDao().insertAllRateDetails(newEntries)
                        Timber.d("Database", "Inserted new RateDetails records")
                    }
                }

            } catch (e: Exception) {
                Timber.d("Database", "Error while syncing data : ${e.message}")
            }

//            AppDbUtils.copyDatabaseToPublicFolder(this@UpdateCollectionActivity)
        }

    }

    private fun collectionDownloadRate() {
        val map = HashMap<String, String>()
        map["SDID"] = PreferenceUtils.getString(PREF_SD_ID)
        map["companyId"] = PreferenceUtils.getString(PREF_COMPANY_ID)
        map["EffectiveDate"] = selectedDate
        map["EffectiveShift"] = PreferenceUtils.getString(PREF_SHIFT_TYPE)
        Timber.d("params", "collectionDownload params : ${map.toString()}")
        collectionViewModel.collectionDownloadRate(this, map)
    }

    private fun initView() {

        settingDbCollectionTypeVisibility(this,binding.llSNF,binding.llCLR)
        settingDbMilkTypeConfig(this,binding.llCow,binding.llBuffaloFilter)
        settingDbCollectionShiftConfig(binding.llMorningFilter,binding.llEveningFilter)

        if(binding.etFat.text.toString().isNotEmpty()){
            val splitValues = binding.etFat.text.toString().trim().split("\\s+".toRegex())
            val rawFatValue = CommonUtils.removeLeadingZeros(splitValues[0].replace("#", ""))
            val roundedFat = applyFATRounding(rawFatValue)
            binding.etFat.setText(roundedFat)
        }

        if(binding.etSNF.text.toString().isNotEmpty()){
            val splitValues = binding.etSNF.text.toString().trim().split("\\s+".toRegex())
            val rawSnfValue = CommonUtils.removeLeadingZeros(splitValues[0])
            val roundedSnf = applySNFRounding(rawSnfValue)
            binding.etSNF.setText(roundedSnf)
        }

//        binding.etLiter.setText("242.58")

        settingsOfflineCollectionInput()
        settingsOfflineWeightScale()
        val updateRights = DairyApp.appDatabase.menuRightDao().getMenuRights(getString(R.string.menu_right_collection_update))
        val deleteRights = DairyApp.appDatabase.menuRightDao().getMenuRights(getString(R.string.menu_right_collection_delete))
        val bulkDeleteRights = DairyApp.appDatabase.menuRightDao().getMenuRights(getString(R.string.menu_right_collection_bulk_delete))

        if (type == "update") {
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.update_collection)
            if(updateRights == "2"){
                binding.layoutToolbar.ivEdit.visibility = View.VISIBLE
            }
            if (deleteRights == "3" || bulkDeleteRights == "3")
                binding.layoutToolbar.ivDelete.visibility = View.VISIBLE

            binding.btnUpdate.visibility = View.INVISIBLE
            binding.etSearch.isEnabled = false
            binding.etSearch.isFocusable = false
            binding.etSearch.isFocusableInTouchMode = false
            binding.ivSearch.isEnabled = false
            binding.llMorningFilter.isEnabled = false
            binding.llEveningFilter.isEnabled = false
            binding.llCow.isEnabled = false
            binding.llBuffaloFilter.isEnabled = false
            binding.tvDate.isEnabled = false
            binding.btnUpdate.text = getString(R.string.update)
            binding.layoutToolbar.ivBluetooth.visibility = View.GONE
            selectedDate = CommonUtils.getFormattedDate(currentDate, "yyyy-MM-dd", "yyyy-MM-dd")
            binding.tvDate.text =
                CommonUtils.getFormattedDate(currentDate, "yyyy-MM-dd", "dd-MM-yyyy")

        } else if (type == "update_collection_adjustment") {
            collectionModel = intent.getParcelableExtra("collection_data")
            Log.d("TAG", "initView collectionModel Fat : ${collectionModel?.fat}")
            if (collectionModel != null) {
                binding.etLiter.setText(collectionModel?.weight.toString())
                binding.etFat.setText(collectionModel?.fat.toString())
                binding.etSNF.setText(collectionModel?.snf.toString())
                binding.etRate.setText(collectionModel?.rate.toString())
                binding.layoutToolbar.ivBluetooth.visibility = View.GONE
                binding.layoutToolbar.ivPopup.visibility = View.VISIBLE
                binding.llWeighingScale.visibility = View.GONE
                binding.llMilkAnalyzer.visibility = View.GONE
                if (collectionModel?.farmerCollectionId == 0) {
                    binding.btnUpdate.text = getString(R.string.save)
                } else {
                    binding.btnUpdate.text = getString(R.string.update)
                }

                if (collectionModel?.cattelType == "C") {
                    setMilkTypeSelected(binding.llCow, binding.tvCow, true)
                    setMilkTypeSelected(binding.llBuffaloFilter, binding.tvBuffalo, false)
                } else {
                    setMilkTypeSelected(binding.llBuffaloFilter, binding.tvBuffalo, true)
                    setMilkTypeSelected(binding.llCow, binding.tvCow, false)
                }

                if (collectionModel?.shift == "M") {
                    setEffectiveShiftSelected(binding.llMorningFilter, binding.tvMorning, true)
                    setEffectiveShiftSelected(binding.llEveningFilter, binding.tvEvening, false)
                } else {
                    setEffectiveShiftSelected(binding.llEveningFilter, binding.tvEvening, true)
                    setEffectiveShiftSelected(binding.llMorningFilter, binding.tvMorning, false)
                }

                binding.tvDate.text = intent.getStringExtra("date").toString()
                selectedDate = CommonUtils.getFormattedDate(
                    binding.tvDate.text.toString(),
                    "dd-MM-yyyy",
                    "yyyy-MM-dd"
                )

                binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.update_collection)
            }
        } else {
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.add_collection)
            binding.layoutToolbar.ivEdit.visibility = View.GONE
            binding.layoutToolbar.ivPopup.visibility = View.VISIBLE
            binding.layoutToolbar.ivBluetooth.visibility = View.VISIBLE
            binding.btnUpdate.visibility = View.VISIBLE
            binding.btnUpdate.text = getString(R.string.save)

            if(binding.llCow.visibility == View.VISIBLE && binding.llBuffaloFilter.visibility == View.GONE){
                setMilkTypeSelected(binding.llCow, binding.tvCow, true)
            }else if(binding.llBuffaloFilter.visibility == View.VISIBLE && binding.llCow.visibility == View.GONE){
                setMilkTypeSelected(binding.llBuffaloFilter, binding.tvBuffalo, true)
            }else{
                setMilkTypeSelected(binding.llCow, binding.tvCow, true)

            }

            setEffectiveShiftSelected(binding.llMorningFilter, binding.tvMorning, true)

            selectedDate = CommonUtils.getFormattedDate(currentDate, "yyyy-MM-dd", "yyyy-MM-dd")
            binding.tvDate.text =
                CommonUtils.getFormattedDate(currentDate, "yyyy-MM-dd", "dd-MM-yyyy")

        }


    }

    private fun settingsOfflineWeightScale() {
        val settings = DairyApp.appDatabase.settingsDao().getAllSettings(PreferenceUtils.getString(
            PREF_SD_ID))
        val weighingScaleFormat = settings.firstOrNull()?.WeighingScaleFormat

        val currentValue = binding.etLiter.text.toString().toDoubleOrNull() ?: return

        when (weighingScaleFormat) {

            "1086" -> {
                // As Per Weighing Scale: Display as is
                binding.etLiter.setText(String.format("%.2f", currentValue)) // Assuming 2 decimal places as per example
            }
            "1087" -> {
                // Zero digit: Remove decimal points, show integer part
                binding.etLiter.setText(String.format("%.0f", currentValue))
            }
            "1088" -> {
                // One digit: Show one digit after decimal
                binding.etLiter.setText(String.format("%.1f", currentValue))
            }
            "1089" -> {
                // Two digits: Show two digits after decimal
                binding.etLiter.setText(String.format("%.2f", currentValue))
            }
        }

    }

    private fun settingsOfflineCollectionInput() {
        val settings = DairyApp.appDatabase.settingsDao().getAllSettings(PreferenceUtils.getString(
            PREF_SD_ID))
        val collectionInputType = settings.firstOrNull()?.CollectionInput

        Log.d("TAG", "settingDbCollectionInputConfig type : $type")


        fun setEditTextState(editText: EditText, isEditable: Boolean) {
            if (isEditable) {
                editText.isEnabled = true
                editText.isFocusable = true
                editText.isFocusableInTouchMode = true
                editText.isCursorVisible = true
                editText.isClickable = true
            } else {
                editText.isEnabled = false
                editText.keyListener = null
                editText.isFocusable = false
                editText.isFocusableInTouchMode = false
                editText.isCursorVisible = false
                editText.isClickable = false
                editText.setOnClickListener(null)
                CommonUtils.hideKeyboard(this,editText)
            }
        }

        Log.d("TAG", "settingsOfflineCollectionInput : $collectionInputType")
        when (collectionInputType) {

            "1027" -> {
                setEditTextState(binding.etLiter,true)
                setEditTextState(binding.etFat,true)
                setEditTextState(binding.etSNF,true)
                setEditTextState(binding.etCLR,true)
            }
            "1028" -> {
                setEditTextState(binding.etLiter,false)
                setEditTextState(binding.etFat,false)
                setEditTextState(binding.etSNF,false)
                setEditTextState(binding.etCLR,false)
            }
            "1029" -> {
                setEditTextState(binding.etLiter,true)
                setEditTextState(binding.etFat,false)
                setEditTextState(binding.etSNF,false)
                setEditTextState(binding.etCLR,false)
            }
            "1030" -> {
                setEditTextState(binding.etLiter,false)
                setEditTextState(binding.etFat,true)
                setEditTextState(binding.etSNF,true)
                setEditTextState(binding.etCLR,true)
            }
        }

    }


    // Function to center text
    fun centerText(text: String, width: Int): String {
        val padding = (width - text.length) / 2
        return " ".repeat(padding) + text
    }

    private fun setListeners() {

        binding.etFat.addTextChangedListener(debouncedTextWatcher(binding.etFat,"FAT"))
        binding.etSNF.addTextChangedListener(debouncedTextWatcher(binding.etSNF,"SNF"))
        binding.etCLR.addTextChangedListener(debouncedTextWatcher(binding.etCLR,"CLR"))

        binding.etSearch.requestFocus()


        binding.etSearch.setOnEditorActionListener { v, actionId, event ->
            when (actionId) {
                EditorInfo.IME_ACTION_NEXT -> {

                    if (binding.etSearch.text.isNotEmpty()) {
                        if (binding.etLiter.isEnabled) {
                            binding.etLiter.requestFocus()
                        } else {
                            if (!PreferenceUtils.getBoolean(PREF_ANALYZER_AUTO_INPUT)) {
                                binding.etFat.requestFocus()
                            } else {
                                binding.btnUpdate.requestFocus()
                            }
                        }


                    }

                    true
                }

                EditorInfo.IME_ACTION_DONE -> {
                    binding.btnUpdate.requestFocus()
                    CommonUtils.hideKeyboard(this, binding.etSearch)

                    true
                }

                else -> false
            }
        }

        binding.layoutToolbar.ivDelete.setOnClickListener {
            CommonUtils.showCustomConfirmDialog(this@UpdateCollectionActivity,
                title = "Delete Farmer Collection",
                message = "Are you sure you want to delete this farmer collection?",
                cancelText = "No",
                okText = "Yes",
                listener = object : ConfirmAlertDialogListener {
                    override fun onOk() {

                        if (CommonUtils.checkInternet(this@UpdateCollectionActivity)) {
                            val map = HashMap<String, String>()
                            map["FarmerCollectionId"] = collectionId
                            collectionViewModel.deleteFarmerCollection(
                                this@UpdateCollectionActivity,
                                map
                            )
                        } else {
                            ToastUtils.showNoInternetToast(this@UpdateCollectionActivity)
                        }
                    }

                    override fun onCancel() {

                    }
                })
        }

        binding.tvWeighingClose.setOnClickListener {
            binding.llWeighingScale.visibility = View.GONE
            PreferenceUtils.removeKey(PREF_WEIGHING_CONNECT_CLICKED)
        }
        binding.tvZeroTare.setOnClickListener {
            for (device in bluetoothHelper.selectedDevices) {
                bluetoothHelper.sendData(device, "Z")
            }

//            binding.etFat.setText("")
//            binding.etSNF.setText("")
//            binding.etCLR.setText("")
//            binding.etRate.setText("")

        }
        binding.tvWeighingConnect.setOnClickListener {
            val storedDeviceAddress = PreferenceUtils.getString(PREF_WEIGHING_SCALE_DEVICE_ID)
            if (!storedDeviceAddress.isNullOrEmpty()) {
//                bluetoothHelper.connectToStoreDevice(storedDeviceAddress)
                val device1 =
                    BluetoothAdapter.getDefaultAdapter().getRemoteDevice(storedDeviceAddress)

                if (bluetoothHelper.isConnected(device1)) {
                    bluetoothHelper.disconnectDevice(device1)
                    Handler(Looper.getMainLooper()).postDelayed({
                        bluetoothHelper.connectToStoreDevice(
                            device1.address,
                            isVisibleDialog = true
                        )
                        PreferenceUtils.saveBoolean(PREF_WEIGHING_CONNECT_CLICKED, true)
                        PreferenceUtils.saveBoolean(PREF_WEIGHING_AUTO_INPUT, true)
                        PreferenceUtils.saveBoolean(PREF_WEIGHING_SCALE_SAVE, true)
                    }, 1000)
                } else {
                    bluetoothHelper.connectToStoreDevice(device1.address, isVisibleDialog = true)
                    PreferenceUtils.saveBoolean(PREF_WEIGHING_CONNECT_CLICKED, true)
                    PreferenceUtils.saveBoolean(PREF_WEIGHING_AUTO_INPUT, true)
                    PreferenceUtils.saveBoolean(PREF_WEIGHING_SCALE_SAVE, true)
                }

//                bluetoothHelper.connectToStoreDevice(device1.address)
//                PreferenceUtils.saveBoolean(PREF_WEIGHING_CONNECT_CLICKED, true)
//                PreferenceUtils.saveBoolean(PREF_WEIGHING_AUTO_INPUT, true)
//                PreferenceUtils.saveBoolean(PREF_WEIGHING_SCALE_SAVE, true)
            } else {
                ToastUtils.errorToast(this, "No stored device found")
            }
        }

        binding.tvAnalyzerConnect.setOnClickListener {
            val storedDeviceAddress = PreferenceUtils.getString(PREF_ANALYZER_SCALE_DEVICE_ID)
            if (!storedDeviceAddress.isNullOrEmpty()) {

                val device1 =
                    BluetoothAdapter.getDefaultAdapter().getRemoteDevice(storedDeviceAddress)
                bluetoothHelper.connectToStoreDevice(device1.address, isVisibleDialog = true)

                PreferenceUtils.saveBoolean(PREF_ANALYZER_CONNECT_CLICKED, true)
                PreferenceUtils.saveBoolean(PREF_ANALYZER_AUTO_INPUT, true)
                PreferenceUtils.saveBoolean(PREF_ANALYZER_SCALE_SAVE, true)
            } else {
                ToastUtils.errorToast(this, "No stored device found")
            }
        }

        binding.tvAnalyzerClose.setOnClickListener {
            binding.llAnalyzerScale.visibility = View.GONE
            PreferenceUtils.removeKey(PREF_ANALYZER_CONNECT_CLICKED)
        }

        binding.etLiter.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                PreferenceUtils.saveString("pref_liter",binding.etLiter.text.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

            }
        })

        binding.layoutToolbar.ivBluetooth.setOnClickListener {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                    100
                )
            } else {
                startActivity(
                    Intent("android.bluetooth.devicepicker.action.LAUNCH")
                        .putExtra("android.bluetooth.devicepicker.extra.NEED_AUTH", false)
                        .putExtra("android.bluetooth.devicepicker.extra.FILTER_TYPE", 0)
                        .putExtra(
                            "android.bluetooth.devicepicker.extra.LAUNCH_PACKAGE",
                            "com.example.ankit2.controllerapp1"
                        )
                        .putExtra(
                            "android.bluetooth.devicepicker.extra.DEVICE_PICKER_LAUNCH_CLASS",
                            "com.example.ankit2.controllerapp1.Fragment1"
                        )
                        .setFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
                );
            }
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s!!.isNotEmpty()) {
                    val query = s.toString().trim()
//                    val farmer = farmerList.find { it.FarmerCode.contains(query) }

//                    val farmer = farmerList.find { it.FarmerCode.trim() == query }

                    val farmer = farmerAllList.find {
                        it.FarmerCode.trimStart('0') == query.trimStart('0')
                    }

                    if (farmer != null) {
                        binding.tvFarmerSearch.text = "${farmer.FirstName} ${farmer.LastName} \n${farmer.MobileNumber}"
                        farmerId = farmer.FarmerId.toString()
                        farmerCode = farmer.FarmerCode
                        farmerName = "${farmer.FirstName.toString()} ${farmer.LastName.toString()}"
                    } else {
                        binding.tvFarmerSearch.text = ""
                        farmerId = ""
                        farmerName = ""
                    }
                } else {
                    binding.tvFarmerSearch.text = ""
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.btnReset.setOnClickListener {
            binding.etLiter.setText("")
            binding.etFat.setText("")
            binding.etSearch.setText("")
            binding.etRate.setText("")
            binding.tvFarmerSearch.setText("")
            binding.etSNF.setText("")
            binding.etCLR.setText("")

//            for (device in bluetoothHelper.selectedDevices){
//                bluetoothHelper.sendData(device,"T")
//            }

        }

        binding.tvDate.setOnClickListener {

            val calender = Calendar.getInstance()
            var year = calender.get(Calendar.YEAR)
            var month = calender.get(Calendar.MONTH)
            var day = calender.get(Calendar.DAY_OF_MONTH)



            val dpd = DatePickerDialog(this,R.style.DatePickerTheme, DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->

                val dateStr = "$year-${(monthOfYear+1)}-$dayOfMonth"
                binding.tvDate.setText(CommonUtils.getFormattedDate(dateStr,"yyyy-MM-dd","dd-MM-yyyy"))

                selectedDate = CommonUtils.getFormattedDate(dateStr,"yyyy-MM-dd","yyyy-MM-dd")


            }, year, month, day)

            when(PreferenceUtils.getString(PREF_COLLECTION_DATA_ACCESS)){

                getString(R.string.allTime) -> {

                }
                getString(R.string.previous_7_days) -> {
                    val minDate = Calendar.getInstance()
                    minDate.add(Calendar.DAY_OF_MONTH,-6)
                    dpd.datePicker.minDate = minDate.timeInMillis
                }
                getString(R.string.previous_10_days) -> {
                    val minDate = Calendar.getInstance()
                    minDate.add(Calendar.DAY_OF_MONTH,-9)
                    dpd.datePicker.minDate = minDate.timeInMillis
                }
                getString(R.string.previous_15_days) -> {
                    val minDate = Calendar.getInstance()
                    minDate.add(Calendar.DAY_OF_MONTH,-14)
                    dpd.datePicker.minDate = minDate.timeInMillis
                }
                getString(R.string.previous_30_days) -> {
                    val minDate = Calendar.getInstance()
                    minDate.add(Calendar.DAY_OF_MONTH,-29)
                    dpd.datePicker.minDate = minDate.timeInMillis
                }
                getString(R.string.current_financial_year) -> {
                    val minDate = Calendar.getInstance()
                    dpd.datePicker.minDate = minDate.timeInMillis
                }
            }

            dpd.datePicker.maxDate = System.currentTimeMillis()
            dpd.show()

        }

        binding.llCow.setOnClickListener {

//            if (!binding.llCow.isEnabled) return@setOnClickListener

            setMilkTypeSelected(binding.llCow, binding.tvCow, true)
            setMilkTypeSelected(binding.llBuffaloFilter, binding.tvBuffalo, false)

            rateMappingEntity = null
            rateDetailsCache = emptyList()

            if (CommonUtils.checkInternet(this)) {
                collectionDownloadRate()
            } else {
                ToastUtils.errorToast(this, getString(R.string.no_internet))
            }

            updateRateIfPossible()

//            binding.etLiter.setText("")
//            binding.etFat.setText("")
//            binding.etSNF.setText("")
//            binding.etRate.setText("")

            binding.etLiter.requestFocus()

        }

        binding.llBuffaloFilter.setOnClickListener {

//            if (!binding.llBuffaloFilter.isEnabled) return@setOnClickListener

            setMilkTypeSelected(binding.llCow, binding.tvCow, false)
            setMilkTypeSelected(binding.llBuffaloFilter, binding.tvBuffalo, true)

            rateMappingEntity = null // Reset rate mapping
            rateDetailsCache = emptyList()

            if (CommonUtils.checkInternet(this)) {
                collectionDownloadRate()
            } else {
                ToastUtils.errorToast(this, getString(R.string.no_internet))
            }


            updateRateIfPossible()


//            binding.etLiter.setText("")
//            binding.etFat.setText("")
//            binding.etSNF.setText("")
//            binding.etRate.setText("")

            binding.etLiter.requestFocus()
        }

        binding.llMorningFilter.setOnClickListener {
            setEffectiveShiftSelected(binding.llMorningFilter, binding.tvMorning, true)
            setEffectiveShiftSelected(binding.llEveningFilter, binding.tvEvening, false)

            if (CommonUtils.checkInternet(this)) {
                collectionDownloadRate()
            } else {
                ToastUtils.errorToast(this, getString(R.string.no_internet))
            }
        }

        binding.llEveningFilter.setOnClickListener {
            setEffectiveShiftSelected(binding.llMorningFilter, binding.tvMorning, false)
            setEffectiveShiftSelected(binding.llEveningFilter, binding.tvEvening, true)
            if (CommonUtils.checkInternet(this)) {
                collectionDownloadRate()
            } else {
                ToastUtils.errorToast(this, getString(R.string.no_internet))
            }
        }

        binding.ivSearch.setOnClickListener {
            val intent = Intent(this, CollectionFarmerActivity::class.java)
            intent.putParcelableArrayListExtra("farmer_list_collection", farmerAllList)
            startActivityForResult(intent, 100)
        }

        binding.layoutToolbar.ivEdit.setOnClickListener {
            isEdit = !isEdit
            binding.layoutToolbar.ivEdit.visibility = View.GONE
            binding.btnUpdate.visibility = View.VISIBLE
            binding.etSearch.isEnabled = true
            binding.etSearch.isFocusable = true
            binding.etSearch.isFocusableInTouchMode = true
            binding.ivSearch.isEnabled = true
            setEditable(binding.main, isEdit)
            binding.etRate.isFocusable = false
            binding.etRate.isEnabled = false
            binding.etRate.isFocusableInTouchMode = false
//            binding.llMorningFilter.isEnabled = true
//            binding.llEveningFilter.isEnabled = true
            binding.llCow.isEnabled = true
            binding.llBuffaloFilter.isEnabled = true
            binding.tvDate.isEnabled = true
        }

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.btnUpdate.setOnClickListener {

//            val format = DairyApp.appDatabase.collectionSettingDao().getPrintFormat(
//                PreferenceUtils.getString(PREF_SD_ID)
//            )
//
//            when (format) {
//                getString(R.string.format_1) -> {
//                    val printFormat1Data = ReceiptPrintFormatter.generatePrintFormat1Data(printData = getPrintData())
//                    BluetoothHelper.sendTextToPrinter(printFormat1Data)
//                }
//                getString(R.string.format_2) -> {
//                    val printFormatData2 = ReceiptPrintFormatter.generatePrintFormat2Data(printData = getPrintData())
//                    BluetoothHelper.sendTextToPrinter(printFormatData2)
//                }
//                getString(R.string.format_3) -> {
//                    val printFormatData3 = ReceiptPrintFormatter.generatePrintFormat3Data(printData = getPrintData())
//                    BluetoothHelper.sendTextToPrinter(printFormatData3)
//                }
//            }


            if (binding.tvFarmerSearch.text.isEmpty()) {
                ToastUtils.errorToast(this, getString(R.string.validation_farmer_code))
            } else if (binding.etLiter.text!!.isEmpty()) {
                ToastUtils.errorToast(this, getString(R.string.validation_enter_liter))
            } else if (binding.etFat.text!!.isEmpty()) {
                ToastUtils.errorToast(this, getString(R.string.validation_enter_fat))
            }
            else {


                if(binding.llSNF.visibility == View.VISIBLE){

                    if (binding.etSNF.text!!.isEmpty()) {
                        ToastUtils.errorToast(this, getString(R.string.validation_enter_snf))
                    }else if (binding.etRate.text!!.isEmpty()) {
                        ToastUtils.errorToast(this, getString(R.string.validation_enter_rate))
                    }else{
                        if (CommonUtils.checkInternet(this)) {
                            insertManualFarmerCollection()
                        } else {
//                            ToastUtils.errorToast(this, getString(R.string.no_internet))
                            offlineCollectionAdd()
                        }

                        binding.etSearch.requestFocus()
                    }

                }else if (binding.llCLR.visibility == View.VISIBLE){
                    if (binding.etCLR.text!!.isEmpty()) {
                        ToastUtils.errorToast(this, getString(R.string.validation_enter_clr))
                    }else if (binding.etRate.text!!.isEmpty()) {
                        ToastUtils.errorToast(this, getString(R.string.validation_enter_rate))
                    }else{

                        if (CommonUtils.checkInternet(this)) {
                            insertManualFarmerCollection()
                        } else {
//                            ToastUtils.errorToast(this, getString(R.string.no_internet))
                            offlineCollectionAdd()
                        }

                        binding.etSearch.requestFocus()
                    }
                }

            }

        }
    }

    private fun offlineCollectionAdd(){
        if(isOfflineCollection()){

            lifecycleScope.launch(Dispatchers.IO) {

                DairyApp.appDatabase.collectionMasterDao().insertCollection(
                    CollectionMasterEntity(
                        farmerId = farmerId,
                        farmerCode = farmerCode,
                        farmerName = farmerName,
                        liter = binding.etLiter.text.toString(),
                        fat = binding.etFat.text.toString(),
                        snf = binding.etSNF.text.toString(),
                        LR = binding.etCLR.text.toString(),
                        rate = binding.etRate.text.toString(),
                        companyId = PreferenceUtils.getString(PREF_COMPANY_ID),
                        collectionDate = binding.tvDate.text.toString(),
                        sdId = PreferenceUtils.getString(PREF_SD_ID),
                        catelType = PreferenceUtils.getString(PREF_CATEL_TYPE),
                        shiftType = PreferenceUtils.getString(PREF_SHIFT_TYPE),
                        totalAmount = "",
                        totalLiter = ""
                    )
                )

                withContext(Dispatchers.Main){
                    ToastUtils.successToast(this@UpdateCollectionActivity,
                        getString(R.string.offline_collection_added))
                    binding.etLiter.setText("")
                    binding.etFat.setText("")
                    binding.etSearch.setText("")
                    binding.etRate.setText("")
                    binding.tvFarmerSearch.setText("")
                    binding.etSNF.setText("")
                    binding.etCLR.setText("")

                    for (device in bluetoothHelper.selectedDevices) {
                        Log.d("TAG", "Tair Device 837 : ${device.name}")
                        bluetoothHelper.sendData(device, "Z")
                    }
                }
            }

        }else{
            ToastUtils.showNoInternetToast(this)
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val farmerData =
                data?.getParcelableExtra<GetFarmerListCollectionModel.Data>("farmer_data")
            Timber.d("Tag", "farmerData ActivityResult: $farmerData")
            if (farmerData != null) {
                binding.tvFarmerSearch.text = "${farmerData.Farmer} \n${farmerData.MobileNumber}"
                farmerId = farmerData.FarmerId.toString()
                farmerName = farmerData.Farmer.toString()
                binding.etSearch.setText(farmerData.FarmerCode)

            }
        }
    }

    private fun debouncedTextWatcher(editText: TextInputEditText,paramsType : String) = object : TextWatcher {

        private var isUserEditing = false
        private var wasAutoFormatted = false

        override fun afterTextChanged(s: Editable?) {
            if (s != null) {
                if (s.isNotEmpty()) {

                    /*if(!s.contains(".") && s.toString().toDoubleOrNull() != null){

                        editText.removeTextChangedListener(this)
                        editText.setText("$s.0")
                        editText.setSelection(editText.text!!.length)
                        editText.addTextChangedListener(this)
                    }*/

                    /* if (!s.contains(".") && s.toString().toDoubleOrNull() != null) {
                         val number = s.toString().toDouble()

                         // Check if the number is an integer (e.g., 5, 10, 100) and add ".0"
                         if (number == number.toInt().toDouble()) {
                             editText.removeTextChangedListener(this)
                             editText.setText("${s}.0")
                             editText.setSelection(editText.text!!.length)
                             editText.addTextChangedListener(this)
                         }
                     }*/

//                    val text = s.toString()

//                    editText.removeTextChangedListener(this)

//                    if (!text.contains(".") && text.toDoubleOrNull() != null) {
//                        val number = text.toDouble()
//                        if (number == number.toInt().toDouble()) {
//                            editText.setText("${text}.")
//                            editText.setSelection(editText.text!!.length)
//                        }
//                    }

//                    editText.addTextChangedListener(this)

                    if (s == null) return

                    if (paramsType == "FAT" || paramsType == "SNF") {
                        validateFatSNFRange()
                    }

                    val text = s.toString()

                    if (isUserEditing) return

                    isUserEditing = true

                    // 🧹 Auto-clear everything when user deletes all
                    if (text.isEmpty() || text == "." || text == "0.") {
                        editText.removeTextChangedListener(this)
                        editText.setText("")
                        wasAutoFormatted = false
                        editText.addTextChangedListener(this)
                        isUserEditing = false
                        return
                    }

                    // If user just typed "1", do nothing (no formatting)
                    if (text == "1") {
                        wasAutoFormatted = false
                        isUserEditing = false
                        return
                    }

                    // If text starts with "1", has 2+ digits, no dot yet, and is a number
                    if (text.startsWith("1") && text.length >= 2 && !text.contains(".") && text.toDoubleOrNull() != null && !wasAutoFormatted) {
                        editText.removeTextChangedListener(this)
                        editText.setText("$text.")
                        editText.setSelection(editText.text!!.length)
                        wasAutoFormatted = true
                        editText.addTextChangedListener(this)
                    }

                    //  For other numbers (e.g., starts with 2, 3...), add dot if valid
                    else if (!text.startsWith("1") && !text.contains(".") && text.toDoubleOrNull() != null && !wasAutoFormatted) {
                        editText.removeTextChangedListener(this)
                        editText.setText("$text.")
                        editText.setSelection(editText.text!!.length)
                        wasAutoFormatted = true
                        editText.addTextChangedListener(this)
                    }

                    // Keep formatting status
                    else if (text.endsWith(".")) {
                        wasAutoFormatted = true
                    } else {
                        wasAutoFormatted = false
                    }

                    isUserEditing = false

                }else{
                    clearFatSNFErrors()
                }
            }
        }

        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            debounce {
                if (paramsType == "FAT" || paramsType == "SNF") {
                    validateFatSNFRange()
                }
                updateRateIfPossible()

            }
        }
    }

    private fun debounce(func: () -> Unit) {
        job?.cancel()
        job = lifecycleScope.launch {
            delay(debouncePeriod)
            func()
        }
    }

    // UPDATED: Validate FAT and SNF, collect errors in single TextView
    private fun validateFatSNFRange() {
        // Skip if no min/max computed (e.g., no rates loaded)
        if (minFat == null || maxFat == null || minSNF == null || maxSNF == null) {
            binding.tvFatError.visibility = View.GONE
            binding.tvFatError.text = ""
            return
        }

        val fatText = binding.etFat.text.toString().trim()
        val snfText = binding.etSNF.text.toString().trim()
        val errorList = mutableListOf<String>()

        // Validate FAT
        if (fatText.isNotEmpty()) {
            val fatValue = fatText.toDoubleOrNull()
            if (fatValue != null) {
                if (fatValue < minFat!!) {
                    errorList.add("FAT is too low. Try ${String.format("%.1f", minFat)} or higher.")
                    // Optional: Set red border on field
//                    binding.tlFat.error = "Invalid FAT (too low)"
                } else if (fatValue > maxFat!!) {
                    errorList.add("FAT is too high. Try ${String.format("%.1f", maxFat)} or lower.")
                    // Optional: Set red border on field
//                    binding.tlFat.error = "Invalid FAT (too high)"
                } else {
                    binding.tlFat.error = null  // Clear if valid
                }
            }
        } else {
            binding.tlFat.error = null
        }

        // Validate SNF
        if (snfText.isNotEmpty()) {
            val snfValue = snfText.toDoubleOrNull()
            if (snfValue != null) {
                if (snfValue < minSNF!!) {
                    errorList.add("SNF is too low. Try ${String.format("%.1f", minSNF)} or higher.")
                    // Optional: Set red border on field
//                    binding.tlSNF.error = "Invalid SNF (too low)"
                } else if (snfValue > maxSNF!!) {
                    errorList.add("SNF is too high. Try ${String.format("%.1f", maxSNF)} or lower.")
                    // Optional: Set red border on field
//                    binding.tlSNF.error = "Invalid SNF (too high)"
                } else {
                    binding.tlSNF.error = null  // Clear if valid
                }
            }
        } else {
            binding.tlSNF.error = null
        }

        // NEW: Display combined errors in single TextView
        if (errorList.isNotEmpty()) {
            binding.tvFatError.text = errorList.joinToString("\n")  // Bullet points, one per line
            binding.tvFatError.visibility = View.VISIBLE
        } else {
            clearFatSNFErrors()  // Clear per-field if using
            binding.tvFatError.visibility = View.GONE
            binding.tvFatError.text = ""
        }
    }

    private fun clearFatSNFErrors() {
        binding.tvFatError.visibility = View.GONE
        binding.tvFatError.text = ""
    }

    fun formatNumber(value: String): String {
//        return if (value.endsWith(".")) {
//            "${value}0"
//        } else {
//            value
//        }
        if(value == "1") return value
        if(value.endsWith(".")) return "${value}0"
        if(value.toDoubleOrNull() != null && !value.contains(".")){
            if(!value.startsWith("1") || value.length >= 2){
                return "$value.0"
            }
        }
        return value
    }

    private fun updateRateIfPossible() {

//        val type = try {
//            DairyApp.appDatabase.settingsDao()
//                .getAllSettings(PreferenceUtils.getString(AppConstants.PREF_SD_ID))
//                .firstOrNull()?.CollectionType
//        } catch (e: Exception) {
//            Log.e("Settings", "Error reading CollectionType: ${e.message}")
//            null
//        }

        val fat = formatNumber(binding.etFat.text.toString())
        val snf = formatNumber(binding.etSNF.text.toString())
//        val clr = formatNumber(binding.etCLR.text.toString())


        if (fat.isNotEmpty() || snf.isNotEmpty()) {
            lifecycleScope.launch(Dispatchers.IO) {
                ensureRateMapping()
                if (rateMappingEntity != null) {
                    val rate: RateDetailsEntity?
                    rate = fetchRate(fat, snf)
//                    if(type != null){
//                        if(type == "1006"){
//                            val clr = formatNumber(binding.etCLR.text.toString())
//                            rate = fetchRateCLR(fat, clr)
//                            Timber.d("UpdateCollection", "Fetch Rate : $rate")
//                        }else{
//                            rate = fetchRate(fat, snf)
//                            Timber.d("UpdateCollection", "Fetch Rate : $rate")
//                        }
//                    }else{
//                        rate = fetchRate(fat, snf)
//                        Timber.d("UpdateCollection", "Fetch Rate : $rate")
//                    }

                    withContext(Dispatchers.Main) {
                        binding.etRate.setText(rate?.rate?.toString() ?: "")
                    }
                }

            }
        } else {
            binding.etRate.setText("")
        }
    }


    private suspend fun ensureRateMapping() {
        if (rateMappingEntity == null) {
            rateMappingEntity = DairyApp.appDatabase.rateMappingDao().findRateMapping(
                sdid = PreferenceUtils.getString(PREF_SD_ID),
                cattleType = PreferenceUtils.getString(PREF_CATEL_TYPE),
                collectionDate = CommonUtils.getFormattedDate(
                    binding.tvDate.text.toString(),
                    "dd-MM-yyyy",
                    "yyyy-MM-dd"
                ),
                collectionShift = PreferenceUtils.getString(PREF_SHIFT_TYPE)
            )
        }

        if (rateMappingEntity != null && minFat == null) {  // Use minFat as sentinel (any var works)
            val rateDetailsList = DairyApp.appDatabase.rateDetailsDao().getAllRateDetailsForType(rateMappingEntity!!.rateTypeId)

            if (rateDetailsList.isNotEmpty()) {
                // Loop to compute min/max (handles String.toDouble() safely)
                minFat = rateDetailsList.mapNotNull { it.fat.toDoubleOrNull() }.minOrNull()
                maxFat = rateDetailsList.mapNotNull { it.fat.toDoubleOrNull() }.maxOrNull()
                minSNF = rateDetailsList.mapNotNull { it.snf.toDoubleOrNull() }.minOrNull()
                maxSNF = rateDetailsList.mapNotNull { it.snf.toDoubleOrNull() }.maxOrNull()

                Timber.d("UpdateCollection", "Computed Min/Max for rateTypeId ${rateMappingEntity!!.rateTypeId}: " +
                        "Fat [${minFat} - ${maxFat}], SNF [${minSNF} - ${maxSNF}]")
            } else {
                Timber.w("UpdateCollection", "No rate details found for rateTypeId ${rateMappingEntity!!.rateTypeId}")
                // minFat etc. remain null, validation skips
            }
        }

    }

//    private suspend fun fetchRateCLR(fat: String, clr: String): RateDetailsEntity? {
//        return if (rateMappingEntity != null && rateDetailsCache.isNotEmpty()) {
//            rateDetailsCache.find {
//                it.RateId == rateMappingEntity!!.rateId.toString() &&
//                        it.fat == fat &&
//                        it.LR == clr &&
//                        it.shift == PreferenceUtils.getString(PREF_SHIFT_TYPE)
//            }
//        } else {
//            DairyApp.appDatabase.rateDetailsDao().getCLRRate(
//                rateCode = rateMappingEntity!!.rateId.toString(),
//                fat = fat,
//                lr = clr,
//                cattelType = PreferenceUtils.getString(PREF_CATEL_TYPE),
//                collectionShift = PreferenceUtils.getString(PREF_SHIFT_TYPE)
//            )
//        }
//
//    }

    private suspend fun fetchRate(fat: String, snf: String): RateDetailsEntity? {
        return if (rateMappingEntity != null && rateDetailsCache.isNotEmpty()) {
            rateDetailsCache.find {
                it.RateId == rateMappingEntity!!.rateId.toString() &&
                        it.fat == fat &&
                        it.snf == snf &&
                        it.shift == PreferenceUtils.getString(PREF_SHIFT_TYPE)
            }
        } else {
            DairyApp.appDatabase.rateDetailsDao().getRate(
                rateCode = rateMappingEntity!!.rateId.toString(),
                fat = fat,
                snf = snf,
//                clr = "0.0",
                cattelType = PreferenceUtils.getString(PREF_CATEL_TYPE),
                collectionShift = PreferenceUtils.getString(PREF_SHIFT_TYPE)
            )
        }

    }

    private fun setPopupMenu() {
        binding.layoutToolbar.ivPopup.setOnClickListener {
            val popupMenu = PopupMenu(this, binding.layoutToolbar.ivPopup)
            val inflater = popupMenu.menuInflater

            if (type == "update_collection_adjustment") {
                inflater.inflate(R.menu.update_collection_adjustment_menu, popupMenu.menu)
            } else {
                inflater.inflate(R.menu.update_collection_menu, popupMenu.menu)
            }
            popupMenu.show()

            popupMenu.setOnMenuItemClickListener {

                when (it.itemId) {

                    R.id.menuReceiptPrint -> {
                        PreferenceUtils.saveString(
                            PREF_TYPE_UPDATE_COLLECTION_POPUP,
                            "receipt_print"
                        )
                        startActivity(Intent(this, ReceiptPrinterActivity::class.java))
                    }

                    R.id.menuWeighingScale -> {
                        PreferenceUtils.saveString(
                            PREF_TYPE_UPDATE_COLLECTION_POPUP,
                            "weighing_scale"
                        )
                        startActivity(Intent(this, ReceiptPrinterActivity::class.java))
                    }

                    R.id.menuMilkAnalyzer -> {
                        PreferenceUtils.saveString(
                            PREF_TYPE_UPDATE_COLLECTION_POPUP,
                            "milk_analyzer"
                        )
                        startActivity(Intent(this, ReceiptPrinterActivity::class.java))
                    }


                }
                true

            }

        }
    }


    private fun setEditable(parent: ViewGroup, isEditable: Boolean) {


        for (i in 0 until parent.childCount) {
            val child = parent.getChildAt(i)
            when (child) {
                is ViewGroup -> {
                    setEditable(child, isEditable)
                }

                is TextInputEditText -> {
                    child.isEnabled = isEditable
                    child.isFocusable = isEditable
                    child.isFocusableInTouchMode = isEditable
                }
            }
        }
    }
}