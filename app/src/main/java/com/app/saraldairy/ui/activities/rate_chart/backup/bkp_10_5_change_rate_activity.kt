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
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.appcompat.app.AppCompatActivity
//import androidx.core.app.ActivityCompat
//import androidx.core.content.ContextCompat
//import androidx.lifecycle.lifecycleScope
//import androidx.recyclerview.widget.LinearLayoutManager
//import com.app.saraldairy.DairyApp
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
//import com.app.saraldairy.utils.AlertDialogListener
//import com.app.saraldairy.utils.AppConstants
//import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
//import com.app.saraldairy.utils.CommonUtils
//import com.app.saraldairy.utils.ConfirmAlertDialogListener
//import com.app.saraldairy.utils.PreferenceUtils
//import com.app.saraldairy.utils.ToastUtils
//import com.app.saraldairy.utils.Validations
//import com.google.gson.Gson
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.GlobalScope
//import kotlinx.coroutines.launch
//import kotlinx.coroutines.withContext
//import org.apache.poi.ss.usermodel.CellType
//import org.apache.poi.xssf.usermodel.XSSFWorkbook
//import timber.log.Timber
//import java.io.InputStream
//import java.math.BigDecimal
//import java.math.RoundingMode
//import java.util.Calendar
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
//    private var effectiveShift = ""
//    private var milkType = ""
//    private val fatEntryList = mutableListOf<FatEntryModel>()
//    private val snfEntryList = mutableListOf<FatEntryModel>()
//    private val fatBonusList = mutableListOf<BonusEntryModel>()
//    private val snfBonusList = mutableListOf<BonusEntryModel>()
//    private lateinit var fatEntryAdapter: StepsAdapter
//    private lateinit var snfEntryAdapter: StepsAdapter
//    private lateinit var fatBonusAdapter: BonusRateAdapter
//    private lateinit var snfBonusAdapter: BonusRateAdapter
//    var selectedDate = ""
//    private var isExcelFileSelected = false // Track Excel file selection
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
//        if (CommonUtils.checkInternet(this)) {
//            getDropDownApi()
//        } else {
//            ToastUtils.showNoInternetToast(this)
//        }
//    }
//
//    private fun getDropDownApi() {
//        rateChartViewModel.getRateChartDropDownFormat(this)
//    }
//
//    private fun observeDropDownApi() {
//        rateChartViewModel.rateChartDropdownResult.observe(this) { response ->
//            if (response.issuccessful) {
//                try {
//                    rateChartFormatList.clear()
//                    rateChartFormatList.addAll(response.data)
//                    val rateChartFormat = rateChartFormatList.map { SearchableSpinnerModel(it.RateCardFormat) }
//                    val stateAdapter = SpinnerAdapter(this, rateChartFormat)
//                    binding.spinnerRateChartFormat.adapter = stateAdapter
//
//                    binding.llExcel.visibility = View.VISIBLE
//                    binding.llTopRate.visibility = View.GONE
//                    binding.llRateFormat.visibility = View.GONE
//                    binding.FixedHeaderTableLayout.visibility = View.VISIBLE
//                } catch (ex: Exception) {
//                    ex.printStackTrace()
//                }
//            }
//        }
//    }
//
//    private fun observeAddRateChartApi() {
//        rateChartViewModel.addRateChartResult.observe(this) { response ->
//            if (response.issuccessful) {
//                ToastUtils.successToast(this, response.message)
//                finish()
//            } else {
//                ToastUtils.errorToast(this, response.message)
//            }
//        }
//    }
//
//    private fun initView() {
//        Log.d("TAG", "initView cattle type : ${PreferenceUtils.getString(AppConstants.PREF_CATEL_TYPE)}")
//
//        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.rate_chart_title_edit)
//        binding.layoutToolbar.ivBack.visibility = View.VISIBLE
//        binding.layoutToolbar.tvSave.visibility = View.VISIBLE
//        binding.rvFat.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
//        binding.rvSnf.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
//        binding.rvFatBonus.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
//        binding.rvSnfBonus.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
//
//        fatEntryAdapter = StepsAdapter(
//            fatEntryList,
//            onGenerateTable = { data -> },
//            onRemoveItem = { position ->
//                if (fatEntryList.size == 1) {
//                    fatEntryAdapter.removeItem(0)
//                } else {
//                    fatEntryAdapter.removeItem(position)
//                }
//            })
//
//        binding.rvFat.adapter = fatEntryAdapter
//
//        snfEntryAdapter = StepsAdapter(
//            snfEntryList,
//            onGenerateTable = { data -> },
//            onRemoveItem = { position ->
//                if (snfEntryList.size == 1) {
//                    snfEntryAdapter.removeItem(0)
//                } else {
//                    snfEntryAdapter.removeItem(position)
//                }
//            })
//
//        binding.rvSnf.adapter = snfEntryAdapter
//
//        fatBonusAdapter = BonusRateAdapter(
//            fatBonusList,
//            onGenerateTable = { data -> },
//            onRemoveItem = { position -> }
//        )
//
//        binding.rvFatBonus.adapter = fatBonusAdapter
//
//        snfBonusAdapter = BonusRateAdapter(
//            snfBonusList,
//            onGenerateTable = { data -> },
//            onRemoveItem = { position -> }
//        )
//
//        binding.rvSnfBonus.adapter = snfBonusAdapter
//    }
//
//    private fun initTableView() {
//        mainTable = FixedHeaderSubTableLayout(this)
//        columnHeaderTable = FixedHeaderSubTableLayout(this)
//        rowHeaderTable = FixedHeaderSubTableLayout(this)
//        cornerTable = FixedHeaderSubTableLayout(this)
//
//        mainTable = createTableLayout(this, 1, 1, R.drawable.list_border) { row, col ->
//            ""
//        }
//        columnHeaderTable = createHeaderTableLayout(
//            this,
//            1,
//            1,
//            R.drawable.header_table_bg,
//            false,
//            false
//        ) { row, col ->
//            "0.0"
//        }
//        rowHeaderTable = createHeaderTableLayout(
//            this,
//            1,
//            1,
//            R.drawable.header_table_bg,
//            false,
//            false
//        ) { row, _ ->
//            "0.0"
//        }
//        cornerTable = createHeaderTableLayout(
//            this,
//            1,
//            1,
//            R.drawable.header_table_bg,
//            false,
//            isCombineTable = false
//        ) { row, _ ->
//            val collectionInputType = DairyApp.appDatabase.settingsDao().getAllSettings(
//                PreferenceUtils.getString(PREF_SD_ID)
//            ).firstOrNull()?.CollectionInput
//            if (collectionInputType == "1006") "FAT/CLR" else "FAT/SNF"
//        }
//
//        columnHeaderTable.setBackgroundResource(R.drawable.bottom_border)
//        rowHeaderTable.setBackgroundColor(getColor(R.color.textColor))
//        cornerTable.setBackgroundColor(getColor(R.color.textColor))
//        binding.FixedHeaderTableLayout.minScale = 0.1f
//
//        binding.FixedHeaderTableLayout.addViews(mainTable, columnHeaderTable, rowHeaderTable, cornerTable)
//
//        hideDefaultTable()
//    }
//
//    private fun hideDefaultTable() {
//        mainTable.visibility = View.GONE
//        columnHeaderTable.visibility = View.GONE
//        rowHeaderTable.visibility = View.GONE
//        cornerTable.visibility = View.GONE
//    }
//
//    private fun showTable() {
//        mainTable.visibility = View.VISIBLE
//        columnHeaderTable.visibility = View.VISIBLE
//        rowHeaderTable.visibility = View.VISIBLE
//        cornerTable.visibility = View.VISIBLE
//    }
//
//    private fun isStoragePermissionGranted(): Boolean {
//        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            Environment.isExternalStorageManager()
//        } else {
//            val readPermission = ContextCompat.checkSelfPermission(
//                this, android.Manifest.permission.READ_EXTERNAL_STORAGE
//            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
//            val writePermission = ContextCompat.checkSelfPermission(
//                this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE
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
//    private fun requestStoragePermission() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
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
//    private fun setListeners() {
//        val calendar = Calendar.getInstance()
//        val year = calendar.get(Calendar.YEAR)
//        val month = calendar.get(Calendar.MONTH)
//        val day = calendar.get(Calendar.DAY_OF_MONTH)
//
//        binding.tvSelectDate.setOnClickListener {
//            val dpd = DatePickerDialog(
//                this, R.style.DatePickerTheme, DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
//                    val dateStr = "$year-${monthOfYear + 1}-$dayOfMonth"
//                    binding.tvSelectDate.text = CommonUtils.getFormattedDate(dateStr, "yyyy-MM-dd", "dd MMMM yyyy")
//                    selectedDate = CommonUtils.getFormattedDate(dateStr, "yyyy-MM-dd", "yyyy-MM-dd")
//                }, year, month, day
//            )
//            dpd.show()
//        }
//
//        binding.layoutToolbar.ivBack.setOnClickListener {
//            if (tableDataList.isEmpty()) {
//                finish()
//            } else {
//                CommonUtils.showCustomConfirmDialog(
//                    this,
//                    title = getString(R.string.rate_chart_update),
//                    message = getString(R.string.rate_chart_dialog_discard_desc),
//                    cancelText = getString(R.string.yes),
//                    okText = getString(R.string.no),
//                    listener = object : ConfirmAlertDialogListener {
//                        override fun onCancel() {
//                            finish()
//                        }
//
//                        override fun onOk() {}
//                    })
//            }
//        }
//
//        binding.llFatMainSteps.setOnClickListener {
//            showStepsDialog(this, getString(R.string.fat_steps), true, false, false)
//        }
//
//        binding.llSnfMainSteps.setOnClickListener {
//            showStepsDialog(this, getString(R.string.snf_steps), false, false, false)
//        }
//
//        binding.layoutToolbar.tvSave.setOnClickListener {
//            Timber.d("tableDataList : ${tableDataList.size}")
//            val jsonFormat = Gson().toJson(tableDataList)
//            Log.d("tag", "Date : $selectedDate")
//            Log.d("tag", "Effective Shift : $effectiveShift")
//            Log.d("tag", "Milk Type : $milkType")
//            Log.d("tag", "ChartData : $jsonFormat")
//
//            // Check if we're in Excel mode (position 0) or manual mode (position 1)
//            if (binding.llTopRate.visibility == View.VISIBLE && binding.llRateFormat.visibility == View.VISIBLE) {
//                // Manual mode
//                if (binding.tvSelectDate.text.isEmpty()) {
//                    ToastUtils.errorToast(this, getString(R.string.validation_effective_date))
//                } else if (milkType == "") {
//                    ToastUtils.errorToast(this, getString(R.string.validation_select_milk_type))
//                } else if (effectiveShift == "") {
//                    ToastUtils.errorToast(this, getString(R.string.validation_effective_shift))
//                } else if (tableDataList.isEmpty()) {
//                    ToastUtils.errorToast(this, getString(R.string.validation_effective_rate_chart))
//                } else {
//                    saveRateChart()
//                }
//            } else {
//                // Excel mode
//                if (binding.tvSelectDate.text.isEmpty()) {
//                    ToastUtils.errorToast(this, getString(R.string.validation_effective_date))
//                } else if (milkType == "") {
//                    ToastUtils.errorToast(this, getString(R.string.validation_select_milk_type))
//                } else if (effectiveShift == "") {
//                    ToastUtils.errorToast(this, getString(R.string.validation_effective_shift))
//                } else if (!isExcelFileSelected) {
//                    ToastUtils.errorToast(this, getString(R.string.validation_effective_excel_chart))
//                } else if (tableDataList.isEmpty()) {
//                    ToastUtils.errorToast(this, "No valid data loaded from Excel file. Please ensure the file has the correct format.")
//                } else {
//                    saveRateChart()
//                }
//            }
//        }
//
//        binding.rgEffectiveShift.setOnCheckedChangeListener { radioGroup, it ->
//            val selectedRadioButton = findViewById<RadioButton>(it)
//            selectedRadioButton?.let {
//                val selectedText = it.text.toString()
//                effectiveShift = if (selectedText == getString(R.string.morning)) "M" else "E"
//            }
//        }
//
//        binding.rgMilkType.setOnCheckedChangeListener { radioGroup, it ->
//            val selectedRadioButton = findViewById<RadioButton>(it)
//            selectedRadioButton?.let {
//                val selectedText = it.text.toString()
//                milkType = if (selectedText == getString(R.string.cow)) "C" else "B"
//            }
//        }
//
//        binding.ivAddFatBonus.setOnClickListener {
//            showStepsDialog(this, getString(R.string.fat_steps), true, true, true)
//        }
//
//        binding.ivAddSnfBonus.setOnClickListener {
//            showStepsDialog(this, getString(R.string.snf_steps), false, true, false)
//        }
//
//        binding.spinnerRateChartFormat.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
//            override fun onNothingSelected(p0: AdapterView<*>?) {}
//
//            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
//                mainTable.removeAllViews()
//                binding.FixedHeaderTableLayout.visibility = View.GONE
//                binding.tvSelectExcel.hint = getString(R.string.click_to_select)
//                tableDataList.clear() // Clear tableDataList when changing mode
//                isExcelFileSelected = false // Reset Excel file selection
//
//                if (position == 0) {
//                    binding.llExcel.visibility = View.VISIBLE
//                    binding.llTopRate.visibility = View.VISIBLE
//                    binding.llRateFormat.visibility = View.GONE
//                } else if (position == 1) {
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
//    }
//
//    private fun saveRateChart() {
//        if (CommonUtils.checkInternet(this)) {
//            val importRateDetails = tableDataList.map { map ->
//                ImportRateDetail(
//                    FAT = map.FAT,
//                    LR = map.LR,
//                    Rate = map.Rate,
//                    SNF = map.SNF
//                )
//            }
//
//            val requestPayload = RequestRateJsonModel(
//                EffectiveDate = selectedDate,
//                EffectiveShift = effectiveShift,
//                ImportRateDetails = importRateDetails,
//                CompanyId = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID).toString(),
//                UserId = PreferenceUtils.getString(AppConstants.PREF_USER_ID).toString(),
//                SDID = PreferenceUtils.getString(AppConstants.PREF_SD_ID).toString(),
//                CattelType = milkType
//            )
//
//            Log.d("TAG", "maps params : ${requestPayload.toString()}")
//            rateChartViewModel.addRateChart(this, requestPayload)
//        } else {
//            ToastUtils.showNoInternetToast(this)
//        }
//    }
//
//    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
//        super.onActivityResult(requestCode, resultCode, data)
//        if (requestCode == REQUEST_CODE_PICK_EXCEL && resultCode == RESULT_OK) {
//            data?.data?.let { uri ->
//                binding.progressBar.visibility = View.VISIBLE
//                binding.FixedHeaderTableLayout.visibility = View.GONE
//                isExcelFileSelected = true // Mark Excel file as selected
//
//                lifecycleScope.launch(Dispatchers.IO) {
//                    readExcelFile(uri)
//                }
//            }
//        }
//    }
//
//    private suspend fun readExcelFile(uri: Uri) {
//        try {
//            val contentResolver: ContentResolver = contentResolver
//            val inputStream: InputStream? = contentResolver.openInputStream(uri)
//
//            inputStream?.let {
//                val excelData = parseExcelFile(it)
//                if (excelData.isEmpty()) {
//                    withContext(Dispatchers.Main) {
//                        ToastUtils.errorToast(
//                            this@ChangeRateChartActivity,
//                            "Excel file is empty or has an invalid format. Ensure it contains FAT and CLR/SNF data."
//                        )
//                        binding.progressBar.visibility = View.GONE
//                        isExcelFileSelected = false
//                    }
//                    return@let
//                }
//
//                Log.d("TAG", "Parsed Excel data size: ${excelData.size}")
//                generateTableFromExcelData(excelData)
//                val fullPath = uri.path ?: "unknown_file"
//                val fileName = fullPath.substringAfterLast("%2F").substringAfterLast("/")
//                withContext(Dispatchers.Main) {
//                    binding.tvSelectExcel.text = fileName
//                    binding.progressBar.visibility = View.GONE
//                    if (excelData.isNotEmpty()) {
//                        showTable()
//                    }
//                }
//                processExcelData(excelData)
//            } ?: run {
//                withContext(Dispatchers.Main) {
//                    ToastUtils.errorToast(this@ChangeRateChartActivity, "Failed to open Excel file")
//                    binding.progressBar.visibility = View.GONE
//                    isExcelFileSelected = false
//                }
//            }
//        } catch (e: Exception) {
//            Log.e("FileAccess", "Error accessing file: $uri", e)
//            withContext(Dispatchers.Main) {
//                ToastUtils.errorToast(this@ChangeRateChartActivity, "Error reading Excel file: ${e.message}")
//                binding.progressBar.visibility = View.GONE
//                isExcelFileSelected = false
//            }
//        }
//    }
//
//    private fun processExcelData(excelData: List<ExcelModel>) {
//        CoroutineScope(Dispatchers.IO).launch {
//            val tableDataLists = mutableListOf<TableRowModel>()
//            val settings = DairyApp.appDatabase.settingsDao().getAllSettings(
//                PreferenceUtils.getString(PREF_SD_ID)
//            )
//            val collectionInputType = settings.firstOrNull()?.CollectionInput ?: "1005" // Default to FAT+SNF if null
//
//            Log.d("TAG", "Processing Excel data with collectionInputType: $collectionInputType")
//            excelData.forEachIndexed { index, entry ->
//                Log.d("TAG", "Excel entry $index: x=${entry.x}, y=${entry.y}, amount=${entry.amount}")
//                when (collectionInputType) {
//                    "1005" -> {
//                        tableDataLists.add(
//                            TableRowModel(
//                                FAT = entry.x,
//                                SNF = entry.y,
//                                LR = 0.0,
//                                Rate = entry.amount,
//                                originalRate = entry.amount
//                            )
//                        )
//                    }
//                    "1006" -> {
//                        tableDataLists.add(
//                            TableRowModel(
//                                FAT = entry.x,
//                                SNF = 0.0,
//                                LR = entry.y,
//                                Rate = entry.amount,
//                                originalRate = entry.amount
//                            )
//                        )
//                    }
//                }
//            }
//
//            withContext(Dispatchers.Main) {
//                tableDataList.clear()
//                tableDataList.addAll(tableDataLists)
//                Log.d("TAG", "tableDataList populated with ${tableDataList.size} items")
//                if (tableDataList.isEmpty()) {
//                    ToastUtils.errorToast(
//                        this@ChangeRateChartActivity,
//                        "No valid data loaded from Excel file. Check file format and content."
//                    )
//                    isExcelFileSelected = false
//                    binding.tvSelectExcel.text = getString(R.string.click_to_select)
//                } else {
//                    binding.progressBar.visibility = View.GONE
//                    showTable()
//                }
//            }
//        }
//    }
//
//    private fun parseExcelFile(inputStream: InputStream): List<ExcelModel> {
//        val excelData = mutableListOf<ExcelModel>()
//        try {
//            val workbook = XSSFWorkbook(inputStream)
//            val sheet = workbook.getSheetAt(0) ?: run {
//                Log.e("ParseExcel", "No sheet found in Excel file")
//                return emptyList()
//            }
//
//            val rowCount = sheet.physicalNumberOfRows
//            Log.d("TAG", "Excel sheet has $rowCount rows")
//
//            if (rowCount < 2) {
//                Log.e("ParseExcel", "Excel file has insufficient rows (less than 2)")
//                workbook.close()
//                return emptyList()
//            }
//
//            val firstRow = sheet.getRow(0) ?: run {
//                Log.e("ParseExcel", "First row is null")
//                workbook.close()
//                return emptyList()
//            }
//
//            val yValues = mutableListOf<Double>()
//            for (i in 1 until firstRow.physicalNumberOfCells) {
//                val cell = firstRow.getCell(i)
//                val cellValue = when {
//                    cell == null -> 0.0
//                    cell.cellType == CellType.NUMERIC -> cell.numericCellValue
//                    cell.cellType == CellType.STRING -> cell.stringCellValue.toDoubleOrNull() ?: 0.0
//                    else -> 0.0
//                }
//                yValues.add(cellValue)
//            }
//            Log.d("TAG", "Parsed yValues (column headers): $yValues")
//
//            if (yValues.isEmpty()) {
//                Log.e("ParseExcel", "No valid y-values (column headers) found in first row")
//                workbook.close()
//                return emptyList()
//            }
//
//            for (rowIndex in 1 until sheet.physicalNumberOfRows) {
//                val row = sheet.getRow(rowIndex) ?: continue
//                val xCell = row.getCell(0)
//                if (xCell == null || (xCell.cellType != CellType.NUMERIC && xCell.cellType != CellType.STRING)) {
//                    Log.d("TAG", "Skipping row $rowIndex: Invalid or missing x-value")
//                    continue
//                }
//
//                val x = when (xCell.cellType) {
//                    CellType.NUMERIC -> xCell.numericCellValue
//                    CellType.STRING -> xCell.stringCellValue.toDoubleOrNull() ?: continue
//                    else -> continue
//                }
//
//                for (i in 1 until row.physicalNumberOfCells) {
//                    val cell = row.getCell(i)
//                    val amount = when {
//                        cell == null -> 0.0
//                        cell.cellType == CellType.NUMERIC -> cell.numericCellValue
//                        cell.cellType == CellType.STRING -> cell.stringCellValue.toDoubleOrNull() ?: 0.0
//                        else -> 0.0
//                    }
//                    val y = yValues.getOrNull(i - 1) ?: 0.0
//                    excelData.add(ExcelModel(x, y, amount))
//                }
//            }
//
//            workbook.close()
//            Log.d("TAG", "Parsed Excel file with ${excelData.size} entries")
//        } catch (e: Exception) {
//            Log.e("ParseExcel", "Error parsing Excel file: ${e.message}", e)
//        }
//        return excelData
//    }
//
//    private fun generateTableFromExcelData(data: List<ExcelModel>) {
//        CoroutineScope(Dispatchers.IO).launch {
//            val settings = DairyApp.appDatabase.settingsDao().getAllSettings(
//                PreferenceUtils.getString(PREF_SD_ID)
//            )
//            val collectionInputType = settings.firstOrNull()?.CollectionInput
//
//            val xValues = data.map { it.x }.toSet().sorted().toMutableList()
//            val yValues = data.map { it.y }.toSet().sorted().toMutableList()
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
//            val dataMap = HashMap<Pair<Double, Double>, Double>(data.size)
//            data.forEach { dataMap[it.x to it.y] = it.amount }
//
//            val rowHeader = xValues.map { String.format("%.1f", it) }
//            val columnHeader = yValues.map { String.format("%.1f", it) }
//
//            val rows = mutableListOf<List<String>>()
//            xValues.forEach { x ->
//                val row = yValues.map { y ->
//                    String.format("%.2f", dataMap[x to y] ?: 0.0)
//                }
//                rows.add(row)
//            }
//
//            withContext(Dispatchers.Main) {
//                binding.FixedHeaderTableLayout.visibility = View.VISIBLE
//                populateTables(
//                    rows,
//                    rowHeader.toMutableList(),
//                    columnHeader.toMutableList(),
//                    isFatTable = collectionInputType == "1006",
//                    isCombineTable = collectionInputType == "1005"
//                )
//                showTable()
//                Log.d("TAG", "Table generated with ${rows.size} rows")
//            }
//        }
//    }
//
//    @SuppressLint("DefaultLocale")
//    fun showStepsDialog(
//        activity: AppCompatActivity, title: String, isFatClicked: Boolean,
//        isBonus: Boolean, isFatBonus: Boolean
//    ) {
//        val dialog = Dialog(activity, R.style.DialogTheme)
//        val dialogView = activity.layoutInflater.inflate(R.layout.dialog_rate_steps, null)
//        val dialogBinding = DialogRateStepsBinding.bind(dialogView)
//        dialog.setContentView(dialogView)
//        dialog.setCancelable(true)
//
//        if (isBonus) {
//            dialogBinding.radioGroupBonus.visibility = View.VISIBLE
//        } else {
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
//        if (isBonus) {
//            if (isFatBonus) {
//                if (fatBonusList.isNotEmpty()) {
//                    val lastPosition = fatBonusList.last()
//                    val lastFromValue = lastPosition.to
//                    val nextFromValue = String.format("%.1f", lastFromValue + 0.1).toDouble()
//                    dialogBinding.etFrom.setText(nextFromValue.toString())
//                    dialogBinding.etFrom.isEnabled = false
//                } else {
//                    dialogBinding.etFrom.isEnabled = true
//                }
//            } else {
//                if (snfBonusList.isNotEmpty()) {
//                    val lastPosition = snfBonusList.last()
//                    val lastFromValue = lastPosition.to
//                    val nextFromValue = String.format("%.1f", lastFromValue + 0.1).toDouble()
//                    dialogBinding.etFrom.setText(nextFromValue.toString())
//                    dialogBinding.etFrom.isEnabled = false
//                } else {
//                    dialogBinding.etFrom.isEnabled = true
//                }
//            }
//        } else {
//            if (isFatClicked) {
//                if (fatEntryList.isNotEmpty()) {
//                    val lastPosition = fatEntryList.last()
//                    val lastFromValue = lastPosition.to
//                    val nextFromValue = String.format("%.1f", lastFromValue + 0.1).toDouble()
//                    dialogBinding.etFrom.setText(nextFromValue.toString())
//                    dialogBinding.etFrom.isEnabled = false
//                }
//            } else {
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
//            if (Validations.validateEmptyField(
//                    dialogBinding.etFrom, dialogBinding.tlFrom,
//                    getString(R.string.validation_please_enter_from_rate)
//                ) && Validations.validateEmptyField(
//                    dialogBinding.etTo, dialogBinding.tlTo,
//                    getString(R.string.validation_please_enter_to_rate)
//                ) && Validations.validateEmptyField(
//                    dialogBinding.etRate, dialogBinding.tlRate,
//                    getString(R.string.validation_please_enter_rate)
//                )
//            ) {
//                binding.FixedHeaderTableLayout.visibility = View.VISIBLE
//                Log.d("TAG", "showStepsDialog tableDataList : ${tableDataList.size}")
//                if (isBonus) {
//                    if (!dialogBinding.radioBonus.isChecked && !dialogBinding.radioPenalty.isChecked) {
//                        ToastUtils.errorToast(this, getString(R.string.validation_please_select_bonus))
//                        return@setOnClickListener
//                    } else {
//                        if (isFatBonus) {
//                            tableDataList.forEach { row -> row.Rate = row.originalRate }
//                            binding.llBonus.visibility = View.VISIBLE
//
//                            fatBonusAdapter = BonusRateAdapter(
//                                fatBonusList,
//                                onGenerateTable = { data -> },
//                                onRemoveItem = { position ->
//                                    if (position >= 0 && position < fatBonusList.size) {
//                                        if (fatBonusList.size == 0) {
//                                            fatBonusAdapter.removeItem(0)
//                                        } else {
//                                            fatBonusAdapter.removeItem(position)
//                                        }
//
//                                        if (fatEntryList.isNotEmpty()) {
//                                            if (snfEntryList.isNotEmpty()) {
//                                                generateCombinedTable(fatEntryList, snfEntryList) { rows, rowHeader, columnHeader, _, _ -> }
//                                            } else {
//                                                generateTables(fatEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                                    println("Row Headers: $rowHeader")
//                                                    println("Column Headers: $columnHeader")
//                                                    println("Rows: $rows")
//                                                }
//                                            }
//                                        }
//                                        fatBonusAdapter.notifyDataSetChanged()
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
//
//                            val newEntry = BonusEntryModel(from, to, rate, isBonusAdd)
//                            fatBonusList.add(newEntry)
//                            fatBonusAdapter.notifyItemInserted(fatBonusList.size - 1)
//
//                            GlobalScope.launch(Dispatchers.Default) {
//                                tableDataList.forEach { row -> row.Rate = row.originalRate }
//                                fatBonusList.forEach { bonus ->
//                                    tableDataList.forEach { row ->
//                                        if (row.FAT in bonus.from..bonus.to) {
//                                            row.Rate += if (bonus.isBonus) bonus.rate else -bonus.rate
//                                        }
//                                    }
//                                }
//
//                                withContext(Dispatchers.Main) {
//                                    val rows = tableDataList.map { listOf(String.format("%.2f", it.Rate)) }
//                                    val rowHeader = tableDataList.map { String.format("%.1f", it.FAT) }
//                                    val columnHeader = listOf("0.0")
//
//                                    populateTables(rows, rowHeader.toMutableList(), columnHeader.toMutableList(), isFatTable = true, isCombineTable = false)
//                                    showTable()
//                                    fatBonusAdapter.notifyDataSetChanged()
//                                }
//                            }
//
//                            dialog.dismiss()
//                            Log.d("TAG", "isFatBonus: $isFatBonus")
//                        } else {
//                            Log.d("TAG", "isFatBonus else : $isFatBonus")
//                            tableDataList.forEach { row -> row.Rate = row.originalRate }
//                            if (binding.llBonus.visibility == View.GONE || binding.llBonus.visibility == View.INVISIBLE) {
//                                binding.llBonus.visibility = View.INVISIBLE
//                            }
//
//                            binding.llBonus2.visibility = View.VISIBLE
//
//                            snfBonusAdapter = BonusRateAdapter(
//                                snfBonusList,
//                                onGenerateTable = { data -> },
//                                onRemoveItem = { position ->
//                                    if (position >= 0 && position < snfBonusList.size) {
//                                        if (snfBonusList.size == 0) {
//                                            snfBonusAdapter.removeItem(0)
//                                        } else {
//                                            snfBonusAdapter.removeItem(position)
//                                        }
//
//                                        if (fatBonusList.isEmpty() && snfBonusList.isNotEmpty()) {
//                                            generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                                println("Row Headers: $rowHeader")
//                                                println("Column Headers: $columnHeader")
//                                                println("Rows: $rows")
//                                            }
//                                        } else {
//                                            if (fatEntryList.isEmpty() && snfEntryList.isNotEmpty()) {
//                                                generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                                    println("Row Headers: $rowHeader")
//                                                    println("Column Headers: $columnHeader")
//                                                    println("Rows: $rows")
//                                                }
//                                            } else {
//                                                generateCombinedTable(fatEntryList, snfEntryList) { rows, rowHeader, columnHeader, _, _ -> }
//                                            }
//                                        }
//                                        snfBonusAdapter.notifyDataSetChanged()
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
//
//                            val newEntry = BonusEntryModel(from, to, rate, isBonusAdd)
//                            snfBonusList.add(newEntry)
//                            snfBonusAdapter.notifyItemInserted(snfBonusList.size - 1)
//
//                            GlobalScope.launch(Dispatchers.Default) {
//                                if (fatBonusList.isEmpty()) {
//                                    tableDataList.forEach { row -> row.Rate = row.originalRate }
//                                    snfBonusList.forEach { add ->
//                                        tableDataList.forEach { row ->
//                                            if (row.SNF in add.from..add.to) {
//                                                row.Rate += if (add.isBonus) add.rate else -add.rate
//                                            }
//                                        }
//                                    }
//
//                                    withContext(Dispatchers.Main) {
//                                        snfBonusAdapter.notifyDataSetChanged()
//                                        val snfColumnValues = mutableListOf<String>()
//                                        val snfRates = mutableListOf<String>()
//
//                                        tableDataList.forEach { row ->
//                                            snfColumnValues.add(String.format("%.1f", row.SNF))
//                                            snfRates.add(String.format("%.2f", row.Rate))
//                                        }
//
//                                        val rowHeader = listOf("0.0")
//                                        val rows = listOf(snfRates)
//
//                                        GlobalScope.launch(Dispatchers.Main) {
//                                            snfBonusAdapter.notifyDataSetChanged()
//                                            populateTables(
//                                                rows,
//                                                rowHeader.toMutableList(),
//                                                snfColumnValues,
//                                                isFatTable = false,
//                                                isCombineTable = false
//                                            )
//                                            showTable()
//                                        }
//                                    }
//                                } else {
//                                    withContext(Dispatchers.Main) {
//                                        val rows = tableDataList.map { listOf(String.format("%.2f", it.Rate)) }
//                                        val rowHeader = tableDataList.map { String.format("%.1f", it.SNF) }
//                                        val columnHeader = listOf("0.0")
//
//                                        populateTables(rows, rowHeader.toMutableList(), columnHeader.toMutableList(), isFatTable = false, isCombineTable = false)
//                                        showTable()
//                                        snfBonusAdapter.notifyDataSetChanged()
//                                    }
//                                }
//                            }
//
//                            dialog.dismiss()
//                        }
//                    }
//                } else {
//                    if (!isFatClicked) {
//                        binding.llSnfSteps.visibility = View.VISIBLE
//                        binding.viewStepsTop.visibility = View.VISIBLE
//                        binding.viewStepsBottom.visibility = View.VISIBLE
//                        binding.viewCenterSteps.visibility = View.VISIBLE
//
//                        val from = dialogBinding.etFrom.text.toString().toDoubleOrNull() ?: 0.0
//                        val to = dialogBinding.etTo.text.toString().toDoubleOrNull() ?: 0.0
//                        val rate = dialogBinding.etRate.text.toString().toDoubleOrNull() ?: 0.0
//
//                        val newEntry = FatEntryModel(from, to, rate)
//                        snfEntryList.add(newEntry)
//                        snfEntryAdapter.notifyItemInserted(snfEntryList.size - 1)
//                        snfEntryAdapter.notifyDataSetChanged()
//
//                        snfEntryAdapter = StepsAdapter(
//                            snfEntryList,
//                            onGenerateTable = { data -> },
//                            onRemoveItem = { position ->
//                                if (snfEntryList.size == 0) {
//                                    snfEntryAdapter.removeItem(0)
//                                } else {
//                                    snfEntryAdapter.removeItem(position)
//                                }
//
//                                if (snfEntryList.isNotEmpty()) {
//                                    if (fatEntryList.isNotEmpty()) {
//                                        generateCombinedTable(fatEntryList, snfEntryList) { rows, rowHeader, columnHeader, _, _ -> }
//                                    } else {
//                                        binding.llFatSteps.visibility = View.INVISIBLE
//                                        generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                            println("Row Headers: $rowHeader")
//                                            println("Column Headers: $columnHeader")
//                                            println("Rows: $rows")
//                                        }
//                                    }
//                                } else {
//                                    if (fatEntryList.isNotEmpty()) {
//                                        generateTables(fatEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                            println("Row Headers: $rowHeader")
//                                            println("Column Headers: $columnHeader")
//                                            println("Rows: $rows")
//                                        }
//                                    } else {
//                                        snfEntryList.clear()
//                                        fatEntryList.clear()
//                                        binding.FixedHeaderTableLayout.visibility = View.GONE
//                                    }
//                                }
//
//                                snfEntryAdapter.notifyDataSetChanged()
//                                fatEntryAdapter.notifyDataSetChanged()
//                            })
//
//                        binding.rvSnf.adapter = snfEntryAdapter
//
//                        if (snfEntryList.isNotEmpty()) {
//                            generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                println("Row Headers: $rowHeader")
//                                println("Column Headers: $columnHeader")
//                                println("Rows: $rows")
//                            }
//                        }
//                    } else {
//                        if (snfEntryList.isNotEmpty()) {
//                            binding.llFatSteps.visibility = View.VISIBLE
//                            binding.viewStepsTop.visibility = View.VISIBLE
//                            binding.viewStepsBottom.visibility = View.VISIBLE
//                            binding.viewCenterSteps.visibility = View.VISIBLE
//
//                            val from = dialogBinding.etFrom.text.toString().toDoubleOrNull() ?: 0.0
//                            val to = dialogBinding.etTo.text.toString().toDoubleOrNull() ?: 0.0
//                            val rate = dialogBinding.etRate.text.toString().toDoubleOrNull() ?: 0.0
//
//                            val newEntry = FatEntryModel(from, to, rate)
//                            fatEntryList.add(newEntry)
//                            fatEntryAdapter.notifyItemInserted(fatEntryList.size - 1)
//                            fatEntryAdapter.notifyDataSetChanged()
//
//                            fatEntryAdapter = StepsAdapter(
//                                fatEntryList,
//                                onGenerateTable = { data -> },
//                                onRemoveItem = { position ->
//                                    if (fatEntryList.size == 0) {
//                                        fatEntryAdapter.removeItem(0)
//                                    } else {
//                                        fatEntryAdapter.removeItem(position)
//                                    }
//
//                                    if (fatEntryList.isNotEmpty()) {
//                                        if (snfEntryList.isNotEmpty()) {
//                                            generateCombinedTable(fatEntryList, snfEntryList) { rows, rowHeader, columnHeader, _, _ -> }
//                                        } else {
//                                            generateTables(fatEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                                println("Row Headers: $rowHeader")
//                                                println("Column Headers: $columnHeader")
//                                                println("Rows: $rows")
//                                            }
//                                        }
//                                    } else {
//                                        if (snfEntryList.isNotEmpty()) {
//                                            generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                                println("Row Headers: $rowHeader")
//                                                println("Column Headers: $columnHeader")
//                                                println("Rows: $rows")
//                                            }
//                                        } else {
//                                            fatEntryList.clear()
//                                            binding.FixedHeaderTableLayout.visibility = View.GONE
//                                        }
//                                    }
//
//                                    fatEntryAdapter.notifyDataSetChanged()
//                                })
//
//                            binding.rvFat.adapter = fatEntryAdapter
//
//                            if (fatEntryList.isNotEmpty()) {
//                                if (snfEntryList.isNotEmpty()) {
//                                    generateCombinedTable(fatEntryList, snfEntryList) { rows, rowHeader, columnHeader, _, _ -> }
//                                } else {
//                                    generateTables(fatEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                        println("Row Headers: $rowHeader")
//                                        println("Column Headers: $columnHeader")
//                                        println("Rows: $rows")
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//
//                if (fatEntryList.isNotEmpty() && snfEntryList.isNotEmpty()) {
//                    generateCombinedTable(fatEntryList, snfEntryList) { rows, rowHeader, columnHeader, _, _ -> }
//                    dialog.dismiss()
//                } else {
//                    if (isBonus) {
//                        if (fatEntryList.isNotEmpty() && snfEntryList.isEmpty()) {
//                            GlobalScope.launch(Dispatchers.Default) {
//                                tableDataList.forEach { row -> row.Rate = row.originalRate }
//                                fatBonusList.forEach { bonus ->
//                                    tableDataList.forEach { row ->
//                                        if (row.FAT in bonus.from..bonus.to) {
//                                            row.Rate += if (bonus.isBonus) bonus.rate else -bonus.rate
//                                        }
//                                    }
//                                }
//
//                                withContext(Dispatchers.Main) {
//                                    val rows = tableDataList.distinct().map { listOf(String.format("%.2f", it.Rate)) }
//                                    val rowHeader = tableDataList.distinct().map { String.format("%.1f", it.FAT) }
//                                    val columnHeader = listOf("0.0")
//
//                                    populateTables(rows, rowHeader.toMutableList(), columnHeader.toMutableList(), isFatTable = true, isCombineTable = false)
//                                    showTable()
//                                    fatBonusAdapter.notifyDataSetChanged()
//                                }
//                            }
//                        }
//                        Timber.tag("TAG").d("else isBonus 480 : %s", isBonus)
//                    } else {
//                        if (isFatClicked) {
//                            binding.llFatSteps.visibility = View.VISIBLE
//                            binding.viewStepsTop.visibility = View.VISIBLE
//                            binding.viewStepsBottom.visibility = View.VISIBLE
//                            binding.viewCenterSteps.visibility = View.VISIBLE
//
//                            val from = dialogBinding.etFrom.text.toString().toDoubleOrNull() ?: 0.0
//                            val to = dialogBinding.etTo.text.toString().toDoubleOrNull() ?: 0.0
//                            val rate = dialogBinding.etRate.text.toString().toDoubleOrNull() ?: 0.0
//
//                            val newEntry = FatEntryModel(from, to, rate)
//                            fatEntryList.add(newEntry)
//                            fatEntryAdapter.notifyItemInserted(fatEntryList.size - 1)
//                            fatEntryAdapter.notifyDataSetChanged()
//
//                            fatEntryAdapter = StepsAdapter(
//                                fatEntryList,
//                                onGenerateTable = { data -> },
//                                onRemoveItem = { position ->
//                                    if (fatEntryList.size == 0) {
//                                        fatEntryAdapter.removeItem(0)
//                                    } else {
//                                        fatEntryAdapter.removeItem(position)
//                                    }
//
//                                    if (fatEntryList.isNotEmpty()) {
//                                        if (snfEntryList.isNotEmpty()) {
//                                            generateCombinedTable(fatEntryList, snfEntryList) { rows, rowHeader, columnHeader, _, _ -> }
//                                        } else {
//                                            generateTables(fatEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                                println("Row Headers: $rowHeader")
//                                                println("Column Headers: $columnHeader")
//                                                println("Rows: $rows")
//                                            }
//                                        }
//                                    } else {
//                                        if (snfEntryList.isNotEmpty()) {
//                                            generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                                println("Row Headers: $rowHeader")
//                                                println("Column Headers: $columnHeader")
//                                                println("Rows: $rows")
//                                            }
//                                        } else {
//                                            fatEntryList.clear()
//                                            if (snfEntryList.isEmpty()) {
//                                                snfEntryList.clear()
//                                                snfBonusList.clear()
//                                                tableDataList.clear()
//                                            }
//                                            binding.FixedHeaderTableLayout.visibility = View.GONE
//                                        }
//                                    }
//
//                                    fatEntryAdapter.notifyDataSetChanged()
//                                })
//
//                            binding.FixedHeaderTableLayout.visibility = View.VISIBLE
//                            if (fatEntryList.isNotEmpty()) {
//                                if (snfEntryList.isNotEmpty()) {
//                                    generateCombinedTable(fatEntryList, snfEntryList) { rows, rowHeader, columnHeader, _, _ -> }
//                                } else {
//                                    generateTables(fatEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                        println("Row Headers: $rowHeader")
//                                        println("Column Headers: $columnHeader")
//                                        println("Rows: $rows")
//                                    }
//                                }
//                            }
//                            binding.rvFat.adapter = fatEntryAdapter
//                            dialog.dismiss()
//                        } else {
//                            val snfFrom = dialogBinding.etFrom.text.toString().toDoubleOrNull()
//                            if (snfFrom != null) {
//                                if (snfFrom < 4.0 || snfFrom > 15.0) {
//                                    dialogBinding.tlFrom.error = "Value must be between 4.0 and 15.0"
//                                } else {
//                                    dialogBinding.tlFrom.error = null
//                                    if (binding.llFatSteps.visibility == View.GONE) {
//                                        binding.llFatSteps.visibility = View.INVISIBLE
//                                    }
//
//                                    binding.llSnfSteps.visibility = View.VISIBLE
//                                    binding.viewStepsTop.visibility = View.VISIBLE
//                                    binding.viewStepsBottom.visibility = View.VISIBLE
//                                    binding.viewCenterSteps.visibility = View.VISIBLE
//
//                                    snfEntryAdapter = StepsAdapter(
//                                        snfEntryList,
//                                        onGenerateTable = { data -> },
//                                        onRemoveItem = { position ->
//                                            if (snfEntryList.size == 0) {
//                                                snfEntryAdapter.removeItem(0)
//                                            } else {
//                                                snfEntryAdapter.removeItem(position)
//                                            }
//                                            snfEntryAdapter.notifyItemInserted(snfEntryList.size - 1)
//                                            snfEntryAdapter.notifyDataSetChanged()
//
//                                            if (snfEntryList.isNotEmpty()) {
//                                                generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                                    println("Row Headers: $rowHeader")
//                                                    println("Column Headers: $columnHeader")
//                                                    println("Rows: $rows")
//                                                }
//                                            } else {
//                                                snfEntryList.clear()
//                                                binding.FixedHeaderTableLayout.visibility = View.GONE
//                                            }
//
//                                            snfEntryAdapter.notifyDataSetChanged()
//                                        })
//
//                                    binding.rvSnf.adapter = snfEntryAdapter
//
//                                    if (snfEntryList.isNotEmpty()) {
//                                        generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                                            println("Row Headers: $rowHeader")
//                                            println("Column Headers: $columnHeader")
//                                            println("Rows: $rows")
//                                        }
//                                    }
//                                    dialog.dismiss()
//                                }
//                            } else {
//                                dialogBinding.tlFrom.error = "Please enter a valid number"
//                            }
//                        }
//                    }
//                }
//            }
//        }
//
//        dialogBinding.tvCancel.setOnClickListener { dialog.dismiss() }
//        dialogBinding.closeIcon.setOnClickListener { dialog.dismiss() }
//        dialog.show()
//    }
//
//    fun generateCombinedTable(
//        fatEntries: List<FatEntryModel>,
//        snfEntries: List<FatEntryModel>,
//        populateTables: (List<List<String>>, List<String>, List<String>, Boolean, Boolean) -> Unit
//    ) {
//        CoroutineScope(Dispatchers.Default).launch {
//            val settings = DairyApp.appDatabase.settingsDao().getAllSettings(
//                PreferenceUtils.getString(PREF_SD_ID)
//            )
//            val collectionInputType = settings.firstOrNull()?.CollectionInput
//
//            val rows = mutableListOf<List<String>>()
//            val rowHeader = mutableListOf<String>()
//            val columnHeaderSet = mutableSetOf<String>()
//            val tableDataLists = mutableListOf<TableRowModel>()
//
//            if (collectionInputType == "1005") {
//                val fatValues = mutableSetOf<Double>()
//                fatEntries.forEach { fatEntry ->
//                    var current = BigDecimal(fatEntry.from).setScale(1, RoundingMode.HALF_UP)
//                    val end = BigDecimal(fatEntry.to).setScale(1, RoundingMode.HALF_UP)
//                    while (current <= end) {
//                        fatValues.add(current.toDouble())
//                        current = current.add(BigDecimal("0.1")).setScale(1, RoundingMode.HALF_UP)
//                    }
//                }
//
//                val snfValues = mutableSetOf<Double>()
//                snfEntries.forEach { snfEntry ->
//                    var current = BigDecimal(snfEntry.from).setScale(1, RoundingMode.HALF_UP)
//                    val end = BigDecimal(snfEntry.to).setScale(3, RoundingMode.HALF_UP)
//                    while (current <= end) {
//                        snfValues.add(current.toDouble())
//                        current = current.add(BigDecimal("0.1")).setScale(1, RoundingMode.HALF_UP)
//                    }
//                }
//
//                val sortedFatValues = fatValues.sorted()
//                val sortedSnfValues = snfValues.sorted()
//                sortedFatValues.forEach { rowHeader.add(String.format("%.1f", it)) }
//                sortedSnfValues.forEach { columnHeaderSet.add(String.format("%.1f", it)) }
//                val columnHeader = columnHeaderSet.sorted()
//
//                for (fat in sortedFatValues) {
//                    val row = mutableListOf<String>()
//                    for (snf in sortedSnfValues) {
//                        val fatRate = fatEntries.find { it.from <= fat && it.to >= fat }?.rate ?: 0.0
//                        val snfRate = snfEntries.find { it.from <= snf && it.to >= snf }?.rate ?: 0.0
//
//                        var combinedRate = ((fat * fatRate) / 100) + ((snf * snfRate) / 100)
//
//                        if (!fatBonusList.isNullOrEmpty()) {
//                            fatBonusList.forEach { fatBonus ->
//                                if (!fatBonus.from.isNaN() && !fatBonus.to.isNaN()) {
//                                    if (fat in fatBonus.from..fatBonus.to) {
//                                        val safeRate = fatBonus.rate ?: 0.0
//                                        combinedRate += if (fatBonus.isBonus) safeRate else -safeRate
//                                    }
//                                }
//                            }
//                        }
//
//                        if (!snfBonusList.isNullOrEmpty()) {
//                            snfBonusList.forEach { snfBonus ->
//                                if (!snfBonus.from.isNaN() && !snfBonus.to.isNaN()) {
//                                    if (snf in snfBonus.from..snfBonus.to) {
//                                        val safeRate = snfBonus.rate ?: 0.0
//                                        combinedRate += if (snfBonus.isBonus) safeRate else -safeRate
//                                    }
//                                }
//                            }
//                        }
//
//                        row.add(String.format("%.2f", combinedRate))
//                        tableDataLists.add(
//                            TableRowModel(
//                                FAT = fat,
//                                SNF = snf,
//                                LR = 0.0,
//                                Rate = String.format("%.2f", combinedRate).toDouble(),
//                                originalRate = String.format("%.2f", combinedRate).toDouble()
//                            )
//                        )
//                    }
//                    rows.add(row)
//                }
//            } else if (collectionInputType == "1006") {
//                val fatValues = tableDataList.map { it.FAT }.toSet().sorted()
//                val clrValues = tableDataList.map { it.LR }.toSet().sorted()
//
//                fatValues.forEach { rowHeader.add(String.format("%.1f", it)) }
//                clrValues.forEach { columnHeaderSet.add(String.format("%.1f", it)) }
//                val columnHeader = columnHeaderSet.sorted()
//
//                for (fat in fatValues) {
//                    val row = mutableListOf<String>()
//                    for (clr in clrValues) {
//                        val rate = tableDataList.find { it.FAT == fat && it.LR == clr }?.Rate ?: 0.0
//                        var adjustedRate = rate
//
//                        if (!fatBonusList.isNullOrEmpty()) {
//                            fatBonusList.forEach { fatBonus ->
//                                if (!fatBonus.from.isNaN() && !fatBonus.to.isNaN()) {
//                                    if (fat in fatBonus.from..fatBonus.to) {
//                                        val safeRate = fatBonus.rate ?: 0.0
//                                        adjustedRate += if (fatBonus.isBonus) safeRate else -safeRate
//                                    }
//                                }
//                            }
//                        }
//
//                        row.add(String.format("%.2f", adjustedRate))
//                        tableDataLists.add(
//                            TableRowModel(
//                                FAT = fat,
//                                SNF = 0.0,
//                                LR = clr,
//                                Rate = String.format("%.2f", adjustedRate).toDouble(),
//                                originalRate = String.format("%.2f", rate).toDouble()
//                            )
//                        )
//                    }
//                    rows.add(row)
//                }
//            }
//
//            val newTableDataList = mutableListOf<TableRowModel>().apply { addAll(tableDataLists) }
//
//            withContext(Dispatchers.Main) {
//                tableDataList.clear()
//                tableDataList.addAll(newTableDataList)
//                Log.d("TAG", "generateCombinedTable updated tableDataList with ${tableDataList.size} items")
//
//                populateTables(
//                    rows,
//                    rowHeader,
//                    columnHeaderSet.toMutableList(),
//                    isFatTable = collectionInputType == "1006",
//                    isCombineTable = collectionInputType == "1005"
//                )
//                showTable()
//            }
//        }
//    }
//
//    @SuppressLint("DefaultLocale")
//    private fun generateSnfTable(
//        positions: List<FatEntryModel>,
//        populateTables: (List<List<String>>, List<String>, List<String>, Boolean, Boolean) -> Unit
//    ) {
//        GlobalScope.launch(Dispatchers.Default) {
//            val rows = mutableListOf<List<String>>()
//            val rowHeader = mutableListOf("0.0")
//            val columnHeader = mutableSetOf<String>()
//
//            rows.clear()
//            columnHeader.clear()
//
//            positions.forEach { position ->
//                var current = position.from
//                val adjustTo = String.format("%.1f", position.to).toDouble()
//                while (current <= adjustTo) {
//                    columnHeader.add(String.format("%.1f", current))
//                    current += 0.1
//                    current = String.format("%.1f", current).toDouble()
//                }
//            }
//
//            val sortedColumnHeader = columnHeader.map { it.toDouble() }.sorted().map { String.format("%.1f", it) }
//
//            val rateRow = sortedColumnHeader.map { colValue ->
//                val matchingPosition = positions.find { it.from <= colValue.toDouble() && it.to >= colValue.toDouble() }
//                if (matchingPosition != null) {
//                    String.format("%.2f", (colValue.toDouble() * matchingPosition.rate / 100))
//                } else {
//                    "0.00"
//                }
//            }
//
//            sortedColumnHeader.forEachIndexed { index, snfValue ->
//                val rateValue = rateRow[index].toDouble()
//                tableDataList.add(
//                    TableRowModel(
//                        FAT = 0.0,
//                        SNF = snfValue.toDouble(),
//                        LR = 0.0,
//                        Rate = String.format("%.2f", rateValue).toDouble()
//                    )
//                )
//            }
//
//            rows.add(rateRow)
//
//            withContext(Dispatchers.Main) {
//                if (positions.isNotEmpty()) {
//                    populateTables(rows, rowHeader, sortedColumnHeader.toMutableList(), isFatTable = false, isCombineTable = false)
//                    showTable()
//                }
//            }
//        }
//    }
//
//    @SuppressLint("DefaultLocale")
//    fun generateTables(
//        positions: List<FatEntryModel>,
//        populateTables: (List<List<String>>, List<String>, List<String>, Boolean, Boolean) -> Unit
//    ) {
//        val generatedRows = mutableListOf<TableRowModel>()
//        val rows = mutableListOf<List<String>>()
//        val rowHeader = mutableListOf<String>()
//        val columnHeader = mutableListOf<String>()
//        var current = 0.0
//        var previousEnd = 0.0
//
//        positions.forEachIndexed { index, position ->
//            current = if (index == 0) position.from else maxOf(previousEnd, position.from)
//            val adjustTo = String.format("%.1f", position.to).toDouble()
//
//            if (index == 0) {
//                columnHeader.add("0.0")
//            }
//
//            while (current <= adjustTo) {
//                val rateCalculate = (position.rate / 100) * current
//                generatedRows.add(
//                    TableRowModel(
//                        FAT = current,
//                        SNF = 0.0,
//                        LR = 0.0,
//                        Rate = String.format("%.2f", rateCalculate).toDouble()
//                    )
//                )
//                rows.add(listOf(String.format("%.2f", rateCalculate)))
//                rowHeader.add(String.format("%.1f", current))
//                tableDataList.add(
//                    TableRowModel(
//                        FAT = current,
//                        SNF = 0.0,
//                        LR = 0.0,
//                        Rate = rateCalculate
//                    )
//                )
//                current += 0.1
//                current = String.format("%.1f", current).toDouble()
//            }
//            previousEnd = adjustTo
//        }
//
//        GlobalScope.launch(Dispatchers.Default) {
//            withContext(Dispatchers.Main) {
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
//        isFatTable: Boolean,
//        isCombineTable: Boolean
//    ) {
//        if (!::mainTable.isInitialized) {
//            mainTable = FixedHeaderSubTableLayout(this)
//            binding.FixedHeaderTableLayout.addViews(mainTable, null, null, null)
//        } else {
//            mainTable.parent?.let { (it as ViewGroup).removeView(mainTable) }
//        }
//
//        mainTable.removeAllViews()
//
//        rows.forEach { row ->
//            val tableRow = FixedHeaderTableRow(this).apply {
//                setBackgroundColor(getColor(R.color.color9d9d9f))
//            }
//            row.forEach { cell ->
//                tableRow.addView(createTableCell(this, cell))
//            }
//            mainTable.addView(tableRow)
//        }
//
//        if (!::rowHeaderTable.isInitialized) {
//            rowHeaderTable = FixedHeaderSubTableLayout(this)
//            binding.FixedHeaderTableLayout.addViews(mainTable, columnHeaderTable, rowHeaderTable, cornerTable)
//        } else {
//            rowHeaderTable.parent?.let { (it as ViewGroup).removeView(rowHeaderTable) }
//        }
//        rowHeaderTable.removeAllViews()
//        rowHeaderTable = createHeaderTableLayout(
//            this,
//            rowHeader.size,
//            1,
//            R.drawable.header_table_bg,
//            isFatTable,
//            isCombineTable
//        ) { row, _ -> rowHeader[row - 1] }
//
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
//            isCombineTable
//        ) { _, col -> columnHeader[col - 1] }
//
//        if (!::cornerTable.isInitialized) {
//            cornerTable = FixedHeaderSubTableLayout(this)
//        } else {
//            cornerTable.parent?.let { (it as ViewGroup).removeView(cornerTable) }
//        }
//
//        binding.FixedHeaderTableLayout.addViews(mainTable, columnHeaderTable, rowHeaderTable, cornerTable)
//    }
//
//    private fun createHeaderTableLayout(
//        context: Context,
//        rowCount: Int,
//        colCount: Int,
//        backgroundRes: Int,
//        isFatTable: Boolean,
//        isCombineTable: Boolean,
//        contentGenerator: (Int, Int) -> String
//    ): FixedHeaderSubTableLayout {
//        val tableLayout = FixedHeaderSubTableLayout(context)
//        val screenWidth = resources.displayMetrics.widthPixels
//        val columnWidth = if (isFatTable) {
//            if (colCount == 1) {
//                (screenWidth * 0.35).toInt()
//            } else {
//                (screenWidth / colCount)
//            }
//        } else {
//            (screenWidth / colCount)
//        }
//
//        repeat(rowCount) { row ->
//            val tableRow = FixedHeaderTableRow(context).apply {
//                setBackgroundColor(context.getColor(R.color.textColor))
//            }
//            repeat(colCount) { col ->
//                val cell = createTableHeaderCell(contentGenerator(row + 1, col + 1))
//                val layoutParams = TableRow.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
//                layoutParams.width = columnWidth
//                cell.layoutParams = layoutParams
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
//        contentGenerator: (Int, Int) -> String
//    ): FixedHeaderSubTableLayout {
//        val tableLayout = FixedHeaderSubTableLayout(context)
//        val screenWidth = resources.displayMetrics.widthPixels
//        val columnWidth = if (colCount == 1) {
//            (screenWidth * 0.45).toInt()
//        } else {
//            (screenWidth / colCount)
//        }
//        repeat(rowCount) { row ->
//            val tableRow = FixedHeaderTableRow(context).apply {
//                setBackgroundColor(context.getColor(R.color.textColor))
//            }
//            repeat(colCount) { col ->
//                val cell = createTableCell(context, contentGenerator(row + 1, col + 1), backgroundRes)
//                val layoutParams = TableRow.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
//                layoutParams.width = columnWidth
//                cell.layoutParams = layoutParams
//                tableRow.addView(cell)
//            }
//            tableLayout.addView(tableRow)
//        }
//        return tableLayout
//    }
//
//    private fun createTableHeaderCell(content: String): View {
//        val bindingTableCell = LayoutTableCellBinding.inflate(layoutInflater)
//        bindingTableCell.tvTableCell.text = content
//        bindingTableCell.tvTableCell.gravity = Gravity.CENTER
//        return bindingTableCell.root
//    }
//
//    private fun createTableCell(
//        context: Context, content: String, backgroundRes: Int = R.drawable.list_border
//    ): TextView {
//        return TextView(context).apply {
//            text = content
//            gravity = Gravity.CENTER
//            setPadding(5, 5, 5, 5)
//            textSize = 14f
//            setTextColor(context.getColor(R.color.textColor))
//            setBackgroundResource(backgroundRes)
//        }
//    }
//}