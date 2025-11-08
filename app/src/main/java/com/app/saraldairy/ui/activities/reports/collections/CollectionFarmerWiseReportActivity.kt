package com.app.saraldairy.ui.activities.reports.collections

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityCollectionDayWiseReportBinding
import com.app.saraldairy.databinding.ActivityCollectionFarmerWiseReportBinding
import com.app.saraldairy.models.GetAllFarmerModel
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.farmers.FarmerSelectActivity
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.CommonDialogs
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.DownloadExcel
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.google.common.reflect.TypeToken
import com.google.gson.Gson

class CollectionFarmerWiseReportActivity : BaseActivity() {

    private lateinit var binding: ActivityCollectionFarmerWiseReportBinding
    private lateinit var farmerList: ArrayList<GetAllFarmerModel.Data.FarmersList>
    private var farmerIds = "0"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionFarmerWiseReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        observeFarmerWiseReport()

    }

    override fun onResume() {
        super.onResume()

        farmerList = ArrayList()

        if(PreferenceUtils.getString(AppConstants.PREF_SELECTED_FARMER).isNotEmpty()){

            val json = PreferenceUtils.getString(AppConstants.PREF_SELECTED_FARMER)

            if(PreferenceUtils.getBoolean(AppConstants.PREF_SELECTED_FARMER_IS_ALL)){
                binding.tvFarmers.text = getString(R.string.all)
                farmerIds = "0"
            }

            if(json.isNotEmpty()){
                val type = object : TypeToken<ArrayList<GetAllFarmerModel.Data.FarmersList>>() {}.type
                farmerList = Gson().fromJson(json,type)

                farmerList.forEach {
                    binding.tvFarmers.text = " ${it.FirstName}, "
                    Log.d("TAG", "onResume : ${it.FirstName}")
                }

                val farmerNames = farmerList.joinToString(", ") { it.FirstName }
                farmerIds = farmerList.joinToString(", ") { it.FarmerId.toString() }

                binding.tvFarmers.text = farmerNames

            }
        }

    }

    private fun observeFarmerWiseReport(){
        reportViewModel.farmerWiseReportList.observe(this,{

            if(it.issuccessful){

                if(it.data.farmerCollection.isNotEmpty()){
                    val fileName = "${PreferenceUtils.getString(PREF_SD_ID)}_CollectionFarmerReport.xlsx"

                    DownloadExcel.downloadExcelFile(this,it.data.farmerCollection,fileName,
                        folderName = DownloadExcel.REPORTS_PATH)
                }else{
                    ToastUtils.errorToast(this,getString(R.string.no_data_found))
                }

            }else{
                ToastUtils.errorToast(this,it.message)
            }
        })
    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.farmer_wise_report)

        val shiftArr = resources.getStringArray(R.array.collection_report_shift)
        val shift = shiftArr.map { it-> SearchableSpinnerModel(it) }
        binding.spinnerFromShift.adapter = SpinnerAdapter(this,shift)
        binding.spinnerFromShift.setTitle(getString(R.string.from_date_shift))

        binding.spinnerToShift.adapter = SpinnerAdapter(this,shift)
        binding.spinnerToShift.setTitle(getString(R.string.to_date_shift))

        val milkShift = resources.getStringArray(R.array.collection_report_milk_shift)
        val mShift = milkShift.map { it-> SearchableSpinnerModel(it) }
        binding.spinnerMilkShift.adapter = SpinnerAdapter(this,mShift)
        binding.spinnerMilkShift.setTitle(getString(R.string.milk_shift))

        val milkType = resources.getStringArray(R.array.collection_report_milk_type)
        val mType = milkType.map { it-> SearchableSpinnerModel(it) }
        binding.spinnerMilkType.adapter = SpinnerAdapter(this,mType)
        binding.spinnerMilkType.setTitle(getString(R.string.milk_type))

        val shortBy = resources.getStringArray(R.array.collection_report_short_by)
        val sBy = shortBy.map { it-> SearchableSpinnerModel(it) }
        binding.spinnerShortBy.adapter = SpinnerAdapter(this,sBy)
        binding.spinnerShortBy.setTitle(getString(R.string.short_by))

        val orderBy = resources.getStringArray(R.array.collection_report_order_by)
        val oBy = orderBy.map { it-> SearchableSpinnerModel(it) }
        binding.spinnerOrderBy.adapter = SpinnerAdapter(this,oBy)

        val dateTime = CommonUtils.getCurrentDateTime("dd-MM-yyyy")
        binding.tvDate.text = dateTime
        binding.tvToDate.text = dateTime

    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
        binding.tvFarmers.setOnClickListener {
            startActivity(Intent(this,FarmerSelectActivity::class.java))
        }

        binding.tvDate.setOnClickListener {
            CommonDialogs.showDatePickerDialog(this,binding.tvDate.text.toString(),
                onDateSelected = {selectedDate ->
                    binding.tvDate.text = selectedDate
                })
        }

        binding.tvToDate.setOnClickListener {
            CommonDialogs.showDatePickerDialog(this,binding.tvToDate.text.toString(),
                onDateSelected = {selectedDate ->
                    binding.tvToDate.text = selectedDate
                })
        }

        binding.btnDownload.setOnClickListener {

            if(CommonUtils.checkInternet(this)){

                var shiftType = "M"
                if(binding.spinnerFromShift.selectedItem.toString() == getString(R.string.morning)){
                    shiftType = "M"
                }else if(binding.spinnerFromShift.selectedItem.toString() == getString(R.string.evening)){
                    shiftType = "E"
                }

                var milkType = "A"
                if(binding.spinnerMilkType.selectedItem.toString() == getString(R.string.buffalo)){
                    milkType = "B"
                }else if(binding.spinnerMilkType.selectedItem.toString() == getString(R.string.cow)){
                    milkType = "C"
                }else if(binding.spinnerMilkType.selectedItem.toString() == getString(R.string.all)){
                    milkType = "A"
                }


                val map = HashMap<String,String>()
                map["sdid"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID)
                map["companyId"] = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ID)
                map["fromDate"] = CommonUtils.getFormattedDate(binding.tvDate.text.toString(),"dd-MM-yyyy","yyyy-MM-dd")
                map["toDate"] = CommonUtils.getFormattedDate(binding.tvToDate.text.toString(),"dd-MM-yyyy","yyyy-MM-dd")
                map["shift"] = shiftType
                map["milkType"] = milkType
                map["zeroType"] = "Non Zeros"
                map["status"] = "All"
                map["reportType"] = "Non Zero"
                map["districtIds"] = "string"
                map["FarmerIds"] = farmerIds.toString()

                reportViewModel.farmerWiseReportList(this,map)

            }else{
                ToastUtils.showNoInternetToast(this)
            }
        }

    }
}