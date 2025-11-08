package com.app.saraldairy.ui.activities.collections

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityCollectionAdjustmentBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.collections.model.CollectionAdjustmentModel
import com.app.saraldairy.ui.activities.collections.model.GetFarmerListCollectionModel
import com.app.saraldairy.ui.activities.farmers.FarmerSelectorActivity
import com.app.saraldairy.ui.adapters.CollectionAdjustmentAdapter
import com.app.saraldairy.utils.AppConstants.Companion.PREF_ANALYZER_AUTO_INPUT
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.CommonDialogs
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

class CollectionAdjustmentActivity : BaseActivity() {

    private lateinit var binding:ActivityCollectionAdjustmentBinding
    private var farmerList: ArrayList<GetFarmerListCollectionModel.Data> = arrayListOf()
    private var farmerId = ""
    private var farmerName = ""
    private var isMorningSelected = false
    private var isEveningSelected = false
    private var isCowSelected = false
    private var isBuffaloSelected = false
    private var listCollection : ArrayList<CollectionAdjustmentModel.Data.CollectionAdjustment> = arrayListOf()
    private lateinit var collectionAdjustmentAdapter: CollectionAdjustmentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionAdjustmentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        if (CommonUtils.checkInternet(this)) {
            collectionAdjustment()
            getFarmerListCollection()
        } else {
            ToastUtils.errorToast(this, getString(R.string.no_internet))
        }
        setListeners()
        observeFarmerListCollection()
        observeCollectionAdjustment()

    }

    override fun onResume() {
        super.onResume()
        if (CommonUtils.checkInternet(this)) {
            collectionAdjustment()
            getFarmerListCollection()
        } else {
            ToastUtils.errorToast(this, getString(R.string.no_internet))
        }
    }

    private fun collectionAdjustment(){

        var milkType = "B,C"
        var shift = "M,E"

        if(isCowSelected){
            milkType = "C"
        }
        if(isBuffaloSelected){
            milkType = "B"
        }
        if(isMorningSelected) {
            shift = "M"
        }
        if(isEveningSelected) {
            shift = "E"
        }
        if(isMorningSelected && isEveningSelected) {
            shift = "M,E"
        }
        if(isCowSelected && isBuffaloSelected) {
            milkType = "B,C"
        }

        val map = HashMap<String,String>()
        map["SDID"] = PreferenceUtils.getString(PREF_SD_ID)
        map["FarmerId"] = farmerId
        map["CattelType"] = milkType
        map["Shift"] = shift
        map["FromDate"] = CommonUtils.getFormattedDate(binding.tvFromDate.text.toString(),"dd-MM-yyyy","yyyy-MM-dd")
        map["ToDate"] = CommonUtils.getFormattedDate(binding.tvToDate.text.toString(),"dd-MM-yyyy","yyyy-MM-dd")

        collectionViewModel.collectionAdjustment(this,map)

    }

    private fun observeCollectionAdjustment(){
        collectionViewModel.collectionAdjustmentResult.observe(this){response->

            if(response.issuccessful){

                Log.d("TAG", "collection observe response: $response")

                if(response.data.collectionAdjustment.isNotEmpty()){
                    listCollection.clear()
                    listCollection.addAll(response.data.collectionAdjustment)
                    binding.tvNoDataFound.visibility = View.GONE
                    binding.rvCollectionAdjustment.visibility = View.VISIBLE
                    collectionAdjustmentAdapter = CollectionAdjustmentAdapter(this,listCollection)
                    binding.rvCollectionAdjustment.adapter = collectionAdjustmentAdapter

                    if(response.data.collectionAdjustmentSummary != null){
                        binding.tvLiterTotal.text = CommonUtils.mathRound(response.data.collectionAdjustmentSummary.weightLiter.toString())
                        binding.tvFatTotal.text = CommonUtils.mathRound(response.data.collectionAdjustmentSummary.Fat.toString())
                        binding.tvSnfTotal.text = CommonUtils.mathRound(response.data.collectionAdjustmentSummary.SNF.toString())
                        binding.tvCLRTotal.text = CommonUtils.mathRound(response.data.collectionAdjustmentSummary.LR.toString())
                        binding.tvRateTotal.text = CommonUtils.mathRound(response.data.collectionAdjustmentSummary.Rate.toString())
                        binding.tvTotalAmount.text = CommonUtils.mathRound(response.data.collectionAdjustmentSummary.TotalAmount.toString())
                    }


                }else{
                    binding.tvNoDataFound.visibility = View.VISIBLE
                    binding.rvCollectionAdjustment.visibility = View.GONE
                }

            }else{
                ToastUtils.errorToast(this,response.message)
                binding.tvNoDataFound.visibility = View.VISIBLE
                binding.rvCollectionAdjustment.visibility = View.GONE
            }
        }
    }

    private fun getFarmerListCollection() {
        var map = HashMap<String, String>()
        map["SDID"] = PreferenceUtils.getString(PREF_SD_ID)
        collectionViewModel.getFarmerListCollection(this, map)
    }

    private fun observeFarmerListCollection() {
        collectionViewModel.getFarmerListCollectionList.observe(this) { response ->
            if (response.issuccessful) {
                if (response.data.isNotEmpty()) {
                    lifecycleScope.launch(Dispatchers.IO) {
                        farmerList.clear()
                        farmerList.addAll(response.data)
                    }
                }
            }
        }
    }

    private fun initView() {

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.collection_adjustment)
        binding.rvCollectionAdjustment.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        collectionAdjustmentAdapter = CollectionAdjustmentAdapter(this,listCollection)
        binding.rvCollectionAdjustment.adapter = collectionAdjustmentAdapter

        val dateTime = CommonUtils.getCurrentDateTime("dd-MM-yyyy")
        binding.tvFromDate.text = dateTime
        binding.tvToDate.text = dateTime

        binding.etSearch.requestFocus()

    }

    private fun setListeners() {

        binding.etSearch.setOnEditorActionListener { v, actionId, event ->
            when (actionId) {
                EditorInfo.IME_ACTION_NEXT -> {

                    if(binding.etSearch.text.isNotEmpty()){
//                        if(binding.etLiter.isEnabled){
//                            binding.etLiter.requestFocus()
//                        }else{
//                            if(!PreferenceUtils.getBoolean(PREF_ANALYZER_AUTO_INPUT)){
//                                binding.etFat.requestFocus()
//                            }else{
//                                binding.btnUpdate.requestFocus()
//                            }
//                        }


                    }

                    true
                }
                EditorInfo.IME_ACTION_DONE -> {
                    CommonUtils.hideKeyboard(this,binding.etSearch)

                    true
                }

                else -> false
            }
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s!!.isNotEmpty()) {
                    val query = s.toString().trim()
//                    val farmer = farmerList.find { it.FarmerCode.contains(query) }
                    val farmer = farmerList.find { it.FarmerCode.trim() == query }
                    if (farmer != null) {
                        binding.tvFarmerSearch.text = "${farmer.Farmer} \n${farmer.MobileNumber}"
                        farmerId = farmer.FarmerId.toString()
                        farmerName = farmer.Farmer.toString()

                        if(CommonUtils.checkInternet(this@CollectionAdjustmentActivity)){
                            collectionAdjustment()
                        }else{
                            ToastUtils.showNoInternetToast(this@CollectionAdjustmentActivity)
                        }
                    }else{
                        binding.tvFarmerSearch.text = ""
                        farmerId = ""
                        farmerName = ""
                    }
                } else {
                    binding.tvFarmerSearch.text = ""
                    listCollection.clear()
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.llMorningFilter.setOnClickListener {
            isMorningSelected = !isMorningSelected
            setEffectiveShiftSelected(binding.llMorningFilter,binding.tvMorning,isMorningSelected)
            if(CommonUtils.checkInternet(this@CollectionAdjustmentActivity)){
                collectionAdjustment()
            }else{
                ToastUtils.showNoInternetToast(this@CollectionAdjustmentActivity)
            }
        }

        binding.llEveningFilter.setOnClickListener {
            isEveningSelected = !isEveningSelected
            setEffectiveShiftSelected(binding.llEveningFilter,binding.tvEvening,isEveningSelected)
            if(CommonUtils.checkInternet(this@CollectionAdjustmentActivity)){
                collectionAdjustment()
            }else{
                ToastUtils.showNoInternetToast(this@CollectionAdjustmentActivity)
            }
        }

        binding.llCow.setOnClickListener {
            isCowSelected = !isCowSelected
            setMilkTypeSelected(binding.llCow,binding.tvCow,isCowSelected)
            if(CommonUtils.checkInternet(this@CollectionAdjustmentActivity)){
                collectionAdjustment()
            }else{
                ToastUtils.showNoInternetToast(this@CollectionAdjustmentActivity)
            }
        }

        binding.llBuffaloFilter.setOnClickListener {
            isBuffaloSelected = !isBuffaloSelected
            setMilkTypeSelected(binding.llBuffaloFilter,binding.tvBuffalo,isBuffaloSelected)
            if(CommonUtils.checkInternet(this@CollectionAdjustmentActivity)){
                collectionAdjustment()
            }else{
                ToastUtils.showNoInternetToast(this@CollectionAdjustmentActivity)
            }
        }

        binding.llFromDate.setOnClickListener {

            CommonDialogs.showDatePickerDialog(this,binding.tvFromDate.text.toString(),
                onDateSelected = {selectedDate ->
                    binding.tvFromDate.text = selectedDate
                    if(CommonUtils.checkInternet(this@CollectionAdjustmentActivity)){
                        collectionAdjustment()
                    }else{
                        ToastUtils.showNoInternetToast(this@CollectionAdjustmentActivity)
                    }
                })
        }

        binding.llToDate.setOnClickListener {
            CommonDialogs.showDatePickerDialog(this,binding.tvToDate.text.toString(),
                onDateSelected = {selectedDate ->
                    binding.tvToDate.text = selectedDate
                    if(CommonUtils.checkInternet(this@CollectionAdjustmentActivity)){
                        collectionAdjustment()
                    }else{
                        ToastUtils.showNoInternetToast(this@CollectionAdjustmentActivity)
                    }
                })
        }

        binding.ivSearch.setOnClickListener {
            val intent = Intent(this, CollectionFarmerActivity::class.java)
            intent.putParcelableArrayListExtra("farmer_list_collection", farmerList)
            startActivityForResult(intent, 100)
        }

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val farmerData =
                data?.getParcelableExtra<GetFarmerListCollectionModel.Data>("farmer_data")
            Timber.d("Tag", "farmerData ActivityResult: $farmerData")
            if (farmerData != null) {
                binding.tvFarmerSearch.text = "${farmerData.Farmer} \n${farmerData.MobileNumber}"
                farmerId = farmerData.FarmerId.toString()
                farmerName = farmerData.Farmer.toString()
                binding.etSearch.setText(farmerData.FarmerCode)
                if (CommonUtils.checkInternet(this)) {
                    collectionAdjustment()
                } else {
                    ToastUtils.errorToast(this, getString(R.string.no_internet))
                }
            }
        }
    }


}