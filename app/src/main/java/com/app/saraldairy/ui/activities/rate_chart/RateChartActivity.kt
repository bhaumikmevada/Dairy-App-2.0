package com.app.saraldairy.ui.activities.rate_chart

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.marginLeft
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityRateChartBinding
import com.app.saraldairy.databinding.LayoutTableCellBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.center_info.CenterInfoActivity
import com.app.saraldairy.ui.activities.rate_chart.model.ApiResponse
import com.app.saraldairy.ui.activities.rate_chart.model.FatEntryModel
import com.app.saraldairy.ui.activities.rate_chart.model.GetRateChartModel
import com.app.saraldairy.ui.activities.rate_chart.model.RateEntry
import com.app.saraldairy.ui.activities.rate_chart.model.SnfEntryModel
import com.app.saraldairy.ui.activities.rate_chart.model.TableRowModel
import com.app.saraldairy.ui.libraries.fixedHeaderTableLayout.FixedHeaderSubTableLayout
import com.app.saraldairy.ui.libraries.fixedHeaderTableLayout.FixedHeaderTableRow
import com.app.saraldairy.utils.AppConstants.Companion.PREF_CATEL_TYPE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_RATE_TYPE_DD_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_RATE_TYPE_DD_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SHIFT_TYPE
import com.app.saraldairy.utils.AppConstants.Companion.TYPE_COLLECTION_SETTING_POPUP
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.json.JSONArray
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.lang.ref.SoftReference
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Calendar
import java.util.Random

class RateChartActivity : BaseActivity() {

    private lateinit var binding: ActivityRateChartBinding
    private lateinit var mainTable: FixedHeaderSubTableLayout
    private lateinit var columnHeaderTable: FixedHeaderSubTableLayout
    private lateinit var rowHeaderTable: FixedHeaderSubTableLayout
    private lateinit var cornerTable: FixedHeaderSubTableLayout

    val fatList = mutableListOf<FatEntryModel>()
    val snfList = mutableListOf<SnfEntryModel>()
    val rateList = mutableListOf<RateEntry>()
    var selectedDate = ""
    var listRates : ArrayList<GetRateChartModel.Data.Rate> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRateChartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        initTableView()
        setListeners()
        observeGetRateChart()

    }

    override fun onResume() {
        super.onResume()
        if(PreferenceUtils.getString(PREF_RATE_TYPE_DD_ID) != "0"){
            binding.tvSelectDate.text = PreferenceUtils.getString(PREF_RATE_TYPE_DD_NAME)
        }else{
            binding.tvSelectDate.text = CommonUtils.getFormattedDate(currentDate, "yyyy-MM-dd", "dd MMMM yyyy")
        }
        if(CommonUtils.checkInternet(this)){
            getRateChart()
        }else{
            ToastUtils.showNoInternetToast(this)
        }
    }


    private fun getRateChart(){

        val map = HashMap<String,String>()
        map["SocietyId"] = PreferenceUtils.getString(PREF_SD_ID)
        map["EffectiveDate"] = selectedDate
        map["EffectiveShift"] = PreferenceUtils.getString(PREF_SHIFT_TYPE)
        map["CattelType"] = PreferenceUtils.getString(PREF_CATEL_TYPE)
        if(PreferenceUtils.getString(PREF_RATE_TYPE_DD_ID).isEmpty()){
            map["RateTypeId"] = "0"
        }else{
            map["RateTypeId"] = PreferenceUtils.getString(PREF_RATE_TYPE_DD_ID)
        }
        rateChartViewModel.getRateChart(this,map)

    }

    private fun observeGetRateChart(){
        rateChartViewModel.getRateChartResult.observe(this,{response->

            if(response.issuccessful){

                if(response.data.rates.isNotEmpty()){
                    ToastUtils.successToast(this,response.message)
                    Log.d("TAG", "getChartRate Res : ${response.data.rates}")
                    binding.FixedHeaderTableLayout.visibility = View.VISIBLE

                    listRates.clear()
                    listRates.addAll(response.data.rates)

                    fatList.clear()
                    snfList.clear()
                    rateList.clear()

                    response.data.rates.forEach { rate ->
                        fatList.add(FatEntryModel(from = rate.Fat, to = rate.Fat, rate = rate.Rate))
                        snfList.add(SnfEntryModel(from = rate.SNF, to = rate.SNF, rate = rate.Rate))
                        rateList.add(RateEntry(fat = rate.Fat, snf = rate.SNF, lr = rate.LR, rate = rate.Rate))
                    }

                    generateCombinedTable(
                        fatEntries = fatList,
                        snfEntries = snfList,
                        rateList
                    )
                }else{
                    ToastUtils.errorToast(this,"No Data")
                    binding.FixedHeaderTableLayout.removeAllViews()
                    binding.FixedHeaderTableLayout.visibility = View.GONE
                }

            }else{

                ToastUtils.errorToast(this,response.message)
            }
        })
    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.rate_chart_title)
        binding.layoutToolbar.ivBack.visibility = View.VISIBLE
        binding.layoutToolbar.ivRefresh.visibility = View.VISIBLE
        binding.layoutToolbar.ivPopup.visibility = View.VISIBLE

        setMilkTypeSelected(binding.llCow,binding.tvCow,true)
        setEffectiveShiftSelected(binding.llMorning,binding.tvMorning,true)
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.rate_chart_title)

        selectedDate = CommonUtils.getFormattedDate(currentDate,"yyyy-dd-MM","yyyy-MM-dd")
    }

    private fun initTableView(){
        mainTable = FixedHeaderSubTableLayout(this)
        columnHeaderTable = FixedHeaderSubTableLayout(this)
        rowHeaderTable = FixedHeaderSubTableLayout(this)
        cornerTable = FixedHeaderSubTableLayout(this)

//        mainTable = createTableLayout(this, 1, 1,R.drawable.list_border) { row, col ->
//            ""
//        }
//        columnHeaderTable = createHeaderTableLayout(this, 1, 1,R.drawable.header_table_bg) { row, col ->
//            "0.0"
//        }
//        rowHeaderTable = createHeaderTableLayout(this, 25, 1,R.drawable.header_table_bg) { row, _ ->
//            "R$row"
//        }
        cornerTable = createHeaderTableLayout(this, 1, 1,R.drawable.header_table_bg) { row, _ ->
            "FAT/SNF"
        }

        // Set table-specific borders
        columnHeaderTable.setBackgroundResource(R.drawable.bottom_border)
//        rowHeaderTable.setBackgroundResource(R.drawable.right_border)
//        cornerTable.setBackgroundResource(R.drawable.corner_border)
        rowHeaderTable.setBackgroundColor(getColor(R.color.textColor))
        cornerTable.setBackgroundColor(getColor(R.color.textColor))
        binding.FixedHeaderTableLayout.minScale = 0.1f

//        binding.FixedHeaderTableLayout.addViews(mainTable, columnHeaderTable, rowHeaderTable, cornerTable)

    }

    private fun setListeners(){

        binding.layoutToolbar.ivRefresh.setOnClickListener {
//            generateTable(rateChartList)
        }

        val calender = Calendar.getInstance()
        val year = calender.get(Calendar.YEAR)
        val month = calender.get(Calendar.MONTH)
        val day = calender.get(Calendar.DAY_OF_MONTH)

        binding.tvSelectDate.setOnClickListener {

//            val dpd = DatePickerDialog(this,R.style.DatePickerTheme, DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
//
//                val dateStr = "$year-${(monthOfYear+1)}-$dayOfMonth"
//                binding.tvSelectDate.setText(CommonUtils.getFormattedDate(dateStr,"yyyy-MM-dd","dd EEEE yyyy"))
//
//                selectedDate = CommonUtils.getFormattedDate(dateStr,"yyyy-MM-dd","yyyy-MM-dd")
//
//
//                if(CommonUtils.checkInternet(this)){
//                    getRateChart()
//                }else{
//                    ToastUtils.showNoInternetToast(this)
//                }
//
//            }, year, month, day)
//
//            dpd.show()
            startActivity(Intent(this,RateChartDropDownActivity::class.java))
        }

        binding.llCow.setOnClickListener {
            setMilkTypeSelected(binding.llCow,binding.tvCow,true)
            setMilkTypeSelected(binding.llBuffaloFilter,binding.tvBuffalo,false)
            if(CommonUtils.checkInternet(this)){
                getRateChart()
            }else{
                ToastUtils.showNoInternetToast(this)
            }
        }

        binding.llBuffaloFilter.setOnClickListener {
            setMilkTypeSelected(binding.llCow,binding.tvCow,false)
            setMilkTypeSelected(binding.llBuffaloFilter,binding.tvBuffalo,true)
            if(CommonUtils.checkInternet(this)){
                getRateChart()
            }else{
                ToastUtils.showNoInternetToast(this)
            }
        }

        binding.llMorning.setOnClickListener {
            setEffectiveShiftSelected(binding.llMorning,binding.tvMorning,true)
            setEffectiveShiftSelected(binding.llEvening,binding.tvEvening,false)
            if(CommonUtils.checkInternet(this)){
                getRateChart()
            }else{
                ToastUtils.showNoInternetToast(this)
            }
        }

        binding.llEvening.setOnClickListener {
            setEffectiveShiftSelected(binding.llMorning,binding.tvMorning,false)
            setEffectiveShiftSelected(binding.llEvening,binding.tvEvening,true)
            if(CommonUtils.checkInternet(this)){
                getRateChart()
            }else{
                ToastUtils.showNoInternetToast(this)
            }
        }

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.tvEditCenter.setOnClickListener {
            startActivity(Intent(this,ChangeRateChartActivity::class.java))
        }

        binding.layoutToolbar.ivPopup.setOnClickListener {
            val popupMenu = PopupMenu(this, binding.layoutToolbar.ivPopup)
            val inflater = popupMenu.menuInflater
            inflater.inflate(R.menu.rate_chart_menu, popupMenu.menu)
            popupMenu.show()

            popupMenu.setOnMenuItemClickListener {

                when(it.itemId){
                    R.id.menuRateChartSetting -> {
                        startActivity(Intent(this, CenterInfoActivity::class.java)
                            .putExtra(TYPE_COLLECTION_SETTING_POPUP,"rate_chart_popup"))
                    }
                    R.id.menuCreateRate -> {
                        startActivity(Intent(this,ChangeRateChartActivity::class.java))
                    }
                    R.id.menuDownloadRate -> {
                        CommonUtils.showLoadingDialog(this,getString(R.string.download))
                        CoroutineScope(Dispatchers.IO).launch {
                            try {

                                val jsonString = Gson().toJson(listRates)
                                val cleanJson = jsonString.replace("\\", "")
                                Log.d("TAG", "cleanJson : $cleanJson")
                                writeJsonToExcel(cleanJson,"RateChart.xlsx")


                            }catch (e : Exception){

                            }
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
                    ToastUtils.successToast(this@RateChartActivity,"File Saved : ${excelFile.absolutePath}")

                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main){
                    CommonUtils.hideLoadingDialog()
                    ToastUtils.errorToast(this@RateChartActivity,"Downloading Failed..")
                    Timber.d("TAG","Download Rate Exception -> ${e.message}")
                }
            }
        }


    }

    fun generateCombinedTable(
        fatEntries: List<FatEntryModel>,
        snfEntries: List<SnfEntryModel>,
        rates: List<RateEntry>,  // List containing the rates data
//        populateTables: (List<List<String>>, List<String>, List<String>, Boolean, Boolean) -> Unit
    ) {

        try {
            CommonUtils.showLoadingDialog(this)

            CoroutineScope(Dispatchers.IO).launch {
                try{
                    val rows = mutableListOf<List<String>>()
                    val rowHeader = mutableListOf<String>()
                    val columnHeaderSet = mutableSetOf<String>()
                    val tableDataLists = mutableListOf<TableRowModel>()

                    // Process Fat entries (Generate row headers)
                    val fatValues = mutableSetOf<Double>()
                    fatEntries.forEach { fatEntry ->
                        var current = BigDecimal(fatEntry.from).setScale(1, RoundingMode.HALF_UP)
                        val end = BigDecimal(fatEntry.to).setScale(1, RoundingMode.HALF_UP)

                        while (current <= end) {
                            fatValues.add(current.toDouble())
                            current = current.add(BigDecimal("0.1")).setScale(1, RoundingMode.HALF_UP)
                        }
                    }

                    // Process SNF entries (Generate column headers)
                    val snfValues = mutableSetOf<Double>()
                    snfEntries.forEach { snfEntry ->
                        var current = BigDecimal(snfEntry.from).setScale(1, RoundingMode.HALF_UP)
                        val end = BigDecimal(snfEntry.to).setScale(1, RoundingMode.HALF_UP)

                        while (current <= end) {
                            snfValues.add(current.toDouble())
                            current = current.add(BigDecimal("0.1")).setScale(1, RoundingMode.HALF_UP)
                        }
                    }

                    // Sort and prepare headers
                    val sortedFatValues = fatValues.sorted()
                    val sortedSnfValues = snfValues.sorted()
//                sortedFatValues.forEach { rowHeader.add(String.format("%.1f", it)) }
//                sortedSnfValues.forEach { columnHeaderSet.add(String.format("%.1f", it)) }
                    rowHeader.addAll(sortedFatValues.map { String.format("%.1f", it) })
                    val columnHeader = sortedSnfValues.map { String.format("%.1f", it) }

//                val columnHeader = columnHeaderSet.sorted()

                    // Generate Table Data
//                for (fat in sortedFatValues) {
//                    val row = mutableListOf<String>()
//
//                    for (snf in sortedSnfValues) {
//                        // Find matching Rate using Fat and SNF from the rates list
//                        val matchingRate = rates.find { it.fat == fat && it.snf == snf }
//                        val combinedRate = matchingRate?.rate ?: 0.0  // Default to 0.0 if no match found
//
//                        row.add(String.format("%.2f", combinedRate))
//
//                        // Store Data for RecyclerView or future use
//                        tableDataLists.add(
//                            TableRowModel(
//                                FAT = fat,
//                                SNF = snf,
//                                LR = matchingRate?.lr ?: 0.0,
//                                Rate = combinedRate
//                            )
//                        )
//                    }
//                    rows.add(row)
//                }

                    val rateMap = rates.associateBy { it.fat to it.snf }
                    for (fat in sortedFatValues) {
                        val row = mutableListOf<String>()
                        for (snf in sortedSnfValues) {
                            val matchingRate = rateMap[fat to snf]
                            val combinedRate = matchingRate?.rate ?: 0.0
                            row.add(String.format("%.2f", combinedRate))
                        }
                        rows.add(row)
                    }

                    // Update UI
                    withContext(Dispatchers.Main) {
                        populateTables(rows, rowHeader, columnHeader.toMutableList())
                        showTable()

                    }
                }catch (ex : Exception){
                    Timber.tag("tag").e("Get rateChart Exception -> ${ex.message}")
                }
                finally {
                    CommonUtils.hideLoadingDialog()
                }
            }
        }catch (ex : Exception){
            Timber.d("RateChart", "generateCombinedTable Ex : ${ex.message}")
            CommonUtils.hideLoadingDialog()
        }
        // CommonUtils.hideLoadingDialog()
    }

    private fun showTable() {
        mainTable.visibility = View.VISIBLE
        columnHeaderTable.visibility = View.VISIBLE
        rowHeaderTable.visibility = View.VISIBLE
        cornerTable.visibility = View.VISIBLE
    }

    private fun populateTables(
        rows: List<List<String>>,
        rowHeader: MutableList<String>,
        columnHeader: MutableList<String>,

        ) {
        // Initialize the Main Table
        if (!::mainTable.isInitialized) {
            mainTable = FixedHeaderSubTableLayout(this)
            binding.FixedHeaderTableLayout.addViews(mainTable, null, null, null)
        } else {
            mainTable.parent?.let { (it as ViewGroup).removeView(mainTable) }
        }
        mainTable.removeAllViews()

        // Populate the main table body
        rows.forEach { row ->
            val tableRow = FixedHeaderTableRow(this).apply {
                setBackgroundColor(getColor(R.color.color9d9d9f))
            }
            row.forEach { cell ->
                tableRow.addView(createTableCell(this, cell))
            }
            mainTable.addView(tableRow)
        }

        // Row Header Table (FAT values)
        if (!::rowHeaderTable.isInitialized) {
            rowHeaderTable = FixedHeaderSubTableLayout(this)
        } else {
            rowHeaderTable.parent?.let { (it as ViewGroup).removeView(rowHeaderTable) }
        }
        rowHeaderTable.removeAllViews()
        rowHeaderTable = createHeaderTableLayout(
            this,
            rowHeader.size,
            1,
            R.drawable.header_table_bg
        ) { row, _ -> rowHeader[row - 1] }

        // Column Header Table (SNF values)
        if (!::columnHeaderTable.isInitialized) {
            columnHeaderTable = FixedHeaderSubTableLayout(this)
        } else {
            columnHeaderTable.parent?.let { (it as ViewGroup).removeView(columnHeaderTable) }
        }
        columnHeaderTable.removeAllViews()
        columnHeaderTable = createHeaderTableLayout(
            this,
            1,
            columnHeader.size,
            R.drawable.header_table_bg
        ) { _, col -> columnHeader[col - 1] }

        // Top-Left Corner Table (Fixed "FAT/SNF" label)
        if (!::cornerTable.isInitialized) {
            cornerTable = FixedHeaderSubTableLayout(this)
        } else {
            cornerTable.parent?.let { (it as ViewGroup).removeView(cornerTable) }
        }
//        cornerTable.removeAllViews()
//        cornerTable.addView(createTableCell(this, "FAT/SNF"))

        binding.FixedHeaderTableLayout.addViews(mainTable, columnHeaderTable, rowHeaderTable, cornerTable)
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
                setBackgroundColor(context.getColor(R.color.textColor))
            }
            repeat(colCount) { col ->
                tableRow.addView(createTableHeaderCell(contentGenerator(row + 1, col + 1)))
            }
            tableLayout.addView(tableRow)
        }

        return tableLayout
    }

    private fun createTableHeaderCell(content: String): View {
        val bindingTableCell =  LayoutTableCellBinding.inflate(layoutInflater)
        bindingTableCell.tvTableCell.text = content
        bindingTableCell.tvTableCell.gravity = Gravity.CENTER

        return bindingTableCell.root
    }

    private fun createTableCell(context: Context, content: String, backgroundRes : Int = R.drawable.list_border,
    ): TextView {
        return TextView(context).apply {
            text = content
            gravity = Gravity.CENTER
            setPadding(5, 5, 5, 5)
            textSize = 14f
            setTextColor(context.getColor(R.color.textColor))
            setBackgroundResource(backgroundRes)
            /*setOnClickListener {
                isSelected = !isSelected
                setBackgroundResource(if (isSelected) R.drawable.selected_border else R.drawable.list_border)
            }*/
        }
    }

}