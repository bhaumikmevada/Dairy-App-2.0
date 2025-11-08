package com.app.saraldairy.ui.activities.center_info

import android.annotation.SuppressLint
import android.app.Dialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TimePicker
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.DairyApp
import com.app.saraldairy.R
import com.app.saraldairy.database.entities.download_settings.DownloadPropertiesSettingEntity
import com.app.saraldairy.database.entities.settings.SettingsEntity
import com.app.saraldairy.databinding.ActivitySettingCollectionDetailBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.models.GetSettingsModel
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.LoginActivity
import com.app.saraldairy.ui.adapters.CollectionInputSettingsAdapter
import com.app.saraldairy.ui.adapters.CollectionReceiptPrintSettingAdapter
import com.app.saraldairy.ui.adapters.CollectionShiftSettingsAdapter
import com.app.saraldairy.ui.adapters.CollectionTypeSettingsAdapter
import com.app.saraldairy.ui.adapters.MilkTypeSettingAdapter
import com.app.saraldairy.ui.adapters.PreviousCollectionTypeSettingsAdapter
import com.app.saraldairy.ui.adapters.SendSMSListRecyclerAdapter
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import com.app.saraldairy.ui.adapters.listeners.RadioListeners
import com.app.saraldairy.utils.AlertDialogListener
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_TYPE_SETTING_COLLECTION_TYPE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_TYPE_SETTING_EVENING_SHIFT
import com.app.saraldairy.utils.AppConstants.Companion.PREF_TYPE_SETTING_MORNING_SHIFT
import com.app.saraldairy.utils.AppConstants.Companion.PREF_TYPE_SETTING_PRINT_FORMAT
import com.app.saraldairy.utils.CommonDialogs
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.PrinterNoteListener
import com.app.saraldairy.utils.ToastUtils
import com.google.android.gms.common.internal.service.Common
import java.time.Duration
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar


class SettingCollectionDetailActivity : BaseActivity() {

    private lateinit var binding: ActivitySettingCollectionDetailBinding
    private lateinit var type : String
    private var startHour = 0
    private var startMinute = 0
    private var endHour = 0
    private var endMinute = 0
    private var collectionTypeList = arrayListOf<GetAllDropDownSettingsModel.Data.CollectionType>()
    private var milkTypeList = arrayListOf<GetAllDropDownSettingsModel.Data.MilkType>()
    private var collectionInputList = arrayListOf<GetAllDropDownSettingsModel.Data.CollectionInput>()
    private var previousCollectionList = arrayListOf<GetAllDropDownSettingsModel.Data.PreviousCollection>()
    private var collectionShiftList = arrayListOf<GetAllDropDownSettingsModel.Data.CollectionShift>()

    private var selectedCollectionTypeId = -1
    private var selectedMilkTypeId = -1
    private var selectedCollectionInputId = -1
    private var selectedCollectionShiftId = -1
    private var selectedCollectionPreviousId = -1

    private var selectedMilkTypeIndex = -1
    private var selectedCollectionTypeIndex = -1

    private var receiptPrintingList = arrayListOf<GetAllDropDownSettingsModel.Data.ReceiptPrinting>()
//    private var receiptPrintingList : ArrayList<DownloadPropertiesSettingEntity> = arrayListOf<DownloadPropertiesSettingEntity>()
    private var collectionSettingModel : GetSettingsModel.Data.CollectionSetting? = null
    private var selectedReceiptPrinting = ""
    private lateinit var collectionReceiptPrintSettingAdapter: CollectionReceiptPrintSettingAdapter
    private var printFormat = ""
    private var printLanguage = ""
    private var printLanguageList = arrayListOf<GetAllDropDownSettingsModel.Data.PrintLanguage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingCollectionDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){
            type = intent.getStringExtra(AppConstants.SETTING_TYPE).toString()
            printLanguageList = intent?.getSerializableExtra("printLanguageId") as? ArrayList<GetAllDropDownSettingsModel.Data.PrintLanguage> ?: arrayListOf()
        }

        setIntent()

        initView()
        visibilityLayout()
        setListeners()
        observeUpdateSettingApi()
        observeCollectionSettingApi()

    }

    private fun observeUpdateSettingApi() {

        settingsViewModel.updateSettingsResult.observe(this){response->

            if(response.issuccessful){

                ToastUtils.successToast(this,response.message)

                if(selectedCollectionTypeId != -1){
                    DairyApp.appDatabase.settingsDao().updateCollectionType(
                        SdId = PreferenceUtils.getString(PREF_SD_ID).toString(),
                        newType = selectedCollectionTypeId.toString(),
                        collectionTypeName = collectionTypeList[selectedCollectionTypeIndex].CollectionType
                    )
                }

                if(selectedMilkTypeId != -1){
                    DairyApp.appDatabase.settingsDao().updateCollectionMilkType(
                        SdId = PreferenceUtils.getString(PREF_SD_ID).toString(),
                        newType = selectedMilkTypeId.toString(),
                        milkTypeName = milkTypeList[selectedMilkTypeIndex].MilkType
                    )
                }

                finish()

            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }

    }

    private fun observeCollectionSettingApi() {

        settingsViewModel.collectionSettingResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }

    }

    private fun setIntent(){
        collectionTypeList = intent?.getSerializableExtra("collectionList") as? ArrayList<GetAllDropDownSettingsModel.Data.CollectionType> ?: arrayListOf()
        previousCollectionList = intent?.getSerializableExtra("previousCollectionList") as? ArrayList<GetAllDropDownSettingsModel.Data.PreviousCollection> ?: arrayListOf()
        milkTypeList = intent?.getSerializableExtra("milkTypeList") as? ArrayList<GetAllDropDownSettingsModel.Data.MilkType> ?: arrayListOf()
        collectionInputList = intent?.getSerializableExtra("collectionInputList") as? ArrayList<GetAllDropDownSettingsModel.Data.CollectionInput> ?: arrayListOf()
        collectionShiftList = intent?.getSerializableExtra("collectionShiftList") as? ArrayList<GetAllDropDownSettingsModel.Data.CollectionShift> ?: arrayListOf()
        collectionSettingModel = intent.getParcelableExtra("collection_data")
        receiptPrintingList = intent?.getSerializableExtra("receipt_printing") as? ArrayList<GetAllDropDownSettingsModel.Data.ReceiptPrinting> ?: arrayListOf()

        Log.d("TAG", "setIntent collectionSettingModel : ${collectionSettingModel}")
        Log.d("TAG", "setIntent receiptPrintingList : ${receiptPrintingList.size}")

    }

    @SuppressLint("DefaultLocale")
    private fun showStartTimePicker() {
        val calendar: Calendar = Calendar.getInstance()
        val currentHour: Int = calendar.get(Calendar.HOUR_OF_DAY)
        val currentMinute: Int = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(
            this,
            { view: TimePicker?, hourOfDay: Int, minute: Int ->
                startHour = hourOfDay
                startMinute = minute
                val isPM = hourOfDay >= 12
                var hourIn12Format = hourOfDay % 12
                if (hourIn12Format == 0) {
                    hourIn12Format = 12
                }

                val time = String.format(
                    "%02d:%02d %s",
                    hourIn12Format,
                    minute,
                    if (isPM) "PM" else "AM"
                )
                binding.tvMorningShiftStartTime.text = time
            },
            currentHour,
            currentMinute,
            false
        )

        timePickerDialog.show()
    }

    @SuppressLint("DefaultLocale")
    private fun showEndTimePicker() {
        val calendar: Calendar = Calendar.getInstance()
        val currentHour: Int = calendar.get(Calendar.HOUR_OF_DAY)
        val currentMinute: Int = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(
            this,
            { view: TimePicker?, hourOfDay: Int, minute: Int ->
                endHour = hourOfDay
                endMinute = minute
                val isPM = hourOfDay >= 12
                var hourIn12Format = hourOfDay % 12
                if (hourIn12Format == 0) {
                    hourIn12Format = 12
                }

                val time = String.format(
                    "%02d:%02d %s",
                    hourIn12Format,
                    minute,
                    if (isPM) "PM" else "AM"
                )
                binding.tvMorningShiftEndTime.text = time
            },
            currentHour,
            currentMinute,
            false
        )

        timePickerDialog.show()
    }


    private fun visibilityLayout() {
        if(type == PREF_TYPE_SETTING_COLLECTION_TYPE){
            binding.llCollectionType.visibility = View.VISIBLE
            collectionTypeList.withIndex().forEach { (index, e) ->
                if (e.isSelected) {
                    selectedCollectionTypeId = e.CollectionTypeId
                    selectedCollectionTypeIndex = index
                }
            }
        }else if(type == AppConstants.PREF_TYPE_SETTING_MILK_TYPE) {
            binding.llMilkType.visibility = View.VISIBLE
            milkTypeList.withIndex().forEach { (index, e) ->
                if (e.isSelected) {
                    selectedMilkTypeId = e.MilkTypeId
                    selectedMilkTypeIndex = index
                }
            }

        }else if(type == AppConstants.PREF_TYPE_SETTING_COLLECTION_INPUT) {
            binding.llCollectionInput.visibility = View.VISIBLE
            collectionInputList.withIndex().forEach { (index, e) ->
                if (e.isSelected) {

                }
            }
        }else if(type == AppConstants.PREF_TYPE_SETTING_PREVIOUS_COLLECTION) {
            binding.llShowPreviousCollection.visibility = View.VISIBLE
        }else if(type == AppConstants.PREF_TYPE_SETTING_COLLECTION_SHIFT) {
            binding.llCollectionShift.visibility = View.VISIBLE
            collectionShiftList.withIndex().forEach { (index, e) ->
                if (e.isSelected) {
                    selectedCollectionShiftId = e.CollectionShiftId
                }
            }
        }else if(type == PREF_TYPE_SETTING_MORNING_SHIFT) {
            binding.llMorningShiftTime.visibility = View.VISIBLE
            binding.tvShiftTitle.text = getString(R.string.morning_shift_time)
            binding.tvMorningShiftStartTime.text = CommonUtils.getFormattedDate(
                intent.getStringExtra("morning_startTime").toString(),"HH:mm:ss","hh:mm a")
            binding.tvMorningShiftEndTime.text = CommonUtils.getFormattedDate(
                intent.getStringExtra("morning_endTime").toString(),"HH:mm:ss","hh:mm a")
        }else if(type == PREF_TYPE_SETTING_EVENING_SHIFT) {
            binding.llMorningShiftTime.visibility = View.VISIBLE
            binding.tvShiftTitle.text = getString(R.string.evening_shift_time)
            binding.tvMorningShiftStartTime.text = CommonUtils.getFormattedDate(
                intent.getStringExtra("evening_startTime").toString(),"HH:mm:ss","hh:mm a")
            binding.tvMorningShiftEndTime.text = CommonUtils.getFormattedDate(
                intent.getStringExtra("evening_endTime").toString(),"HH:mm:ss","hh:mm a")
        }
        else if(type == PREF_TYPE_SETTING_PRINT_FORMAT) {

            binding.nestedScrollPrintSetting.visibility = View.VISIBLE

            if(collectionSettingModel == null){
                printLanguage = "1"
                collectionReceiptPrintSettingAdapter = CollectionReceiptPrintSettingAdapter(this,receiptPrintingList,
                    arrayListOf()
                )
                binding.rvReceiptPrint.adapter = collectionReceiptPrintSettingAdapter
            }else{

                val selectedReceiptPrintIds = collectionSettingModel!!.ReceiptPrinting.split(",").map { it.trim() }
                collectionReceiptPrintSettingAdapter = CollectionReceiptPrintSettingAdapter(this,receiptPrintingList,
                    selectedReceiptPrintIds
                )

                binding.rvReceiptPrint.adapter = collectionReceiptPrintSettingAdapter

            }

            if(collectionSettingModel != null){
                selectedReceiptPrinting = collectionSettingModel!!.ReceiptPrinting.toString()
                printLanguage = collectionSettingModel!!.PrintLanguage.toString()

                binding.spinnerPrintLanguage.searchableSpinner.setTitle(getString(R.string.select_language))

                val languageList = printLanguageList.map { it -> SearchableSpinnerModel(it.PrintLanguage) }
                binding.spinnerPrintLanguage.searchableSpinner.adapter = SpinnerAdapter(this, languageList)

                val selectedIndexLanguage = languageList.indexOfFirst { it.name == printLanguage }
                if(selectedIndexLanguage != -1){
                    binding.spinnerPrintLanguage.searchableSpinner.setSelection(selectedIndexLanguage)
                }

                if(collectionSettingModel?.Notes == "null" ||
                    collectionSettingModel!!.Notes.isEmpty()){
                    binding.tvAddExtraPayment.text = ""
                }else{
                    binding.tvAddExtraPayment.text = collectionSettingModel!!.Notes
                }

                if(collectionSettingModel!!.PrintFormat == getString(R.string.format_1)){
                    binding.rbFormat1.isChecked = true
                    printFormat = getString(R.string.format_1)
                }
                if(collectionSettingModel!!.PrintFormat == getString(R.string.format_2)){
                    binding.rbFormat2.isChecked = true
                    printFormat = getString(R.string.format_2)
                }
                if(collectionSettingModel!!.PrintFormat == getString(R.string.format_3)){
                    binding.rbFormat3.isChecked = true
                    printFormat = getString(R.string.format_3)
                }
            }

        }

        else{
            binding.llCollectionType.visibility = View.GONE
            binding.llMilkType.visibility = View.GONE
            binding.llCollectionInput.visibility = View.GONE
            binding.llShowPreviousCollection.visibility = View.GONE
            binding.llCollectionShift.visibility = View.GONE
            binding.llMorningShiftTime.visibility = View.GONE
            binding.nestedScrollPrintSetting.visibility = View.GONE

        }
    }

    fun onReceiptPrintSelectionChanged() {
        // Show/hide the CLR TextView based on whether "CLR" is selected
        binding.layoutPrintFormat.llClr1.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.clr))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.tvCLR3.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.clr))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.llFat1.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.fat))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.tvFat3.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.fat))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.llLiter1.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.liter))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.tvLiter3.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.liter))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.llRate1.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.rate))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.tvRate2.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.rate))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.llSnf1.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.snf))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.tvSnf3.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.snf))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.llAmount1.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.amount))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.tvTotalAmount2.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.amount))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.tvTotalAmount3.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.amount))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.llTotalLiter1.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.total_liter))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.tvTotalLiter2.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.total_liter))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.tvTotalLiter3.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.total_liter))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.llTotalAmount1.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.total_amount))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.tvCenterName.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.centername))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.tvCenterName2.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.centername))) View.VISIBLE else View.GONE
        binding.layoutPrintFormat.tvCenterName3.visibility =
            if (collectionReceiptPrintSettingAdapter.isItemSelected(getString(R.string.centername))) View.VISIBLE else View.GONE
    }

    private fun initView() {
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.collection_settings)

        binding.rvCollectionType.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.rvMilkType.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.rvCollectionInput.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.rvShowPreviousCollection.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.rvCollectionShift.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.rvReceiptPrint.layoutManager = GridLayoutManager(this,2)

        binding.rvCollectionType.adapter = CollectionTypeSettingsAdapter(this,collectionTypeList,object : RadioListeners{
            override fun onRadioSelect(position: Int) {
                selectedCollectionTypeId = collectionTypeList[position].CollectionTypeId
                selectedCollectionTypeIndex = position
            }
        })

        binding.rvMilkType.adapter = MilkTypeSettingAdapter(this,milkTypeList,object : RadioListeners{
            override fun onRadioSelect(position: Int) {
                selectedMilkTypeId = milkTypeList[position].MilkTypeId
                selectedMilkTypeIndex = position
            }
        })

        binding.rvShowPreviousCollection.adapter = PreviousCollectionTypeSettingsAdapter(this,previousCollectionList,object : RadioListeners{
            override fun onRadioSelect(position: Int) {
                selectedCollectionPreviousId = previousCollectionList[position].PreviousCollectionId
            }
        })

        binding.rvCollectionInput.adapter = CollectionInputSettingsAdapter(this,collectionInputList,object : RadioListeners{
            override fun onRadioSelect(position: Int) {
                selectedCollectionInputId = collectionInputList[position].CollectionInputId
            }
        })
        binding.rvCollectionShift.adapter = CollectionShiftSettingsAdapter(this,collectionShiftList,object : RadioListeners{
            override fun onRadioSelect(position: Int) {
                selectedCollectionShiftId = collectionShiftList[position].CollectionShiftId
            }
        })



    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.tvMorningShiftStartTime.setOnClickListener {
            showStartTimePicker()
        }
        binding.tvMorningShiftEndTime.setOnClickListener {
            showEndTimePicker()
        }

        binding.tvAddExtraPayment.setOnClickListener {
            CommonDialogs.showReceiptNotesDialog(this@SettingCollectionDetailActivity,getString(R.string.receipt_notes),
                binding.tvAddExtraPayment.text.toString(),object :
                PrinterNoteListener {

                override fun onOk(dialog: Dialog, value: String) {
                    binding.tvAddExtraPayment.text = value
                }
            })
        }

        binding.rgPrintFormat.setOnCheckedChangeListener { group, checkedId ->
            when (checkedId) {
                R.id.rbFormat1 -> {
                    printFormat = getString(R.string.format_1)
                    binding.layoutPrintFormat.llPrintFormat1.visibility = View.VISIBLE
                    binding.layoutPrintFormat.llPrintFormat2.visibility = View.GONE
                    binding.layoutPrintFormat.llPrintFormat3.visibility = View.GONE
                }

                R.id.rbFormat2 -> {
                    printFormat = getString(R.string.format_2)
                    binding.layoutPrintFormat.llPrintFormat1.visibility = View.GONE
                    binding.layoutPrintFormat.llPrintFormat2.visibility = View.VISIBLE
                    binding.layoutPrintFormat.llPrintFormat3.visibility = View.GONE
                }

                R.id.rbFormat3 -> {
                    printFormat = getString(R.string.format_3)
                    binding.layoutPrintFormat.llPrintFormat1.visibility = View.GONE
                    binding.layoutPrintFormat.llPrintFormat2.visibility = View.GONE
                    binding.layoutPrintFormat.llPrintFormat3.visibility = View.VISIBLE
                }

                else -> {
                    printFormat = ""
                    binding.layoutPrintFormat.llPrintFormat1.visibility = View.GONE
                    binding.layoutPrintFormat.llPrintFormat2.visibility = View.GONE
                    binding.layoutPrintFormat.llPrintFormat3.visibility = View.GONE
                }
            }

            println("Selected value: $printFormat")
        }

        binding.btnSave.setOnClickListener {
            val map = HashMap<String,String>()
            map["SDId"] = PreferenceUtils.getString(PREF_SD_ID)

            settingsApiSet(binding.llCollectionType,selectedCollectionTypeId,
                getString(R.string.validation_select_collection_type))
            settingsApiSet(binding.llMilkType,selectedMilkTypeId,
                getString(R.string.validation_select_milk_type))
            settingsApiSet(binding.llShowPreviousCollection,selectedCollectionPreviousId,
                getString(R.string.validation_select_previous_collection))
            settingsApiSet(binding.llCollectionShift,selectedCollectionShiftId,
                getString(R.string.validation_select_collection_shift))
            settingsApiSet(binding.llCollectionInput,selectedCollectionInputId,
                getString(R.string.validation_previous_select_collection))

            if(binding.llMorningShiftTime.isVisible){
                if(binding.tvMorningShiftStartTime.text.toString() == getString(R.string.select_start_time)){
                    ToastUtils.errorToast(this@SettingCollectionDetailActivity,
                        getString(R.string.validation_select_start_time))
                }else if(binding.tvMorningShiftEndTime.text.toString() == getString(R.string.select_end_time)){
                    ToastUtils.errorToast(this@SettingCollectionDetailActivity,
                        getString(R.string.validation_select_end_time))
                }else{

                    if(validateShiftTimes(CommonUtils.getFormattedDate(binding.tvMorningShiftStartTime.text.toString(),
                        "hh:mm a","HH:mm:ss"),
                        CommonUtils.getFormattedDate(binding.tvMorningShiftEndTime.text.toString(),"hh:mm a",
                            "HH:mm:ss"))){

                        if(type == PREF_TYPE_SETTING_MORNING_SHIFT){
                            map["MorningStartTime"] = binding.tvMorningShiftStartTime.text.toString()
                            map["MorningEndTime"] = binding.tvMorningShiftEndTime.text.toString()
                        }else if(type == PREF_TYPE_SETTING_EVENING_SHIFT){
                            map["EveningStartTime"] = binding.tvMorningShiftStartTime.text.toString()
                            map["EveningEndTime"] = binding.tvMorningShiftEndTime.text.toString()
                        }

                        updateSettingApi(map)
                    }
                }
            }
            else if(type == PREF_TYPE_SETTING_PRINT_FORMAT){

                if(CommonUtils.checkInternet(this)){
                    var receiptPrintStr = collectionReceiptPrintSettingAdapter.getSelectedIds()
                    if(receiptPrintStr.startsWith(",")){
                        receiptPrintStr = receiptPrintStr.substring(1)
                    }
                    map["PrintLanguage"] = printLanguage
                    map["ReceiptPriting"] = receiptPrintStr
                    map["PrintFormat"] = printFormat
                    map["CollectionSettingNotes"] = binding.tvAddExtraPayment.text.toString()

                    settingsViewModel.collectionSetting(this,map)

                }else{
                    ToastUtils.showNoInternetToast(this)
                }
            }


        }


    }

    fun validateShiftTimes(startTimeStr: String, endTimeStr: String): Boolean {
        val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")

        val startTime = LocalTime.parse(startTimeStr, formatter)
        val endTime = LocalTime.parse(endTimeStr, formatter)

        if (!startTime.isBefore(endTime)) {

            CommonUtils.showApiAlertDialog(this,
                getString(R.string.start_time_must_be_before_end_time),isCloseIconVisible = false,
                isCancelable = false,
                object : AlertDialogListener {
                    override fun onOk() {

                    }
                })

            return false
        }

        val duration = Duration.between(startTime, endTime)
        if (duration.toHours() > 6) {
            CommonUtils.showApiAlertDialog(this,
                getString(R.string.shift_duration_must_not_be_more_than_6_hours),isCloseIconVisible = false,
                isCancelable = false,
                object : AlertDialogListener {
                    override fun onOk() {

                    }
                })
            return false
        }

        return true
    }

    private fun updateSettingApi(map: HashMap<String,String>){
        if(CommonUtils.checkInternet(this)){
            settingsViewModel.updateSettings(this@SettingCollectionDetailActivity,map)
        }else{
            ToastUtils.showNoInternetToast(this)
        }
    }

    private fun settingsApiSet(view: View,selectedId : Int,validationMsg : String){
        val map = HashMap<String, String>()
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID) ?: ""
//        map["SDId"] = "1000000013"
        if(selectedCollectionTypeId != -1){
            map["CollectionType"] = selectedCollectionTypeId.toString()
        }
        if (selectedMilkTypeId != -1){
            map["MilkType"] = selectedMilkTypeId.toString()
        }
        if(selectedCollectionInputId != -1){
            map["CollectionInput"] = selectedCollectionInputId.toString()
        }
        if(selectedCollectionPreviousId != -1){
            map["ShowPreviousCollection"] = selectedCollectionPreviousId.toString()
        }
        if(selectedCollectionShiftId != -1){
            map["CollectionShift"] = selectedCollectionShiftId.toString()
        }

        if (view.isVisible){

            if(selectedId == -1){

                ToastUtils.errorToast(this@SettingCollectionDetailActivity,validationMsg)

            }else{

                if(CommonUtils.checkInternet(this)){
                    settingsViewModel.updateSettings(this@SettingCollectionDetailActivity,map.toMap())
                }else{
                    ToastUtils.showNoInternetToast(this)
                }
            }
        }
    }
}