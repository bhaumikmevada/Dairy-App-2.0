package com.app.saraldairy.ui.activities.collections

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Telephony.Mms.Rate
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.TableRow
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityFarmerImportBinding
import com.app.saraldairy.databinding.LayoutTableCellBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.collections.model.ImportFarmerCollections
import com.app.saraldairy.ui.activities.collections.model.RequestImportCollectionFarmer
import com.app.saraldairy.ui.activities.farmers.model.FarmerExcelModel
import com.app.saraldairy.ui.activities.farmers.model.ImportFarmerDetail
import com.app.saraldairy.ui.activities.farmers.model.ImportFarmerModel
import com.app.saraldairy.ui.activities.farmers.model.RequestImportFarmerModel
import com.app.saraldairy.ui.activities.farmers.model.TableFarmerModel
import com.app.saraldairy.ui.adapters.ExcelPreviewAdapter
import com.app.saraldairy.ui.adapters.FarmerImportListAdapter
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.apache.xmlbeans.impl.xb.ltgfmt.Code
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

    }
    private fun observeImportFarmer(){
        collectionViewModel.importFarmerCollectionResult.observe(this){response->

            if(response.issuccessful){

                ToastUtils.successToast(this,response.message)

                finish()

            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }
    }

    private fun importFarmerApi(){

//        if (tableDataList.isNotEmpty()) {
//            tableDataList.removeAt(0) // Remove the first element
//        }

        val jsonFormat = Gson().toJson(tableDataList)
        val cleanJson = jsonFormat.replace("\\", "")
        Log.d("TAG", "processExcelData tableDataList : $cleanJson")

        val map = HashMap<String,String>()
        map["sdid"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID)
        map["userId"] = PreferenceUtils.getString(AppConstants.PREF_USER_ID)
        map["CompanyId"] = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID)
        map["ImportFarmerCollections"] = cleanJson

        val importFarmer = tableDataList.map { map ->
            ImportFarmerCollections(
                Code = map.Code,
                Name = map.Name,
                Shift = map.Shift,
                Milk = map.Milk,
                Liter = map.Liter,
                FAT = map.FAT,
                SNF = map.SNF,
                CLR = map.CLR,
                Rate = map.Rate,
                Amount = map.Amount,
                Pouring = map.Pouring,
                Date = map.Date
            )
        }

        val requestPayload = RequestImportCollectionFarmer(
            ImportFarmerCollections = importFarmer,
            CompanyId = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID).toString(),
            userId = PreferenceUtils.getString(AppConstants.PREF_USER_ID).toString(),
            sdid = PreferenceUtils.getString(AppConstants.PREF_SD_ID).toString(),
        )

        collectionViewModel.importFarmerCollection(this,requestPayload)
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
                    importFarmerApi()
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
                lifecycleScope.launch(Dispatchers.IO) {
                    withContext(Dispatchers.Main) {
                        binding.progressBar.visibility = View.GONE
                        if (isStoragePermissionGranted(this@FarmerImportActivity)) {
                            binding.progressBar.visibility = View.VISIBLE
                            readExcelFile(uri)
                        } else {
                            ToastUtils.errorToast(this@FarmerImportActivity, "Storage permission is not granted")
                        }
                    }
                }
            }
        }
    }
    private fun readExcelFile(uri: Uri) {
                try {
            val contentResolver: ContentResolver = contentResolver
            val inputStream: InputStream? = contentResolver.openInputStream(uri)

            inputStream?.use {
                val excelData = parseExcelFile(it)
                Log.d("FileAccess", "Successfully opened file: $uri")
                generateTableFromExcelData(excelData)
                processExcelData(excelData)
                val fullPath = uri.path ?:  "unknown_file"
                binding.tvFileName.text = fullPath.substringAfterLast("%2F").substringAfterLast("/")


            } ?: run {
                Log.e("FileAccess", "InputStream is null for URI: $uri")
                ToastUtils.errorToast(this,"Failed to open file")
            }
        } catch (e: Exception) {
            Log.e("FileAccess", "Error accessing file: $uri", e)
            ToastUtils.errorToast(this,"Error accessing file: ${e.message}")
        }
    }

    private fun generateTableFromExcelData(data: List<ImportFarmerCollections>) {
        CoroutineScope(Dispatchers.IO).launch {
            val rows = data.map {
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
            val rowHeaders = data.mapIndexed { index, _ -> "${index + 1}" }
            val columnHeaders = listOf("Date", "Code","Name","Shift","Milk","Liter","FAT",
                "SNF","CLR","Rate","Amount","Pouring")

            withContext(Dispatchers.Main) {
                fixedHeaderTableLayout.visibility = View.VISIBLE
                populateTables(rows, rowHeaders.toMutableList(), columnHeaders.toMutableList())
                showTable()
            }
        }
    }

    private fun parseExcelFile(inputStream: InputStream): List<ImportFarmerCollections> {
        val excelData = mutableListOf<ImportFarmerCollections>()
        val workbook = XSSFWorkbook(inputStream)
        val sheet = workbook.getSheetAt(0)

        for (rowIndex in 1 until sheet.physicalNumberOfRows) {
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
                        Pouring = getCellValue(row, 11),
                    )

                    // Add only if there is at least one non-empty field
                    excelData.add(farmer)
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

    private fun processExcelData(excelData: List<ImportFarmerCollections>) {
        CoroutineScope(Dispatchers.Main).launch {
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