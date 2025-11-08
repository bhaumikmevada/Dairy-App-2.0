package com.app.saraldairy.ui.activities.reports.collections

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityCollectionCenterWiseReportBinding
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.CommonDialogs
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.DownloadExcel
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils

class CollectionCenterWiseReportActivity : BaseActivity() {

    private lateinit var binding : ActivityCollectionCenterWiseReportBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionCenterWiseReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        observeCenterWiseReport()

    }

    private fun observeCenterWiseReport(){
        reportViewModel.centerWiseReportList.observe(this,{

            if(it.issuccessful){

                if(it.data.farmerCollection.isNotEmpty()){
                    val fileName = "${PreferenceUtils.getString(PREF_SD_ID)}_CollectionCenterWiseReport.xlsx"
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

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.center_wise_report)

        val shiftArr = resources.getStringArray(R.array.collection_report_shift)
        val shift = shiftArr.map { it-> SearchableSpinnerModel(it) }
        binding.spinnerFromShift.adapter = SpinnerAdapter(this,shift)
        binding.spinnerFromShift.setTitle(getString(R.string.from_date_shift))

        binding.spinnerToShift.adapter = SpinnerAdapter(this,shift)
        binding.spinnerToShift.setTitle(getString(R.string.to_date_shift))

        val milkType = resources.getStringArray(R.array.collection_report_milk_type)
        val mType = milkType.map { it-> SearchableSpinnerModel(it) }
        binding.spinnerMilkType.adapter = SpinnerAdapter(this,mType)
        binding.spinnerMilkType.setTitle(getString(R.string.milk_type))

        val milkStatus = resources.getStringArray(R.array.collection_report_milk_status)
        val mStatus = milkStatus.map { it-> SearchableSpinnerModel(it) }
        binding.spinnerMilkStatus.adapter = SpinnerAdapter(this,mStatus)
        binding.spinnerMilkStatus.setTitle(getString(R.string.milk_status))

        val dateTime = CommonUtils.getCurrentDateTime("dd-MM-yyyy")
        binding.tvDate.text = dateTime
        binding.tvToDate.text = dateTime

    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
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
                map["status"] = binding.spinnerMilkStatus.selectedItem.toString()
                map["reportType"] = "Non Zero"
                map["districtIds"] = "string"

                reportViewModel.centerWiseReportList(this,map)

            }else{
                ToastUtils.showNoInternetToast(this)
            }

        }
    }

}