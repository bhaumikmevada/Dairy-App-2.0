package com.app.saraldairy.ui.activities.farmers

import android.content.Intent
import android.graphics.PorterDuff
import android.os.Bundle
import android.os.Environment
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.DairyApp
import com.app.saraldairy.R
import com.app.saraldairy.database.entities.master.FarmerMasterEntity
import com.app.saraldairy.databinding.ActivityFarmerListBinding
import com.app.saraldairy.models.GetAllFarmerModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.farmers.model.FarmerExcelModel
import com.app.saraldairy.ui.activities.farmers.model.FarmerExportExcelModel
import com.app.saraldairy.ui.adapters.FarmerListAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream

class FarmerListActivity : BaseActivity() {

    private lateinit var binding : ActivityFarmerListBinding
    private var farmerList = arrayListOf<GetAllFarmerModel.Data.FarmersList>()
    private lateinit var farmerAdapter : FarmerListAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFarmerListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        observeAllFarmerListApi()
        observeExportListApi()
    }

    override fun onResume() {
        super.onResume()

        if(viewFarmerRights() == "0"){
            if(CommonUtils.checkInternet(this)){
                getAllFarmerList()
            }else{
                ToastUtils.showNoInternetToast(this)

                var listOfflineFarmer : List<FarmerMasterEntity> = arrayListOf()
                var listFarmer : ArrayList<GetAllFarmerModel.Data.FarmersList> = arrayListOf()
                listOfflineFarmer = DairyApp.appDatabase.farmerMasterDao().getAllFarmers()

                if(listOfflineFarmer.isNotEmpty()){
                    listOfflineFarmer.forEach {
                        listFarmer.addAll(
                            listOf(
                                GetAllFarmerModel.Data.FarmersList(
                                    FarmerId = it.farmerId.toInt(),
                                    FarmerCode = it.farmerCode,
                                    FirstName =  it.farmerName,
                                    MilkType = it.milkType,
                                    MobileNumber = it.mobileNo,
                                    Bank = "",
                                    IFSCCode = "",
                                    LastName = "",
                                    AccountNo = "",
                                    CompanyId = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID).toInt(),
                                    BankBranch = "",
                                    isSelected = false,

                                )
                            )
                        )
                    }
                }
                farmerAdapter = FarmerListAdapter(this,listFarmer)
                binding.rvFarmerList.adapter = farmerAdapter
            }
        }

    }

    private fun viewFarmerRights() : String{
        return DairyApp.appDatabase.menuRightDao().getMenuRights(getString(R.string.menu_right_farmer_view))
    }

    private fun observeExportListApi(){
        farmerViewModel.exportFarmerResult.observe(this) { response ->
            if (response.issuccessful) {
                if(response.data.isNotEmpty()){
                    val jsonString = Gson().toJson(response.data)
                    val cleanJson = jsonString.replace("\\", "")
                    Log.d("TAG", "cleanJson : $cleanJson")
                    writeCustomerRegisterToExcel(cleanJson,"FarmerRegister.xlsx")
                }

            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }
    }

    private fun exportFarmerListApi(){

        var map = HashMap<String,String>()
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID)
        farmerViewModel.exportFarmer(this,map)

    }
    fun writeCustomerRegisterToExcel(jsonString: String, fileName: String, ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                withContext(Dispatchers.Main) {
                    CommonUtils.showLoadingDialog(this@FarmerListActivity,getString(R.string.download))
                }

                // Convert JSON string to a list of FarmerExcelModel objects
                val objectMapper = jacksonObjectMapper()
                val customers: List<FarmerExportExcelModel> = objectMapper.readValue(jsonString)

                val workbook: Workbook = XSSFWorkbook()
                val sheet: Sheet = workbook.createSheet("Farmer Register")

                // Create Header Row
                val headerRow = sheet.createRow(0)
                val headers = arrayOf("Code", "Name", "Name English", "Mobile", "Milk", "Bank Name", "IFSC Code", "Account Number", "Branch")

                headers.forEachIndexed { index, header ->
                    headerRow.createCell(index).setCellValue(header)
                }

                // Add customer data
                customers.forEachIndexed { rowIndex, customer ->
                    val row = sheet.createRow(rowIndex + 1)
                    row.createCell(0).setCellValue(customer.Code ?: "")
                    row.createCell(1).setCellValue(customer.Name ?: "")
                    row.createCell(2).setCellValue(customer.NameEnglish ?: "")
                    row.createCell(3).setCellValue(customer.Mobile ?: "")
                    row.createCell(4).setCellValue(customer.Milk ?: "")
                    row.createCell(5).setCellValue(customer.BankName ?: "")
                    row.createCell(6).setCellValue(customer.IFSCCode ?: "")
                    row.createCell(7).setCellValue(customer.AccountNumber ?: "")
                    row.createCell(8).setCellValue(customer.BankBranch ?: "")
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
                    ToastUtils.successToast(this@FarmerListActivity, "File Saved: ${excelFile.absolutePath}")
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    CommonUtils.hideLoadingDialog()
                    ToastUtils.errorToast(this@FarmerListActivity, "Downloading Failed..")
                    Timber.d("TAG", "Download Customer Register Exception -> ${e.message}")
                }
            }
        }
    }
    private fun observeAllFarmerListApi(){
        farmerViewModel.getAllFarmerListResult.observe(this) { response ->
            if (response.issuccessful) {

                if(response.data.farmersList.isNotEmpty()){
                    farmerList.clear()
                    farmerList.addAll(response.data.farmersList)

                    binding.tvActive.text = response.data.farmersCount.CountActiveFarmer.toString()
                    binding.tvInActive.text = response.data.farmersCount.CountInActiveFarmer.toString()
                    binding.tvTotal.text = response.data.farmersCount.TotalFarmer.toString()
                    binding.rvFarmerList.visibility = View.VISIBLE
                    binding.tvNoDataFound.visibility = View.GONE
                    farmerAdapter = FarmerListAdapter(this,farmerList)
                    val sortedList = response.data.farmersList.sortedBy { farmer ->
                        farmer.FarmerCode.toIntOrNull() ?: 0
                    }
                    farmerAdapter.updateFarmers(sortedList)
                    binding.rvFarmerList.adapter = farmerAdapter

                    if(farmerList.isNotEmpty()){

                        CoroutineScope(Dispatchers.IO).launch {

                            DairyApp.appDatabase.farmerMasterDao().deleteAllFarmer()

                            farmerList.map { e ->
                                DairyApp.appDatabase.farmerMasterDao().insertFarmer(
                                 FarmerMasterEntity(
                                     farmerId = e.FarmerId.toString(),
                                     farmerName = "${e.FirstName} ${e.LastName}",
                                     farmerCode = e.FarmerCode,
                                     milkType = e.MilkType,
                                     mobileNo = e.MobileNumber
                                 )
                                )
                            }

                        }
                    }

                }else {
                    binding.rvFarmerList.visibility = View.GONE
                    binding.tvNoDataFound.visibility = View.VISIBLE
                }
            } else {
                ToastUtils.errorToast(this, response.message)
            }
        }
    }

    private fun getAllFarmerList(){
        var map = HashMap<String,String>()
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID)
        farmerViewModel.getAllFarmerList(this,map)
    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.list_farmer)
        binding.fabAdd.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_add));
        binding.fabAdd.setColorFilter(ContextCompat.getColor(this, R.color.white), PorterDuff.Mode.SRC_IN)
        binding.layoutToolbar.ivPopup.visibility = View.VISIBLE

        binding.rvFarmerList.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)

        val addMenuRights = DairyApp.appDatabase.menuRightDao().getMenuRights(getString(R.string.menu_right_farmer_add))

        if(addMenuRights == "1"){
            binding.fabAdd.visibility = View.VISIBLE
        }else{
            binding.fabAdd.visibility = View.GONE
        }

        if(viewFarmerRights() == "0"){
            binding.rvFarmerList.visibility = View.VISIBLE
            binding.tvNoDataFound.visibility = View.GONE
        }else{
            binding.rvFarmerList.visibility = View.GONE
            binding.tvNoDataFound.visibility = View.VISIBLE
            binding.tvNoDataFound.text = getString(R.string.access_not_found)
        }
    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher{
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                if(farmerAdapter != null){
                    farmerAdapter.filterList(s.toString())
                }
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }
        })

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this,AddFarmerActivity::class.java)
                .putExtra("farmer_type","add"))
        }

        binding.layoutToolbar.ivPopup.setOnClickListener {
            val popupMenu = PopupMenu(this, binding.layoutToolbar.ivPopup)
            val inflater = popupMenu.menuInflater
            inflater.inflate(R.menu.farmer_list_menu, popupMenu.menu)

            if(viewFarmerRights() != "0"){
                popupMenu.menu.removeItem(R.id.menuExportFarmer)
            }

            popupMenu.show()

            popupMenu.setOnMenuItemClickListener {

                when(it.itemId){
                    R.id.menuFarmerRegister -> {
//                        startActivity(Intent(this,FarmerSelectActivity::class.java))
                    }
                    R.id.menuImportFarmerExcel -> {
                        startActivity(Intent(this,FarmerExcelActivity::class.java)
                            .putExtra("farmer_excel","import"))
                    }
//                    R.id.menuUpdateFarmersExcel -> {
//                        startActivity(Intent(this,FarmerExcelActivity::class.java)
//                            .putExtra("farmer_excel","update"))
//                    }
                    R.id.menuExportFarmer ->{
                        if(CommonUtils.checkInternet(this)){
                            exportFarmerListApi()
                        }else{
                            ToastUtils.showNoInternetToast(this)
                        }
                    }
                }
                true

            }
        }

    }

}