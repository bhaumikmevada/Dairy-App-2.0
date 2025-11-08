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
//import com.app.saraldairy.utils.AppConstants
//import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
//import com.app.saraldairy.utils.CommonUtils
//import com.app.saraldairy.utils.ConfirmAlertDialogListener
//import com.app.saraldairy.utils.PreferenceUtils
//import com.app.saraldairy.utils.ToastUtils
//import com.app.saraldairy.utils.Validations
//import com.google.gson.Gson
//import kotlinx.coroutines.Dispatchers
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
//    private var selectedDate = ""
//    private var isExcelFileSelected = false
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
//                    binding.FixedHeaderTableLayout.visibility = View.GONE
//                } catch (ex: Exception) {
//                    Timber.e(ex, "Error in observeDropDownApi")
//                    ToastUtils.errorToast(this, "Failed to load rate chart formats")
//                }
//            } else {
//                ToastUtils.errorToast(this, response.message)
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
//        Timber.d("initView cattle type: ${PreferenceUtils.getString(AppConstants.PREF_CATEL_TYPE)}")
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
//            onGenerateTable = { generateTableFromEntries() },
//            onRemoveItem = { position ->
//                if (fatEntryList.isNotEmpty()) {
//                    fatEntryList.removeAt(position)
//                    fatEntryAdapter.notifyItemRemoved(position)
//                    generateTableFromEntries()
//                }
//            })
//
//        binding.rvFat.adapter = fatEntryAdapter
//
//        snfEntryAdapter = StepsAdapter(
//            snfEntryList,
//            onGenerateTable = { generateTableFromEntries() },
//            onRemoveItem = { position ->
//                if (snfEntryList.isNotEmpty()) {
//                    snfEntryList.removeAt(position)
//                    snfEntryAdapter.notifyItemRemoved(position)
//                    generateTableFromEntries()
//                }
//            })
//
//        binding.rvSnf.adapter = snfEntryAdapter
//
//        fatBonusAdapter = BonusRateAdapter(
//            fatBonusList,
//            onGenerateTable = { generateTableFromEntries() },
//            onRemoveItem = { position ->
//                if (fatBonusList.isNotEmpty()) {
//                    fatBonusList.removeAt(position)
//                    fatBonusAdapter.notifyItemRemoved(position)
//                    generateTableFromEntries()
//                }
//            })
//
//        binding.rvFatBonus.adapter = fatBonusAdapter
//
//        snfBonusAdapter = BonusRateAdapter(
//            snfBonusList,
//            onGenerateTable = { generateTableFromEntries() },
//            onRemoveItem = { position ->
//                if (snfBonusList.isNotEmpty()) {
//                    snfBonusList.removeAt(position)
//                    snfBonusAdapter.notifyItemRemoved(position)
//                    generateTableFromEntries()
//                }
//            })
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
//        mainTable = createTableLayout(this, 1, 1, R.drawable.list_border) { _, _ -> "" }
//        columnHeaderTable = createHeaderTableLayout(this, 1, 1, R.drawable.header_table_bg, false, false) { _, _ -> "0.0" }
//        rowHeaderTable = createHeaderTableLayout(this, 1, 1, R.drawable.header_table_bg, false, false) { _, _ -> "0.0" }
//        cornerTable = createHeaderTableLayout(this, 1, 1, R.drawable.header_table_bg, false, false) { _, _ ->
//            val collectionInputType = DairyApp.appDatabase.settingsDao().getAllSettings(
//                PreferenceUtils.getString(PREF_SD_ID)
//            ).firstOrNull()?.CollectionType ?: "1005"
//            if (collectionInputType == "1006") "FAT/CLR" else "FAT/SNF"
//        }
//
//        columnHeaderTable.setBackgroundResource(R.drawable.bottom_border)
//        rowHeaderTable.setBackgroundColor(getColor(R.color.textColor))
//        cornerTable.setBackgroundColor(getColor(R.color.textColor))
//        binding.FixedHeaderTableLayout.minScale = 0.1f
//
//        binding.FixedHeaderTableLayout.removeAllViews()
//        binding.FixedHeaderTableLayout.addViews(mainTable, columnHeaderTable, rowHeaderTable, cornerTable)
//
//        hideDefaultTable()
//    }
//
//    private fun hideDefaultTable() {
//        binding.FixedHeaderTableLayout.visibility = View.GONE
//    }
//
//    private fun showTable() {
//        binding.FixedHeaderTableLayout.visibility = View.VISIBLE
//    }
//
//    private fun isStoragePermissionGranted(): Boolean {
//        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            Environment.isExternalStorageManager()
//        } else {
//            ContextCompat.checkSelfPermission(
//                this, android.Manifest.permission.READ_EXTERNAL_STORAGE
//            ) == android.content.pm.PackageManager.PERMISSION_GRANTED &&
//                    ContextCompat.checkSelfPermission(
//                        this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE
//                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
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
//                this, R.style.DatePickerTheme, { _, selectedYear, selectedMonth, selectedDay ->
//                    val dateStr = "$selectedYear-${selectedMonth + 1}-$selectedDay"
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
//            Timber.d("tableDataList size: ${tableDataList.size}")
//            val jsonFormat = Gson().toJson(tableDataList)
//            Timber.d("Date: $selectedDate, Effective Shift: $effectiveShift, Milk Type: $milkType, ChartData: $jsonFormat")
//
//            if (binding.llTopRate.visibility == View.VISIBLE && binding.llRateFormat.visibility == View.VISIBLE) {
//                // Manual mode
//                if (binding.tvSelectDate.text.isEmpty()) {
//                    ToastUtils.errorToast(this, getString(R.string.validation_effective_date))
//                } else if (milkType.isEmpty()) {
//                    ToastUtils.errorToast(this, getString(R.string.validation_select_milk_type))
//                } else if (effectiveShift.isEmpty()) {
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
//                } else if (milkType.isEmpty()) {
//                    ToastUtils.errorToast(this, getString(R.string.validation_select_milk_type))
//                } else if (effectiveShift.isEmpty()) {
//                    ToastUtils.errorToast(this, getString(R.string.validation_effective_shift))
//                } else if (!isExcelFileSelected) {
//                    ToastUtils.errorToast(this, getString(R.string.validation_effective_excel_chart))
//                } else if (tableDataList.isEmpty()) {
//                    ToastUtils.errorToast(this, "No valid data loaded from Excel file")
//                } else {
//                    saveRateChart()
//                }
//            }
//        }
//
//        binding.rgEffectiveShift.setOnCheckedChangeListener { _, checkedId ->
//            val selectedRadioButton = findViewById<RadioButton>(checkedId)
//            selectedRadioButton?.let {
//                effectiveShift = if (it.text.toString() == getString(R.string.morning)) "M" else "E"
//            }
//        }
//
//        binding.rgMilkType.setOnCheckedChangeListener { _, checkedId ->
//            val selectedRadioButton = findViewById<RadioButton>(checkedId)
//            selectedRadioButton?.let {
//                milkType = if (it.text.toString() == getString(R.string.cow)) "C" else "B"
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
//            override fun onNothingSelected(parent: AdapterView<*>?) {}
//
//            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
//                tableDataList.clear()
//                fatEntryList.clear()
//                snfEntryList.clear()
//                fatBonusList.clear()
//                snfBonusList.clear()
//                fatEntryAdapter.notifyDataSetChanged()
//                snfEntryAdapter.notifyDataSetChanged()
//                fatBonusAdapter.notifyDataSetChanged()
//                snfBonusAdapter.notifyDataSetChanged()
//                isExcelFileSelected = false
//                binding.tvSelectExcel.text = getString(R.string.click_to_select)
//                hideDefaultTable()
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
//            val importRateDetails = tableDataList.map {
//                ImportRateDetail(
//                    FAT = it.FAT,
//                    LR = it.LR,
//                    Rate = it.Rate,
//                    SNF = it.SNF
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
//            Timber.d("Saving rate chart: ${requestPayload.toString()}")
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
//                hideDefaultTable()
//                isExcelFileSelected = true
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
//                        ToastUtils.errorToast(this@ChangeRateChartActivity, "Excel file is empty or invalid")
//                        binding.progressBar.visibility = View.GONE
//                        isExcelFileSelected = false
//                    }
//                    return@let
//                }
//
//                Timber.d("Parsed Excel data size: ${excelData.size}")
//                processExcelData(excelData)
//                val fullPath = uri.path ?: "unknown_file"
//                val fileName = fullPath.substringAfterLast("%2F").substringAfterLast("/")
//                withContext(Dispatchers.Main) {
//                    binding.tvSelectExcel.text = fileName
//                    binding.progressBar.visibility = View.GONE
//                }
//            } ?: run {
//                withContext(Dispatchers.Main) {
//                    ToastUtils.errorToast(this@ChangeRateChartActivity, "Failed to open Excel file")
//                    binding.progressBar.visibility = View.GONE
//                    isExcelFileSelected = false
//                }
//            }
//        } catch (e: Exception) {
//            Timber.e(e, "Error reading Excel file: $uri")
//            withContext(Dispatchers.Main) {
//                ToastUtils.errorToast(this@ChangeRateChartActivity, "Error reading Excel file: ${e.message}")
//                binding.progressBar.visibility = View.GONE
//                isExcelFileSelected = false
//            }
//        }
//    }
//
//    private fun processExcelData(excelData: List<ExcelModel>) {
//        lifecycleScope.launch(Dispatchers.IO) {
//            val settings = DairyApp.appDatabase.settingsDao().getAllSettings(
//                PreferenceUtils.getString(PREF_SD_ID)
//            )
//            val collectionInputType = settings.firstOrNull()?.CollectionType ?: "1005"
//            val tableDataLists = mutableListOf<TableRowModel>()
//
//            excelData.forEachIndexed { index, entry ->
//                if (entry.x <= 0.0 || entry.y <= 0.0 || entry.amount <= 0.0) {
//                    Timber.w("Skipping invalid entry $index: x=${entry.x}, y=${entry.y}, amount=${entry.amount}")
//                    return@forEachIndexed
//                }
//
//                when (collectionInputType) {
//                    "1005" -> {
//                        if (entry.y < 4.0 || entry.y > 15.0) {
//                            Timber.w("Suspicious SNF value for entry $index: y=${entry.y} (expected 4.0-15.0)")
//                        }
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
//                        if (entry.y < 20.0 || entry.y > 40.0) {
//                            Timber.w("Suspicious CLR value for entry $index: y=${entry.y} (expected 20.0-40.0)")
//                        }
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
//                if (tableDataList.isEmpty()) {
//                    ToastUtils.errorToast(this@ChangeRateChartActivity, "No valid data in Excel file")
//                    isExcelFileSelected = false
//                    binding.tvSelectExcel.text = getString(R.string.click_to_select)
//                    hideDefaultTable()
//                } else {
//                    generateTableFromExcelData(excelData)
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
//                Timber.e("No sheet found in Excel file")
//                workbook.close()
//                return emptyList()
//            }
//
//            val rowCount = sheet.physicalNumberOfRows
//            Timber.d("Excel sheet has $rowCount rows")
//
//            if (rowCount < 2) {
//                Timber.e("Excel file has insufficient rows")
//                workbook.close()
//                return emptyList()
//            }
//
//            val firstRow = sheet.getRow(0) ?: run {
//                Timber.e("First row is null")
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
//                if (cellValue > 0.0) yValues.add(cellValue)
//            }
//            Timber.d("Parsed yValues: $yValues")
//
//            if (yValues.isEmpty()) {
//                Timber.e("No valid y-values in first row")
//                workbook.close()
//                return emptyList()
//            }
//
//            for (rowIndex in 1 until sheet.physicalNumberOfRows) {
//                val row = sheet.getRow(rowIndex) ?: continue
//                val xCell = row.getCell(0) ?: continue
//                val x = when (xCell.cellType) {
//                    CellType.NUMERIC -> xCell.numericCellValue
//                    CellType.STRING -> xCell.stringCellValue.toDoubleOrNull() ?: continue
//                    else -> continue
//                }
//                if (x <= 0.0) continue
//
//                for (i in 1 until row.physicalNumberOfCells) {
//                    val cell = row.getCell(i)
//                    val amount = when {
//                        cell == null -> 0.0
//                        cell.cellType == CellType.NUMERIC -> cell.numericCellValue
//                        cell.cellType == CellType.STRING -> cell.stringCellValue.toDoubleOrNull() ?: 0.0
//                        else -> 0.0
//                    }
//                    if (amount <= 0.0) continue
//                    val y = yValues.getOrNull(i - 1) ?: continue
//                    excelData.add(ExcelModel(x, y, amount))
//                }
//            }
//
//            workbook.close()
//            Timber.d("Parsed Excel file with ${excelData.size} entries")
//        } catch (e: Exception) {
//            Timber.e(e, "Error parsing Excel file")
//        }
//        return excelData
//    }
//
//    private fun generateTableFromExcelData(data: List<ExcelModel>) {
//        lifecycleScope.launch(Dispatchers.IO) {
//            val settings = DairyApp.appDatabase.settingsDao().getAllSettings(
//                PreferenceUtils.getString(PREF_SD_ID)
//            )
//            val collectionInputType = settings.firstOrNull()?.CollectionType ?: "1005"
//
//            val xValues = data.map { it.x }.distinct().sorted().toMutableList()
//            val yValues = data.map { it.y }.distinct().sorted().toMutableList()
//
//            if (xValues.isEmpty() || yValues.isEmpty()) {
//                withContext(Dispatchers.Main) {
//                    ToastUtils.errorToast(this@ChangeRateChartActivity, "Invalid Excel data")
//                    hideDefaultTable()
//                }
//                return@launch
//            }
//
//            val dataMap = HashMap<Pair<Double, Double>, Double>()
//            data.forEach { dataMap[it.x to it.y] = it.amount }
//
//            val rowHeader = xValues.map { String.format("%.1f", it) }
//            val columnHeader = yValues.map { String.format("%.1f", it) }
//
//            val rows = xValues.map { x ->
//                yValues.map { y ->
//                    String.format("%.2f", dataMap[x to y] ?: 0.0)
//                }
//            }
//
//            withContext(Dispatchers.Main) {
//                populateTables(
//                    rows,
//                    rowHeader.toMutableList(),
//                    columnHeader.toMutableList(),
//                    isFatTable = collectionInputType == "1006",
//                    isCombineTable = collectionInputType == "1005"
//                )
//                showTable()
//                Timber.d("Table generated with ${rows.size} rows")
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
//        dialogBinding.radioGroupBonus.visibility = if (isBonus) View.VISIBLE else View.GONE
//        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//        dialog.window?.setLayout(
//            (activity.resources.displayMetrics.widthPixels - (20 * activity.resources.displayMetrics.density).toInt() * 2),
//            WindowManager.LayoutParams.WRAP_CONTENT
//        )
//
//        dialogBinding.tvDialogTitle.text = title
//
//        // Set 'from' field based on last entry
//        if (isBonus) {
//            val list = if (isFatBonus) fatBonusList else snfBonusList
//            if (list.isNotEmpty()) {
//                val lastFrom = list.last().to
//                val nextFrom = String.format("%.1f", lastFrom + 0.1).toDouble()
//                dialogBinding.etFrom.setText(nextFrom.toString())
//                dialogBinding.etFrom.isEnabled = false
//            }
//        } else {
//            val list = if (isFatClicked) fatEntryList else snfEntryList
//            if (list.isNotEmpty()) {
//                val lastFrom = list.last().to
//                val nextFrom = String.format("%.1f", lastFrom + 0.1).toDouble()
//                dialogBinding.etFrom.setText(nextFrom.toString())
//                dialogBinding.etFrom.isEnabled = false
//            }
//        }
//
//        dialogBinding.tvOk.setOnClickListener {
//            val from = dialogBinding.etFrom.text.toString().toDoubleOrNull()
//            val to = dialogBinding.etTo.text.toString().toDoubleOrNull()
//            val rate = dialogBinding.etRate.text.toString().toDoubleOrNull()
//
//            if (from == null || from <= 0.0) {
//                dialogBinding.tlFrom.error = "Enter a valid from value"
//                return@setOnClickListener
//            }
//            if (to == null || to <= from) {
//                dialogBinding.tlTo.error = "To must be greater than from"
//                return@setOnClickListener
//            }
//            if (rate == null || rate <= 0.0) {
//                dialogBinding.tlRate.error = "Enter a valid rate"
//                return@setOnClickListener
//            }
//            if (!isFatClicked && !isBonus && (from < 4.0 || to > 15.0)) {
//                dialogBinding.tlFrom.error = "SNF must be between 4.0 and 15.0"
//                return@setOnClickListener
//            }
//
//            if (isBonus && !dialogBinding.radioBonus.isChecked && !dialogBinding.radioPenalty.isChecked) {
//                ToastUtils.errorToast(this, getString(R.string.validation_please_select_bonus))
//                return@setOnClickListener
//            }
//
//            if (isBonus) {
//                val isBonusAdd = dialogBinding.radioBonus.isChecked
//                val newEntry = BonusEntryModel(from, to, rate, isBonusAdd)
//                if (isFatBonus) {
//                    fatBonusList.add(newEntry)
//                    fatBonusAdapter.notifyItemInserted(fatBonusList.size - 1)
//                    binding.llBonus.visibility = View.VISIBLE
//                } else {
//                    snfBonusList.add(newEntry)
//                    snfBonusAdapter.notifyItemInserted(snfBonusList.size - 1)
//                    binding.llBonus2.visibility = View.VISIBLE
//                }
//            } else {
//                val newEntry = FatEntryModel(from, to, rate)
//                if (isFatClicked) {
//                    fatEntryList.add(newEntry)
//                    fatEntryAdapter.notifyItemInserted(fatEntryList.size - 1)
//                    binding.llFatSteps.visibility = View.VISIBLE
//                    binding.viewStepsTop.visibility = View.VISIBLE
//                    binding.viewStepsBottom.visibility = View.VISIBLE
//                    binding.viewCenterSteps.visibility = View.VISIBLE
//                } else {
//                    snfEntryList.add(newEntry)
//                    snfEntryAdapter.notifyItemInserted(snfEntryList.size - 1)
//                    binding.llSnfSteps.visibility = View.VISIBLE
//                    binding.viewStepsTop.visibility = View.VISIBLE
//                    binding.viewStepsBottom.visibility = View.VISIBLE
//                    binding.viewCenterSteps.visibility = View.VISIBLE
//                }
//            }
//
//            generateTableFromEntries()
//            dialog.dismiss()
//        }
//
//        dialogBinding.tvCancel.setOnClickListener { dialog.dismiss() }
//        dialogBinding.closeIcon.setOnClickListener { dialog.dismiss() }
//        dialog.show()
//    }
//
//    private fun generateTableFromEntries() {
//        if (fatEntryList.isNotEmpty() && snfEntryList.isNotEmpty()) {
//            generateCombinedTable(fatEntryList, snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                populateTables(rows, rowHeader.toMutableList(), columnHeader.toMutableList(), isFatTable, isCombineTable)
//            }
//        } else if (fatEntryList.isNotEmpty()) {
//            generateTables(fatEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                populateTables(rows, rowHeader.toMutableList(), columnHeader.toMutableList(), isFatTable, isCombineTable)
//            }
//        } else if (snfEntryList.isNotEmpty()) {
//            generateSnfTable(snfEntryList) { rows, rowHeader, columnHeader, isFatTable, isCombineTable ->
//                populateTables(rows, rowHeader.toMutableList(), columnHeader.toMutableList(), isFatTable, isCombineTable)
//            }
//        } else {
//            tableDataList.clear()
//            hideDefaultTable()
//        }
//    }
//
//    fun generateCombinedTable(
//        fatEntries: List<FatEntryModel>,
//        snfEntries: List<FatEntryModel>,
//        populateTables: (List<List<String>>, List<String>, List<String>, Boolean, Boolean) -> Unit
//    ) {
//        lifecycleScope.launch(Dispatchers.Default) {
//            val settings = DairyApp.appDatabase.settingsDao().getAllSettings(
//                PreferenceUtils.getString(PREF_SD_ID)
//            )
//            val collectionInputType = settings.firstOrNull()?.CollectionType ?: "1005"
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
//                    val end = BigDecimal(snfEntry.to).setScale(1, RoundingMode.HALF_UP)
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
//                        var combinedRate = ((fat * fatRate) / 100) + ((snf * snfRate) / 100)
//
//                        fatBonusList.forEach { fatBonus ->
//                            if (fat in fatBonus.from..fatBonus.to) {
//                                combinedRate += if (fatBonus.isBonus) fatBonus.rate else -fatBonus.rate
//                            }
//                        }
//
//                        snfBonusList.forEach { snfBonus ->
//                            if (snf in snfBonus.from..snfBonus.to) {
//                                combinedRate += if (snfBonus.isBonus) snfBonus.rate else -snfBonus.rate
//                            }
//                        }
//
//                        row.add(String.format("%.2f", combinedRate))
//                        tableDataLists.add(
//                            TableRowModel(
//                                FAT = fat,
//                                SNF = snf,
//                                LR = 0.0,
//                                Rate = combinedRate,
//                                originalRate = combinedRate
//                            )
//                        )
//                    }
//                    rows.add(row)
//                }
//            } else if (collectionInputType == "1006") {
//                val fatValues = fatEntries.map { it.from }.toSet().sorted()
//                val clrValues = tableDataList.map { it.LR }.filter { it > 0.0 }.toSet().sorted()
//
//                fatValues.forEach { rowHeader.add(String.format("%.1f", it)) }
//                if (clrValues.isEmpty()) {
//                    columnHeaderSet.add("0.0")
//                } else {
//                    clrValues.forEach { columnHeaderSet.add(String.format("%.1f", it)) }
//                }
//                val columnHeader = columnHeaderSet.sorted()
//
//                for (fat in fatValues) {
//                    val row = mutableListOf<String>()
//                    if (clrValues.isEmpty()) {
//                        val rate = fatEntries.find { it.from <= fat && it.to >= fat }?.rate ?: 0.0
//                        row.add(String.format("%.2f", rate))
//                        tableDataLists.add(
//                            TableRowModel(
//                                FAT = fat,
//                                SNF = 0.0,
//                                LR = 0.0,
//                                Rate = rate,
//                                originalRate = rate
//                            )
//                        )
//                    } else {
//                        for (clr in clrValues) {
//                            val rate = tableDataList.find { it.FAT == fat && it.LR == clr }?.Rate ?: 0.0
//                            var adjustedRate = rate
//                            fatBonusList.forEach { fatBonus ->
//                                if (fat in fatBonus.from..fatBonus.to) {
//                                    adjustedRate += if (fatBonus.isBonus) fatBonus.rate else -fatBonus.rate
//                                }
//                            }
//                            row.add(String.format("%.2f", adjustedRate))
//                            tableDataLists.add(
//                                TableRowModel(
//                                    FAT = fat,
//                                    SNF = 0.0,
//                                    LR = clr,
//                                    Rate = adjustedRate,
//                                    originalRate = rate
//                                )
//                            )
//                        }
//                    }
//                    rows.add(row)
//                }
//
//                withContext(Dispatchers.Main) {
//                    tableDataList.clear()
//                    tableDataList.addAll(tableDataLists.distinctBy { it.FAT to it.SNF to it.LR })
//                    populateTables(
//                        rows,
//                        rowHeader,
//                        columnHeader.toMutableList(),
//                        isFatTable = collectionInputType == "1006",
//                        isCombineTable = collectionInputType == "1005"
//                    )
//                    showTable()
//                    Timber.d("generateCombinedTable updated tableDataList with ${tableDataList.size} items")
//                }
//
//            }
//
//
//        }
//    }
//
//    @SuppressLint("DefaultLocale")
//    private fun generateSnfTable(
//        positions: List<FatEntryModel>,
//        populateTables: (List<List<String>>, List<String>, List<String>, Boolean, Boolean) -> Unit
//    ) {
//        lifecycleScope.launch(Dispatchers.Default) {
//            val settings = DairyApp.appDatabase.settingsDao().getAllSettings(
//                PreferenceUtils.getString(PREF_SD_ID)
//            )
//            val collectionInputType = settings.firstOrNull()?.CollectionType ?: "1005"
//
//            if (collectionInputType == "1006") {
//                withContext(Dispatchers.Main) {
//                    ToastUtils.errorToast(this@ChangeRateChartActivity, "SNF table not supported for FAT+CLR")
//                }
//                return@launch
//            }
//
//            val rows = mutableListOf<List<String>>()
//            val rowHeader = mutableListOf("0.0")
//            val columnHeader = mutableSetOf<String>()
//            val tableDataLists = mutableListOf<TableRowModel>()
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
//            val rateRow = sortedColumnHeader.map { colValue ->
//                val matchingPosition = positions.find { it.from <= colValue.toDouble() && it.to >= colValue.toDouble() }
//                val rate = (matchingPosition?.rate ?: 0.0) * colValue.toDouble() / 100
//                String.format("%.2f", rate)
//            }
//
//            sortedColumnHeader.forEachIndexed { index, snfValue ->
//                val rateValue = rateRow[index].toDouble()
//                tableDataLists.add(
//                    TableRowModel(
//                        FAT = 0.0,
//                        SNF = snfValue.toDouble(),
//                        LR = 0.0,
//                        Rate = rateValue,
//                        originalRate = rateValue
//                    )
//                )
//            }
//
//            rows.add(rateRow)
//
//            withContext(Dispatchers.Main) {
//                tableDataList.clear()
//                tableDataList.addAll(tableDataLists)
//                populateTables(rows, rowHeader, sortedColumnHeader.toMutableList(), isFatTable = false, isCombineTable = false)
//                showTable()
//            }
//        }
//    }
//
//    @SuppressLint("DefaultLocale")
//    fun generateTables(
//        positions: List<FatEntryModel>,
//        populateTables: (List<List<String>>, List<String>, List<String>, Boolean, Boolean) -> Unit
//    ) {
//        lifecycleScope.launch(Dispatchers.Default) {
//            val rows = mutableListOf<List<String>>()
//            val rowHeader = mutableListOf<String>()
//            val columnHeader = mutableListOf("0.0")
//            val tableDataLists = mutableListOf<TableRowModel>()
//            var current = 0.0
//            var previousEnd = 0.0
//
//            positions.forEachIndexed { index, position ->
//                current = if (index == 0) position.from else maxOf(previousEnd, position.from)
//                val adjustTo = String.format("%.1f", position.to).toDouble()
//
//                while (current <= adjustTo) {
//                    val rateCalculate = (position.rate / 100) * current
//                    rows.add(listOf(String.format("%.2f", rateCalculate)))
//                    rowHeader.add(String.format("%.1f", current))
//                    tableDataLists.add(
//                        TableRowModel(
//                            FAT = current,
//                            SNF = 0.0,
//                            LR = 0.0,
//                            Rate = rateCalculate,
//                            originalRate = rateCalculate
//                        )
//                    )
//                    current += 0.1
//                    current = String.format("%.1f", current).toDouble()
//                }
//                previousEnd = adjustTo
//            }
//
//            withContext(Dispatchers.Main) {
//                tableDataList.clear()
//                tableDataList.addAll(tableDataLists)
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
//        binding.FixedHeaderTableLayout.removeAllViews()
//
//        mainTable = createTableLayout(this, rows.size, columnHeader.size, R.drawable.list_border) { row, col ->
//            rows.getOrNull(row)?.getOrNull(col) ?: "0.0"
//        }
//        columnHeaderTable = createHeaderTableLayout(this, 1, columnHeader.size, R.drawable.header_table_bg, isFatTable, isCombineTable) { _, col ->
//            columnHeader.getOrNull(col) ?: "0.0"
//        }
//        rowHeaderTable = createHeaderTableLayout(this, rowHeader.size, 1, R.drawable.header_table_bg, isFatTable, isCombineTable) { row, _ ->
//            rowHeader.getOrNull(row) ?: "0.0"
//        }
//        cornerTable = createHeaderTableLayout(this, 1, 1, R.drawable.header_table_bg, isFatTable, isCombineTable) { _, _ ->
//            val collectionInputType = DairyApp.appDatabase.settingsDao().getAllSettings(
//                PreferenceUtils.getString(PREF_SD_ID)
//            ).firstOrNull()?.CollectionType ?: "1005"
//            if (collectionInputType == "1006") "FAT/CLR" else "FAT/SNF"
//        }
//
//        columnHeaderTable.setBackgroundResource(R.drawable.bottom_border)
//        rowHeaderTable.setBackgroundColor(getColor(R.color.textColor))
//        cornerTable.setBackgroundColor(getColor(R.color.textColor))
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
//        val columnWidth = if (isFatTable && colCount == 1) {
//            (screenWidth * 0.35).toInt()
//        } else {
//            (screenWidth / (colCount + 1)) // Reserve space for row header
//        }
//
//        repeat(rowCount) { row ->
//            val tableRow = FixedHeaderTableRow(context).apply {
//                setBackgroundColor(context.getColor(R.color.textColor))
//            }
//            repeat(colCount) { col ->
//                val cell = createTableHeaderCell(contentGenerator(row, col))
//                val layoutParams = TableRow.LayoutParams(columnWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
//                cell.layoutParams = layoutParams
//                tableRow.addView(cell)
//            }
//            tableLayout.addView(tableRow)
//        }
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
//            (screenWidth * 0.35).toInt()
//        } else {
//            (screenWidth / (colCount + 1))
//        }
//
//        repeat(rowCount) { row ->
//            val tableRow = FixedHeaderTableRow(context).apply {
//                setBackgroundColor(context.getColor(R.color.color9d9d9f))
//            }
//            repeat(colCount) { col ->
//                val cell = createTableCell(context, contentGenerator(row, col), backgroundRes)
//                val layoutParams = TableRow.LayoutParams(columnWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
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