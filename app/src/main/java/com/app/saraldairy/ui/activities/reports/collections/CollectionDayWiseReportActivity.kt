package com.app.saraldairy.ui.activities.reports.collections

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityCollectionDayWiseReportBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.reports.collections.model.DateWiseReportModel
import com.app.saraldairy.ui.activities.reports.collections.model.DayWiseReportModel
import com.app.saraldairy.ui.adapters.CollectionReportDateWiseAdapter
import com.app.saraldairy.ui.adapters.CollectionReportDayWiseAdapter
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
import timber.log.Timber

class CollectionDayWiseReportActivity : BaseActivity() {

    private lateinit var binding : ActivityCollectionDayWiseReportBinding
    private var listDateReport = arrayListOf<DayWiseReportModel.Data.FarmerCollection>()

    private var isMorningSelected = false
    private var isEveningSelected = false
    private var isCowSelected = false
    private var isBuffaloSelected = false
    private var status = "All"
    private var zeroType = "Non Zeros"
    private lateinit var adapter: CollectionReportDayWiseAdapter
    var shift = "A"
    var milkType = "A"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionDayWiseReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvDate.text = PreferenceUtils.getString("date_report")

        initView()
        setListeners()
        observeDateWise()

    }

    override fun onResume() {
        super.onResume()

        if(CommonUtils.checkInternet(this)){
            getDayWiseReport()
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

    private fun getDayWiseReport(){

        setFilters()

        val map = HashMap<String,String>()
        map["sdid"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID)
        map["DumpDate"] = CommonUtils.getFormattedDate(binding.tvDate.text.toString(),"dd-MM-yyyy","yyyy-MM-dd")
        map["shift"] = shift
        map["milkType"] = milkType
        map["milkType"] = milkType
        map["zeroType"] = zeroType
        map["companyId"] = PreferenceUtils.getString(PREF_COMPANY_ID)

        reportViewModel.dayWiseReportList(this,map)
    }

    private fun observeDateWise(){
        reportViewModel.dayWiseReportList.observe(this){
            if(it.issuccessful){


                if(it.data.farmerCollection.isNotEmpty()){

                    binding.tvCenters.text = it.data.farmerCollection[0].Name

                    binding.rvReport.visibility = View.VISIBLE
                    binding.tvNoDataFound.visibility = View.GONE
                    listDateReport.clear()
                    listDateReport.addAll(it.data.farmerCollection)
                    adapter = CollectionReportDayWiseAdapter(this,listDateReport)
                    binding.rvReport.adapter = adapter
                }else{
                    binding.rvReport.visibility = View.GONE
                    binding.tvNoDataFound.visibility = View.VISIBLE
                }


                if(it.data.farmerCollectionSummary != null){
                    binding.tvTotalFat.text = CommonUtils.mathRound(it.data.farmerCollectionSummary.Fat.toString())
                    binding.tvTotalSNF.text = CommonUtils.mathRound(it.data.farmerCollectionSummary.SNF.toString())
                    binding.tvTotalRate.text = CommonUtils.mathRound(it.data.farmerCollectionSummary.Rate.toString())
                    binding.tvTotalAmount.text = CommonUtils.mathRound(it.data.farmerCollectionSummary.TotalAmount.toString())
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
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.report)
        binding.layoutToolbar.ivDownload.visibility = View.VISIBLE
        binding.rvReport.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)
//        binding.rvReport.adapter = CollectionReportDateWiseAdapter(this, )

    }

    private fun setListeners(){

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                adapter.filterList(s.toString())
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }
        })

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.btnSubmit.setOnClickListener {
            if(CommonUtils.checkInternet(this)){
                getDayWiseReport()
            }else{
                ToastUtils.showNoInternetToast(this)
            }
        }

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

        binding.layoutToolbar.ivDownload.setOnClickListener {
            val fileName = "${PreferenceUtils.getString(PREF_SD_ID)}_CollectionDayReport.xlsx"
            DownloadExcel.downloadExcelFile(this,listDateReport,fileName,
                folderName = DownloadExcel.REPORTS_PATH)
        }

        binding.layoutToolbar.ivViewReport.setOnClickListener {
            startActivity(Intent(this, CollectionViewReportActivity::class.java))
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