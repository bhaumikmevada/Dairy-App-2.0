package com.app.saraldairy.ui.activities.collections

import BluetoothHelper
import android.app.DatePickerDialog
import android.app.Dialog
import android.app.ProgressDialog
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.os.Environment
import android.preference.Preference
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.view.ContextThemeWrapper
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.DairyApp
import com.app.saraldairy.R
import com.app.saraldairy.config.getShiftMessage
import com.app.saraldairy.config.settingDbCollectionTypeVisibility
import com.app.saraldairy.config.settingDbMilkTypeConfig
import com.app.saraldairy.databinding.ActivityCollectionsBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.LoginActivity
import com.app.saraldairy.ui.activities.center_info.CenterInfoActivity
import com.app.saraldairy.ui.activities.collections.model.GetFarmerCollectionModel
import com.app.saraldairy.ui.adapters.CollectionListAdapter
import com.app.saraldairy.ui.adapters.FarmerListAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.PREF_CATEL_TYPE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SHIFT_TYPE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_TYPE_UPDATE_COLLECTION_POPUP
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_WEIGHING_CONNECT_CLICKED
import com.app.saraldairy.utils.AppConstants.Companion.TYPE_COLLECTION_SETTING_POPUP
import com.app.saraldairy.utils.CommonDialogs
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.ConfirmAlertDialogListener
import com.app.saraldairy.utils.PermissionUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.PrinterSelectListener
import com.app.saraldairy.utils.ToastUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.Timer

class CollectionsActivity : BaseActivity() {
    private lateinit var binding : ActivityCollectionsBinding
    var selectedDate = ""
    var collectionList : ArrayList<GetFarmerCollectionModel.Data.Collection> = arrayListOf()
    private lateinit var collectionAdapter : CollectionListAdapter
    private var collectionModel : GetFarmerCollectionModel? = null
    private lateinit var bluetoothHelper: BluetoothHelper
    private var isMorningSelected = false
    private var isEveningSelected = false
    private var isCowSelected = false
    private var isBuffaloSelected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionsBinding.inflate(layoutInflater)
        setContentView(binding.root)


        initView()
        initBluetooth()
        setListeners()
        observeGetFarmerCollection()
        observeRateReCalculation()
    }

    private fun initBluetooth(){
        bluetoothHelper = BluetoothHelper(this,object : BluetoothHelper.BluetoothListener{
            override fun onDeviceSelected(device: BluetoothDevice) {

            }

            override fun onConnectionStatusChanged(device: BluetoothDevice?, connected: Boolean) {

            }

            override fun onDataReceived(device: BluetoothDevice, data: String) {

            }

            override fun onDataReceivedAnalyzer(device: BluetoothDevice, data: String) {

            }
        })
    }

    private fun viewMenuRights() : String{
        return DairyApp.appDatabase.menuRightDao().getMenuRights(getString(R.string.menu_right_collection_view))
    }

    override fun onResume() {
        super.onResume()

        if(viewMenuRights() == "0"){
            if(CommonUtils.checkInternet(this)){
                getFarmerCollection()
            }else{
                ToastUtils.showNoInternetToast(this)
            }
        }

    }

    private fun getFarmerCollection(){

        var milkType = "B,C"
        var shift = "M,E"

        if(isCowSelected){
            milkType = "C"
        }
        if(isBuffaloSelected){
            milkType = "B"
        }
        if(isMorningSelected) {
            shift = "M"
        }
        if(isEveningSelected) {
            shift = "E"
        }
        if(isMorningSelected && isEveningSelected) {
            shift = "M,E"
        }
        if(isCowSelected && isBuffaloSelected) {
            milkType = "B,C"
        }

        val map = HashMap<String,String>()
        map["SDID"] = PreferenceUtils.getString(PREF_SD_ID)
        map["CollectionDate"] = CommonUtils.getFormattedDate(binding.tvDate.text.toString(),
            "dd-MM-yyyy","yyyy-MM-dd")
        map["CollectionShift"] = shift
        map["cattleType"] = milkType

        collectionViewModel.getFarmerCollection(this,map)
    }

    private fun observeRateReCalculation(){
        collectionViewModel.rateReCalculationResult.observe(this){response->

            if(response.issuccessful){

                ToastUtils.successToast(this@CollectionsActivity,response.message)

            }else{
                ToastUtils.errorToast(this@CollectionsActivity,response.message)
            }
        }
    }
    private fun observeGetFarmerCollection(){
        collectionViewModel.getFarmerCollectionList.observe(this){response->
            if(response.issuccessful){

                collectionModel = response

                if(response.data.collections.isNotEmpty()){
                    lifecycleScope.launch(Dispatchers.IO) {
                        collectionList.clear()
                        collectionList.addAll(response.data.collections)

                        withContext(Dispatchers.Main){
                            collectionAdapter = CollectionListAdapter(this@CollectionsActivity,collectionList)
                            val sortedList = response.data.collections.sortedBy { farmer ->
                                farmer.FarmerCode.toIntOrNull() ?: 0
                            }
                            collectionAdapter.updateFarmers(sortedList)
                            binding.rvCollection.visibility = View.VISIBLE
                            binding.tvNoDataFound.visibility = View.GONE
                            binding.rvCollection.adapter = collectionAdapter
                            collectionAdapter.notifyDataSetChanged()
                        }
                    }
                }else{
                    binding.rvCollection.visibility = View.GONE
                    binding.tvNoDataFound.visibility = View.VISIBLE
                    collectionList.clear()
                    binding.rvCollection.adapter = collectionAdapter
                    collectionAdapter.notifyDataSetChanged()
                }

                if(response.data.stats.isNotEmpty()){
                    binding.tvAccepted.text = response.data.stats[0].Accepted
                    binding.tvPresent.text = response.data.stats[0].Present
                    binding.tvAbsent.text = response.data.stats[0].Absent
                    binding.tvActive.text = response.data.stats[0].Active
//                    binding.tvFat.text = CommonUtils.mathRound(response.data.stats[0].Fat)
//                    binding.tvSnf.text = CommonUtils.mathRound(response.data.stats[0].SNF)
//                    binding.tvRate.text = CommonUtils.mathRound(response.data.stats[0].Rate)
//                    binding.tvLiter.text = CommonUtils.mathRound(response.data.stats[0].Liter)
//                    binding.tvAmount.text = CommonUtils.mathRound(response.data.stats[0].TotalAmount)
//                    binding.tvFat.text = response.data.stats[0].Fat
//                    binding.tvSnf.text = response.data.stats[0].SNF
                    binding.tvClr.text = "0.0"
                    binding.tvFat.text = response.data.stats[0].Fat
                    binding.tvSnf.text = response.data.stats[0].SNF
                    binding.tvRate.text = response.data.stats[0].Rate
                    binding.tvLiter.text = response.data.stats[0].Liter
                    binding.tvAmount.text = response.data.stats[0].TotalAmount
                }

            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }
    }

    private fun initView(){

        settingDbCollectionTypeVisibility(this,binding.llSnf,binding.llCLR)
        settingDbMilkTypeConfig(this,binding.llCow,binding.llBuffaloFilter)
        if(!binding.llCow.isEnabled) binding.tvCow.setTextColor(getColor(R.color.color7E7E7E))
        if(!binding.llBuffaloFilter.isEnabled) binding.tvBuffalo.setTextColor(getColor(R.color.color7E7E7E))


        if(getShiftMessage().isNotEmpty()){
            binding.tvShiftValidate.visibility = View.VISIBLE
            binding.tvShiftValidate.text = getShiftMessage()
        }

        val addMenuRights = DairyApp.appDatabase.menuRightDao().getMenuRights(getString(R.string.menu_right_collection_add))

        if(addMenuRights == "1"){
            binding.layoutToolbar.ivAdd.visibility = View.VISIBLE
        }else{
            binding.layoutToolbar.ivAdd.visibility = View.GONE
        }

        if(viewMenuRights() == "0"){
            binding.rvCollection.visibility = View.VISIBLE
            binding.tvNoDataFound.visibility = View.GONE
        }else{
            binding.rvCollection.visibility = View.GONE
            binding.tvNoDataFound.text = getString(R.string.access_not_found)
        }

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.collection)
        binding.layoutToolbar.ivPopup.visibility = View.VISIBLE

        binding.rvCollection.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.rvCollection.setHasFixedSize(true)
        binding.rvCollection.setItemViewCacheSize(20)
        binding.rvCollection.isNestedScrollingEnabled = false
        collectionAdapter = CollectionListAdapter(this,collectionList)

//        setMilkTypeSelected(binding.llCow,binding.tvCow,true)
//        setEffectiveShiftSelected(binding.llMorningFilter,binding.tvMorning,true)
        selectedDate = CommonUtils.getFormattedDate(currentDate,"yyyy-dd-MM","yyyy-MM-dd")
        binding.tvDate.text = CommonUtils.getFormattedDate(currentDate, "yyyy-MM-dd", "dd-MM-yyyy")

        if(PermissionUtils.isStoragePermissionGranted(this)){

        }else{
            PermissionUtils.requestStoragePermission(this)
        }

    }

    private fun generatePrintReportText() : String{

        val adapter = binding.rvCollection.adapter as CollectionListAdapter
        val itemCount = adapter.itemCount
        val sb = StringBuilder()

        sb.append(BluetoothHelper.centerText("** ${PreferenceUtils.getString(PREF_COMPANY_NAME)} ** \n",32))
        sb.append(BluetoothHelper.centerText("** DAILY MILK REPORT **",0))
        sb.append("--------------------------------\n")
        val currentDate = if (itemCount > 0) CommonUtils.getFormattedDate(adapter.getItem(0).DumpDate,"yyyy-MM-dd","dd MMMM yyyy") else
            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val shift = if (itemCount > 0) adapter.getItem(0).Shift else "MORNING/EVENING"
        val cattleType = if (itemCount > 0) adapter.getItem(0).CattelType else "\t COW/BUFFALO"
        val shiftLine = String.format("%-22s %s", "$currentDate  $shift", cattleType)
        sb.append(shiftLine).append("\n")
        sb.append("--------------------------------\n")

        var totalLiters = 0.0
        var totalAmount = 0.0
        var avgFat = 0.0
        var avgSNF = 0.0

        for (i in 0 until itemCount) {
            val item = adapter.getItem(i)

            sb.append("${item.FarmerCode}   FAT:${String.format("%.1f", item.Fat)} ")
            sb.append("SNF:${String.format("%.1f", item.SNF)} CLR:${String.format("%.1f", 0.0)}\n")

            sb.append("L: ${String.format("%.2f", item.weightLiter)} ")
            sb.append("R:${String.format("%.2f", item.Rate)} AMT: ${String.format("%.2f", item.TotalAmount)}\n")

            sb.append("-".repeat(35)).append("\n")

            totalLiters += item.weightLiter
            totalAmount += item.TotalAmount
            avgFat += item.Fat
            avgSNF += item.SNF
        }

        val avgFatValue = if (itemCount > 0) avgFat / itemCount else 0.0
        val avgSNFValue = if (itemCount > 0) avgSNF / itemCount else 0.0

        sb.append("TOTAL   FAT:${String.format("%.1f", avgFatValue)} ")
        sb.append("SNF:${String.format("%.1f", avgSNFValue)} CLR:0.0\n")

        sb.append("Total Liter: ${String.format("%.2f", totalLiters)} L\n")
        sb.append("Total Amount: ${String.format("%.2f", totalAmount)} \n")
        sb.append("--------------------------------\n")
        sb.append(BluetoothHelper.centerText("<<<<< THANK YOU >>>>>\n\n",32))

        return sb.toString()

    }

    private fun createTextReportScreenshot(): Bitmap {
        val adapter = binding.rvCollection.adapter as CollectionListAdapter
        val itemCount = adapter.itemCount

        // Adjustable parameters
        val lineHeight = 60           // Increased for larger text
        val padding = 40              // Padding from edges
        val headerTextSize = 40f      // Header font size
        val itemTextSize = 50f        // Much larger font size for items and footer
        val bitmapWidth = 1200        // Increased width for larger text

        // Calculate total lines for height
        val linesPerItem = 3          // 2 lines of data + 1 separator
        val headerLines = 3
        val footerLines = 5
        val totalLines = headerLines + (itemCount * linesPerItem) + footerLines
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
            textSize = itemTextSize   // Larger font size
            typeface = Typeface.MONOSPACE
        }

        // Log to verify sizes (for debugging)
        Log.d("TextSize", "Header Size: $headerTextSize, Item Size: $itemTextSize")

        // Calculate starting yOffset to center content vertically
        val verticalPadding = (bitmapHeight - contentHeight) / 2
        var yOffset = verticalPadding.toFloat()

        // Helper function to center text horizontally
        fun drawCenteredText(text: String, y: Float, paint: Paint) {
            val textWidth = paint.measureText(text)
            val x = (bitmapWidth - textWidth) / 2
            canvas.drawText(text, x, y, paint)
        }

        // Header (using headerPaint)
        drawCenteredText(PreferenceUtils.getString(PREF_COMPANY_NAME), yOffset, headerPaint)
        yOffset += lineHeight
        drawCenteredText("DAILY COLLECTION REPORT", yOffset, headerPaint)
        yOffset += lineHeight
        val currentDate = if (itemCount > 0) adapter.getItem(0).DumpDate else SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val shift = if (itemCount > 0) adapter.getItem(0).Shift else "MORNING/EVENING"
        drawCenteredText("$currentDate  $shift", yOffset, headerPaint)
        yOffset += lineHeight

        // Items (using itemPaint for larger text)
        var totalLiters = 0.0
        var totalAmount = 0.0
        var avgFat = 0.0
        var avgSNF = 0.0

        drawCenteredText("-".repeat(35), yOffset, itemPaint)
        yOffset += lineHeight * 2

        for (i in 0 until itemCount) {
            val item = adapter.getItem(i)

            val line1 = "${item.FarmerCode}   FAT:${String.format("%.1f", item.Fat)} " +
                    "SNF:${String.format("%.1f", item.SNF)} CLR:${String.format("%.1f", 0.0)}"
            drawCenteredText(line1, yOffset, itemPaint)
            yOffset += lineHeight

            val line2 = "L: ${String.format("%.2f", item.weightLiter)} " +
                    "R:${String.format("%.2f", item.Rate)} AMT: ${String.format("%.2f", item.TotalAmount)}"
            drawCenteredText(line2, yOffset, itemPaint)
            yOffset += lineHeight

            drawCenteredText("-".repeat(35), yOffset, itemPaint)
            yOffset += lineHeight

            totalLiters += item.weightLiter
            totalAmount += item.TotalAmount
            avgFat += item.Fat
            avgSNF += item.SNF
        }

        // Footer (using itemPaint for larger text)
        val avgFatValue = if (itemCount > 0) avgFat / itemCount else 0.0
        val avgSNFValue = if (itemCount > 0) avgSNF / itemCount else 0.0
        val totalLine = "TOTAL   FAT:${String.format("%.1f", avgFatValue)} SNF:${String.format("%.1f", avgSNFValue)} CLR:0.0"
        drawCenteredText(totalLine, yOffset, itemPaint)
        yOffset += lineHeight * 2

        drawCenteredText("Total Liter: ${String.format("%.2f", totalLiters)} L", yOffset, itemPaint)
        yOffset += lineHeight
        drawCenteredText("Total Amount: ${String.format("%.2f", totalAmount)} ₹", yOffset, itemPaint)
        yOffset += lineHeight
        drawCenteredText("-".repeat(35), yOffset, itemPaint)
        yOffset += lineHeight
        drawCenteredText("THANK YOU!", yOffset, itemPaint)

        return bitmap
    }

    private fun saveImage(bitmap: Bitmap): String {
        val filename = "DairyReport_${System.currentTimeMillis()}.png"
        val directory = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "DairyReports")

        if (!directory.exists()) {
            directory.mkdirs() // Create directory if it doesn't exist
        }

        val file = File(directory, filename)
        return try {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) // Save as PNG
            }
            file.absolutePath // Return saved file path
        } catch (e: IOException) {
            e.printStackTrace()
            ""
        }
    }

    private fun setListeners(){

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                collectionAdapter.filterList(s.toString())
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }
        })

        binding.tvDate.setOnClickListener {

            if(viewMenuRights() == "0"){
                CommonDialogs.showDatePickerDialog(this,binding.tvDate.text.toString(),
                    onDateSelected = {selectedDates ->
                        binding.tvDate.text = selectedDates
                        selectedDate = CommonUtils.getFormattedDate(selectedDates,"yyyy-MM-dd","yyyy-MM-dd")

                        if(CommonUtils.checkInternet(this)){
                            getFarmerCollection()
                        }else{
                            ToastUtils.showNoInternetToast(this)
                        }

                    })
            }

//            val calender = Calendar.getInstance()
//            val year = calender.get(Calendar.YEAR)
//            val month = calender.get(Calendar.MONTH)
//            val day = calender.get(Calendar.DAY_OF_MONTH)
//
//            val dpd = DatePickerDialog(this,R.style.DatePickerTheme, DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
//
//                val dateStr = "$year-${(monthOfYear+1)}-$dayOfMonth"
//                binding.tvDate.setText(CommonUtils.getFormattedDate(dateStr,"yyyy-MM-dd","dd-MM-yyyy"))
//
//                selectedDate = CommonUtils.getFormattedDate(dateStr,"yyyy-MM-dd","yyyy-MM-dd")
//
//
//                if(CommonUtils.checkInternet(this)){
//                    getFarmerCollection()
//                }else{
//                    ToastUtils.showNoInternetToast(this)
//                }
//
//            }, year, month, day)
//
//            dpd.show()
        }

        binding.llCow.setOnClickListener {
//            setMilkTypeSelected(binding.llCow,binding.tvCow,true)
//            setMilkTypeSelected(binding.llBuffaloFilter,binding.tvBuffalo,false)
            isCowSelected = !isCowSelected
            setMilkTypeSelected(binding.llCow,binding.tvCow,isCowSelected)
            if(CommonUtils.checkInternet(this)){
                getFarmerCollection()
            }else{
                ToastUtils.showNoInternetToast(this)
            }
        }

        binding.llBuffaloFilter.setOnClickListener {

//            setMilkTypeSelected(binding.llCow,binding.tvCow,false)
//            setMilkTypeSelected(binding.llBuffaloFilter,binding.tvBuffalo,true)
            isBuffaloSelected = !isBuffaloSelected
            setMilkTypeSelected(binding.llBuffaloFilter,binding.tvBuffalo,isBuffaloSelected)

            if(CommonUtils.checkInternet(this)){
                getFarmerCollection()
            }else{
                ToastUtils.showNoInternetToast(this)
            }

        }

        binding.llMorningFilter.setOnClickListener {
//            setEffectiveShiftSelected(binding.llMorningFilter,binding.tvMorning,true)
//            setEffectiveShiftSelected(binding.llEveningFilter,binding.tvEvening,false)
            isMorningSelected = !isMorningSelected
            setEffectiveShiftSelected(binding.llMorningFilter,binding.tvMorning,isMorningSelected)
            if(CommonUtils.checkInternet(this)){
                getFarmerCollection()
            }else{
                ToastUtils.showNoInternetToast(this)
            }
        }

        binding.llEveningFilter.setOnClickListener {
//            setEffectiveShiftSelected(binding.llMorningFilter,binding.tvMorning,false)
//            setEffectiveShiftSelected(binding.llEveningFilter,binding.tvEvening,true)
            isEveningSelected = !isEveningSelected
            setEffectiveShiftSelected(binding.llEveningFilter,binding.tvEvening,isEveningSelected)
            if(CommonUtils.checkInternet(this)){
                getFarmerCollection()
            }else{
                ToastUtils.showNoInternetToast(this)
            }
        }

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.layoutToolbar.ivAdd.setOnClickListener {
            if(PermissionUtils.isStoragePermissionGranted(this)){
                PreferenceUtils.removeKey(PREF_TYPE_UPDATE_COLLECTION_POPUP)
                startActivity(Intent(this,UpdateCollectionActivity::class.java)
                    .putExtra("type","add"))
            }else{
                PermissionUtils.requestStoragePermission(this)
            }
        }

        binding.layoutToolbar.ivPopup.setOnClickListener {
            val popupMenu = PopupMenu(this,it)
            val inflater = popupMenu.menuInflater
            inflater.inflate(R.menu.collection_menu, popupMenu.menu)
            popupMenu.show()

            popupMenu.setOnMenuItemClickListener {

                when(it.itemId){
                    R.id.menuCollectionAdjustment -> {
                        startActivity(Intent(this,CollectionAdjustmentActivity::class.java))
                    }
                    R.id.menuCollectionPrint ->{
//                        CommonDialogs.showPrinterDialog(this,object : PrinterSelectListener {
//                            override fun onSelectPrinter(dialog: Dialog, value: String) {
//                                Toast.makeText(this@CollectionsActivity, value, Toast.LENGTH_SHORT).show()
//                            }
//                        })

//                        val bitmap = getRecyclerViewScreenshot(binding.rvCollection, binding.llBottomCalculate)


                        if (intent != null) {
                            val progressDialog = ProgressDialog(this@CollectionsActivity).apply {
                                setMessage("Generating Report...")
                                setCancelable(false)
                                show()
                            }

                            lifecycleScope.launch(Dispatchers.IO) {
                                val bitmap = createTextReportScreenshot()
                                val imagePath = saveImage(bitmap)

                                withContext(Dispatchers.Main) {
                                    progressDialog.dismiss() // Hide loading dialog

                                    val reportData = generatePrintReportText() ?: "No Data Available"
                                    val intent = Intent(this@CollectionsActivity, ReceiptImagePreviewActivity::class.java).apply {
                                        putExtra("image_path", imagePath)
                                        putExtra("print_report_text_data", reportData)
                                    }
                                    startActivity(intent)
                                }
                            }
                        }


                    }
                    R.id.menuUpdateCollectionRate ->{
                        CommonUtils.showCustomConfirmDialog(this, title = getString(R.string.rate_chart_update),
                            message = getString(R.string.rate_chart_update_msg),
                            cancelText = getString(R.string.yes),
                            okText = getString(R.string.no), listener = object :
                                ConfirmAlertDialogListener {
                                override fun onCancel() {

                                    if(CommonUtils.checkInternet(this@CollectionsActivity)){

                                        val map = HashMap<String,String>()
                                        map["societyId"] = PreferenceUtils.getString(PREF_SD_ID)
                                        map["fromDate"] = CommonUtils.getFormattedDate(CommonUtils.getCurrentDateTime(outputFormat = "dd-MM-yyyy"),
                                            "dd-MM-yyyy","yyyy-MM-dd")
                                        map["toDate"] = CommonUtils.getFormattedDate(CommonUtils.getCurrentDateTime(outputFormat = "dd-MM-yyyy"),
                                            "dd-MM-yyyy","yyyy-MM-dd")
                                        map["companyId"] = PreferenceUtils.getString(PREF_COMPANY_ID)
                                        map["userId"] = PreferenceUtils.getString(PREF_USER_ID)

                                        collectionViewModel.rateRecCalculation(this@CollectionsActivity,map)

                                    }else{
                                        ToastUtils.showNoInternetToast(this@CollectionsActivity)
                                    }
                                }

                                override fun onOk() {


                                }
                            })
                    }
                    R.id.menuCollectionSettings -> {
                        startActivity(Intent(this, CenterInfoActivity::class.java)
                            .putExtra("center_sd_id",PreferenceUtils.getString(PREF_SD_ID))
                            .putExtra(TYPE_COLLECTION_SETTING_POPUP,"collection_popup"))
                    }
                    R.id.menuImportFarmer->{
                        startActivity(Intent(this,FarmerImportActivity::class.java))
                    }
                    R.id.menuDailyCollectionSheet ->{
                        startActivity(Intent(this,DailyCollectionSheetActivity::class.java))
                    }
                    R.id.menuShortByFarmerCode ->{

                        collectionList.sortBy {
                            it.FarmerId
                        }

                        collectionList.forEach {
                            Timber.d("sort","${it.FarmerCode} , Name : ${it.Farmer}")
                        }
                        binding.rvCollection.adapter?.notifyDataSetChanged()

                    }
                    R.id.menuShortByTime ->{
                        collectionList.sortBy {
                            it.DumpDate
                        }
                        binding.rvCollection.adapter?.notifyDataSetChanged()
                    }
                }
                true

            }
        }

    }
}