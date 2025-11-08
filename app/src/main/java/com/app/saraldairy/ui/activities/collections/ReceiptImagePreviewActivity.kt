package com.app.saraldairy.ui.activities.collections

import BluetoothHelper
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityReceiptImagePreviewBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.utils.AppConstants.Companion.PREF_THERMAL_PRINTER_DEVICE_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_THERMAL_PRINTER_DEVICE_NAME
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils


class ReceiptImagePreviewActivity : BaseActivity() {

    private lateinit var binding: ActivityReceiptImagePreviewBinding
    private var imagePath: String = ""
    private lateinit var bluetoothHelper: BluetoothHelper
    private var bitmap:Bitmap? = null
    private var printData = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReceiptImagePreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){

            imagePath = intent.getStringExtra("image_path").toString() ?: ""
            printData = intent.getStringExtra("print_report_text_data").toString() ?: ""
            Log.d("TAG", "Print Data : $printData")

        }

        initBluetooth()
        initView()
        setListeners()
    }

    @SuppressLint("MissingPermission")
    private fun initBluetooth(){
        bluetoothHelper = BluetoothHelper(this,object :BluetoothHelper.BluetoothListener{
            override fun onDeviceSelected(device: BluetoothDevice) {

            }

            override fun onDataReceivedAnalyzer(device: BluetoothDevice, data: String) {

            }

            override fun onConnectionStatusChanged(device: BluetoothDevice?, connected: Boolean) {

            }

            override fun onDataReceived(device: BluetoothDevice, data: String) {

            }
        })

        bluetoothHelper.registerReceiver()

//        bluetoothHelper.connectToStoreDevice(PreferenceUtils.getString(
//            PREF_THERMAL_PRINTER_DEVICE_ID),isVisibleDialog = true)
//        bluetoothHelper.connectToDevices(true)
        BluetoothHelper.connectToPrinter(this,PreferenceUtils.getString(PREF_THERMAL_PRINTER_DEVICE_NAME),false,object : BluetoothHelper.BluetoothListener{

            override fun onDeviceSelected(device: BluetoothDevice) {

            }

            override fun onConnectionStatusChanged(device: BluetoothDevice?, connected: Boolean) {

            }

            override fun onDataReceivedAnalyzer(device: BluetoothDevice, data: String) {

            }

            override fun onDataReceived(device: BluetoothDevice, data: String) {

            }
        })

//        val deviceName = PreferenceUtils.getString(PREF_THERMAL_PRINTER_DEVICE_NAME)
//        val pairedDevices: Set<BluetoothDevice>? = bluetoothHelper.bluetoothAdapter?.bondedDevices
//        val printerDevice: BluetoothDevice? = pairedDevices?.find { it.name == deviceName }
//
//        if (printerDevice != null) {
//            bluetoothHelper.connectToPrinter(printerDevice, isShowDialog = true)
//        } else {
//            Toast.makeText(this, "Printer not found. Pair it first!", Toast.LENGTH_SHORT).show()
//        }

//        bluetoothHelper.stopReadingDataForAllDevices()

        bluetoothHelper.requestBluetoothPermissions(this)
        Log.d("TAG", "setListeners : ${PreferenceUtils.getString(PREF_THERMAL_PRINTER_DEVICE_NAME)} ")
    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.collection_print)
        binding.layoutToolbar.ivPrint.visibility = View.VISIBLE

        if (imagePath != null) {
            bitmap = BitmapFactory.decodeFile(imagePath)
            binding.ivPrintPreview.setImageBitmap(bitmap)
        }

    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.layoutToolbar.ivPrint.setOnClickListener {
            BluetoothHelper.sendTextToPrinter(printData)

//            bluetoothHelper.sendTextToPrinter(printData)

//            if(bitmap != null){
//                printBitmap(bitmap)
//            }else{
//                ToastUtils.errorToast(this, "No image found")
//            }
        }

    }

    private fun printBitmap(bitmap: Bitmap?){
        val deviceName = PreferenceUtils.getString(PREF_THERMAL_PRINTER_DEVICE_NAME)
        Log.d("TAG", "Pref Printer Name : $deviceName")

//        BluetoothHelper.connectToPrinter(this,deviceName)

    }
}
