package com.app.saraldairy.ui.activities.reports.collections

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityCollectionDateWiseReportBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.reports.collections.model.DateWiseReportModel
import com.app.saraldairy.ui.adapters.CollectionReportDateWiseAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.PREF_CATEL_TYPE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SHIFT_TYPE
import com.app.saraldairy.utils.CommonDialogs
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.DownloadExcel
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import java.util.Calendar

class CollectionDateWiseReportActivity : BaseActivity() {

    private lateinit var binding : ActivityCollectionDateWiseReportBinding
    private var isMorningSelected = false
    private var isEveningSelected = false
    private var isCowSelected = false
    private var isBuffaloSelected = false
    private var status = "All"
    private var zeroType = "Non Zeros"
    private var listDateReport = arrayListOf<DateWiseReportModel.Data.FarmerCollection>()
    var shift = "A"
    var milkType = "A"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionDateWiseReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        observeDateWise()
    }

    override fun onResume() {
        super.onResume()

        if(CommonUtils.checkInternet(this)){
            getDateWiseReport()
        }else{
            ToastUtils.showNoInternetToast(this)
        }
    }

    private fun setFilters(){

        if (isMorningSelected && isEveningSelected) {
            shift = "A"
        } else if (isMorningSelected) {
            shift = "M"
        } else if (isEveningSelected) {
            shift = "E"
        } else {
            shift = "A"
        }

        // Milk type logic
        if (isCowSelected && isBuffaloSelected) {
            milkType = "A"
        } else if (isCowSelected) {
            milkType = "C"
        } else if (isBuffaloSelected) {
            milkType = "B"
        } else {
            milkType = "A"
        }

    }

    private fun getDateWiseReport(){

        setFilters()

        val map = HashMap<String,String>()
        map["sdid"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID)
        map["fromDate"] = CommonUtils.getFormattedDate(binding.tvFromDate.text.toString(),"dd-MM-yyyy","yyyy-MM-dd")
        map["toDate"] = CommonUtils.getFormattedDate(binding.tvToDate.text.toString(),"dd-MM-yyyy","yyyy-MM-dd")
        map["shift"] = shift
        map["milkType"] = milkType
        map["zeroType"] = zeroType
        map["status"] = status
        map["reportType"] = "Non Zero"
        map["districtIds"] = "string"
        map["companyId"] = PreferenceUtils.getString(PREF_COMPANY_ID)

        reportViewModel.dateWiseReportList(this,map)
    }

    private fun observeDateWise(){
        reportViewModel.dateWiseReportList.observe(this){
            if(it.issuccessful){

                if(intent != null){
                    binding.tvCenters.text = intent.getStringExtra("center_name")
                }

                if(it.data.farmerCollection.isNotEmpty()){
                    binding.rvReport.visibility = View.VISIBLE
                    binding.tvNoDataFound.visibility = View.GONE
                    listDateReport.clear()
                    listDateReport.addAll(it.data.farmerCollection)
                    binding.rvReport.adapter = CollectionReportDateWiseAdapter(this,listDateReport,shift,milkType)
                }else{
                    binding.rvReport.visibility = View.GONE
                    binding.tvNoDataFound.visibility = View.VISIBLE
                }


                if(it.data.farmerCollectionSummary != null){
                    binding.tvTotalFat.text = CommonUtils.mathRound(it.data.farmerCollectionSummary.Fat.toString())
                    binding.tvTotalSNF.text = CommonUtils.mathRound(it.data.farmerCollectionSummary.SNF.toString())
                    binding.tvTotalRate.text = CommonUtils.mathRound(it.data.farmerCollectionSummary.Rate.toString())
                    binding.tvTotalAmount.text = CommonUtils.mathRound(it.data.farmerCollectionSummary.TotalAmount.toString())
//                    binding.tvTotalLiter.text = CommonUtils.mathRound(it.data.farmerCollectionSummary.)
                }else{
                    binding.tvTotalFat.text = "0.0"
                    binding.tvTotalSNF.text = "0.0"
                    binding.tvTotalRate.text = "0.0"
                    binding.tvTotalAmount.text = "0.0"
                }

            }else{
                ToastUtils.errorToast(this,it.message)
            }
        }
    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.date_wise)
        binding.layoutToolbar.ivViewReport.visibility = View.VISIBLE
        binding.layoutToolbar.ivDownload.visibility = View.VISIBLE
        binding.rvReport.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)

        val dateTime = CommonUtils.getCurrentDateTime("dd-MM-yyyy")
        binding.tvFromDate.text = dateTime
        binding.tvToDate.text = dateTime

    }

    private fun setListeners(){


        binding.llMorningFilter.setOnClickListener {
            isMorningSelected = !isMorningSelected
            setEffectiveShiftSelected(binding.llMorningFilter,binding.tvMorning,isMorningSelected)
        }

        binding.llEveningFilter.setOnClickListener {
            isEveningSelected = !isEveningSelected
            setEffectiveShiftSelected(binding.llEveningFilter,binding.tvEvening,isEveningSelected)
        }

        binding.llCow.setOnClickListener {
            isCowSelected = !isCowSelected
            setMilkTypeSelected(binding.llCow,binding.tvCow,isCowSelected)

        }

        binding.llBuffaloFilter.setOnClickListener {
            isBuffaloSelected = !isBuffaloSelected
            setMilkTypeSelected(binding.llBuffaloFilter,binding.tvBuffalo,isBuffaloSelected)

        }

        binding.tvToDate.setOnClickListener {
            CommonDialogs.showDatePickerDialog(this,binding.tvToDate.text.toString(),
                onDateSelected = {selectedDate ->
                    binding.tvToDate.text = selectedDate
                })
        }

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.layoutToolbar.ivDownload.setOnClickListener {
            val fileName = "${PreferenceUtils.getString(PREF_SD_ID)}_CollectionDateReport.xlsx"
            DownloadExcel.downloadExcelFile(this,listDateReport,fileName,
                folderName = DownloadExcel.REPORTS_PATH)
        }

        binding.layoutToolbar.ivViewReport.setOnClickListener {
            startActivity(Intent(this, CollectionViewReportActivity::class.java))
        }

        binding.llFromDate.setOnClickListener {

            CommonDialogs.showDatePickerDialog(this,binding.tvFromDate.text.toString(),
                onDateSelected = {selectedDate ->
                    binding.tvFromDate.text = selectedDate
            })
        }

        binding.llToDate.setOnClickListener {
            CommonDialogs.showDatePickerDialog(this,binding.tvToDate.text.toString(),
                onDateSelected = {selectedDate ->
                    binding.tvToDate.text = selectedDate
            })
        }

        binding.btnSubmit.setOnClickListener {
            if(CommonUtils.checkInternet(this)){
                getDateWiseReport()
            }else{
                ToastUtils.showNoInternetToast(this)
            }
        }

        binding.tvExtraFilter.setOnClickListener {

            CommonDialogs.showExtraFilterDialog(this,
                status,
                zeroType,
                {selectedStatus,selectedZeroType ->
                status = selectedStatus
                zeroType = selectedZeroType
                Log.d("TAG", "setListeners status: $status")
                Log.d("TAG", "setListeners zero Type : $zeroType")
            },{

            })
        }

    }
}