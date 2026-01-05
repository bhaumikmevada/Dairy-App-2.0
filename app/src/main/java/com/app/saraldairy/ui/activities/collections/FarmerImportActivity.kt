package com.app.saraldairy.ui.activities.collections

import android.app.AlertDialog
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TableRow
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityFarmerImportBinding
import com.app.saraldairy.databinding.LayoutTableCellBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.collections.model.ImportFarmerCollections
import com.app.saraldairy.ui.activities.collections.model.RequestImportCollectionFarmer
import com.app.saraldairy.ui.libraries.fixedHeaderTableLayout.FixedHeaderSubTableLayout
import com.app.saraldairy.ui.libraries.fixedHeaderTableLayout.FixedHeaderTableLayout
import com.app.saraldairy.ui.libraries.fixedHeaderTableLayout.FixedHeaderTableRow
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PermissionUtils.Companion.isStoragePermissionGranted
import com.app.saraldairy.utils.PermissionUtils.Companion.requestStoragePermission
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.InputStream

class FarmerImportActivity : BaseActivity() {

    private lateinit var binding : ActivityFarmerImportBinding
    private var type = ""
    private val REQUEST_CODE_PICK_EXCEL = 200
    private val REQUEST_CODE_MANAGE_STORAGE = 202
    private var tableDataList = mutableListOf<ImportFarmerCollections>()

    private lateinit var mainTable: FixedHeaderSubTableLayout
    private lateinit var columnHeaderTable: FixedHeaderSubTableLayout
    private lateinit var rowHeaderTable: FixedHeaderSubTableLayout
    private lateinit var cornerTable: FixedHeaderSubTableLayout
    private lateinit var fixedHeaderTableLayout: FixedHeaderTableLayout

    // Config for batching - adjust based on API limits (e.g., 500-1000 per batch)
    private val BATCH_SIZE = 500
    private var totalBatches = 0
    private var successfulBatches = 0
    private var progressDialog: AlertDialog? = null
    private var progressSimulationJob: Job? = null
    private var currentUploaded = 0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFarmerImportBinding.inflate(layoutInflater)
        setContentView(binding.root)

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
        fixedHeaderTableLayout.visibility = View.GONE // Hide by default until needed

    }
    private fun observeImportFarmer(){
        collectionViewModel.importFarmerCollectionResult.observe(this){response->

            // Stop simulation on response
            progressSimulationJob?.cancel()

            if (response == null) {
                dismissProgressDialog()
                ToastUtils.errorToast(this@FarmerImportActivity, "Upload failed: Invalid response from server.")
                return@observe
            }

            if(response.issuccessful){

                val batchUploaded = minOf(BATCH_SIZE, tableDataList.size - currentUploaded)
                currentUploaded += batchUploaded
                val totalData = tableDataList.size
                updateProgressDialog(currentUploaded, totalData)

                successfulBatches++
                Log.d("BatchUpload", "Batch successful: $successfulBatches / $totalBatches")

                // If all batches done, show final success after delay
                if (successfulBatches >= totalBatches) {
                    lifecycleScope.launch {
                        delay(2000) // 2 seconds delay after complete
                        dismissProgressDialog()
                        ToastUtils.successToast(this@FarmerImportActivity, "All data imported successfully! ($totalData records)")
                        // Optionally generate preview here if needed after success
                        // generateTableFromExcelData(tableDataList)
                        finish()
                    }
                } else {
                    // Continue to next batch
                    uploadNextBatch()
                }

            }else{
                dismissProgressDialog()
                ToastUtils.errorToast(this@FarmerImportActivity, "Batch failed: ${response.message}. Total successful: $successfulBatches / $totalBatches")
                // Optionally continue or stop - here we stop on error
            }
        }
    }

    private suspend fun importFarmerApi(batchData: List<ImportFarmerCollections>) {

        val importFarmer = batchData.map { entry ->
            ImportFarmerCollections(
                Code = entry.Code,
                Name = entry.Name,
                Shift = entry.Shift,
                Milk = entry.Milk,
                Liter = entry.Liter,
                FAT = entry.FAT,
                SNF = entry.SNF,
                CLR = entry.CLR,
                Rate = entry.Rate,
                Amount = entry.Amount,
                Pouring = entry.Pouring,
                Date = entry.Date
            )
        }

        val requestPayload = RequestImportCollectionFarmer(
            ImportFarmerCollections = importFarmer,
            CompanyId = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID).toString(),
            userId = PreferenceUtils.getString(AppConstants.PREF_USER_ID).toString(),
            sdid = PreferenceUtils.getString(AppConstants.PREF_SD_ID).toString(),
        )

        withContext(Dispatchers.Main) {
            collectionViewModel.importFarmerCollection(this@FarmerImportActivity,requestPayload)
        }

    }

    // Start batch upload process
    private fun startBatchUpload() {
        totalBatches = (tableDataList.size + BATCH_SIZE - 1) / BATCH_SIZE // Ceiling division
        successfulBatches = 0
        currentUploaded = 0
        binding.progressBar.visibility = View.GONE // Hide activity progress bar
        showProgressDialog(currentUploaded, tableDataList.size)
        uploadNextBatch()
    }

    // Upload next batch sequentially
    private fun uploadNextBatch() {
        val startIndex = successfulBatches * BATCH_SIZE
        if (startIndex >= tableDataList.size) {
            // All done
            return
        }

        val endIndex = minOf(startIndex + BATCH_SIZE, tableDataList.size)
        val batchData = tableDataList.subList(startIndex, endIndex)
        val batchSize = endIndex - startIndex

        Log.d("BatchUpload", "Uploading batch ${successfulBatches + 1}/$totalBatches (${batchSize} records)")

        // Start simulation for this batch
        startBatchSimulation(batchSize)

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                importFarmerApi(batchData)
            }
        }
    }

    // Simulate one-by-one counting for the batch
    private fun startBatchSimulation(batchSize: Int) {
        progressSimulationJob = lifecycleScope.launch {
            repeat(batchSize) { increment ->
                if (isActive) { // Check if job is cancelled
                    val tempUploaded = currentUploaded + increment + 1
                    updateProgressDialog(tempUploaded, tableDataList.size)
                    delay(10) // Adjust delay for speed (10ms = ~5s for 500 records)
                }
            }
        }
    }

    // Show centered progress dialog with count
    private fun showProgressDialog(uploaded: Int, total: Int) {
        val dialogView = layoutInflater.inflate(R.layout.layout_progress, null)
        val tvProgress = dialogView.findViewById<TextView>(R.id.tvProgress)
        tvProgress?.text = "Uploading $uploaded / $total records..."

        progressDialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()
            .apply {
                window?.setBackgroundDrawableResource(android.R.color.transparent)
                window?.setGravity(Gravity.CENTER)
                show()
            }
    }

    // Update progress text
    private fun updateProgressDialog(uploaded: Int, total: Int) {
        progressDialog?.let { dialog ->
            val tvProgress = dialog.findViewById<TextView>(R.id.tvProgress)
            tvProgress?.text = "Uploaded $uploaded / $total records..."
        }
    }

    // Dismiss progress
    private fun dismissProgressDialog() {
        progressSimulationJob?.cancel()
        progressDialog?.dismiss()
        progressDialog = null
        progressSimulationJob = null
    }

    private fun initView() {
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.import_farmer)
        binding.layoutToolbar.ivPopup.visibility = View.GONE

    }

    private fun setListeners() {

        binding.tvSaveFile.setOnClickListener {

            if(tableDataList.isEmpty()){

                ToastUtils.errorToast(this, getString(R.string.please_select_file))
            }else{

                if(CommonUtils.checkInternet(this)){
                    // Start batch upload instead of single call
                    startBatchUpload()
                }else{
                    ToastUtils.showNoInternetToast(this)
                }
            }
        }

        binding.tvSelect.setOnClickListener {
            if (isStoragePermissionGranted(this)) {
                pickFile()
            } else {
                requestStoragePermission(this@FarmerImportActivity)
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
                        if (isStoragePermissionGranted(this@FarmerImportActivity)) {
                            val jsonString = Gson().toJson(tableDataList)
                            val cleanJson = jsonString.replace("\\", "")
                            Log.d("TAG", "cleanJson : $cleanJson")
                        } else {
                            requestStoragePermission(this@FarmerImportActivity)
                        }
                    }
                }
                true
            }
        }
    }

    private fun pickFile() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        startActivityForResult(intent, REQUEST_CODE_PICK_EXCEL)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_PICK_EXCEL && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                binding.progressBar.visibility = View.VISIBLE
                lifecycleScope.launch {
                    try {
                        val excelData = withContext(Dispatchers.IO) {
                            readExcelFileAsync(uri) // All heavy work on IO
                        }

                        withContext(Dispatchers.Main) {
                            binding.progressBar.visibility = View.GONE
                            if (excelData.isNotEmpty()) {
                                val fullPath = uri.path ?: "unknown_file"
                                binding.tvFileName.text = fullPath.substringAfterLast("%2F").substringAfterLast("/")
                                processExcelData(excelData)
                                ToastUtils.successToast(this@FarmerImportActivity, "File loaded successfully! ${excelData.size} records ready to import.")
                            } else {
                                ToastUtils.errorToast(this@FarmerImportActivity, "No data found in the file.")
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("FileAccess", "Error accessing file: $uri", e)
                        withContext(Dispatchers.Main) {
                            binding.progressBar.visibility = View.GONE
                            ToastUtils.errorToast(this@FarmerImportActivity, "Error accessing file: ${e.message}")
                        }
                    }
                }
            }
        }
    }

    // Async version of readExcelFile - all on IO
    private suspend fun readExcelFileAsync(uri: Uri): List<ImportFarmerCollections> {
        val contentResolver: ContentResolver = contentResolver
        return withContext(Dispatchers.IO) {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            inputStream?.use {
                val excelData = parseExcelFile(it)
                Log.d("FileAccess", "Successfully opened file: $uri - Parsed ${excelData.size} rows")
                excelData
            } ?: run {
                Log.e("FileAccess", "InputStream is null for URI: $uri")
                emptyList()
            }
        }
    }

    private fun generateTableFromExcelData(data: List<ImportFarmerCollections>) {
        CoroutineScope(Dispatchers.IO).launch {
            // Limit to first 100 rows for preview to avoid ANR
            val limitedData = data.take(100)
            val rows = limitedData.map {
                listOf(
                    it.Date,
                    it.Code,
                    it.Name,
                    it.Shift,
                    it.Milk,
                    it.Liter,
                    it.FAT,
                    it.SNF,
                    it.CLR,
                    it.Rate,
                    it.Amount,
                    it.Pouring
                )
            }
            val rowHeaders = limitedData.mapIndexed { index, _ -> "${index + 1}" }
            val columnHeaders = listOf("Date", "Code","Name","Shift","Milk","Liter","FAT",
                "SNF","CLR","Rate","Amount","Pouring")

            withContext(Dispatchers.Main) {
                fixedHeaderTableLayout.visibility = View.VISIBLE
                populateTables(rows, rowHeaders.toMutableList(), columnHeaders.toMutableList())
                showTable()
                if (data.size > 100) {
                    ToastUtils.infoToast(this@FarmerImportActivity, "Preview shows first 100 of ${data.size} records.")
                }
            }
        }
    }

    private fun parseExcelFile(inputStream: InputStream): List<ImportFarmerCollections> {
        val excelData = mutableListOf<ImportFarmerCollections>()
        val workbook = XSSFWorkbook(inputStream)
        val sheet = workbook.getSheetAt(0)

        // Early exit if too many rows to prevent OOM/ANR
        val maxRows = 10000 // Configurable limit
        var processedRows = 0

        for (rowIndex in 1 until sheet.physicalNumberOfRows) {
            if (processedRows >= maxRows) {
                Log.w("ExcelParse", "Reached max rows limit ($maxRows). Skipping remaining rows.")
                break
            }
            val row = sheet.getRow(rowIndex)
            if (row != null) {
                try {
                    val farmer = ImportFarmerCollections(
                        Date = getCellValue(row, 0),
                        Code = getCellValue(row, 1),
                        Name = getCellValue(row, 2),
                        Shift = getCellValue(row, 3),
                        Milk = getCellValue(row, 4),
                        Liter = getCellValue(row, 5),
                        FAT = getCellValue(row, 6),
                        SNF = getCellValue(row, 7),
                        CLR = getCellValue(row, 8),
                        Rate = getCellValue(row, 9),
                        Amount = getCellValue(row, 10),
                        Pouring = getCellValue1(row, 11),
                    )

                    // Filter empty rows
                    val nonEmptyFields = listOf(
                        farmer.Date, farmer.Code, farmer.Name, farmer.Shift, farmer.Milk,
                        farmer.Liter, farmer.FAT, farmer.SNF, farmer.CLR, farmer.Rate,
                        farmer.Amount, farmer.Pouring
                    ).any { it.isNotBlank() }

                    if (nonEmptyFields) {
                        excelData.add(farmer)
                        processedRows++
                    }
                } catch (e: Exception) {
                    Log.e("ExcelParseError", "Error parsing row $rowIndex: ${e.message}")
                }
            }
        }

        workbook.close()
        Log.d("ExcelParse", "Parsed ${excelData.size} valid rows from ${sheet.physicalNumberOfRows - 1} total")
        return excelData
    }

    private fun getCellValue(row: org.apache.poi.ss.usermodel.Row, index: Int): String {
        val cell = row.getCell(index)
        return when {
            cell == null -> ""
            cell.cellType == org.apache.poi.ss.usermodel.CellType.STRING -> cell.stringCellValue.trim()
            cell.cellType == org.apache.poi.ss.usermodel.CellType.NUMERIC -> {
                cell.numericCellValue.toDouble().toString()
            }
            cell.cellType == org.apache.poi.ss.usermodel.CellType.BOOLEAN -> cell.booleanCellValue.toString()
            else -> cell.toString().trim()
        }
    }

    private fun getCellValue1(row: org.apache.poi.ss.usermodel.Row, index: Int): String {
        val cell = row.getCell(index)
        return when {
            cell == null -> ""
            cell.cellType == org.apache.poi.ss.usermodel.CellType.STRING -> cell.stringCellValue.trim()
            cell.cellType == org.apache.poi.ss.usermodel.CellType.NUMERIC -> cell.numericCellValue.toLong().toString()
            cell.cellType == org.apache.poi.ss.usermodel.CellType.BOOLEAN -> cell.booleanCellValue.toString()
            else -> cell.toString().trim()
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
                tableRow.addView(createTableCell(this@FarmerImportActivity, cell))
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
            columnHeader[col - 1]
        }

        if (!::rowHeaderTable.isInitialized) {
            rowHeaderTable = FixedHeaderSubTableLayout(this)
        } else {
            rowHeaderTable.parent?.let { (it as ViewGroup).removeView(rowHeaderTable) }
        }
        rowHeaderTable.removeAllViews()
        rowHeaderTable = createHeaderTableLayout(this, 0, 0, R.drawable.header_table_bg) { row, _ ->
            rowHeader[row - 1]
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

    private fun processExcelData(excelData: List<ImportFarmerCollections>) {
        // Move mapping to IO for large lists
        CoroutineScope(Dispatchers.IO).launch {
            val tableDataLists = excelData.map { entry ->
                ImportFarmerCollections(
                    Date = entry.Date,
                    Code = entry.Code,
                    Name = entry.Name,
                    Shift = entry.Shift,
                    Milk = entry.Milk,
                    Liter = entry.Liter,
                    FAT = entry.FAT,
                    SNF = entry.SNF,
                    CLR = entry.CLR,
                    Rate = entry.Rate,
                    Amount = entry.Amount,
                    Pouring = entry.Pouring,
                )
            }

            withContext(Dispatchers.Main) {
                tableDataList.clear()
                tableDataList.addAll(tableDataLists)

                if(tableDataList.isNotEmpty()){
                    binding.tvSaveFile.visibility = View.VISIBLE
                    binding.tvSelect.visibility = View.GONE
                }
                binding.progressBar.visibility = View.GONE
            }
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