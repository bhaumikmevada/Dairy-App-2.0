package com.app.saraldairy.ui.activities.collections

import BluetoothHelper
import android.Manifest
import android.annotation.SuppressLint
import android.app.Dialog
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityReceiptPrinterBinding
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.collections.model.GetMachineDropdownModel
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import com.app.saraldairy.ui.libraries.switch_lib.SwitchButton
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.PREF_ANALYZER_FORMAT_SELECTED
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_THERMAL_PRINTER_DEVICE_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_TYPE_UPDATE_COLLECTION_POPUP
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_ID
import com.app.saraldairy.utils.CommonDialogs
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.CommonUtils.upperCaseString
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.PrinterSelectListener
import com.app.saraldairy.utils.ToastUtils
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.io.IOException


class ReceiptPrinterActivity : BaseActivity() {

    private lateinit var binding: ActivityReceiptPrinterBinding
    private val TAG = "BLE_ACTIVITY"

    private var selectedDevice : BluetoothDevice? = null

    private var type = ""

    private var weighingScaleList = arrayListOf<GetMachineDropdownModel.Data.WeighingScale>()
    private var milkAnalyzerList = arrayListOf<GetMachineDropdownModel.Data.MilkAnalyzer>()
    private lateinit var bluetoothHelper : BluetoothHelper

    private var machineType = ""
    private var thermalPrinter = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReceiptPrinterBinding.inflate(layoutInflater)
        setContentView(binding.root)


        requestBluetoothPermissions()
        type = intent.getStringExtra("type").toString()
        Log.d(TAG, "onCreate type : ${type}")

        if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "weighing_scale"){
            binding.llAutoInput.visibility = View.VISIBLE
            binding.llWeighingScale.visibility = View.VISIBLE
            binding.llLineEnding.visibility = View.VISIBLE
            machineType = "Weighing Scale"

        }else if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "milk_analyzer"){
            binding.llAutoInput.visibility = View.VISIBLE
            binding.llAnalyzer.visibility = View.VISIBLE
            binding.llWeighingScale.visibility = View.GONE
            binding.llLineEnding.visibility = View.GONE
            machineType = "Milk Analyzer"
            binding.tvZeroTare.visibility = View.GONE

        }

        else if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "receipt_print"){
            binding.llReceiptPrinting.visibility = View.VISIBLE
            binding.llThermalPrinting.visibility = View.VISIBLE
            binding.llPrintFormat.visibility = View.VISIBLE
            binding.llConnectionSetting.visibility = View.VISIBLE
            binding.rbBluetooth.isChecked = true
            thermalPrinter = binding.rbBluetooth.text.toString()
            binding.tvZeroTare.visibility = View.GONE
            machineType = "Receipt Printer"
        }

        else{
            binding.llAnalyzer.visibility = View.GONE
            binding.llAutoInput.visibility = View.GONE
            binding.llWeighingScale.visibility = View.GONE
            binding.llLineEnding.visibility = View.GONE
        }

        bluetoothHelper = BluetoothHelper(this, object : BluetoothHelper.BluetoothListener {
            override fun onDeviceSelected(device: BluetoothDevice) {
                if (ActivityCompat.checkSelfPermission(
                        this@ReceiptPrinterActivity,
                        Manifest.permission.BLUETOOTH_CONNECT
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    return
                }
                Log.d("TAG", "onDeviceSelected: ${device.name}")
            }

            @SuppressLint("MissingPermission")
            override fun onDataReceived(device: BluetoothDevice, data: String) {
                Log.d("TAG", "onDataReceived from ${device.name}: $data")
               if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "weighing_scale"){
                   binding.tvReceivedData.append("> $data\n")
                   binding.tvReceivedData.post{
                       val scrollAmount = binding.tvReceivedData.layout.getLineTop(binding.tvReceivedData.lineCount) - binding.tvReceivedData.height
                       if (scrollAmount > 0) {
                           binding.tvReceivedData.scrollTo(0, scrollAmount)
                       } else {
                           binding.tvReceivedData.scrollTo(0, 0)
                       }
                   }
               }

               if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "milk_analyzer"){
                   binding.tvReceivedData.append("> $data\n")
                   binding.tvReceivedData.post{
                       val scrollAmount = binding.tvReceivedData.layout.getLineTop(binding.tvReceivedData.lineCount) - binding.tvReceivedData.height
                       if (scrollAmount > 0) {
                           binding.tvReceivedData.scrollTo(0, scrollAmount)
                       } else {
                           binding.tvReceivedData.scrollTo(0, 0)
                       }
                   }
               }
            }

            override fun onDataReceivedAnalyzer(device: BluetoothDevice, data: String) {
                if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "milk_analyzer"){
                    binding.tvReceivedData.append("> $data\n")
                    binding.tvReceivedData.post{
                        val scrollAmount = binding.tvReceivedData.layout.getLineTop(binding.tvReceivedData.lineCount) - binding.tvReceivedData.height
                        if (scrollAmount > 0) {
                            binding.tvReceivedData.scrollTo(0, scrollAmount)
                        } else {
                            binding.tvReceivedData.scrollTo(0, 0)
                        }
                    }
                }
            }

            @SuppressLint("MissingPermission")
            override fun onConnectionStatusChanged(device: BluetoothDevice?, connected: Boolean) {
                Log.d("TAG", "Connection status changed: ${device!!.name} is ${if (connected) "Connected" else "Disconnected"}")

                if(connected){

                    runOnUiThread {
                        binding.llDisconnectBtns.visibility = View.VISIBLE
                        binding.tvConnectionTest.visibility = View.GONE
                    }

                }
            }
        })

        bluetoothHelper.registerReceiver()

        bluetoothHelper.stopReadingDataForAllDevices()

        bluetoothHelper.requestBluetoothPermissions(this)

        initView()
        setListeners()
        observeCollectionDownloadRate()
        observeGetMachineDetail()
        observeaddUpdateMilkAnalyzer()
        observeaddUpdateWeightScale()
        observeaddUpdateReceiptPrinter()

        if(CommonUtils.checkInternet(this)){
            getMachineDropdown()
        }else{
            ToastUtils.showNoInternetToast(this)
        }


    }

    private fun getMachineDetails(){

        val map = HashMap<String,String>()
        map["SDID"] = PreferenceUtils.getString(PREF_SD_ID)
        map["MachineType"] = machineType
        collectionViewModel.getMachineDetails(this@ReceiptPrinterActivity,map)

    }

    private fun addUpdateMilkAnalyzer(){

        val map = HashMap<String,String>()
        map["machineId"] = milkAnalyzerList[binding.spinnerAnalyzerModel.searchableSpinner.selectedItemPosition].MilkAnalyzerId.toString()
        map["autoInput"] = if(binding.switchAutoInput.isChecked)  "true" else "false"
        map["bluetooth"] =binding.tvBluetoothDevice.text.toString()
        map["lineEnding"] = ""
        map["UserId"] = PreferenceUtils.getString(PREF_USER_ID)
        map["SDID"] = PreferenceUtils.getString(PREF_SD_ID)
        map["companyId"] = PreferenceUtils.getString(PREF_COMPANY_ID)


        collectionViewModel.addUpdateMilkAnalyzer(this@ReceiptPrinterActivity,map)


    }


    private fun addUpdateWeightScale(){

        val map = HashMap<String,String>()

        map["machineId"] = weighingScaleList[binding.spinnerWeighing.searchableSpinner.selectedItemPosition].WeighingScaleId.toString()
        map["autoInput"] = if(binding.switchAutoInput.isChecked)  "true" else "false"
        map["bluetooth"] =binding.tvBluetoothDevice.text.toString()
        map["lineEnding"] = ""
        map["UserId"] = PreferenceUtils.getString(PREF_USER_ID)
        map["SDID"] = PreferenceUtils.getString(PREF_SD_ID)
        map["companyId"] = PreferenceUtils.getString(PREF_COMPANY_ID)

        collectionViewModel.addUpdateWeightScale(this@ReceiptPrinterActivity,map)


    }

    private fun addUpdateReceiptPrinter(){

        val map = HashMap<String,String>()
        map["AllowPrintReceipt"] = if(binding.switchReceiptPrint.isChecked)  "true" else "false"
        map["bluetooth"] =binding.tvBluetoothDevice.text.toString()
        map["ThermalPrinterType"] = thermalPrinter
        map["PrinterFormat"] = binding.tvPrintFormat.text.toString()
        map["UserId"] = PreferenceUtils.getString(PREF_USER_ID)
        map["SDID"] = PreferenceUtils.getString(PREF_SD_ID)
        map["companyId"] = PreferenceUtils.getString(PREF_COMPANY_ID)
        collectionViewModel.addUpdatReceiptPrinter(this@ReceiptPrinterActivity,map)

    }

    private fun observeaddUpdateWeightScale(){
        collectionViewModel.addUpdateWeightScaleResult.observe(this) { response ->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }else {
                ToastUtils.errorToast(this, response.message)
            }

        }
    }

    private fun observeGetMachineDetail(){

        collectionViewModel.getMachineDetailsResult.observe(this){response->

            if(response.issuccessful){

                if(response.data.isNotEmpty()){

                    if(response.data[0].AutoInput){
                        binding.tvAutoInput.text = upperCaseString(getString(R.string.on))
                        binding.switchAutoInput.isChecked = true

                    }else{
                        binding.tvAutoInput.text = upperCaseString(getString(R.string.off))
                        binding.switchAutoInput.isChecked = false
                    }

                    if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "weighing_scale"){
                        val selectedId = weighingScaleList.indexOfFirst { it.WeighingScaleId == response.data[0].MachineId }

                        if(selectedId >= 0){
                            binding.spinnerWeighing.searchableSpinner.setSelection(selectedId)
                        }
                    }


                    if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "milk_analyzer"){
                        val selectedId = milkAnalyzerList.indexOfFirst {
                            it.MilkAnalyzerId == response.data[0].MachineId
                        }

                        milkAnalyzerList.forEach {
                            if(it.MilkAnalyzerId == response.data[0].MachineId){
                                Log.d(TAG, "Matched Id : ${it.MilkAnalyzerId} ")

                            }
                        }

                        if(selectedId >= 0){
                            binding.spinnerAnalyzerModel.searchableSpinner.setSelection(selectedId)
                        }
                    }

                    if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "receipt_print"){

                        if(response.data[0].AllowReceiptPrinter){
                            binding.tvReceiptPrintLbl.text = upperCaseString(getString(R.string.on))
                            binding.switchReceiptPrint.isChecked = true
                        }else{
                            binding.tvReceiptPrintLbl.text = upperCaseString(getString(R.string.off))
                            binding.switchReceiptPrint.isChecked = false
                        }

                        if(response.data[0].ThermalPrinterType == binding.rbBluetooth.text){
                            binding.rbBluetooth.isChecked = true
                        }else if(response.data[0].ThermalPrinterType == binding.rbUSB.text){
                            binding.rbUSB.isChecked = true
                        }

                        binding.tvBluetoothDevice.text = response.data[0].Bluetooth
                        binding.tvPrintFormat.text = response.data[0].PrinterFormat

                    }

                    binding.tvBluetoothDevice.text = response.data[0].Bluetooth
                }
            }

        }
    }

    private fun observeaddUpdateMilkAnalyzer(){
        collectionViewModel.addUpdateMilkAnalyzerResult.observe(this) { response ->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }

        }
    }
    private fun observeaddUpdateReceiptPrinter(){
        collectionViewModel.addUpdateReceiptResult.observe(this){response->
            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }
    }

    private fun getMachineDropdown(){
        collectionViewModel.getMachineDropdown(this@ReceiptPrinterActivity, HashMap())
    }



    private fun observeCollectionDownloadRate(){
        collectionViewModel.getMachineDropdownResult.observe(this) { response ->

            if(response.issuccessful) {


                if(response.data.weighingScale.isNotEmpty()){

                    weighingScaleList.clear()
                    weighingScaleList.add(0, GetMachineDropdownModel.Data.WeighingScale(getString(R.string.click_to_select),0))
                    weighingScaleList.addAll(response.data.weighingScale)

                    milkAnalyzerList.clear()
                    milkAnalyzerList.add(0, GetMachineDropdownModel.Data.MilkAnalyzer(getString(R.string.click_to_select),0))
                    milkAnalyzerList.addAll(response.data.milkAnalyzer)

                    val weighingScale = weighingScaleList.map { weighingScale -> SearchableSpinnerModel(weighingScale.WeighingScale) }
                    val weighingScaleAdapter = SpinnerAdapter(this,weighingScale)
                    binding.spinnerWeighing.searchableSpinner.adapter = weighingScaleAdapter

                    val milkAnalyzer = milkAnalyzerList.map { milk -> SearchableSpinnerModel(milk.MilkAnalyzer) }
                    val milkAnalyzerAdapter = SpinnerAdapter(this,milkAnalyzer)
                    binding.spinnerAnalyzerModel.searchableSpinner.adapter = milkAnalyzerAdapter

                }


                getMachineDetails()


            }else{
                ToastUtils.errorToast(this,response.message)
            }

        }
    }


    private val mReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context, intent: Intent) {
            val device =
                intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE)
            Toast.makeText(context, "Device" + device!!.address, Toast.LENGTH_SHORT).show()
            Log.d("TAG", "onReceive: Device -> ${device!!.name}")
            selectedDevice = device
            binding.tvBluetoothDevice.text = device.name
        }
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(mReceiver, IntentFilter("android.bluetooth.devicepicker.action.DEVICE_SELECTED"))
    }


    private fun requestBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { // Android 12+ (API 31+)
            val permissions = arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )

            if (!permissions.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }) {
                ActivityCompat.requestPermissions(this, permissions, 1)
            }
        } else { // Android 10+ (API 29+)
            val permissions = arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )

            if (!permissions.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }) {
                ActivityCompat.requestPermissions(this, permissions, 1)
            }
        }
    }

    private fun initView(){
        if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "weighing_scale"){
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.weighing_scale)
        }else if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "milk_analyzer"){
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.milk_analyzer)
        }else if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "receipt_print"){
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.receipt_printer)
        }
    }

    private fun switchListener(switchButton : SwitchButton, textView: TextView){

        switchButton.setOnCheckedChangeListener(object : SwitchButton.OnCheckedChangeListener{
            override fun onCheckedChanged(view: SwitchButton, isChecked: Boolean) {

                if(isChecked){
                    textView.text = upperCaseString(getString(R.string.on))
                }else{
                    textView.text = upperCaseString(getString(R.string.off))

                }

            }
        })
    }

    private fun setListeners(){

        binding.tvPrintFormat.setOnClickListener {
            CommonDialogs.showPrintFormatDialog(this,object : PrinterSelectListener{
                override fun onSelectPrinter(dialog: Dialog, value: String) {
                    binding.tvPrintFormat.text = value
                }
            })
        }

        binding.rgPrinter.setOnCheckedChangeListener { _, checkedId ->
            val selectedRadioButton = findViewById<RadioButton>(checkedId)
            thermalPrinter = selectedRadioButton?.text.toString() ?: ""
        }

        binding.tvDisconnect.setOnClickListener {
            bluetoothHelper.stopReadingDataForAllDevices()
            bluetoothHelper.unregisterReceiver()
            for (device in bluetoothHelper.selectedDevices){
                bluetoothHelper.disconnectDevice(device)
            }
            binding.llDisconnectBtns.visibility = View.GONE
            binding.tvConnectionTest.visibility  = View.VISIBLE

        }

        binding.tvZeroTare.setOnClickListener {
            for (device in bluetoothHelper.selectedDevices){
                bluetoothHelper.sendData(device,"T")
            }
        }

        switchListener(binding.switchAutoInput,binding.tvAutoInput)
        switchListener(binding.switchReceiptPrint,binding.tvReceiptPrintLbl)

        binding.tvWeighingScale.setOnClickListener {
            binding.spinnerWeighing.searchableSpinner.performClick()
        }

        binding.spinnerWeighing.searchableSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                if (position > 0) { // Ignore default "Select Weighing Scale"
                    val selectedItem = weighingScaleList[position].WeighingScale
//                    binding.tvWeighingScale.text = selectedItem
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }
        }

        binding.spinnerAnalyzerModel.searchableSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                if (position > 0) { // Ignore default "Select Weighing Scale"
                    val selectedItem = milkAnalyzerList[position].MilkAnalyzer
//                    binding.tvWeighingScale.text = selectedItem
                    PreferenceUtils.saveString(PREF_ANALYZER_FORMAT_SELECTED,selectedItem)
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }
        }


        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.tvBluetoothDevice.setOnClickListener {

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 100)
            } else {
                startActivity( Intent("android.bluetooth.devicepicker.action.LAUNCH")
                    .putExtra("android.bluetooth.devicepicker.extra.NEED_AUTH", false)
                    .putExtra("android.bluetooth.devicepicker.extra.FILTER_TYPE", 0)
                    .putExtra("android.bluetooth.devicepicker.extra.LAUNCH_PACKAGE","com.example.ankit2.controllerapp1")
                    .putExtra("android.bluetooth.devicepicker.extra.DEVICE_PICKER_LAUNCH_CLASS","com.example.ankit2.controllerapp1.Fragment1")
                    .setFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS));
            }

        }

        binding.tvConnectionTest.setOnClickListener {

            if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "receipt_print"){
//                val deviceName = PreferenceUtils.getString(PREF_THERMAL_PRINTER_DEVICE_NAME)
//                val pairedDevices: Set<BluetoothDevice>? = bluetoothHelper.bluetoothAdapter?.bondedDevices
//                val printerDevice: BluetoothDevice? = pairedDevices?.find { it.name == deviceName }
//
//                if (printerDevice != null) {
//                    bluetoothHelper.connectToPrinter(printerDevice, isShowDialog = true)
//
//
//
//                } else {
//                    Toast.makeText(this, "Printer not found. Pair it first!", Toast.LENGTH_SHORT).show()
//                }

                BluetoothHelper.connectToPrinter(this,PreferenceUtils.getString(
                    PREF_THERMAL_PRINTER_DEVICE_NAME),isShowDialog = true,object : BluetoothHelper.BluetoothListener{
                    override fun onDeviceSelected(device: BluetoothDevice) {

                    }

                    override fun onConnectionStatusChanged(
                        device: BluetoothDevice?,
                        connected: Boolean
                    ) {
                        if(connected){
                            binding.tvConnectionTest.visibility = View.GONE
                            binding.llDisconnectBtns.visibility = View.VISIBLE
                        }
                    }

                    override fun onDataReceivedAnalyzer(device: BluetoothDevice, data: String) {

                    }

                    override fun onDataReceived(device: BluetoothDevice, data: String) {

                    }
                })

            }else{
                if(selectedDevice == null){
                    Toast.makeText(this, "Please select device", Toast.LENGTH_SHORT).show()
                }else{

                    bluetoothHelper.connectToDevices(true)

                }
            }

        }

        binding.btnSave.setOnClickListener {

            if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "weighing_scale"){
                PreferenceUtils.saveBoolean(AppConstants.PREF_WEIGHING_SCALE_SAVE,true)

                try {
                    if(binding.switchAutoInput.isChecked){
                        PreferenceUtils.saveBoolean(AppConstants.PREF_WEIGHING_AUTO_INPUT,binding.switchAutoInput.isChecked)
                        PreferenceUtils.saveString(AppConstants.PREF_WEIGHING_SCALE_DEVICE_ID,selectedDevice!!.address)
                        PreferenceUtils.saveString(AppConstants.PREF_WEIGHING_SCALE_DEVICE_NAME,selectedDevice!!.name)
                    }else{
                        PreferenceUtils.removeKey(AppConstants.PREF_WEIGHING_AUTO_INPUT)
                        PreferenceUtils.removeKey(AppConstants.PREF_WEIGHING_SCALE_DEVICE_ID)
                        PreferenceUtils.removeKey(AppConstants.PREF_WEIGHING_SCALE_DEVICE_NAME)
                    }
                }catch (ex : Exception){
                    Log.d(TAG, "setListeners Ex : ${ex.message}")
                }

                if(CommonUtils.checkInternet(this)){
                    addUpdateWeightScale()
                }else{
                    ToastUtils.showNoInternetToast(this)
                }


            }else if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "milk_analyzer"){
                PreferenceUtils.saveBoolean(AppConstants.PREF_ANALYZER_SCALE_SAVE,true)
                try {
                    if(binding.switchAutoInput.isChecked){
                        PreferenceUtils.saveBoolean(AppConstants.PREF_ANALYZER_AUTO_INPUT,binding.switchAutoInput.isChecked)
                        PreferenceUtils.saveString(AppConstants.PREF_ANALYZER_SCALE_DEVICE_ID,selectedDevice!!.address)
                        PreferenceUtils.saveString(AppConstants.PREF_ANALYZER_SCALE_DEVICE_NAME,selectedDevice!!.name)
                    }else{
                        PreferenceUtils.removeKey(AppConstants.PREF_ANALYZER_AUTO_INPUT)
                        PreferenceUtils.removeKey(AppConstants.PREF_ANALYZER_SCALE_DEVICE_ID)
                        PreferenceUtils.removeKey(AppConstants.PREF_ANALYZER_SCALE_DEVICE_NAME)
                    }
                }catch (ex : Exception){
                    Log.d(TAG, "setListeners Exception : ${ex.message}")
                }

                if(CommonUtils.checkInternet(this)){
                    addUpdateMilkAnalyzer()
                }else{
                    ToastUtils.showNoInternetToast(this)
                }

            }else if(PreferenceUtils.getString(PREF_TYPE_UPDATE_COLLECTION_POPUP) == "receipt_print"){

               try {
                   if(binding.switchReceiptPrint.isChecked){
                       PreferenceUtils.saveBoolean(AppConstants.PREF_THERMAL_PRINTER_AUTO_ON,binding.switchReceiptPrint.isChecked)
                       PreferenceUtils.saveString(AppConstants.PREF_THERMAL_PRINTER_DEVICE_ID,selectedDevice!!.address)
                       PreferenceUtils.saveString(AppConstants.PREF_THERMAL_PRINTER_DEVICE_NAME,selectedDevice!!.name)
                   }else{
                       PreferenceUtils.removeKey(AppConstants.PREF_THERMAL_PRINTER_AUTO_ON)
                       PreferenceUtils.removeKey(AppConstants.PREF_THERMAL_PRINTER_DEVICE_ID)
                       PreferenceUtils.removeKey(AppConstants.PREF_THERMAL_PRINTER_DEVICE_NAME)
                   }
               }catch (ex : Exception){
                   Timber.e("Receipt Print Exception : ${ex.message}")
               }

                if(CommonUtils.checkInternet(this)){
                    addUpdateReceiptPrinter()
                }else{
                    ToastUtils.showNoInternetToast(this)
                }

            }

        }

    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            bluetoothHelper.unregisterReceiver()
            bluetoothHelper.stopReadingDataForAllDevices()
        }catch (ex : Exception){
            Timber.v("onDestroy : ${ex.message}")
        }

    }
}
