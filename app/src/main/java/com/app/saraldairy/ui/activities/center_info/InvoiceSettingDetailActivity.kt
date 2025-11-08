package com.app.saraldairy.ui.activities.center_info

import android.app.Dialog
import android.content.ContentValues.TAG
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.RadioButton
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityInvoiceSettingDetailBinding
import com.app.saraldairy.databinding.DialogInvoiceColumnBinding
import com.app.saraldairy.databinding.DialogSettingPrinterBinding
import com.app.saraldairy.databinding.DialogSettingPrinterTypeBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.models.GetSettingsModel
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.CollectionReceiptPrintSettingAdapter
import com.app.saraldairy.ui.adapters.InvoiceColumnAdapter
import com.app.saraldairy.ui.adapters.MilkSalePrinterTypeAdapter
import com.app.saraldairy.ui.adapters.PaymentPeriodSettingsAdapter
import com.app.saraldairy.ui.adapters.RadioRecyclerAdapter
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import com.app.saraldairy.ui.adapters.listeners.RadioListeners
import com.app.saraldairy.ui.libraries.switch_lib.SwitchButton
import com.app.saraldairy.utils.AlertDialogListener
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.PREF_TYPE_SETTING_EVENING_SHIFT
import com.app.saraldairy.utils.AppConstants.Companion.PREF_TYPE_SETTING_MORNING_SHIFT
import com.app.saraldairy.utils.CommonDialogs
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.PrinterNoteListener
import com.app.saraldairy.utils.ToastUtils
import com.google.android.gms.common.internal.service.Common

class InvoiceSettingDetailActivity : BaseActivity() {

    private lateinit var binding : ActivityInvoiceSettingDetailBinding
    private lateinit var type : String
    private var paymentPeriodList = arrayListOf<GetAllDropDownSettingsModel.Data.PaymentMethod>()
    private var printLanguageList = arrayListOf<GetAllDropDownSettingsModel.Data.PrintLanguage>()
    private var selectedPaymentPeriodId = -1
    private var paymentRegisterSetting: GetSettingsModel.Data.PaymentRegisterSetting? = null
    private var printFormat = ""
    private var invoiceItemList = arrayListOf<GetAllDropDownSettingsModel.Data.InvoiceItem>()
    private var invoiceColumnList = arrayListOf<GetAllDropDownSettingsModel.Data.InvoiceColumn>()
    private var printerTypeList = arrayListOf<GetAllDropDownSettingsModel.Data.PrinterType>()
    private var invoiceSettingModel : GetSettingsModel.Data.InvoicePrintSetting? = null
    private lateinit var columnAdapter : InvoiceColumnAdapter
    private var selectedPrinterTypeId = ""
    private var selectedColumnId = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoiceSettingDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){
            type = intent.getStringExtra(AppConstants.PREF_INVOICE_SETTING).toString()
            paymentPeriodList = intent?.getSerializableExtra("paymentPeriodList") as? ArrayList<GetAllDropDownSettingsModel.Data.PaymentMethod> ?: arrayListOf()
            printLanguageList = intent?.getSerializableExtra("printLanguageId") as? ArrayList<GetAllDropDownSettingsModel.Data.PrintLanguage> ?: arrayListOf()
            invoiceItemList = intent?.getSerializableExtra("invoice_item_list") as? ArrayList<GetAllDropDownSettingsModel.Data.InvoiceItem> ?: arrayListOf()
            invoiceColumnList = intent?.getSerializableExtra("invoice_column_list") as? ArrayList<GetAllDropDownSettingsModel.Data.InvoiceColumn> ?: arrayListOf()
            printerTypeList = intent?.getSerializableExtra("printer_type_list") as? ArrayList<GetAllDropDownSettingsModel.Data.PrinterType> ?: arrayListOf()
        }

        initView()
        visibilityLayout()
        setListeners()
        setSpinnerListeners()
        observeUpdatePaymentSettingApi()
        observeUpdateSettings()
        PreferenceUtils.removeKey("invoice_ids")
        observeInvoicePrintSettingApi()

    }


    private fun observeUpdateSettings(){
        settingsViewModel.updateSettingsResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }
            else{
                ToastUtils.errorToast(this@InvoiceSettingDetailActivity,response.message)
            }
        }

    }
    private fun observeUpdatePaymentSettingApi() {

        settingsViewModel.paymentRegisterSettingResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }

    }

    private fun observeInvoicePrintSettingApi() {

        settingsViewModel.invoiceSettingListResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }

    }

    private fun visibilityLayout() {
        if(type == AppConstants.PREF_TYPE_PAYMENT_PERIOD){
            binding.llPaymentPeriod.visibility = View.VISIBLE

            paymentPeriodList.withIndex().forEach { (index, e) ->
                if (e.isSelected) {
                    selectedPaymentPeriodId = e.PaymentMethodId
                }
            }

        }else if(type == AppConstants.PREF_TYPE_PAYMENT_REGISTER_PRINT) {

            paymentRegisterSetting = intent.getParcelableExtra("payment_register_data")!!

            binding.llPaymentRegisterPrint.visibility = View.VISIBLE
            switchListener(binding.switchSignatureColumn,binding.tvSignatureColumnSwitchLbl)
            switchListener(binding.switchZeroAmt,binding.tvZeroAmtSwitchLbl)

            if(paymentRegisterSetting != null){
                if(paymentRegisterSetting!!.AllowSingleColumn){
                    binding.tvSignatureColumnSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.on))
                    binding.switchSignatureColumn.isChecked = true
                }else{
                    binding.tvSignatureColumnSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.off))
                    binding.switchSignatureColumn.isChecked = false
                }

                if(paymentRegisterSetting!!.ZeroAmountColumn){
                    binding.tvZeroAmtSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.on))
                    binding.switchZeroAmt.isChecked = true
                }else{
                    binding.tvZeroAmtSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.off))
                    binding.switchZeroAmt.isChecked = false
                }

                if(paymentRegisterSetting!!.PrintFormat == getString(R.string.format_1)){
                    binding.rbFormat1.isChecked = true
                    printFormat = getString(R.string.format_1)
                }
                if(paymentRegisterSetting!!.PrintFormat == getString(R.string.format_2)){
                    binding.rbFormat2.isChecked = true
                    printFormat = getString(R.string.format_2)
                }
            }
        }else if(type == AppConstants.PREF_TYPE_INVOICE_PRINT) {
            binding.nestedInvoicePrint.visibility = View.VISIBLE
            invoiceSettingModel = intent.getParcelableExtra("invoice_setting_data")

            switchListener(binding.switchFeedDetails,binding.tvFeedDetailSwitchLbl)
            switchListener(binding.switchAverageInvoice,binding.tvAverageInvoiceSwitchLbl)
            switchListener(binding.switchSeparateCowInvoice,binding.tvSeparateCowSwitchLbl)
            switchListener(binding.switchNumberLanguage,binding.tvNumberLanguageSwitchLbl)
            switchListener(binding.switchRateColumn,binding.tvRateColumnSwitchLbl)

            if(invoiceSettingModel != null){

                binding.tvAddExtraPayment.text = invoiceSettingModel!!.Notes
                binding.tvAddPrinter.text = invoiceSettingModel!!.InvoicePrinterName
                selectedPrinterTypeId = invoiceSettingModel!!.InvoicePrinter.toString()
                selectedColumnId = invoiceSettingModel!!.InvoiceAutomatic.toString()
                binding.tvColumns.text = invoiceSettingModel!!.InvoiceAutomaticName.trimStart(',')

                val invoiceItem = invoiceItemList.find { it.InvoiceItemId == invoiceSettingModel!!.InvoiceItem}

                if(invoiceItem != null){

                    val selectedIndex = invoiceItemList.indexOfFirst { it.InvoiceItem == invoiceItem.InvoiceItem }
                    binding.spinnerInvoiceItem.searchableSpinner.setSelection(selectedIndex)
                }

                if(invoiceSettingModel!!.AllowFeedDetails){
                    binding.tvFeedDetailSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.on))
                    binding.switchFeedDetails.isChecked = true
                }else{
                    binding.tvFeedDetailSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.off))
                    binding.switchFeedDetails.isChecked = false
                }

                if(invoiceSettingModel!!.AllowAverageInvoice){
                    binding.tvAverageInvoiceSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.on))
                    binding.switchAverageInvoice.isChecked = true
                }else{
                    binding.tvAverageInvoiceSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.off))
                    binding.switchAverageInvoice.isChecked = false
                }

                if(invoiceSettingModel!!.AllowCowBuffaloSeprate){
                    binding.tvSeparateCowSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.on))
                    binding.switchSeparateCowInvoice.isChecked = true
                }else{
                    binding.tvSeparateCowSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.off))
                    binding.switchSeparateCowInvoice.isChecked = false
                }

                if(invoiceSettingModel!!.AllowNumberOfLanguage){
                    binding.tvNumberLanguageSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.on))
                    binding.switchNumberLanguage.isChecked = true
                }else{
                    binding.tvNumberLanguageSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.off))
                    binding.switchNumberLanguage.isChecked = false
                }

                if(invoiceSettingModel!!.AllowRateColumn){
                    binding.tvRateColumnSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.on))
                    binding.switchRateColumn.isChecked = true
                }else{
                    binding.tvRateColumnSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.off))
                    binding.switchRateColumn.isChecked = false
                }

                if(invoiceSettingModel!!.InvoiceFormat == getString(R.string.format_1)){
                    binding.rbInvoiceFormat1.isChecked = true
                    printFormat = getString(R.string.format_1)
                }
                if(invoiceSettingModel!!.InvoiceFormat == getString(R.string.format_2)){
                    binding.rbInvoiceFormat2.isChecked = true
                    printFormat = getString(R.string.format_2)
                }
                if(invoiceSettingModel!!.InvoiceFormat == getString(R.string.format_3)){
                    binding.rbInvoiceFormat3.isChecked = true
                    printFormat = getString(R.string.format_3)
                }

            }

        }
        else{
            binding.llPaymentPeriod.visibility = View.GONE
            binding.llPaymentRegisterPrint.visibility = View.GONE
            binding.nestedInvoicePrint.visibility = View.GONE
        }
    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.invoice_settings)

        binding.rvPaymentPeriod.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)

        binding.rvPaymentPeriod.adapter = PaymentPeriodSettingsAdapter(this,paymentPeriodList,object : RadioListeners{
            override fun onRadioSelect(position: Int) {
                selectedPaymentPeriodId = paymentPeriodList[position].PaymentMethodId
            }
        })

        binding.spinnerPrintLanguage.searchableSpinner.setTitle(getString(R.string.select_language))

        val languageList = printLanguageList.map { it -> SearchableSpinnerModel(it.PrintLanguage) }
        binding.spinnerPrintLanguage.searchableSpinner.adapter = SpinnerAdapter(this, languageList)


        val invoiceItem = invoiceItemList.map { it -> SearchableSpinnerModel(it.InvoiceItem) }
        binding.spinnerInvoiceItem.searchableSpinner.adapter = SpinnerAdapter(this, invoiceItem)


    }

    private fun setSpinnerListeners(){

        binding.spinnerPrintLanguage.searchableSpinner.onItemSelectedListener = object :AdapterView.OnItemSelectedListener{
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                Log.d("TAG", "language selected id : ${printLanguageList[position].PrintLanguageId} -- name ${printLanguageList[position].PrintLanguage}")
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }
        }

        binding.spinnerInvoiceItem.searchableSpinner.onItemSelectedListener = object :AdapterView.OnItemSelectedListener{
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                Log.d("TAG", "language selected id : ${invoiceItemList[position].InvoiceItem}")
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }
        }
    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
        binding.tvColumns.setOnClickListener {
            showColumnDialog()
        }
        binding.tvAddPrinter.setOnClickListener {
            showPrinterTypeDialog()
        }

        binding.rgPrintFormat.setOnCheckedChangeListener { group, checkedId ->
            val selectedValue = when (checkedId) {
                R.id.rbFormat1 -> getString(R.string.format_1)
                R.id.rbFormat2 -> getString(R.string.format_2)
                else -> ""
            }

            // Log or use the selected value
            printFormat = selectedValue
            println("Selected value: $selectedValue")
        }

        binding.rgInvoicePrintFormat.setOnCheckedChangeListener { group, checkedId ->
            val selectedValue = when (checkedId) {
                R.id.rbInvoiceFormat1 -> getString(R.string.format_1)
                R.id.rbInvoiceFormat2 -> getString(R.string.format_2)
                R.id.rbInvoiceFormat3 -> getString(R.string.format_3)
                else -> ""
            }

            // Log or use the selected value
            printFormat = selectedValue
            println("Selected value: $selectedValue")
        }

        binding.tvAddExtraPayment.setOnClickListener {
            CommonDialogs.showReceiptNotesDialog(this@InvoiceSettingDetailActivity,getString(R.string.receipt_notes),
                binding.tvAddExtraPayment.text.toString(),object :
                    PrinterNoteListener {

                    override fun onOk(dialog: Dialog, value: String) {
                        binding.tvAddExtraPayment.text = value
                    }
                })
        }

        binding.btnSave.setOnClickListener {

            if(binding.llPaymentRegisterPrint.isVisible){

                if (CommonUtils.checkInternet(this)){
                    updateSettings()
                }else{
                    ToastUtils.showNoInternetToast(this)
                }
            }
            else if(binding.nestedInvoicePrint.isVisible){

                val map = HashMap<String, String>()
                map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID) ?: ""
                map["Language"] = printLanguageList[binding.spinnerPrintLanguage.searchableSpinner.selectedItemPosition].PrintLanguageId.toString()
                map["InvoiceItem"] = invoiceItemList[binding.spinnerInvoiceItem.searchableSpinner.selectedItemPosition].InvoiceItemId.toString()
                map["InvoiceAutomatic"] = selectedColumnId
                map["AllowFeedDetails"] = if(binding.switchFeedDetails.isChecked)  "true" else "false"
                map["AllowAverageInvoice"] = if(binding.switchAverageInvoice.isChecked)  "true" else "false"
                map["AllowCowBuffaloSeprate"] = if(binding.switchSeparateCowInvoice.isChecked)  "true" else "false"
                map["AllowNumberOfLanguage"] = if(binding.switchNumberLanguage.isChecked)  "true" else "false"
                map["AllowRateColumn"] = if(binding.switchRateColumn.isChecked)  "true" else "false"
                map["InvoicePrinter"] = selectedPrinterTypeId
                map["InvoiceFormat"] = printFormat
                map["InvoicePrintSettingNotes"] = binding.tvAddExtraPayment.text.toString()

                settingsViewModel.invoiceSetting(this,map)
            }
            else{
                settingsApiSet(binding.llPaymentPeriod,selectedPaymentPeriodId,
                    getString(R.string.validation_select_payment_period_time))
            }
        }
    }


    private fun switchListener(switchButton : SwitchButton, textView:TextView){

        switchButton.isChecked = true
        switchButton.setOnCheckedChangeListener(object : SwitchButton.OnCheckedChangeListener{
            override fun onCheckedChanged(view: SwitchButton, isChecked: Boolean) {

                if(isChecked){
                    textView.text = CommonUtils.upperCaseString(getString(R.string.on))
                }else{
                    textView.text = CommonUtils.upperCaseString(getString(R.string.off))

                }

            }
        })
    }


    private fun updateSettings(){

        val map = HashMap<String, String>()
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID) ?: ""
        map["PrintFormat"] = printFormat
        map["AllowSingleColumn"] = if(binding.switchSignatureColumn.isChecked)  "true" else "false"
        map["ZeroAmountColumn"] = if(binding.switchZeroAmt.isChecked)  "true" else "false"


        settingsViewModel.paymentRegisterSetting(this@InvoiceSettingDetailActivity,map)

    }

    private fun settingsApiSet(view: View,selectedId : Int,validationMsg : String){
        val map = HashMap<String, String>()
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID) ?: ""
        if(selectedPaymentPeriodId != -1){
            map["PaymentPeriodId"] = selectedPaymentPeriodId.toString()
        }

        if (view.isVisible){

            if(selectedId == -1){

                ToastUtils.errorToast(this@InvoiceSettingDetailActivity,validationMsg)
                finish()

            }else{

                if(CommonUtils.checkInternet(this)){
                    settingsViewModel.updateSettings(this@InvoiceSettingDetailActivity,map.toMap())
                }else{
                    ToastUtils.showNoInternetToast(this)
                }
            }
        }
    }

    private fun showPrinterTypeDialog(){

        val dialog = Dialog(this,R.style.DialogTheme)
        val dialogView = layoutInflater.inflate(R.layout.dialog_setting_printer_type, null)
        val dialogBinding = DialogSettingPrinterTypeBinding.bind(dialogView)
        dialog.setContentView(dialogView)
        dialog.setCancelable(true)

        dialogBinding.rvMilkSalePrinterType.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)

        val updatedPrinterType = printerTypeList.map { item->
            item.copy(isSelected = (item.PrinterTypeId == invoiceSettingModel!!.InvoicePrinter))
        }

        val printerTypeAdapter = MilkSalePrinterTypeAdapter(this,updatedPrinterType,object : RadioListeners{
            override fun onRadioSelect(position: Int) {
                selectedPrinterTypeId = printerTypeList[position].PrinterTypeId.toString()
                binding.tvAddPrinter.text = printerTypeList[position].PrinterType
                dialog.dismiss()
            }
        })
        dialogBinding.rvMilkSalePrinterType.adapter = printerTypeAdapter

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels - (20 * resources.displayMetrics.density).toInt() * 2),
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        dialogBinding.tvPrinterDialogTitle.text = getString(R.string.select_printer)


        dialogBinding.closeIcon.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()

    }

    private fun showColumnDialog(){

        val dialog = Dialog(this,R.style.DialogTheme)
        val dialogView = layoutInflater.inflate(R.layout.dialog_invoice_column, null)
        val dialogBinding = DialogInvoiceColumnBinding.bind(dialogView)
        dialog.setContentView(dialogView)
        dialog.setCancelable(true)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels - (20 * resources.displayMetrics.density).toInt() * 2),
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        dialogBinding.rvInvoiceColumn.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)

        var selectedInvoiceIds : List<String> = listOf()

        if(PreferenceUtils.getString("invoice_ids") == ""){
            selectedInvoiceIds = invoiceSettingModel!!.InvoiceAutomatic.split(",").map { it.trim() }
        }else{
            Log.d(TAG, "selected invoice ids pref : ${PreferenceUtils.getString("invoice_ids")}")
            selectedInvoiceIds = PreferenceUtils.getString("invoice_ids").split(",")
        }
        columnAdapter = InvoiceColumnAdapter(this,invoiceColumnList,selectedInvoiceIds)
        dialogBinding.rvInvoiceColumn.adapter = columnAdapter

        dialogBinding.tvOk.setOnClickListener {
//            Log.d("TAG", "showColumnDialog message : $message")
            val selectedText = columnAdapter.getSelectedText().joinToString(", ")
            val selectedId = columnAdapter.getSelectedIds()

            // Update the TextView (tvColumns) with the selected text
            binding.tvColumns.text = selectedText
            PreferenceUtils.saveString("invoice_ids",selectedId.replace(", ",","))
            selectedColumnId = selectedId

            dialog.dismiss()
        }

        dialogBinding.tvCancel.setOnClickListener {
            dialog.dismiss()
        }
        dialogBinding.closeIcon.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()

    }

}