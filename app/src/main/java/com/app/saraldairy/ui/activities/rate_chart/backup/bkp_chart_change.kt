//package com.app.saraldairy.ui.activities.rate_chart
//
//import android.annotation.SuppressLint
//import android.app.DatePickerDialog
//import android.app.Dialog
//import android.content.ContentResolver
//import android.content.Context
//import android.content.Intent
//import android.graphics.Color
//import android.graphics.drawable.ColorDrawable
//import android.net.Uri
//import android.os.Build
//import android.os.Bundle
//import android.os.Environment
//import android.provider.Settings
//import android.util.Log
//import android.view.Gravity
//import android.view.View
//import android.view.ViewGroup
//import android.view.WindowManager
//import android.widget.AdapterView
//import android.widget.RadioButton
//import android.widget.TableRow
//import android.widget.TextView
//import android.widget.Toast
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.appcompat.app.AppCompatActivity
//import androidx.core.app.ActivityCompat
//import androidx.core.content.ContextCompat
//import androidx.lifecycle.lifecycleScope
//import androidx.recyclerview.widget.LinearLayoutManager
//import com.app.saraldairy.R
//import com.app.saraldairy.databinding.ActivityChangeRateChartBinding
//import com.app.saraldairy.databinding.DialogRateStepsBinding
//import com.app.saraldairy.databinding.LayoutTableCellBinding
//import com.app.saraldairy.models.RateChartFormatDropDownModel
//import com.app.saraldairy.models.SearchableSpinnerModel
//import com.app.saraldairy.ui.activities.BaseActivity
//import com.app.saraldairy.ui.activities.rate_chart.model.BonusEntryModel
//import com.app.saraldairy.ui.activities.rate_chart.model.ExcelModel
//import com.app.saraldairy.ui.activities.rate_chart.model.FatEntryModel
//import com.app.saraldairy.ui.activities.rate_chart.model.ImportRateDetail
//import com.app.saraldairy.ui.activities.rate_chart.model.RequestRateJsonModel
//import com.app.saraldairy.ui.activities.rate_chart.model.TableRowModel
//import com.app.saraldairy.ui.adapters.BonusRateAdapter
//import com.app.saraldairy.ui.adapters.SpinnerAdapter
//import com.app.saraldairy.ui.adapters.StepsAdapter
//import com.app.saraldairy.ui.libraries.fixedHeaderTableLayout.FixedHeaderSubTableLayout
//import com.app.saraldairy.ui.libraries.fixedHeaderTableLayout.FixedHeaderTableRow
//import com.app.saraldairy.utils.AppConstants
//import com.app.saraldairy.utils.CommonUtils
//import com.app.saraldairy.utils.PreferenceUtils
//import com.app.saraldairy.utils.ToastUtils
//import com.app.saraldairy.utils.Validations
//import com.google.gson.Gson
//import com.google.gson.JsonParser
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.GlobalScope
//import kotlinx.coroutines.launch
//import kotlinx.coroutines.withContext
//import org.apache.poi.xssf.usermodel.XSSFWorkbook
//import timber.log.Timber
//import java.io.BufferedReader
//import java.io.InputStream
//import java.io.InputStreamReader
//import java.math.BigDecimal
//import java.math.RoundingMode
//import java.nio.charset.Charset
//import java.util.Calendar
//import kotlin.math.log
//
//class ChangeRateChartActivity : BaseActivity() {
//    private lateinit var binding: ActivityChangeRateChartBinding
//
//    private lateinit var mainTable: FixedHeaderSubTableLayout
//    private lateinit var columnHeaderTable: FixedHeaderSubTableLayout
//    private lateinit var rowHeaderTable: FixedHeaderSubTableLayout
//    private lateinit var cornerTable: FixedHeaderSubTableLayout
//
//    private var rateChartFormatList = arrayListOf<RateChartFormatDropDownModel.Data>()
//    private var tableDataList = mutableListOf<TableRowModel>()
//    private var effectiveShift  = ""
//    private val fatEntryList = mutableListOf<FatEntryModel>()
//    private val snfEntryList = mutableListOf<FatEntryModel>()
//    private val fatBonusList = mutableListOf<BonusEntryModel>()
//    private val snfBonusList = mutableListOf<BonusEntryModel>()
//    private lateinit var fatEntryAdapter: StepsAdapter
//    private lateinit var snfEntryAdapter: StepsAdapter
//    private lateinit var fatBonusAdapter: BonusRateAdapter
//    private lateinit var snfBonusAdapter: BonusRateAdapter
//    var selectedDate = ""
//    private val REQUEST_CODE_PICK_EXCEL = 200
//    private val REQUEST_CODE_MANAGE_STORAGE = 202
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        binding = ActivityChangeRateChartBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//
//        initView()
//        initTableView()
//        setListeners()
//        observeDropDownApi()
//        observeAddRateChartApi()
//
//        if(CommonUtils.checkInternet(this)){
//            getDropDownApi()
//        }else{
//            ToastUtils.showNoInternetToast(this)
//        }
//
//    }
//
//    private fun getDropDownApi(){
//        rateChartViewModel.getRateChartDropDownFormat(this)
//    }
//
//    private fun observeDropDownApi(){
//        rateChartViewModel.rateChartDropdownResult.observe(this){response->
//            if (response.issuccessful){
//
//                try{
//
//                    rateChartFormatList.clear()
//                    rateChartFormatList.addAll(response.data)
//                    val rateChartFormat = rateChartFormatList.map { rateChartFormat -> SearchableSpinnerModel(rateChartFormat.RateCardFormat) }
//                    val stateAdapter = SpinnerAdapter(this,rateChartFormat)
//                    binding.spinnerRateChartFormat.adapter = stateAdapter
//
//                    binding.llExcel.visibility = View.VISIBLE
//                    binding.llTopRate.visibility = View.GONE
//                    binding.llRateFormat.visibility = View.GONE
//                    binding.FixedHeaderTableLayout.visibility = View.VISIBLE
//
//                }catch (ex : Exception){
//                    ex.printStackTrace()
//                }
//            }
//        }
//    }
//
//    private fun observeAddRateChartApi(){
//        rateChartViewModel.addRateChartResult.observe(this){response->
//            if (response.issuccessful){
//                ToastUtils.successToast(this,response.message)
//                finish()
//            }else{
//                ToastUtils.errorToast(this,response.message)
//            }
//        }
//    }
//
//    private fun initView(){
//        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.rate_chart_title_edit)
//        binding.layoutToolbar.ivBack.visibility = View.VISIBLE
//        binding.layoutToolbar.tvSave.visibility = View.VISIBLE
//        binding.rvFat.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
//        binding.rvSnf.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
//        binding.rvFatBonus.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
//        binding.rvSnfBonus.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
//
//        fatEntryAdapter = StepsAdapter(fatEntryList,
//            onGenerateTable = { data ->
////                generateTables(data.from,data.to,data.rate)
//            },
//            onRemoveItem = { position ->
//                if(fatEntryList.size == 1){
//                    fatEntryAdapter.removeItem(0)
//                }else{
//                    fatEntryAdapter.removeItem(position)
//                }
//            })
//
//        binding.rvFat.adapter = fatEntryAdapter
//
//        snfEntryAdapter = StepsAdapter(snfEntryList,
//            onGenerateTable = { data ->
////                generateTables(data.from,data.to,data.rate)
//            },
//            onRemoveItem = { position ->
//                if(snfEntryList.size == 1){
//                    snfEntryAdapter.removeItem(0)
//                }else{
//                    snfEntryAdapter.removeItem(position)
//                }
//            })
//
//        binding.rvSnf.adapter = snfEntryAdapter
//
//        fatBonusAdapter = BonusRateAdapter(fatBonusList,
//            onGenerateTable = { data ->
////                generateTables(data.from,data.to,data.rate)
//            },
//            onRemoveItem = { position ->
//
//            })
//
//        binding.rvFatBonus.adapter = fatBonusAdapter
//
//        snfBonusAdapter = BonusRateAdapter(snfBonusList,
//            onGenerateTable = { data ->
////                generateTables(data.from,data.to,data.rate)
//            },
//            onRemoveItem = { position ->
//
//            })
//
//        binding.rvSnfBonus.adapter = snfBonusAdapter
//    }
//
//    private fun initTableView(){
////        GenerateTables(this).execute()
//        mainTable = FixedHeaderSubTableLayout(this)
//        columnHeaderTable = FixedHeaderSubTableLayout(this)
//        rowHeaderTable = FixedHeaderSubTableLayout(this)
//        cornerTable = FixedHeaderSubTableLayout(this)
//
//        mainTable = createTableLayout(this, 1, 1,R.drawable.list_border) { row, col ->
//            ""
//        }
//        columnHeaderTable = createHeaderTableLayout(
//            this,
//            1,
//            1,
//            R.drawable.header_table_bg,
//            false,
//            false,
//        ) { row, col ->
//            "0.0"
//        }
////        rowHeaderTable = createHeaderTableLayout(this, 25, 1,R.drawable.header_table_bg) { row, _ ->
////            "R$row"
////        }
//        cornerTable = createHeaderTableLayout(
//            this,
//            1,
//            1,
//            R.drawable.header_table_bg,
//            false,
//            isCombineTable = false
//        ) { row, _ ->
//            "FAT/SNF"
//        }
//
//        // Set table-specific borders
//        columnHeaderTable.setBackgroundResource(R.drawable.bottom_border)
////        rowHeaderTable.setBackgroundResource(R.drawable.right_border)
////        cornerTable.setBackgroundResource(R.drawable.corner_border)
//        rowHeaderTable.setBackgroundColor(getColor(R.color.textColor))
//        cornerTable.setBackgroundColor(getColor(R.color.textColor))
//        binding.FixedHeaderTableLayout.minScale = 0.1f
//
//        binding.FixedHeaderTableLayout.addViews(mainTable, columnHeaderTable, rowHeaderTable, cornerTable)
//
//        hideDefaultTable()
//
//    }
//    private fun hideDefaultTable() {
//        mainTable.visibility = View.GONE
//        columnHeaderTable.visibility = View.GONE
//        rowHeaderTable.visibility = View.GONE
//        cornerTable.visibility = View.GONE
//    }
//
//    private fun showTable() {
//
//        mainTable.visibility = View.VISIBLE
//        columnHeaderTable.visibility = View.VISIBLE
//        rowHeaderTable.visibility = View.VISIBLE
//        cornerTable.visibility = View.VISIBLE
//        binding.progressBar.visibility = View.GONE
//    }
//
//    private fun isStoragePermissionGranted(): Boolean {
//        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            Environment.isExternalStorageManager()
//        } else {
//            val readPermission = ContextCompat.checkSelfPermission(
//                this,
//                android.Manifest.permission.READ_EXTERNAL_STORAGE
//            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
//            val writePermission = ContextCompat.checkSelfPermission(
//                this,
//                android.Manifest.permission.WRITE_EXTERNAL_STORAGE
//            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
//            readPermission && writePermission
//        }
//    }
//
//    private fun pickFile() {
//        val intent = Intent(Intent.ACTION_GET_CONTENT)
//        intent.type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
//        startActivityForResult(intent, REQUEST_CODE_PICK_EXCEL)
//    }
//
//
//    private fun requestStoragePermission() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
////            startActivityForResult(intent, REQUEST_CODE_MANAGE_STORAGE)
//            startActivityForResult(intent, REQUEST_CODE_MANAGE_STORAGE)
//        } else {
//            ActivityCompat.requestPermissions(
//                this,
//                arrayOf(
//                    android.Manifest.permission.READ_EXTERNAL_STORAGE,
//                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
//                ),
//                REQUEST_CODE_PICK_EXCEL
//            )
//        }
//    }
//
//
//    private fun setListeners(){
//        val calender = Calendar.getInstance()
//        val year = calender.get(Calendar.YEAR)
//        val month = calender.get(Calendar.MONTH)
//        val day = calender.get(Calendar.DAY_OF_MONTH)
//
//        binding.tvSelectDate.setOnClickListener {
//
//            val dpd = DatePickerDialog(this,R.style.DatePickerTheme, DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
//
//                val dateStr = "$year-${(monthOfYear+1)}-$dayOfMonth"
//                binding.tvSelectDate.setText(CommonUtils.getFormattedDate(dateStr,"yyyy-MM-dd","dd EEEE yyyy"))
//
//                selectedDate = CommonUtils.getFormattedDate(dateStr,"yyyy-MM-dd","yyyy-MM-dd")
//
//            }, year, month, day)
//
//            dpd.show()
//        }
//
//        binding.layoutToolbar.ivBack.setOnClickListener {
//            finish()
//        }
//
//        binding.llFatMainSteps.setOnClickListener {
//            showStepsDialog(this,getString(R.string.fat_steps),true,false,false)
//        }
//
//        binding.llSnfMainSteps.setOnClickListener {
//            showStepsDialog(this,getString(R.string.snf_steps),false,false,false)
//        }
//
//        binding.layoutToolbar.tvSave.setOnClickListener {
//            Timber.d("tableDataList : ${tableDataList.size}")
//            val jsonFormat = Gson().toJson(tableDataList)
//            Log.d("tag","Date : ${selectedDate}")
//            Log.d("tag","Effective Shift : ${effectiveShift}")
//            val cleanJson = jsonFormat.replace("\\", "")
//            Log.d("tag","ChartData : ${cleanJson}")
//
//            if(binding.llTopRate.visibility == View.VISIBLE && binding.llRateFormat.visibility == View.VISIBLE){
//                if(binding.tvSelectDate.text.isEmpty()){
//                    ToastUtils.errorToast(this,getString(R.string.validation_effective_date))
//                }else if(effectiveShift == ""){
//                    ToastUtils.errorToast(this,getString(R.string.validation_effective_shift))
//                }else if(tableDataList.isEmpty()){
//                    ToastUtils.errorToast(this,getString(R.string.validation_effective_rate_chart))
//                }else{
//
//
//                    if(CommonUtils.checkInternet(this)){
////
//                        val importRateDetails = tableDataList.map { map ->
//                            ImportRateDetail(
//                                FAT = map.FAT,
//                                LR = map.LR,
//                                Rate = map.Rate,
//                                SNF = map.SNF
//                            )
//                        }
//
//                        val requestPayload = RequestRateJsonModel(
//                            EffectiveDate = selectedDate,
//                            EffectiveShift = effectiveShift,
//                            ImportRateDetails = importRateDetails,
//                            CompanyId = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID).toString(),
//                            UserId = PreferenceUtils.getString(AppConstants.PREF_USER_ID).toString(),
//                            SDID = PreferenceUtils.getString(AppConstants.PREF_SD_ID).toString(),
//                            CattelType = PreferenceUtils.getString(AppConstants.PREF_CATEL_TYPE).toString()
//                        )
//
//                        Log.d("TAG", "maps params : ${requestPayload.toString()}")
//                        rateChartViewModel.addRateChart(this,requestPayload)
//
//                    }else{
//                        ToastUtils.showNoInternetToast(this)
//                    }
//                }
//            }else{
//                if(CommonUtils.checkInternet(this)){
////
//                    val importRateDetails = tableDataList.map { map ->
//                        ImportRateDetail(
//                            FAT = map.FAT,
//                            LR = map.LR,
//                            Rate = map.Rate,
//                            SNF = map.SNF
//                        )
//                    }
//
//                    val requestPayload = RequestRateJsonModel(
//                        EffectiveDate = "",
//                        EffectiveShift = "",
//                        ImportRateDetails = importRateDetails,
//                        CompanyId = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID).toString(),
//                        UserId = PreferenceUtils.getString(AppConstants.PREF_USER_ID).toString(),
//                        SDID = PreferenceUtils.getString(AppConstants.PREF_SD_ID).toString(),
//                        CattelType = PreferenceUtils.getString(AppConstants.PREF_CATEL_TYPE).toString()
//                    )
//
//                    Log.d("TAG", "maps params : ${requestPayload.toString()}")
//                    rateChartViewModel.addRateChart(this,requestPayload)
//
//                }else{
//                    ToastUtils.showNoInternetToast(this)
//                }
//            }
//
//        }
//
//        binding.rgEffectiveShift.setOnCheckedChangeListener { radioGroup, it ->
//
//            val selectedRadioButton = findViewById<RadioButton>(it)
//
//            selectedRadioButton?.let {
//
//                val selectedText = it.text.toString()
//                if(selectedText == getString(R.string.morning)){
//                    effectiveShift = "M"
//                }else {
//                    effectiveShift = "E"
//                }
//            }
//        }
//
//
//        binding.ivAddFatBonus.setOnClickListener {
//
//            showStepsDialog(this,getString(R.string.fat_steps),true,true,true)
//        }
//
//        binding.ivAddSnfBonus.setOnClickListener {
//            showStepsDialog(this,getString(R.string.snf_steps),false,true,false)
//        }
//
//        binding.spinnerRateChartFormat.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
//
//            override fun onNothingSelected(p0: AdapterView<*>?) {
//
//            }
//
//            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
//
//                mainTable.removeAllViews()
//                binding.FixedHeaderTableLayout.visibility = View.GONE
//                binding.tvSelectExcel.hint = getString(R.string.click_to_select)
//
//                if(position == 0){
//                    binding.llExcel.visibility = View.VISIBLE
//                    binding.llTopRate.visibility = View.GONE
//                    binding.llRateFormat.visibility = View.GONE
//                }else if(position == 1){
//                    binding.llExcel.visibility = View.GONE
//                    binding.llTopRate.visibility = View.VISIBLE
//                    binding.llRateFormat.visibility = View.VISIBLE
//                }
//            }
//        }
//
//        binding.tvSelectExcel.setOnClickListener {
//            if (isStoragePermissionGranted()) {
//                pickFile()
//            } else {
//                requestStoragePermission()
//            }
//        }
//
//        /*binding.ivCloseBonus.setOnClickListener {
//            binding.llBonus.visibility = View.INVISIBLE
//
//            val rows = tableDataList.map { listOf(String.format("%.2f", it.originalRate)) }
//            val rowHeader = tableDataList.map { String.format("%.1f", it.FAT) }
//            val columnHeader = listOf("0.0") // Adjust column headers as necessary
//
//            populateTables(rows, rowHeader.toMutableList(), columnHeader.toMutableList(), isFatTable = true, isCombineTable = false)
//            showTable()
//
//        }*/
//
//        /*binding.ivCloseBonus2.setOnClickListener {
//            binding.llBonus2.visibility = View.INVISIBLE
//
//            tableDataList.forEach { row ->
//                row.Rate = row.originalRate
//            }
//
//            refreshSnfTable()
//
//        }*/
//
//    }
//
//    fun refreshSnfTable() {
//        GlobalScope.launch(Dispatchers.Default) {
//            val rows = mutableListOf<List<String>>()
//            val rowHeader = mutableListOf("0.0")
//            val columnHeader = mutableListOf<String>()
//
//            // Add SNF values as the column headers (4.1, 4.2, 4.3, ...)
//            tableDataList.forEach { row ->
//                if (!columnHeader.contains(String.format("%.1f", row.SNF))) {
//                    columnHeader.add(String.format("%.1f", row.SNF)) // Add SNF values as columns
//                }
//            }
//
//            // Create a new row for the reset rate values
//            val rateRow = columnHeader.map { snfValue ->
//                // Get the corresponding rate for each SNF value in the row
//                val rate = tableDataList.firstOrNull { it.SNF.toString() == snfValue }?.Rate ?: 0.0
//                String.format("%.2f", rate)
//            }
//
//            rows.add(rateRow) // Add the rate row to the rows
//
//            // Add the "0.0" column header for the last column
//            columnHeader.add("0.0")
//
//            // Update the UI with the new table data
//            withContext(Dispatchers.Main) {
//                populateTables(rows, rowHeader, columnHeader, false, isCombineTable = false)
//                showTable()
//            }
//        }
//    }
//
//    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
//        super.onActivityResult(requestCode, resultCode, data)
//
//
//        if (requestCode == REQUEST_CODE_PICK_EXCEL && resultCode == RESULT_OK) {
//            data?.data?.let { uri ->
//                binding.progressBar.visibility = View.VISIBLE
//                binding.FixedHeaderTableLayout.visibility = View.GONE
//
//                lifecycleScope.launch(Dispatchers.IO) {
//
//                    withContext(Dispatchers.Main) {
//                        binding.progressBar.visibility = View.GONE
//                        binding.FixedHeaderTableLayout.visibility = View.VISIBLE
//                        if (isStoragePermissionGranted()) {
//                            binding.progressBar.visibility = View.VISIBLE
//                            binding.FixedHeaderTableLayout.visibility = View.GONE
//                            readExcelFile(uri)
////                            generateTableFromExcelData(excelData, isXTable = false, isCombineTable = true)
//                        } else {
//                            ToastUtils.errorToast(this@ChangeRateChartActivity, "Storage permission is not granted")
//                        }
//                    }
//                }
//
//
//            }
//        }
//
//    }
//
//    private fun readExcelFile(uri: Uri) {
//
//        try {
//            // Get the content resolver and open an InputStream for the file
//            val contentResolver: ContentResolver = contentResolver
//            val inputStream: InputStream? = contentResolver.openInputStream(uri)
//
//            // Process the file (read and parse Excel content here)
//            inputStream?.let {
//                // Parse your Excel file here (using Apache POI or any other library)
//                val excelData = parseExcelFile(it)
//
//                // Call generateTableFromExcelData to generate table from parsed Excel data
//                generateTableFromExcelData(excelData)
//                Log.d("FileAccess", "Successfully opened file: $uri")
//                val fullPath = uri.path ?:  "unknown_file"
//                binding.tvSelectExcel.text = fullPath.substringAfterLast("%2F").substringAfterLast("/")
//
//                processExcelData(excelData)
//            }
//
//
//
//        } catch (e: Exception) {
//            Log.e("FileAccess", "Error accessing file: $uri", e)
//        }
//    }
//
//    private fun processExcelData(excelData: List<ExcelModel>) {
//        CoroutineScope(Dispatchers.IO).launch {
//            val tableDataLists = mutableListOf<TableRowModel>()
//
//            excelData.forEach { entry ->
//                tableDataLists.add(
//                    TableRowModel(
//                        FAT = entry.x,
//                        SNF = entry.y,
//                        LR = 0.0,
//                        Rate = entry.amount
//                    )
//                )
//            }
//
//            // Store the processed data
//            tableDataList.clear()
//            tableDataList.addAll(tableDataLists)
//
//            withContext(Dispatchers.Main) {
//                showTable() // Ensure UI updates
//            }
//        }
//    }
//
//    private fun parseExcelFile(inputStream: InputStream): List<ExcelModel> {
//        val excelData = mutableListOf<ExcelModel>()
//
//        // Use Apache POI or your preferred library to parse the Excel file
//        val workbook = XSSFWorkbook(inputStream) // Apache POI for XLSX files
//        val sheet = workbook.getSheetAt(0)
//
//        // Get X and Y values (assuming the first row contains Y values and the first column contains X values)
//        val yValues = mutableListOf<Double>()
//        val xValues = mutableListOf<Double>()
//
//        // Extract Y values (first row)
//        val firstRow = sheet.getRow(0)
//        for (i in 1 until firstRow.physicalNumberOfCells) {  // start from 1 to skip the first cell
//            val y = firstRow.getCell(i).numericCellValue
//            yValues.add(y)
//        }
//
//        // Extract X values (first column)
//        for (rowIndex in 1 until sheet.physicalNumberOfRows) {  // start from 1 to skip the first row
//            val row = sheet.getRow(rowIndex)
//            if (row != null) {
//                val x = row.getCell(0).numericCellValue
//                xValues.add(x)
//
//                // Extract amount values (start from 1 because the first column is X values)
//                for (i in 1 until row.physicalNumberOfCells) {
//                    val amount = row.getCell(i).numericCellValue
//
//                    // Create ExcelModel for this X, Y, and Amount
//                    val excelModel = ExcelModel(x, yValues[i - 1], amount)
//                    excelData.add(excelModel)
//                }
//            }
//        }
//
//        return excelData
//    }
//
//    private fun generateTableFromExcelData(data: List<ExcelModel>) {
//        CoroutineScope(Dispatchers.IO).launch {
//            val xValues = data.map { it.x }.distinct().sorted().toMutableList()
//            val yValues = data.map { it.y }.distinct().sorted().toMutableList()
//
//            val maxX = xValues.maxOrNull() ?: 0.0
//            val maxY = yValues.maxOrNull() ?: 0.0
//
//            if (!xValues.contains(maxX)) xValues.add(maxX)
//            if (!yValues.contains(maxY)) yValues.add(maxY)
//
//            xValues.sort()
//            yValues.sort()
//
//            // **Optimization: Use HashMap for Faster Lookups**
//            val dataMap = HashMap<Pair<Double, Double>, Double>()
//            data.forEach { dataMap[it.x to it.y] = it.amount }
//
//            val rowHeader = xValues.map { String.format("%.1f", it) }
//            val columnHeader = yValues.map { String.format("%.1f", it) }
//
//            val rows = xValues.map { x ->
//                yValues.map { y ->
//                    String.format("%.2f", dataMap[x to y] ?: 0.0) // **O(1) lookup**
//                }
//            }
//
//            // **Move UI Updates to Main Thread Only Once**
//            withContext(Dispatchers.Main) {
//                binding.FixedHeaderTableLayout.visibility = View.VISIBLE
//                populateTables(rows, rowHeader.toMutableList(), columnHeader.toMutableList(), isFatTable = false, isCombineTable = true)
//                showTable()
//            }
//        }
//    }
//
//    @SuppressLint("DefaultLocale")
//    fun showStepsDialog(activity: AppCompatActivity, title : String, isFatClicked : Boolean,
//                        isBonus:Boolean,isFatBonus:Boolean){
//
//        val dialog = Dialog(activity, R.style.DialogTheme)
//        val dialogView = activity.layoutInflater.inflate(R.layout.dialog_rate_steps, null)
//        val dialogBinding = DialogRateStepsBinding.bind(dialogView)
//        dialog.setContentView(dialogView)
//        dialog.setCancelable(true)
//
//        var isTypeBonus = false
//        var selectedRadio = -1
//
//        if(isBonus){
//            dialogBinding.radioGroupBonus.visibility = View.VISIBLE
//        }
//        else{
//            dialogBinding.radioGroupBonus.visibility = View.GONE
//        }
//
//        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//        dialog.window?.setLayout(
//            (activity.resources.displayMetrics.widthPixels - (20 * activity.resources.displayMetrics.density).toInt() * 2),
//            WindowManager.LayoutParams.WRAP_CONTENT
//        )
//
//        dialogBinding.tvDialogTitle.text = title
//
//        if(isBonus){
//            if (fatBonusList.isNotEmpty()) {
//
//                val lastPosition = fatBonusList.last()
//                val lastFromValue = lastPosition.to
//
//                val nextFromValue = String.format("%.1f", lastFromValue + 0.1).toDouble()
//                dialogBinding.etFrom.setText(nextFromValue.toString())
//                dialogBinding.etFrom.isEnabled = false
//            }
//        }else{
//            if(isFatClicked){
//                if (fatEntryList.isNotEmpty()) {
//
//                    val lastPosition = fatEntryList.last()
//                    val lastFromValue = lastPosition.to
//
//                    val nextFromValue = String.format("%.1f", lastFromValue + 0.1).toDouble()
//                    dialogBinding.etFrom.setText(nextFromValue.toString())
//                    dialogBinding.etFrom.isEnabled = false
//                }
//            }else{
//                if (snfEntryList.isNotEmpty()) {
//                    val lastPosition = snfEntryList.last()
//                    val lastFromValue = lastPosition.to
//                    val nextFromValue = String.format("%.1f", lastFromValue + 0.1).toDouble()
//                    dialogBinding.etFrom.setText(nextFromValue.toString())
//                    dialogBinding.etFrom.isEnabled = false
//                }
//            }
//        }
//
//        dialogBinding.tvOk.setOnClickListener {
//
//            if(Validations.validateEmptyField(dialogBinding.etFrom,dialogBinding.tlFrom,
//                    getString(R.string.validation_please_enter_from_rate)) && Validations.validateEmptyField(dialogBinding.etTo,dialogBinding.tlTo,
//                    getString(R.string.validation_please_enter_to_rate)) && Validations.validateEmptyField(dialogBinding.etRate,dialogBinding.tlRate,
//                    getString(R.string.validation_please_enter_rate))){
//
//
//                binding.FixedHeaderTableLayout.visibility = View.VISIBLE
//                Log.d("TAG", "showStepsDialog tableDataList : ${tableDataList.size}")
//                if(isBonus){
//
//                    if(!dialogBinding.radioBonus.isChecked && !dialogBinding.radioPenalty.isChecked){
//                        ToastUtils.errorToast(this,getString(R.string.validation_please_select_bonus))
//                        return@setOnClickListener
//                    }else{
//
//                        if(isFatBonus){
//
//                            tableDataList.forEach { row ->
//                                row.Rate = row.originalRate
//                            }
//
//                            binding.llBonus.visibility = View.VISIBLE
//
//                            fatBonusAdapter = BonusRateAdapter(
//                                fatBonusList,
//                                onGenerateTable = { data ->
//
//                                },
//                                onRemoveItem = { position ->
//                                    if (position >= 0 && position < fatBonusList.size) {
//                                        // Remove the bonus entry from the list
//                                        fatBonusList.removeAt(position)
//
//                                        // Update the RecyclerView to reflect the change
//                                        fatBonusAdapter.notifyItemRemoved(position)
//
//                                        // Reset all row rates to their original values
//                                        tableDataList.forEach { row ->
//                                            row.Rate = row.originalRate
//                                        }
//
//                                        // Reapply the remaining bonuses
//                                        fatBonusList.forEach { bonus ->
//                                            tableDataList.forEach { row ->
//                                                if (row.FAT in bonus.from..bonus.to) {
//                                                    if (bonus.isBonus) {
//                                                        row.Rate += bonus.rate
//                                                    } else {
//                                                        row.Rate -= bonus.rate
//                                                    }
//                                                }
//                                            }
//                                        }
//
//                                        GlobalScope.launch(Dispatchers.Main) {
//                                            val rows = tableDataList.map { listOf(String.format("%.2f", it.Rate)) }
//                                            val rowHeader = tableDataList.map { String.format("%.1f", it.FAT) }
//                                            val columnHeader = listOf("0.0")
//
//                                            fatBonusAdapter.notifyDataSetChanged()
//                                            snfBonusAdapter.notifyDataSetChanged()
//                                            if(snfEntryList.isNotEmpty()){
//                                                if(snfBonusList.isNotEmpty()){
//                                                    populateTables(rows, rowHeader.toMutableList(), columnHeader.toMutableList(), isFatTable = false, isCombineTable = true)
//                                                }
//                                            }else{
//                                                populateTables(rows, rowHeader.toMutableList(), columnHeader.toMutableList(), isFatTable = true, isCombineTable = false)
//                                            }
//                                            showTable()
//                                        }
//                                    }
//                                }
//                            )
//
//                            binding.rvFatBonus.adapter = fatBonusAdapter
//
//                            val from = dialogBinding.etFrom.text.toString().toDoubleOrNull() ?: 0.0
//                            val to = dialogBinding.etTo.text.toString().toDoubleOrNull() ?: 0.0
//                            val rate = dialogBinding.etRate.text.toString().toDoubleOrNull() ?: 0.0
//                            val isBonusAdd = dialogBinding.radioBonus.isChecked
////                            binding.tvBonusFrom.text = String.format("%.1f", from)
////                            binding.tvBonusTo.text = String.format("%.1f", to)
////                            binding.tvBonusFatPrice.text = String.format("%.2f", rate)
//
//                            val newEntry = BonusEntryModel(from, to, rate, isBonusAdd)
//                            fatBonusList.add(newEntry)
//                            fatBonusAdapter.notifyItemInserted(fatBonusList.size - 1)
//
//                            GlobalScope.launch(Dispatchers.Default) {
//                                tableDataList.forEach { row ->
//                                    row.Rate = row.originalRate
//                                }
//
//                                fatBonusList.forEach { bonus ->
//                                    tableDataList.forEach { row ->
//                                        if (row.FAT in bonus.from..bonus.to) {
//                                            if (bonus.isBonus) {
//                                                Log.d("TAG", "bonus data added : ${row.FAT}")
//                                                row.Rate += bonus.rate
//                                            } else {
//                                                Log.d("TAG", "bonus data minus : ${row.FAT}")
//                                                row.Rate -= bonus.rate
//                                            }
//                                        }
//
//                                    }
//                                }
//
//                                fatBonusAdapter = BonusRateAdapter(fatBonusList,
//                                    onGenerateTable = { data ->
////                                    generateTables(data.from,data.to,data.rate)
//                                    },
//                                    onRemoveItem = { position ->
//                                        if(fatBonusList.size == 0){
//                                            fatBonusAdapter.removeItem(0)
//                                        }else{
//                                            fatBonusAdapter.removeItem(position)
//                                        }
//
//                                        generateTables(fatEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                            println("Row Headers: $rowHeader")
//                                            println("Column Headers: $columnHeader")
//                                            println("Rows: $rows")
//                                        }
//
//                                        fatBonusAdapter.notifyDataSetChanged()
//
//                                    })
//
//                                withContext(Dispatchers.Main) {
//                                    val rows = tableDataList.map { listOf(String.format("%.2f", it.Rate)) }
//                                    val rowHeader = tableDataList.map { String.format("%.1f", it.FAT) }
//                                    val columnHeader = listOf("0.0")
//
//                                    populateTables(rows, rowHeader.toMutableList(), columnHeader.toMutableList(), isFatTable = true, isCombineTable = false)
//
//                                    showTable()
//
//                                    fatBonusAdapter.notifyDataSetChanged()
//
//                                }
//                            }
//
//                            dialog.dismiss()
//
//                            Log.d("TAG", "isFatBonus: $isFatBonus")
//
//                        }else{
//                            Log.d("TAG", "isFatBonus else : $isFatBonus")
//
////
////                            binding.rvSnfBonus.adapter = snfBonusAdapter
////
//
//
//                            tableDataList.forEach { row ->
//                                row.Rate = row.originalRate
//                            }
//
//
//                            if(binding.llBonus.visibility == View.GONE || binding.llBonus.visibility == View.INVISIBLE){
//                                binding.llBonus.visibility = View.INVISIBLE
//                            }
//
//                            binding.llBonus2.visibility = View.VISIBLE
//                            binding.llBonus.visibility = View.VISIBLE
//
//                            snfBonusAdapter = BonusRateAdapter(
//                                snfBonusList,
//                                onGenerateTable = { data ->
//
//                                },
//                                onRemoveItem = { position ->
//                                    if (position >= 0 && position < snfBonusList.size) {
//                                        // Remove the bonus entry from the list
//                                        snfBonusList.removeAt(position)
//
//                                        // Update the RecyclerView to reflect the change
//                                        snfBonusAdapter.notifyItemRemoved(position)
//
//                                        GlobalScope.launch(Dispatchers.Default) {
//                                            tableDataList.forEach { row ->
//                                                row.Rate = row.originalRate
//                                            }
//
//                                            snfBonusList.forEach { bonus ->
//                                                tableDataList.forEach { row ->
//                                                    if (row.SNF in bonus.from..bonus.to) {
//                                                        if (bonus.isBonus) {
//                                                            row.Rate += bonus.rate
//                                                        } else {
//                                                            row.Rate -= bonus.rate
//                                                        }
//                                                    }
//                                                }
//                                            }
//
//                                            withContext(Dispatchers.Main) {
//                                                snfBonusAdapter.notifyDataSetChanged()
//
//                                                val snfColumnValues = mutableListOf<String>()
//                                                val snfRates = mutableListOf<String>()
//
//                                                tableDataList.forEach { row ->
//                                                    snfColumnValues.add(String.format("%.1f", row.SNF))
//                                                    snfRates.add(String.format("%.2f", row.Rate))
//                                                }
//
//                                                val rowHeader = listOf("0.0")
//
//                                                val rows = listOf(snfRates)
//
//                                                GlobalScope.launch(Dispatchers.Main) {
//                                                    snfBonusAdapter.notifyDataSetChanged()
//
//                                                    populateTables(
//                                                        rows,
//                                                        rowHeader.toMutableList(),
//                                                        snfColumnValues,
//                                                        isFatTable = false,
//                                                        isCombineTable = false
//                                                    )
//
//                                                    showTable()
//                                                }
//                                            }
//                                        }
//                                    }else{
//
//                                    }
//                                }
//                            )
//
//                            binding.rvSnfBonus.adapter = snfBonusAdapter
//
//                            val from = dialogBinding.etFrom.text.toString().toDoubleOrNull() ?: 0.0
//                            val to = dialogBinding.etTo.text.toString().toDoubleOrNull() ?: 0.0
//                            val rate = dialogBinding.etRate.text.toString().toDoubleOrNull() ?: 0.0
//                            val isBonusAdd = dialogBinding.radioBonus.isChecked
////                            binding.tvBonusFrom.text = String.format("%.1f", from)
////                            binding.tvBonusTo.text = String.format("%.1f", to)
////                            binding.tvBonusFatPrice.text = String.format("%.2f", rate)
//
//                            val newEntry = BonusEntryModel(from, to, rate, isBonusAdd)
//                            snfBonusList.add(newEntry)
//                            snfBonusAdapter.notifyItemInserted(snfBonusList.size - 1)
//
//                            GlobalScope.launch(Dispatchers.Default) {
//                                tableDataList.forEach { row ->
//                                    row.Rate = row.originalRate
//                                }
//
//                                snfBonusList.forEach { bonus ->
//                                    tableDataList.forEach { row ->
//                                        if (row.SNF in bonus.from..bonus.to) {
//                                            if (bonus.isBonus) {
//                                                row.Rate += bonus.rate
//                                            } else {
//                                                row.Rate -= bonus.rate
//                                            }
//                                        }
//                                    }
//                                }
//
//                                // After applying the bonuses, update the UI on the main thread
//                                withContext(Dispatchers.Main) {
//                                    // Notify the adapter to refresh the RecyclerView
//                                    snfBonusAdapter.notifyDataSetChanged()
//
//                                    val snfColumnValues = mutableListOf<String>()
//                                    val snfRates = mutableListOf<String>()
//
//                                    tableDataList.forEach { row ->
//                                        snfColumnValues.add(String.format("%.1f", row.SNF))
//                                        snfRates.add(String.format("%.2f", row.Rate))
//                                    }
//
//                                    val rowHeader = listOf("0.0")
//
//                                    val rows = listOf(snfRates)
//
//                                    GlobalScope.launch(Dispatchers.Main) {
//                                        snfBonusAdapter.notifyDataSetChanged()
//
//                                        populateTables(
//                                            rows,
//                                            rowHeader.toMutableList(),
//                                            snfColumnValues,
//                                            isFatTable = false,
//                                            isCombineTable = false
//                                        )
//
//                                        showTable()
//                                    }
//                                }
//                            }
//
//                            dialog.dismiss()
//
//
//                        }
//
//                    }
//
//                }else{
//
//                    if(!isFatClicked){
//
//                        binding.llSnfSteps.visibility = View.VISIBLE
//                        binding.viewStepsTop.visibility = View.VISIBLE
//                        binding.viewStepsBottom.visibility = View.VISIBLE
//                        binding.viewCenterSteps.visibility = View.VISIBLE
//
//                        val from = dialogBinding.etFrom.text.toString().toDoubleOrNull() ?: 0.0
//                        val to = dialogBinding.etTo.text.toString().toDoubleOrNull() ?: 0.0
//                        val rate = dialogBinding.etRate.text.toString().toDoubleOrNull() ?: 0.0
//
////                        binding.tvSnfFrom.text = String.format("%.1f", from)
////                        binding.tvSnfTo.text = String.format("%.1f", to)
////                        binding.tvSnfPrice.text = String.format("%.2f", rate)
//
//                        val newEntry = FatEntryModel(from, to, rate)
//                        snfEntryList.add(newEntry)
////                            fatEntryAdapter.addFatEntry(newEntry)
//                        snfEntryAdapter.notifyItemInserted(snfEntryList.size - 1)
//                        snfEntryAdapter.notifyDataSetChanged()
//
//                        snfEntryAdapter = StepsAdapter(snfEntryList,
//                            onGenerateTable = { data ->
////                                    generateTables(data.from,data.to,data.rate)
//                            },
//                            onRemoveItem = { position ->
//                                if(snfEntryList.size == 0){
//                                    snfEntryAdapter.removeItem(0)
//                                }else{
//                                    snfEntryAdapter.removeItem(position)
//                                }
//
//                                if(snfEntryList.isNotEmpty()){
//                                    if(fatEntryList.isNotEmpty()){
//                                        generateCombinedTable(fatEntryList, snfEntryList)
//                                        { rows, rowHeader, columnHeader, _, _ ->
//                                        }
//                                    }else{
//                                        binding.llFatSteps.visibility = View.INVISIBLE
//
//                                        generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                            println("Row Headers: $rowHeader")
//                                            println("Column Headers: $columnHeader")
//                                            println("Rows: $rows")
//                                        }
//                                    }
//
//                                }else{
//
//                                    if(fatEntryList.isNotEmpty()){
//                                        generateTables(fatEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                            println("Row Headers: $rowHeader")
//                                            println("Column Headers: $columnHeader")
//                                            println("Rows: $rows")
//                                        }
//                                    }else{
//                                        snfEntryList.clear()
//                                        fatEntryList.clear()
//                                        binding.FixedHeaderTableLayout.visibility = View.GONE
//                                    }
//                                }
//
//                                snfEntryAdapter.notifyDataSetChanged()
//                                fatEntryAdapter.notifyDataSetChanged()
//
//                            })
//
//                        binding.rvSnf.adapter = snfEntryAdapter
//
//                        if(snfEntryList.isNotEmpty()){
////                            if(binding.llFatSteps.visibility == View.VISIBLE){
////                                generateCombinedTable(fatEntryList, snfEntryList)
////                                { rows, rowHeader, columnHeader, _, _ ->
////                                }
////                            }else{
////
////                            }
//
//                            generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                println("Row Headers: $rowHeader")
//                                println("Column Headers: $columnHeader")
//                                println("Rows: $rows")
//                            }
//
//                        }
//
//                    }else{
//
//                        if(snfEntryList.isNotEmpty()){
//                            binding.llFatSteps.visibility = View.VISIBLE
//                            binding.viewStepsTop.visibility = View.VISIBLE
//                            binding.viewStepsBottom.visibility = View.VISIBLE
//                            binding.viewCenterSteps.visibility = View.VISIBLE
//
//                            val from = dialogBinding.etFrom.text.toString().toDoubleOrNull() ?: 0.0
//                            val to = dialogBinding.etTo.text.toString().toDoubleOrNull() ?: 0.0
//                            val rate = dialogBinding.etRate.text.toString().toDoubleOrNull() ?: 0.0
////                            binding.tvFatFrom.text = String.format("%.1f", from)
////                            binding.tvFatTo.text = String.format("%.1f", to)
////                            binding.tvFatPrice.text = String.format("%.2f", rate)
//                            val newEntry = FatEntryModel(from, to, rate)
//                            fatEntryList.add(newEntry)
////                            fatEntryAdapter.addFatEntry(newEntry)
//                            fatEntryAdapter.notifyItemInserted(fatEntryList.size - 1)
//                            fatEntryAdapter.notifyDataSetChanged()
//
//                            fatEntryAdapter = StepsAdapter(fatEntryList,
//                                onGenerateTable = { data ->
////                                    generateTables(data.from,data.to,data.rate)
//                                },
//                                onRemoveItem = { position ->
//                                    if(fatEntryList.size == 0){
//                                        fatEntryAdapter.removeItem(0)
//                                    }else{
//                                        fatEntryAdapter.removeItem(position)
//                                    }
//
//
//                                    if(fatEntryList.isNotEmpty()){
//
//                                        if(snfEntryList.isNotEmpty()){
//                                            generateCombinedTable(fatEntryList, snfEntryList) { rows, rowHeader, columnHeader, _, _ ->
//                                            }
//                                        }else{
//                                            generateTables(fatEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                                println("Row Headers: $rowHeader")
//                                                println("Column Headers: $columnHeader")
//                                                println("Rows: $rows")
//                                            }
//                                        }
//
//                                    }else{
//                                        if(snfEntryList.isNotEmpty()){
//                                            generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                                println("Row Headers: $rowHeader")
//                                                println("Column Headers: $columnHeader")
//                                                println("Rows: $rows")
//                                            }
//                                        }else{
//                                            fatEntryList.clear()
//                                            binding.FixedHeaderTableLayout.visibility = View.GONE
//                                        }
//
//                                    }
//
//                                    fatEntryAdapter.notifyDataSetChanged()
//
//                                })
//
//                            binding.rvFat.adapter = fatEntryAdapter
//
//                            if(fatEntryList.isNotEmpty()){
////                                generateTables(fatEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
////                                    println("Row Headers: $rowHeader")
////                                    println("Column Headers: $columnHeader")
////                                    println("Rows: $rows")
////                                }
//
//                                if(snfEntryList.isNotEmpty()){
//                                    generateCombinedTable(fatEntryList, snfEntryList)
//                                    { rows, rowHeader, columnHeader, _, _ ->
//                                    }
//                                }else{
//                                    generateTables(fatEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                        println("Row Headers: $rowHeader")
//                                        println("Column Headers: $columnHeader")
//                                        println("Rows: $rows")
//                                    }
//                                }
//                            }
//                        }
//                    }
//
//                }
//
//
//                if (fatEntryList.isNotEmpty() && snfEntryList.isNotEmpty()) {
////                    generateCombinedTable(from,to,rate,from,to,rate)
//                    tableDataList.clear()
////                    generateCombinedTable(binding.tvFatFrom.text.toString().toDouble(),
////                        binding.tvFatTo.text.toString().toDouble(),binding.tvFatPrice.text.toString().toDouble(),
////                        binding.tvSnfFrom.text.toString().toDouble(),binding.tvSnfTo.text.toString().toDouble(),
////                        binding.tvSnfPrice.text.toString().toDouble())
//
//                    generateCombinedTable(fatEntryList, snfEntryList) { rows, rowHeader, columnHeader, _, _ ->
//                        // Pass data to RecyclerView adapter
////                        combinedTableAdapter.updateTable(rows, rowHeader, columnHeader)
//                    }
//                    dialog.dismiss()
//
//                }else{
//
//                    if(isBonus){
//                        Timber.tag("TAG").d("else isBonus 480 : %s", isBonus)
//                    }else{
//                        if(isFatClicked){
//                            binding.llFatSteps.visibility = View.VISIBLE
//                            binding.viewStepsTop.visibility = View.VISIBLE
//                            binding.viewStepsBottom.visibility = View.VISIBLE
//                            binding.viewCenterSteps.visibility = View.VISIBLE
//
//                            val from = dialogBinding.etFrom.text.toString().toDoubleOrNull() ?: 0.0
//                            val to = dialogBinding.etTo.text.toString().toDoubleOrNull() ?: 0.0
//                            val rate = dialogBinding.etRate.text.toString().toDoubleOrNull() ?: 0.0
//
////                            binding.tvFatFrom.text = String.format("%.1f", from)
////                            binding.tvFatTo.text = String.format("%.1f", to)
////                            binding.tvFatPrice.text = String.format("%.2f", rate)
//
////                            tableDataList.clear()
//
//                            val newEntry = FatEntryModel(from, to, rate)
//                            fatEntryList.add(newEntry)
//                            fatEntryAdapter.notifyItemInserted(fatEntryList.size - 1)
//                            fatEntryAdapter.notifyDataSetChanged()
//
//                            fatEntryAdapter = StepsAdapter(fatEntryList,
//                                onGenerateTable = { data ->
////                                    generateTables(data.from,data.to,data.rate)
//                                },
//                                onRemoveItem = { position ->
//                                    if(fatEntryList.size == 0){
//                                        fatEntryAdapter.removeItem(0)
//                                    }else{
//                                        fatEntryAdapter.removeItem(position)
//                                    }
//
//                                    if(fatEntryList.isNotEmpty()){
//                                        if(snfEntryList.isNotEmpty()){
//                                            generateCombinedTable(fatEntryList, snfEntryList)
//                                            { rows, rowHeader, columnHeader, _, _ ->
//                                            }
//                                        }else{
//                                            generateTables(fatEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                                println("Row Headers: $rowHeader")
//                                                println("Column Headers: $columnHeader")
//                                                println("Rows: $rows")
//                                            }
//                                        }
//                                    }else{
//                                        if(snfEntryList.isNotEmpty()){
//                                            generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                                println("Row Headers: $rowHeader")
//                                                println("Column Headers: $columnHeader")
//                                                println("Rows: $rows")
//                                            }
//                                        }else{
//                                            fatEntryList.clear()
//                                            binding.FixedHeaderTableLayout.visibility = View.GONE
//                                        }
//                                    }
//
//                                    fatEntryAdapter.notifyDataSetChanged()
//
//                                })
//
//                            binding.FixedHeaderTableLayout.visibility = View.VISIBLE
////                            generateTables(from,to,rate)
//
//                            if(fatEntryList.isNotEmpty()){
//                                if(snfEntryList.isNotEmpty()){
//                                    generateCombinedTable(fatEntryList, snfEntryList)
//                                    { rows, rowHeader, columnHeader, _, _ ->
//                                    }
//                                }else{
//                                    generateTables(fatEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                        println("Row Headers: $rowHeader")
//                                        println("Column Headers: $columnHeader")
//                                        println("Rows: $rows")
//                                    }
//                                }
//                            }else{
//
//                            }
//                            binding.rvFat.adapter = fatEntryAdapter
//
//                            dialog.dismiss()
//
//                        }else{
//
//                            val snfFrom = dialogBinding.etFrom.text.toString().toDoubleOrNull()
//
//                            if (snfFrom != null) {
//
//                                if (snfFrom < 4.0 || snfFrom > 15.0) {
//
//                                    dialogBinding.tlFrom.error = "Value must be between 4.0 and 15.0"
//                                } else {
//                                    dialogBinding.tlFrom.error = null
//
//                                    if(binding.llFatSteps.visibility == View.GONE){
//                                        binding.llFatSteps.visibility = View.INVISIBLE
//                                    }
//
//                                    binding.llSnfSteps.visibility = View.VISIBLE
//                                    binding.viewStepsTop.visibility = View.VISIBLE
//                                    binding.viewStepsBottom.visibility = View.VISIBLE
//                                    binding.viewCenterSteps.visibility = View.VISIBLE
//
//
//                                    snfEntryAdapter = StepsAdapter(snfEntryList,
//                                        onGenerateTable = { data ->
////                                    generateTables(data.from,data.to,data.rate)
//                                        },
//                                        onRemoveItem = { position ->
//                                            if(snfEntryList.size == 0){
//                                                snfEntryAdapter.removeItem(0)
//                                            }else{
//                                                snfEntryAdapter.removeItem(position)
//                                            }
//                                            snfEntryAdapter.notifyItemInserted(snfEntryList.size - 1)
//                                            snfEntryAdapter.notifyDataSetChanged()
//
//                                            if(snfEntryList.isNotEmpty()){
//
////                                                if(binding.llFatSteps.visibility == View.VISIBLE){
////                                                    generateCombinedTable(fatEntryList, snfEntryList)
////                                                    { rows, rowHeader, columnHeader, _, _ ->
////                                                    }
////                                                }else{
////
////                                                }
//
//                                                generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                                    println("Row Headers: $rowHeader")
//                                                    println("Column Headers: $columnHeader")
//                                                    println("Rows: $rows")
//                                                }
//
//                                            }else{
//                                                snfEntryList.clear()
//                                                binding.FixedHeaderTableLayout.visibility = View.GONE
//                                            }
//
//                                            snfEntryAdapter.notifyDataSetChanged()
//
//                                        })
//
//                                    binding.rvSnf.adapter = snfEntryAdapter
//
//                                    if(snfEntryList.isNotEmpty()){
////                                        if(binding.llFatSteps.visibility == View.VISIBLE){
////                                            generateCombinedTable(fatEntryList, snfEntryList)
////                                            { rows, rowHeader, columnHeader, _, _ ->
////                                            }
////                                        }else{
////
////                                        }
//
//                                        generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                            println("Row Headers: $rowHeader")
//                                            println("Column Headers: $columnHeader")
//                                            println("Rows: $rows")
//                                        }
//                                    }
//                                    dialog.dismiss()
//
//                                }
//
//                            } else {
//                                dialogBinding.tlFrom.error = "Please enter a valid number"
//                            }
//
//                        }
//                    }
//
//                }
//
//            }
//        }
//
//        dialogBinding.tvCancel.setOnClickListener {
//            dialog.dismiss()
//        }
//        dialogBinding.closeIcon.setOnClickListener {
//            dialog.dismiss()
//        }
//
//        dialog.show()
//
//    }
//
//    fun generateCombinedTable(
//        fatEntries: List<FatEntryModel>,
//        snfEntries: List<FatEntryModel>,
//        populateTables: (List<List<String>>, List<String>, List<String>, Boolean, Boolean) -> Unit
//    ) {
//        CoroutineScope(Dispatchers.Default).launch {
//            val rows = mutableListOf<List<String>>()
//            val rowHeader = mutableListOf<String>()
//            val columnHeaderSet = mutableSetOf<String>()
//            val tableDataLists = mutableListOf<TableRowModel>()
//
//            // Process Fat entries (Generate row headers)
//            val fatValues = mutableSetOf<Double>()
//            fatEntries.forEach { fatEntry ->
//                var current = BigDecimal(fatEntry.from).setScale(1, RoundingMode.HALF_UP)
//                val end = BigDecimal(fatEntry.to).setScale(1, RoundingMode.HALF_UP)
//
//                while (current <= end) {
//                    fatValues.add(current.toDouble())
//                    current = current.add(BigDecimal("0.1")).setScale(1, RoundingMode.HALF_UP)
//                }
//            }
//
//            // Process SNF entries (Generate column headers)
//            val snfValues = mutableSetOf<Double>()
//            snfEntries.forEach { snfEntry ->
//                var current = BigDecimal(snfEntry.from).setScale(1, RoundingMode.HALF_UP)
//                val end = BigDecimal(snfEntry.to).setScale(1, RoundingMode.HALF_UP)
//
//                while (current <= end) {
//                    snfValues.add(current.toDouble())
//                    current = current.add(BigDecimal("0.1")).setScale(1, RoundingMode.HALF_UP)
//                }
//            }
//
//            // Sort and prepare headers
//            val sortedFatValues = fatValues.sorted()
//            val sortedSnfValues = snfValues.sorted()
//            sortedFatValues.forEach { rowHeader.add(String.format("%.1f", it)) }
//            sortedSnfValues.forEach { columnHeaderSet.add(String.format("%.1f", it)) }
//            val columnHeader = columnHeaderSet.sorted()
//
//            // Generate Table Data
//            for (fat in sortedFatValues) {
//                val row = mutableListOf<String>()
//
//                for (snf in sortedSnfValues) {
//                    // Find matching Fat rate
//                    val fatRate = fatEntries.find { it.from <= fat && it.to >= fat }?.rate ?: 0.0
//
//                    // Find matching SNF rate
//                    val snfRate = snfEntries.find { it.from <= snf && it.to >= snf }?.rate ?: 0.0
//
//                    // Calculate Combined Rate
//                    var combinedRate = ((fat * fatRate) / 100) + ((snf * snfRate) / 100)
//
//                    if (fatBonusList.isNotEmpty()) {
//                        fatBonusList.forEach { xAdd ->
//                            if(xAdd.isBonus){
//                                if (fatRate >= xAdd.from && fatRate <= xAdd.to) {
//                                    combinedRate += xAdd.rate
//                                }
//                            }else{
//                                if (fatRate >= xAdd.from && fatRate <= xAdd.to) {
//                                    combinedRate -= xAdd.rate
//                                }
//                            }
//                        }
//                    }
//
//                    if (snfBonusList.isNotEmpty()) {
//                        snfBonusList.forEach { yAdd ->
//                            if(yAdd.isBonus){
//                                if (snfRate >= yAdd.from && snfRate <= yAdd.to) {
//                                    combinedRate += yAdd.rate
//                                }
//                            }else{
//                                if (snfRate >= yAdd.from && snfRate <= yAdd.to) {
//                                    combinedRate -= yAdd.rate
//                                }
//                            }
//                        }
//                    }
//
//                    row.add(String.format("%.2f", combinedRate))
//
//                    // Store Data for RecyclerView or future use
//                    tableDataLists.add(
//                        TableRowModel(
//                            FAT = fat,
//                            SNF = snf,
//                            LR = 0.0,
//                            Rate = String.format("%.2f", combinedRate).toDouble()
//                        )
//                    )
//                }
//                rows.add(row)
//            }
//
//            tableDataList.clear()
//            tableDataList.addAll(tableDataLists)
//
//            // Update UI
//            withContext(Dispatchers.Main) {
//                populateTables(rows, rowHeader, columnHeader.toMutableList(), isFatTable = false, isCombineTable = true)
//                showTable()
//            }
//        }
//    }
//
//    @SuppressLint("DefaultLocale")
//    private fun generateSnfTable(positions: List<FatEntryModel>, populateTables: (List<List<String>>, List<String>, List<String>, Boolean, Boolean) -> Unit) {
//        GlobalScope.launch(Dispatchers.Default) {
//            val rows = mutableListOf<List<String>>()  // Holds rate values for SNF
//            val rowHeader = mutableListOf("0.0")  // Row header is fixed
//            val columnHeader = mutableSetOf<String>()  // Store unique column values
//
//            // Clear lists before processing
//            rows.clear()
//            columnHeader.clear()
//
//            // Process each fat entry to generate SNF columns
//            positions.forEach { position ->
//                var current = position.from
//                val adjustTo = String.format("%.1f", position.to).toDouble()
//
//                while (current <= adjustTo) {
//                    columnHeader.add(String.format("%.1f", current))
//                    current += 0.1
//                    current = String.format("%.1f", current).toDouble()
//                }
//            }
//
//            // Sort columnHeader to maintain order (important when adding new ranges)
//            val sortedColumnHeader = columnHeader.map { it.toDouble() }.sorted().map { String.format("%.1f", it) }
//
//
//            // Generate a single row with SNF rate calculations
//            val rateRow = sortedColumnHeader.map { colValue ->
//                val matchingPosition = positions.find { it.from <= colValue.toDouble() && it.to >= colValue.toDouble() }
//                if (matchingPosition != null) {
//                    String.format("%.2f", (colValue.toDouble() * matchingPosition.rate / 100))
//                } else {
//                    "0.00" // Default rate when no matching position is found
//                }
//            }
//
//            sortedColumnHeader.forEachIndexed{index,snfValue ->
//                val rateValue = rateRow[index].toDouble()
//                tableDataList.add(TableRowModel(FAT = 0.0, SNF = snfValue.toDouble(), LR = 0.0, Rate = String.format("%.2f", rateValue).toDouble()))
//            }
//
//            // Add rateRow as a single row inside `rows`
//            rows.add(rateRow)
//
//            withContext(Dispatchers.Main) {
//                if (positions.isNotEmpty()) {
//                    populateTables(rows, rowHeader, sortedColumnHeader.toMutableList(), false, isCombineTable = false)
//                    showTable()
//                } else {
//                    // Handle case when no data exists
////                    populateTables(emptyList(), emptyList(), emptyList(), false, isCombineTable = false)
//                }
//            }
//        }
//    }
//
//    @SuppressLint("DefaultLocale")
//    fun generateTables(positions: List<FatEntryModel>, populateTables: (List<List<String>>, List<String>, List<String>, Boolean, Boolean) -> Unit) {
//        val generatedRows = mutableListOf<TableRowModel>()
//        val rows = mutableListOf<List<String>>()
//        val rowHeader = mutableListOf<String>()
//        val columnHeader = mutableListOf<String>()
//        var current = 0.0
//        var previousEnd = 0.0
//
//        // Iterate through each position to generate data for each range
//        positions.forEachIndexed { index, position ->
//            // Start from the max of current or position.from to ensure continuity
//            current = if (index == 0) position.from else maxOf(previousEnd, position.from)
//
//            val adjustTo = String.format("%.1f", position.to).toDouble()
//
//            // Add headers (rowHeader and columnHeader) once
//            if (index == 0) {
//                columnHeader.add("0.0")
//                // Add dynamic columns like "C1", "C2", etc.
////                for (i in 1 until (position.to.toInt() + 1)) {
////                    columnHeader.add("C$i")
////                }
//            }
//
//            // Loop to generate the rows within the current position range
//            while (current <= adjustTo) {
//                val rateCalculate = (position.rate / 100) * current
//
//                // Add the generated row to the list of rows (TableRowModel)
//                generatedRows.add(TableRowModel(FAT = current, SNF = 0.0, LR = 0.0, Rate = String.format("%.2f", rateCalculate).toDouble()))
//
//
//                rows.add(listOf(String.format("%.2f", rateCalculate)))
//
//                rowHeader.add(String.format("%.1f", current))
//                tableDataList.add(TableRowModel(FAT = current, SNF = 0.0, LR = 0.0, Rate = rateCalculate))
//
//                current += 0.1
//                current = String.format("%.1f", current).toDouble()
//            }
//
//
//            // Update previousEnd to the current "to" value for the next iteration's continuity
//            previousEnd = adjustTo
//        }
//
//        // Use withContext to ensure UI updates happen on the main thread
//        GlobalScope.launch(Dispatchers.Default) {
//            withContext(Dispatchers.Main) {
//
//                populateTables(rows, rowHeader, columnHeader, isFatTable = true, isCombineTable = false)
//                showTable()
//            }
//        }
//    }
//
//    private fun populateTables(
//        rows: List<List<String>>,
//        rowHeader: MutableList<String>,
//        columnHeader: MutableList<String>,
//        isFatTable : Boolean,
//        isCombineTable : Boolean,
//    ){
//
//        if(!::mainTable.isInitialized){
//            mainTable = FixedHeaderSubTableLayout(this)
//            binding.FixedHeaderTableLayout.addViews(mainTable, null, null, null)
//        }else {
//            mainTable.parent?.let { (it as ViewGroup).removeView(mainTable) }
//        }
//
//        mainTable.removeAllViews()
//
//        rows.forEach { row->
//
//            val tableRow = FixedHeaderTableRow(this).apply {
//                setBackgroundColor(getColor(R.color.color9d9d9f))
//            }
//
//            row.forEach{cell ->
//                tableRow.addView(createTableCell(this,cell))
//            }
//
//            mainTable.addView(tableRow)
//        }
//
//        //rowHeader Table
//        if(!::rowHeaderTable.isInitialized){
//            rowHeaderTable = FixedHeaderSubTableLayout(this)
//            binding.FixedHeaderTableLayout.addViews(mainTable, columnHeaderTable, rowHeaderTable, cornerTable)
//        }else {
//            rowHeaderTable.parent?.let { (it as ViewGroup).removeView(rowHeaderTable) }
//        }
//        rowHeaderTable.removeAllViews()
//        rowHeaderTable = createHeaderTableLayout(
//            this,
//            rowHeader.size,
//            1,
//            R.drawable.header_table_bg,
//            isFatTable,
//            isCombineTable,
//        ){row,_ ->
//            rowHeader[row - 1]
//        }
//
//        // Safely handle other tables
//        if (!::columnHeaderTable.isInitialized) {
//            columnHeaderTable = FixedHeaderSubTableLayout(this)
//        } else {
//            columnHeaderTable.parent?.let { (it as ViewGroup).removeView(columnHeaderTable) }
//        }
//
//        columnHeaderTable.removeAllViews()
//        columnHeaderTable = createHeaderTableLayout(
//            this,
//            1,
//            columnHeader.size,
//            R.drawable.header_table_bg,
//            isFatTable,
//            isCombineTable,
//        ) { _, col -> columnHeader[col - 1] }
//
//        if (!::cornerTable.isInitialized) {
//            cornerTable = FixedHeaderSubTableLayout(this)
//        } else {
//            cornerTable.parent?.let { (it as ViewGroup).removeView(cornerTable) }
//        }
//
//        binding.FixedHeaderTableLayout.addViews(mainTable,columnHeaderTable, rowHeaderTable, cornerTable)
//
//    }
//
//
//    private fun createHeaderTableLayout(
//        context: Context,
//        rowCount: Int,
//        colCount: Int,
//        backgroundRes: Int,
//        isFatTable: Boolean,
//        isCombineTable : Boolean,
//        contentGenerator: (Int, Int) -> String
//    ): FixedHeaderSubTableLayout {
//        val tableLayout = FixedHeaderSubTableLayout(context)
//        var screenWidth = 0
//        var columnWidth = 0
//        if(isFatTable){
//            screenWidth = resources.displayMetrics.widthPixels
//            columnWidth = if (colCount == 1) {
//                (screenWidth * 0.35).toInt()
//            } else {
//                Timber.d("else width ")
//                (screenWidth / colCount)
//
//            }
//        }
//
//        repeat(rowCount) { row ->
//            val tableRow = FixedHeaderTableRow(context).apply {
//                setBackgroundColor(context.getColor(R.color.textColor))
//            }
//            repeat(colCount) { col ->
////                tableRow.addView(createTableHeaderCell(contentGenerator(row + 1, col + 1)))
//                val cell = createTableHeaderCell(contentGenerator(row + 1, col + 1))
//                if(isFatTable){
//                    val layoutParams = TableRow.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
//                    layoutParams.width = columnWidth
//                    cell.layoutParams = layoutParams
//                }
//                tableRow.addView(cell)
//            }
//            tableLayout.addView(tableRow)
//        }
//
//        return tableLayout
//    }
//
//    private fun createTableLayout(
//        context: Context,
//        rowCount: Int,
//        colCount: Int,
//        backgroundRes: Int,
//        contentGenerator: (Int, Int) -> String,
//
//        ): FixedHeaderSubTableLayout {
//        val tableLayout = FixedHeaderSubTableLayout(context)
//
//        val screenWidth = resources.displayMetrics.widthPixels
//
//        val columnWidth = if(colCount == 1){
//            (screenWidth * 0.45).toInt()
//        }else{
//            (screenWidth / colCount)
//        }
//        repeat(rowCount) { row ->
//            val tableRow = FixedHeaderTableRow(context).apply {
//                setBackgroundColor(context.getColor(R.color.textColor))
//            }
//            repeat(colCount) { col ->
////                tableRow.addView(createTableCell(context, contentGenerator(row + 1, col + 1),backgroundRes))
//                val cell = createTableCell(context, contentGenerator(row + 1, col + 1), backgroundRes)
//                val layoutParams = TableRow.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
//                layoutParams.width = columnWidth  // Explicitly set the width
//                cell.layoutParams = layoutParams
//                tableRow.addView(cell)
//            }
//
//            tableLayout.addView(tableRow)
//        }
//
//        return tableLayout
//    }
//
//    private fun createTableHeaderCell(content: String): View {
//        val bindingTableCell =  LayoutTableCellBinding.inflate(layoutInflater)
//        bindingTableCell.tvTableCell.text = content
//        bindingTableCell.tvTableCell.gravity = Gravity.CENTER
//
//        return bindingTableCell.root
//    }
//
//    private fun createTableCell(
//        context: Context, content: String, backgroundRes: Int = R.drawable.list_border,
//    ): TextView {
//        return TextView(context).apply {
//            text = content
//            gravity = Gravity.CENTER
//            setPadding(5, 5, 5, 5)
//            textSize = 14f
//            setTextColor(context.getColor(R.color.textColor))
//            setBackgroundResource(backgroundRes)
//            /*setOnClickListener {
//                isSelected = !isSelected
//                setBackgroundResource(if (isSelected) R.drawable.selected_border else R.drawable.list_border)
//            }*/
//        }
//    }
//}