package com.app.saraldairy.ui.activities.center_info

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityMilkSaleSettingDetailBinding
import com.app.saraldairy.databinding.DialogSettingPrinterTypeBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.models.GetSettingsModel
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.MilkSalePrinterTypeAdapter
import com.app.saraldairy.ui.adapters.PaymentPeriodSettingsAdapter
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import com.app.saraldairy.ui.adapters.listeners.RadioListeners
import com.app.saraldairy.ui.libraries.switch_lib.SwitchButton
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonDialogs
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.PrinterNoteListener
import com.app.saraldairy.utils.ToastUtils

class MilkSaleSettingDetailActivity : BaseActivity() {

    private lateinit var binding : ActivityMilkSaleSettingDetailBinding
    private lateinit var type : String
    private var paymentPeriodList = arrayListOf<GetAllDropDownSettingsModel.Data.PaymentMethod>()
    private var selectedPaymentPeriod = -1
    private var printLanguageList = arrayListOf<GetAllDropDownSettingsModel.Data.PrintLanguage>()
    private var printerTypeList = arrayListOf<GetAllDropDownSettingsModel.Data.PrinterType>()
    private var selectedPrinterTypeId = ""
    private var printFormat = ""
    private var milkSaleSetting: GetSettingsModel.Data.MilkSaleBillPrintSetting? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMilkSaleSettingDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){
            type = intent.getStringExtra(AppConstants.PREF_MILK_SALE_SETTING).toString()
            paymentPeriodList = intent?.getSerializableExtra("billingPeriodList") as? ArrayList<GetAllDropDownSettingsModel.Data.PaymentMethod> ?: arrayListOf()
            printLanguageList = intent?.getSerializableExtra("print_language_list") as? ArrayList<GetAllDropDownSettingsModel.Data.PrintLanguage> ?: arrayListOf()
            printerTypeList = intent?.getSerializableExtra("printer_type_list") as? ArrayList<GetAllDropDownSettingsModel.Data.PrinterType> ?: arrayListOf()

        }

        initView()
        visibilityLayout()
        setListeners()
        observeUpdateSettingApi()
        observeMilkSalePrintSettingApi()
    }

    private fun visibilityLayout() {
        if(type == AppConstants.PREF_TYPE_MILK_SALE_BILLING_PERIOD){
            binding.llBillingPeriod.visibility = View.VISIBLE
            paymentPeriodList.withIndex().forEach { (index, e) ->
                if (e.isSelected) {
                    selectedPaymentPeriod = e.PaymentMethodId
                }
            }
        }else if(type == AppConstants.PREF_TYPE_MILK_SALE_BILL_PRINT_SETTING) {
            binding.llBillPrintSetting.visibility = View.VISIBLE
            milkSaleSetting = intent.getParcelableExtra("milk_sale_data")

            switchListener(binding.switchNumberLanguage,binding.tvNumberLanguageSwitchLbl)

            if(milkSaleSetting != null){
                binding.tvAddPrinter.text = milkSaleSetting!!.PrinterName
                binding.tvNote.text = milkSaleSetting!!.Notes
                selectedPrinterTypeId = milkSaleSetting!!.Printer.toString()

                if(milkSaleSetting!!.AllowNumberOfLanguage){
                    binding.tvNumberLanguageSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.on))
                    binding.switchNumberLanguage.isChecked = true
                }else{
                    binding.tvNumberLanguageSwitchLbl.text = CommonUtils.upperCaseString(getString(R.string.off))
                    binding.switchNumberLanguage.isChecked = false
                }

                if(milkSaleSetting!!.MilkSaleFormat == "Format-1"){
                    binding.rbInvoiceFormat1.isChecked = true
                    printFormat = "Format-1"
                }
                if(milkSaleSetting!!.MilkSaleFormat == "Format-2"){
                    binding.rbInvoiceFormat2.isChecked = true
                    printFormat = "Format-2"
                }

            }
        }
        else{
            binding.llBillingPeriod.visibility = View.GONE
            binding.llBillPrintSetting.visibility = View.GONE

        }
    }

    private fun switchListener(switchButton : SwitchButton, textView: TextView){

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

    private fun observeUpdateSettingApi() {

        settingsViewModel.updateSettingsResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }

    }

    private fun observeMilkSalePrintSettingApi() {

        settingsViewModel.milkSaleBillPrintSettingResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }

    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.milk_sale_settings)

        val languageList = printLanguageList.map { it -> SearchableSpinnerModel(it.PrintLanguage) }
        binding.spinnerPrintLanguage.searchableSpinner.adapter = SpinnerAdapter(this, languageList)

        binding.rvMilkBillingPeriod.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.rvMilkBillingPeriod.adapter = PaymentPeriodSettingsAdapter(this,paymentPeriodList,object : RadioListeners{
            override fun onRadioSelect(position: Int) {
                selectedPaymentPeriod = paymentPeriodList[position].PaymentMethodId
            }
        })

    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
        binding.tvAddPrinter.setOnClickListener {
            showPrinterTypeDialog()
        }
        binding.tvNote.setOnClickListener {
            CommonDialogs.showReceiptNotesDialog(this@MilkSaleSettingDetailActivity,getString(R.string.receipt_notes),
                binding.tvNote.text.toString(),object :
                PrinterNoteListener {

                override fun onOk(dialog: Dialog, value: String) {
                    binding.tvNote.text = value
                }
            })
        }

        binding.rgInvoicePrintFormat.setOnCheckedChangeListener { group, checkedId ->
            val selectedValue = when (checkedId) {
                R.id.rbInvoiceFormat1 -> "Format-1"
                R.id.rbInvoiceFormat2 -> "Format-2"
                else -> ""
            }

            // Log or use the selected value
            printFormat = selectedValue
            println("Selected value: $selectedValue")
        }

        binding.btnSave.setOnClickListener {
            val map = HashMap<String, String>()
            map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID) ?: ""

            if(binding.llBillingPeriod.isVisible){

                if(selectedPaymentPeriod == -1){

                    ToastUtils.errorToast(this@MilkSaleSettingDetailActivity,
                        getString(R.string.validation_billing_period_milk_sale))

                }else{

                    map["BillingPeriod"] = selectedPaymentPeriod.toString()

                    if(CommonUtils.checkInternet(this)){
                        settingsViewModel.updateSettings(this@MilkSaleSettingDetailActivity,map.toMap())
                    }else{
                        ToastUtils.showNoInternetToast(this)
                    }
                }

            }else if(binding.llBillPrintSetting.isVisible){

                if (CommonUtils.checkInternet(this)){
                    map["Language"] = printLanguageList[binding.spinnerPrintLanguage.searchableSpinner.selectedItemPosition].PrintLanguageId.toString()
                    map["AllowNumberOfLanguage"] = if(binding.switchNumberLanguage.isChecked)  "true" else "false"
                    map["Printer"] = selectedPrinterTypeId
                    map["MilkSaleFormat"] = printFormat
                    map["MilkSaleBillPrintSettingNotes"] = binding.tvNote.text.toString()
                    settingsViewModel.milkSaleBillPrintSetting(this,map)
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
            item.copy(isSelected = (item.PrinterTypeId == milkSaleSetting!!.Printer))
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

}