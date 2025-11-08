package com.app.saraldairy.ui.activities.reports.collections

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.*
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityDateCenterReportBinding
import com.app.saraldairy.models.GetAllSocietyListModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.center_info.CenterSelectionActivity
import com.app.saraldairy.ui.activities.reports.collections.model.DateCenterReportModel
import com.app.saraldairy.ui.adapters.CollectionReportCenterDateWiseAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.CommonDialogs
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.DownloadExcel
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.google.common.reflect.TypeToken
import com.google.gson.Gson

class DateCenterReportActivity : BaseActivity() {

    private lateinit var binding : ActivityDateCenterReportBinding
    private val REQUEST_CODE_SELECTED_CENTER = 1001
    private var centerList : ArrayList<GetAllSocietyListModel.GetAllSocietyData> = ArrayList()
    private var centerIds : String = ""
    private var isMorningSelected = false
    private var isEveningSelected = false
    private var isCowSelected = false
    private var isBuffaloSelected = false
    var shift = "A"
    var milkType = "A"
    private var status = "All"
    private var zeroType = "Non Zeros"
    private var listDateCenterReport = arrayListOf<DateCenterReportModel.Data.SocietyCollection>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDateCenterReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        observeDateCenterWiseReport()

    }

    private fun observeDateCenterWiseReport(){
        reportViewModel.dateCenterReportList.observe(this,{

            if(it.issuccessful){

                if(it.data.societyCollection.isNotEmpty()){
                    binding.rvReport.visibility = View.VISIBLE
                    binding.tvNoDataFound.visibility = View.GONE
                    listDateCenterReport.clear()
                    listDateCenterReport.addAll(it.data.societyCollection)
                    binding.rvReport.adapter = CollectionReportCenterDateWiseAdapter(this,shift,milkType,listDateCenterReport)

                }else{
                    binding.rvReport.visibility = View.GONE
                    binding.tvNoDataFound.visibility = View.VISIBLE
                }


                if(it.data.societyCollectionSummary != null){
                    binding.tvTotalFat.text = CommonUtils.mathRound(it.data.societyCollectionSummary.Fat.toString())
                    binding.tvTotalSNF.text = CommonUtils.mathRound(it.data.societyCollectionSummary.SNF.toString())
                    binding.tvTotalRate.text = CommonUtils.mathRound(it.data.societyCollectionSummary.Rate.toString())
                    binding.tvTotalAmount.text = CommonUtils.mathRound(it.data.societyCollectionSummary.TotalAmount.toString())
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
        })
    }

    override fun onResume() {
        super.onResume()

        if(CommonUtils.checkInternet(this)){
            getDateWiseCenterReport()
        }else{
            ToastUtils.showNoInternetToast(this)
        }
    }

    private fun getDateWiseCenterReport(){

        setFilters()

        val map = HashMap<String,String>()
//        map["sdid"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID)
        map["fromDate"] = CommonUtils.getFormattedDate(binding.tvFromDate.text.toString(),"dd-MM-yyyy","yyyy-MM-dd")
        map["toDate"] = CommonUtils.getFormattedDate(binding.tvToDate.text.toString(),"dd-MM-yyyy","yyyy-MM-dd")
        map["shift"] = shift
        map["cattelType"] = milkType
        if(binding.tvCenters.text.toString() == "All"){
            map["societyIds"] = "0"
        }else{
            map["societyIds"] = centerIds
        }
        map["companyId"] = PreferenceUtils.getString(PREF_COMPANY_ID)

        reportViewModel.dateCenterReportList(this,map)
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

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.date_wise)
        binding.layoutToolbar.ivViewReport.visibility = VISIBLE
        binding.layoutToolbar.ivDownload.visibility = VISIBLE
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
            val fileName = "${PreferenceUtils.getString(PREF_SD_ID)}_CollectionDateCenterReport.xlsx"
            DownloadExcel.downloadExcelFile(this,listDateCenterReport,fileName,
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
                getDateWiseCenterReport()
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

        binding.tvCenters.setOnClickListener {
            val intent = Intent(this,CenterSelectionActivity::class.java)
            intent.putExtra("type","collection_report")
            startActivityForResult(intent,REQUEST_CODE_SELECTED_CENTER)
        }

    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if(requestCode == REQUEST_CODE_SELECTED_CENTER && resultCode == RESULT_OK){
            val selectedCenterJson = data?.getStringExtra("selected_centers")
            val isAllSelected = data?.getBooleanExtra("is_all_selected", false)

            val type = object : TypeToken<ArrayList<GetAllSocietyListModel.GetAllSocietyData>>() {}.type
            centerList = Gson().fromJson(selectedCenterJson,type)
            val centerNames = centerList.joinToString(", ") { it.Society }
            centerIds = centerList.joinToString(", ") { it.SDId.toString() }
            binding.tvCenters.text = centerNames
            Log.d("TAG", "onActivityResult : $selectedCenterJson")
            Log.d("TAG", "onActivityResult selectedCenterIds : $centerIds")
        }
    }

}