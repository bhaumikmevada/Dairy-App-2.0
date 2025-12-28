package com.app.saraldairy.ui.activities.farmers

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityFarmerExcelBinding
import com.app.saraldairy.databinding.LayoutTableCellBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.collections.model.ImportFarmerCollections
import com.app.saraldairy.ui.activities.farmers.model.FarmerExcelModel
import com.app.saraldairy.ui.activities.farmers.model.ImportFarmerDetail
import com.app.saraldairy.ui.activities.farmers.model.RequestImportFarmerModel
import com.app.saraldairy.ui.activities.farmers.model.TableFarmerModel
import com.app.saraldairy.ui.activities.rate_chart.model.ImportRateDetail
import com.app.saraldairy.ui.activities.rate_chart.model.RequestRateJsonModel
import com.app.saraldairy.ui.adapters.ExcelPreviewAdapter
import com.app.saraldairy.ui.adapters.FarmerImportListAdapter
import com.app.saraldairy.ui.libraries.fixedHeaderTableLayout.FixedHeaderSubTableLayout
import com.app.saraldairy.ui.libraries.fixedHeaderTableLayout.FixedHeaderTableLayout
import com.app.saraldairy.ui.libraries.fixedHeaderTableLayout.FixedHeaderTableRow
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.google.android.gms.common.internal.service.Common
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.apache.xmlbeans.impl.xb.ltgfmt.Code
import org.json.JSONArray
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

class FarmerExcelActivity : BaseActivity() {
    private lateinit var binding: ActivityFarmerExcelBinding
    private var type = ""
    private val REQUEST_CODE_PICK_EXCEL = 200
    private val REQUEST_CODE_MANAGE_STORAGE = 202
    private var tableDataList = mutableListOf<TableFarmerModel>()
    private val list = mutableListOf<List<String>>()
    private lateinit var mainTable: FixedHeaderSubTableLayout
    private lateinit var columnHeaderTable: FixedHeaderSubTableLayout
    private lateinit var rowHeaderTable: FixedHeaderSubTableLayout
    private lateinit var cornerTable: FixedHeaderSubTableLayout
    private lateinit var fixedHeaderTableLayout: FixedHeaderTableLayout


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFarmerExcelBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent != null) {
            type = intent.getStringExtra("farmer_excel").toString()
        }
        initView()
        initTableView()
        setListeners()
        observeImportFarmer()
    }

    private fun initTableView(){
        fixedHeaderTableLayout = binding.FixedHeaderTableLayout
        mainTable = FixedHeaderSubTableLayout(this)
        columnHeaderTable = FixedHeaderSubTableLayout(this)
        rowHeaderTable = FixedHeaderSubTableLayout(this)
        cornerTable = FixedHeaderSubTableLayout(this)

        // Initialize with empty table
        mainTable = createTableLayout(this, 0, 2, R.drawable.list_border) { _, _ -> "" }
        columnHeaderTable = createHeaderTableLayout(this, 1, 2, R.drawable.header_table_bg) { _, col ->
            ""
        }
        rowHeaderTable = createHeaderTableLayout(this, 0, 0, R.drawable.header_table_bg) { row, _ -> "R$row" }
        cornerTable = createHeaderTableLayout(this, 0, 0, R.drawable.header_table_bg) { _, _ -> "" }
        fixedHeaderTableLayout.setMinScale(0.1f)
        fixedHeaderTableLayout.addViews(mainTable, columnHeaderTable, rowHeaderTable, cornerTable)

    }

    private fun initView() {
        binding.layoutToolbar.tvToolbarTitle.text =
            if (type == "import") getString(R.string.import_farmer_excel)
            else getString(R.string.update_farmers_excel)

        binding.rvImportFarmerList.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.layoutToolbar.ivPopup.visibility = View.VISIBLE

    }

    private fun setListeners() {

        binding.tvSaveFile.setOnClickListener {

            if(tableDataList.isEmpty()){

                ToastUtils.errorToast(this, getString(R.string.please_select_file))
            }else{

                if(CommonUtils.checkInternet(this)){
                    importFarmerApi()
                }else{
                    ToastUtils.showNoInternetToast(this)
                }
            }
        }

        binding.tvSelect.setOnClickListener {
            if (isStoragePermissionGranted()) {
                pickFile()
            } else {
                requestStoragePermission()
            }
        }

        binding.layoutToolbar.ivBack.setOnClickListener { finish() }

        binding.layoutToolbar.ivPopup.setOnClickListener {
            val popupMenu = PopupMenu(this, binding.layoutToolbar.ivPopup)
            popupMenu.menuInflater.inflate(R.menu.download_sample_menu, popupMenu.menu)
            popupMenu.show()

            popupMenu.setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.menuDownloadSample -> {
                        if (isStoragePermissionGranted()) {
                            val jsonString = Gson().toJson(tableDataList)
                            val cleanJson = jsonString.replace("\\", "")
                            Log.d("TAG", "cleanJson : $cleanJson")
                            writeCustomerRegisterToExcel(cleanJson,"CustomerRegister.xlsx")
                        } else {
                            requestStoragePermission()
                        }
                    }
                }
                true
            }
        }
    }

    fun writeJsonToExcel(jsonString: String, fileName: String) {

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val jsonArray = JSONArray(jsonString)

                val snfValues = mutableSetOf<Double>()
                val fatValues = mutableSetOf<Double>()
                val rateMap = mutableMapOf<Pair<Double, Double>, Double>()

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val fat = obj.getDouble("Fat")
                    val rate = obj.getDouble("Rate")
                    val snf = obj.getDouble("SNF")

                    fatValues.add(fat)
                    snfValues.add(snf)
                    rateMap[fat to snf] = rate
                }

                val sortedFat = fatValues.sorted()
                val sortedSnf = snfValues.sorted()

                val workbook: Workbook = XSSFWorkbook()
                val sheet: Sheet = workbook.createSheet("Milk Rates")

                val headerRow = sheet.createRow(0)
                headerRow.createCell(0).setCellValue("FAT \\ SNF")
                sortedSnf.forEachIndexed { index, snf ->
                    headerRow.createCell(index + 1).setCellValue(snf)
                }

                sortedFat.forEachIndexed { rowIndex, fat ->
                    val row = sheet.createRow(rowIndex + 1)
                    row.createCell(0).setCellValue(fat)
                    sortedSnf.forEachIndexed { colIndex, snf ->
                        val rate = rateMap[fat to snf] ?: 0.0
                        row.createCell(colIndex + 1).setCellValue(rate)
                    }
                }

                val directory = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "SaralDairy")
                if (!directory.exists()) directory.mkdirs()

                val excelFile = File(directory, fileName)
                if (excelFile.exists()) excelFile.delete()

                val fos = FileOutputStream(excelFile)
                workbook.write(fos)
                fos.close()
                workbook.close()
                println("Excel file saved at: ${excelFile.absolutePath}")
                withContext(Dispatchers.Main){
                    CommonUtils.hideLoadingDialog()
                    ToastUtils.successToast(this@FarmerExcelActivity,"File Saved : ${excelFile.absolutePath}")

                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main){
                    CommonUtils.hideLoadingDialog()
                    ToastUtils.errorToast(this@FarmerExcelActivity,"Downloading Failed..")
                    Timber.d("TAG","Download Rate Exception -> ${e.message}")
                }
            }
        }


    }

    fun writeCustomerRegisterToExcel(jsonString: String, fileName: String, ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                withContext(Dispatchers.Main) {
                    CommonUtils.showLoadingDialog(this@FarmerExcelActivity,getString(R.string.download))
                }

                // Convert JSON string to a list of FarmerExcelModel objects
                val objectMapper = jacksonObjectMapper()
                val customers: List<FarmerExcelModel> = objectMapper.readValue(jsonString)

                val workbook: Workbook = XSSFWorkbook()
                val sheet: Sheet = workbook.createSheet("Customer Register")

                // Create Header Row
                val headerRow = sheet.createRow(0)
                val headers = arrayOf("Code","FirstName","LastName","Society","SocietyCode",
                    "NameEnglish","Mobile","Milk","BankName",
                    "IFSC Code","Account Number","Branch","Status","DateAdded")

                headers.forEachIndexed { index, header ->
                    headerRow.createCell(index).setCellValue(header)
                }

                // Add customer data
                customers.forEachIndexed { rowIndex, customer ->
                    val row = sheet.createRow(rowIndex + 1)
                    row.createCell(0).setCellValue(customer.code ?: "")
                    row.createCell(1).setCellValue(customer.firstName ?: "")
                    row.createCell(2).setCellValue(customer.lastName ?: "")
                    row.createCell(3).setCellValue(customer.society ?: "")
                    row.createCell(4).setCellValue(customer.societyCode ?: "")
//                    row.createCell(5).setCellValue(customer.name ?: "")
                    row.createCell(5).setCellValue(customer.nameEnglish ?: "")
                    row.createCell(6).setCellValue(customer.mobile ?: "")
                    row.createCell(7).setCellValue(customer.milk ?: "")
                    row.createCell(8).setCellValue(customer.bankName ?: "")
                    row.createCell(9).setCellValue(customer.ifscCode ?: "")
                    row.createCell(10).setCellValue(customer.accountNumber ?: "")
                    row.createCell(11).setCellValue(customer.branch ?: "")
                    row.createCell(12).setCellValue(customer.status ?: "")
                    row.createCell(13).setCellValue(customer.dateAdded ?: "")
                }

                // Define file path
                val directory = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "SaralDairy")
                if (!directory.exists()) directory.mkdirs()

                val excelFile = File(directory, fileName)
                if (excelFile.exists()) excelFile.delete()

                // Write file
                FileOutputStream(excelFile).use { fos ->
                    workbook.write(fos)
                }
                workbook.close()

                withContext(Dispatchers.Main) {
                    CommonUtils.hideLoadingDialog()
                    ToastUtils.successToast(this@FarmerExcelActivity, "File Saved: ${excelFile.absolutePath}")
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    CommonUtils.hideLoadingDialog()
                    ToastUtils.errorToast(this@FarmerExcelActivity, "Downloading Failed..")
                    Timber.d("TAG", "Download Customer Register Exception -> ${e.message}")
                }
            }
        }
    }

    private fun observeImportFarmer(){
        farmerViewModel.importFarmerResult.observe(this){response->

            if(response.issuccessful){

                ToastUtils.successToast(this,response.message)

                finish()

            }else{
                ToastUtils.errorToast(this,response.message)
                binding.rvImportFarmerList.visibility = View.VISIBLE
                binding.rvImportFarmerList.adapter = FarmerImportListAdapter(this,response.data)
            }
        }
    }

    private fun importFarmerApi(){

//        if (tableDataList.isNotEmpty()) {
//            tableDataList.removeAt(0)
//        }

        val jsonFormat = Gson().toJson(tableDataList)
        val cleanJson = jsonFormat.replace("\\", "")
        Log.d("TAG", "processExcelData tableDataList : $cleanJson")

        val map = HashMap<String,String>()
        map["sdid"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID)
        map["userId"] = PreferenceUtils.getString(AppConstants.PREF_USER_ID)
        map["CompanyId"] = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID)
        map["farmerImports"] = cleanJson

        val importFarmer = tableDataList.map { map ->
            ImportFarmerDetail(
                accountNumber = map.accountNumber,
//                name = map.name,
                nameEnglish = map.nameEnglish,
                mobile = map.mobile,
                code = map.code,
                milk = map.milk,
                branch = map.branch,
                bankName = map.bankName,
                ifscCode = map.ifscCode,
                firstName = map.firstName,
                lastName = map.lastName,
                societyCode = map.societyCode,
                society = map.society,
                dateAdded = map.dateAdded,
                status = map.status
            )
        }

        val requestPayload = RequestImportFarmerModel(
            farmerImports = importFarmer,
            CompanyId = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID).toString(),
            userId = PreferenceUtils.getString(AppConstants.PREF_USER_ID).toString(),
            sdid = PreferenceUtils.getString(AppConstants.PREF_SD_ID).toString(),
        )

        farmerViewModel.importFarmer(this,requestPayload)

    }

    private fun isStoragePermissionGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            val readPermission = ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.READ_EXTERNAL_STORAGE
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED

            val writePermission = ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED

            readPermission && writePermission
        }
    }

    private fun pickFile() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        startActivityForResult(intent, REQUEST_CODE_PICK_EXCEL)
    }

    private fun requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
            startActivityForResult(intent, REQUEST_CODE_MANAGE_STORAGE)
        } else {
            ActivityCompat.requestPermissions(
                this, arrayOf(
                    android.Manifest.permission.READ_EXTERNAL_STORAGE,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                ), REQUEST_CODE_PICK_EXCEL
            )
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_PICK_EXCEL && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                binding.progressBar.visibility = View.VISIBLE
                lifecycleScope.launch(Dispatchers.IO) {
                    withContext(Dispatchers.Main) {
                        binding.progressBar.visibility = View.GONE
                        if (isStoragePermissionGranted()) {
                            binding.progressBar.visibility = View.VISIBLE
                            readExcelFile(uri)
                            previewExcelFile(uri)
                        } else {
                            ToastUtils.errorToast(this@FarmerExcelActivity, "Storage permission is not granted")
                        }
                    }
                }
            }
        }
    }

    private fun previewExcelFile(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri)
            val workbook = WorkbookFactory.create(inputStream)
            val sheet = workbook.getSheetAt(0)

            // Clear existing data
            list.clear()

            var headerRowIndex = -1
            // Dynamically find header
            for (rowIndex in 0 until sheet.physicalNumberOfRows) {
                val row = sheet.getRow(rowIndex)
                if (row != null && getCellValue(row, 0) == "Farmer Code") {
                    headerRowIndex = rowIndex
                    break
                }
            }

            if (headerRowIndex == -1) {
                Log.e("PreviewError", "Header not found for preview")
                workbook.close()
                return
            }

            // Preview data from next row (same columns as parse, skip col 3)
            for (rowIndex in (headerRowIndex + 1) until sheet.physicalNumberOfRows) {
                val row = sheet.getRow(rowIndex)
                if (row != null) {
                    val code = getCellValue(row, 0)
                    if (code.isNotEmpty() && code.matches(Regex("\\d+"))) {
                        val rowData = listOf(
                            code,                          // 0: Code
                            getCellValue(row, 1),          // 1: First Name
                            getCellValue(row, 2),          // 2: Last Name
                            getCellValue(row, 5),          // 5: Society (Center Name, skip 3)
                            getCellValue(row, 4),          // 4: Society Code (before society for order)
                            getCellValue(row, 6),          // 6: Name English
                            getCellValue(row, 7),          // 7: Mobile
                            getCellValue(row, 8),          // 8: Milk
                            getCellValue(row, 9),          // 9: Bank Name
                            getCellValue(row, 10),         // 10: IFSC
                            getCellValue(row, 11),         // 11: Account
                            getCellValue(row, 12),         // 12: Branch
                            getCellValue(row, 13),         // 13: Status
                            getCellValue(row, 14)          // 14: Date Added
                        )
                        list.add(rowData)
                    }
                }
            }

            workbook.close()
            Log.d("PreviewData", "Preview list dynamically loaded ${list.size} rows")
            // Update adapter if needed: binding.rvImportFarmerList.adapter?.notifyDataSetChanged()
        } catch (e: Exception) {
            e.printStackTrace()
            ToastUtils.errorToast(this, "Error reading file for preview")
        }
    }

    private fun previewExcelFile1(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri)
            val workbook = WorkbookFactory.create(inputStream)
            val sheet = workbook.getSheetAt(0)  // Get the first sheet

            // Clear any existing data in the list
            list.clear()

            // Iterate through the rows and add data to the list
            for (row in sheet) {
                val rowData = mutableListOf<String>()
                for (cell in row) {
                    rowData.add(cell.toString())  // Get cell value as string
                }
                list.add(rowData)  // Add the row data to the list
            }

            // Notify the adapter that the data has changed
            workbook.close()
        } catch (e: Exception) {
            e.printStackTrace()
            ToastUtils.errorToast(this, "Error reading file")
        }
    }

    private fun readExcelFile(uri: Uri) {
        try {
            val contentResolver: ContentResolver = contentResolver
            val inputStream: InputStream? = contentResolver.openInputStream(uri)

            inputStream?.let {
                val excelData = parseExcelFile(it)
                Log.d("FileAccess", "Successfully opened file: $uri")
                val fullPath = uri.path ?: "unknown_file"
                binding.tvFileName.text = fullPath.substringAfterLast("%2F").substringAfterLast("/")

                if(binding.tvFileName.text.isNotEmpty()){
                    binding.tvSaveFile.visibility = View.VISIBLE
//                    binding.tvSelect.visibility = View.GONE
                }
                Log.d("FileAccess", "Excel Data: $excelData")
                generateTableFromExcelData(excelData)
                processExcelData(excelData)
            }
        } catch (e: Exception) {
            Log.e("FileAccess", "Error accessing file: $uri", e)
        }
    }

    private fun generateTableFromExcelData(data: List<FarmerExcelModel>) {
        CoroutineScope(Dispatchers.IO).launch {
            val rows = data.map {
                listOf(
                    it.code ?: "",
                    it.firstName ?: "",
                    it.lastName ?: "",
                    it.society ?: "",
                    it.societyCode ?: "",
                    it.nameEnglish ?: "",
                    it.mobile ?: "",
                    it.milk ?: "",
                    it.bankName ?: "",
                    it.ifscCode ?: "",
                    it.accountNumber ?: "",
                    it.branch ?: "",
                    it.status ?: "",
                    it.dateAdded ?: ""
                )
            }
            val rowHeaders = data.mapIndexed { index, _ -> "${index + 1}" }

            val columnHeaders = listOf(
                "Code", "FirstName", "LastName", "Society", "SocietyCode",
                "Name English", "Mobile", "Milk", "Bank Name",
                "IFSC Code", "Account Number", "Branch", "Status", "DateAdded"
            )

            withContext(Dispatchers.Main) {
                binding.scrollView.visibility = View.VISIBLE
                populateTables(rows, rowHeaders.toMutableList(), columnHeaders.toMutableList())
                showTable()
            }
        }
    }

    private fun generateTableFromExcelData1(data: List<FarmerExcelModel>) {
        CoroutineScope(Dispatchers.IO).launch {
            val rows = data.map {
                listOf(
                    it.code,
                    it.firstName,
                    it.lastName,
                    it.society,
                    it.societyCode,
//                    it.name,
                    it.nameEnglish,
                    it.mobile,
                    it.milk,
                    it.bankName,
                    it.ifscCode,
                    it.accountNumber,
                    it.branch,
                    it.status,
                    it.dateAdded
                )
            }
            val rowHeaders = data.mapIndexed { index, _ -> "${index + 1}" }
            val columnHeaders = listOf("Code","FirstName","LastName","Society","SocietyCode",
                "Name English","Mobile","Milk","Bank Name",
                "IFSC Code","Account Number","Branch","Status","DateAdded")

            withContext(Dispatchers.Main) {
                binding.scrollView.visibility = View.VISIBLE
                populateTables(rows, rowHeaders.toMutableList(), columnHeaders.toMutableList())
                showTable()
            }
        }
    }

    private fun showTable() {
        mainTable.visibility = View.VISIBLE
        columnHeaderTable.visibility = View.VISIBLE
        rowHeaderTable.visibility = View.VISIBLE
        cornerTable.visibility = View.VISIBLE
    }

    private fun populateTables(rows: List<List<String>>, rowHeader: MutableList<String>, columnHeader: MutableList<String>) {
        if (!::mainTable.isInitialized) {
            mainTable = FixedHeaderSubTableLayout(this)
        } else {
            mainTable.parent?.let { (it as ViewGroup).removeView(mainTable) }
        }
        mainTable.removeAllViews()

        rows.forEach { row ->
            val tableRow = FixedHeaderTableRow(this).apply {
                setBackgroundColor(getColor(R.color.color9d9d9f))
            }
            row.forEach { cell ->
                tableRow.addView(createTableCell(this@FarmerExcelActivity, cell))
            }
            mainTable.addView(tableRow)
        }

        if (!::columnHeaderTable.isInitialized) {
            columnHeaderTable = FixedHeaderSubTableLayout(this)
        } else {
            columnHeaderTable.parent?.let { (it as ViewGroup).removeView(columnHeaderTable) }
        }
        columnHeaderTable.removeAllViews()
        columnHeaderTable = createHeaderTableLayout(this, 1, columnHeader.size, R.drawable.header_table_bg) { _, col ->
            columnHeader[col - 1] // "Code" and "Name"
        }

        if (!::rowHeaderTable.isInitialized) {
            rowHeaderTable = FixedHeaderSubTableLayout(this)
        } else {
            rowHeaderTable.parent?.let { (it as ViewGroup).removeView(rowHeaderTable) }
        }
        rowHeaderTable.removeAllViews()
        rowHeaderTable = createHeaderTableLayout(this, 0, 0, R.drawable.header_table_bg) { row, _ ->
            rowHeader[row - 1] // R1, R2, etc.
        }

        if (!::cornerTable.isInitialized) {
            cornerTable = FixedHeaderSubTableLayout(this)
        } else {
            cornerTable.parent?.let { (it as ViewGroup).removeView(cornerTable) }
        }
        cornerTable.removeAllViews()
        cornerTable = createHeaderTableLayout(this, 0, 0, R.drawable.header_table_bg) { _, _ -> "" }

        fixedHeaderTableLayout.addViews(mainTable, columnHeaderTable, rowHeaderTable, cornerTable)
    }

    private fun parseExcelFile(inputStream: InputStream): List<FarmerExcelModel> {
        val excelData = mutableListOf<FarmerExcelModel>()
        val workbook = XSSFWorkbook(inputStream)
        val sheet = workbook.getSheetAt(0)

        var headerRowIndex = -1
        // Dynamically find the header row where col 0 == "Farmer Code"
        for (rowIndex in 0 until sheet.physicalNumberOfRows) {
            val row = sheet.getRow(rowIndex)
            if (row != null && getCellValue(row, 0) == "Farmer Code") {
                headerRowIndex = rowIndex
                break
            }
        }

        if (headerRowIndex == -1) {
            Log.e("ExcelParseError", "Header row 'Farmer Code' not found. Skipping parse.")
            workbook.close()
            return excelData
        }

        Log.d("ExcelParse", "Header found at row $headerRowIndex. Starting data from ${headerRowIndex + 1}")

        // Parse data from next row onward
        for (rowIndex in (headerRowIndex + 1) until sheet.physicalNumberOfRows) {
            val row = sheet.getRow(rowIndex)
            if (row != null) {
                try {
                    val code = getCellValue(row, 0)
                    // Only parse if code is non-empty and numeric (valid data row)
                    if (code.isNotEmpty() && code.matches(Regex("\\d+"))) {
                        val farmer = FarmerExcelModel(
                            code = code,
                            firstName = getCellValue(row, 1),  // First Name
                            lastName = getCellValue(row, 2),   // Last Name
                            // Skip col 3: English Name (empty/not used)
                            societyCode = getCellValue(row, 4), // Center Code
                            society = getCellValue(row, 5),     // Center Name
                            nameEnglish = getCellValue(row, 6), // Center English Name (maps to "Name English")
                            mobile = getCellValue(row, 7),      // Mobile
                            milk = getCellValue(row, 8),        // Milk
                            bankName = getCellValue(row, 9),    // Bank Name
                            ifscCode = getCellValue(row, 10),   // IFSC Code
                            accountNumber = getCellValue(row, 11), // Account Number
                            branch = getCellValue(row, 12),     // Branch
                            status = getCellValue(row, 13),     // Status
                            dateAdded = getCellValue(row, 14)   // Date Added (fixed: col 14)
                        )
                        excelData.add(farmer)
                    }
                } catch (e: Exception) {
                    Log.e("ExcelParseError", "Error parsing row $rowIndex: ${e.message}")
                }
            }
        }

        workbook.close()
        Log.d("ParsedData", "Dynamically parsed ${excelData.size} valid farmers starting after header")
        return excelData
    }

    private fun parseExcelFile1(inputStream: InputStream): List<FarmerExcelModel> {
        val excelData = mutableListOf<FarmerExcelModel>()
        val workbook = XSSFWorkbook(inputStream)
        val sheet = workbook.getSheetAt(0)

        for (rowIndex in 0 until sheet.physicalNumberOfRows) {
            val row = sheet.getRow(rowIndex)
            if (row != null) {
                try {
                    val farmer = FarmerExcelModel(
                        code = getCellValue(row, 0),
                        firstName = getCellValue(row,1),
                        lastName = getCellValue(row,2),
                        society = getCellValue(row,3),
                        societyCode = getCellValue(row,4),
//                        name = getCellValue(row, 5),
                        nameEnglish = getCellValue(row, 5),
                        mobile = getCellValue(row, 6),
                        milk = getCellValue(row, 7),
                        bankName = getCellValue(row, 8),
                        ifscCode = getCellValue(row, 9),
                        accountNumber = getCellValue(row, 10),
                        branch = getCellValue(row, 11),
                        status = getCellValue(row,12),
                        dateAdded = getCellValue(row,13)
                    )

                    // Add only if there is at least one non-empty field
                    if (farmer.code.isNotEmpty()) {
                        excelData.add(farmer)
                    }
                } catch (e: Exception) {
                    Log.e("ExcelParseError", "Error parsing row $rowIndex: ${e.message}")
                }
            }
        }

        workbook.close()
        return excelData
    }

    private fun getCellValue(row: org.apache.poi.ss.usermodel.Row, index: Int): String {
        val cell = row.getCell(index)
        return when {
            cell == null -> ""  // Return empty if cell is null
            cell.cellType == org.apache.poi.ss.usermodel.CellType.STRING -> cell.stringCellValue.trim()
            cell.cellType == org.apache.poi.ss.usermodel.CellType.NUMERIC -> cell.numericCellValue.toLong().toString()
            cell.cellType == org.apache.poi.ss.usermodel.CellType.BOOLEAN -> cell.booleanCellValue.toString()
            else -> cell.toString().trim()  // Fallback for unknown types
        }
    }


    private fun processExcelData(excelData: List<FarmerExcelModel>) {
        CoroutineScope(Dispatchers.Main).launch {
            val tableDataLists = excelData.map { entry ->
                TableFarmerModel(
                    entry.code,
//                    entry.name,
                    entry.firstName,
                    entry.lastName,
                    entry.societyCode,
                    entry.society,
                    entry.nameEnglish,
                    entry.mobile,
                    entry.milk,
                    entry.bankName,
                    entry.ifscCode,
                    entry.accountNumber,
                    entry.branch,
                    entry.status,
                    entry.dateAdded
                )
            }

            tableDataList.clear()
            tableDataList.addAll(tableDataLists)


            if(tableDataList.isNotEmpty()){
                binding.tvSaveFile.visibility = View.VISIBLE
                binding.tvSelect.visibility = View.GONE
            }
            binding.progressBar.visibility = View.GONE


//            ToastUtils.successToast(this@FarmerExcelActivity, "Excel data loaded successfully!")
        }
    }

    private fun createTableLayout(
        context: Context,
        rowCount: Int,
        colCount: Int,
        backgroundRes: Int,
        contentGenerator: (Int, Int) -> String
    ): FixedHeaderSubTableLayout {
        val tableLayout = FixedHeaderSubTableLayout(context)
        val screenWidth = resources.displayMetrics.widthPixels
        val columnWidth = screenWidth / colCount

        repeat(rowCount) { row ->
            val tableRow = FixedHeaderTableRow(context).apply {
                setBackgroundColor(context.getColor(R.color.black))
            }
            repeat(colCount) { col ->
                val cell = createTableCell(context, contentGenerator(row + 1, col + 1), backgroundRes)
                val layoutParams = TableRow.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
                layoutParams.width = columnWidth
                cell.layoutParams = layoutParams
                tableRow.addView(cell)
            }
            tableLayout.addView(tableRow)
        }
        return tableLayout
    }

    private fun createHeaderTableLayout(
        context: Context,
        rowCount: Int,
        colCount: Int,
        backgroundRes: Int,
        contentGenerator: (Int, Int) -> String
    ): FixedHeaderSubTableLayout {
        val tableLayout = FixedHeaderSubTableLayout(context)
        repeat(rowCount) { row ->
            val tableRow = FixedHeaderTableRow(context).apply {
                setBackgroundColor(context.getColor(R.color.black))
            }
            repeat(colCount) { col ->
                tableRow.addView(createTableHeaderCell(contentGenerator(row + 1, col + 1)))
            }
            tableLayout.addView(tableRow)
        }
        return tableLayout
    }

    private fun createTableHeaderCell(content: String): View {
        val bindingTableCell = LayoutTableCellBinding.inflate(layoutInflater)
        bindingTableCell.tvTableCell.text = content
        bindingTableCell.tvTableCell.gravity = Gravity.CENTER
        return bindingTableCell.root
    }

    private fun createTableCell(
        context: Context,
        content: String,
        backgroundRes: Int = R.drawable.list_border
    ): TextView {
        return TextView(context).apply {
            text = content
            gravity = Gravity.CENTER
            setPadding(5, 5, 5, 5)
            textSize = 14f
            setTextColor(context.getColor(R.color.black))
            setBackgroundResource(backgroundRes)
        }
    }

}