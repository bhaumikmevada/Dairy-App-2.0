package com.app.saraldairy.utils

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.RadioButton
import androidx.appcompat.app.AppCompatActivity
import com.app.saraldairy.R
import com.app.saraldairy.databinding.DialogExtraFilterCollectionDateReportBinding
import com.app.saraldairy.databinding.DialogFilterCollectionDateReportBinding
import com.app.saraldairy.databinding.DialogInputNotesBinding
import com.app.saraldairy.databinding.DialogSettingPrinterBinding
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import java.util.Calendar


interface PrinterNoteListener{
    fun onOk(dialog: Dialog, value: String)
}

interface PrinterSelectListener{
    fun onSelectPrinter(dialog: Dialog, value: String)
}
class CommonDialogs {

    companion object{

        fun showDatePickerDialog(
            context: Context,
            selectedDate: String? = null,  // Optional preselected date
            minDate: Long? = null,         // Optional minimum date
            maxDate: Long? = null,         // Optional maximum date
            inputFormat : String = "yyyy-MM-dd",
            outputFormat : String = "dd-MM-yyyy",
            isHideFeatureDate : Boolean = true,
            onDateSelected: (String) -> Unit,
        ) {
            val calendar = Calendar.getInstance()

            // If a selected date is provided, set it as default

            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                context,
                R.style.DatePickerTheme,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val formattedDate = "$selectedYear-${selectedMonth + 1}-$selectedDay"
                    val outputDate = CommonUtils.getFormattedDate(formattedDate, "yyyy-MM-dd", "dd-MM-yyyy")
                    onDateSelected(outputDate) // Pass selected date to callback
                },
                year, month, day
            )

            // Set min/max date if provided
            minDate?.let { datePickerDialog.datePicker.minDate = it }
            maxDate?.let { datePickerDialog.datePicker.maxDate = it }

            if(isHideFeatureDate){
                datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
            }

            datePickerDialog.show()
        }

        fun showReceiptNotesDialog(activity: AppCompatActivity,title : String,value:String,listener: PrinterNoteListener){

            val dialog = Dialog(activity, R.style.DialogTheme)
            val dialogView = activity.layoutInflater.inflate(R.layout.dialog_input_notes, null)
            val dialogBinding = DialogInputNotesBinding.bind(dialogView)
            dialog.setContentView(dialogView)
            dialog.setCancelable(true)

            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog.window?.setLayout(
                (activity.resources.displayMetrics.widthPixels - (20 * activity.resources.displayMetrics.density).toInt() * 2),
                WindowManager.LayoutParams.WRAP_CONTENT
            )

            dialogBinding.tvDialogTitle.text = title

            if(value.isNotEmpty()){
                dialogBinding.etNotes.setText(value)
            }
            dialogBinding.tvOk.setOnClickListener {
                listener.onOk(dialog,dialogBinding.etNotes.text.toString())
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


        fun showPrinterDialog(activity: AppCompatActivity,listener: PrinterSelectListener){

            val dialog = Dialog(activity,R.style.DialogTheme)
            val dialogView = activity.layoutInflater.inflate(R.layout.dialog_setting_printer, null)
            val dialogBinding = DialogSettingPrinterBinding.bind(dialogView)
            dialog.setContentView(dialogView)
            dialog.setCancelable(true)


            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog.window?.setLayout(
                (activity.resources.displayMetrics.widthPixels - (20 * activity.resources.displayMetrics.density).toInt() * 2),
                WindowManager.LayoutParams.WRAP_CONTENT
            )

            dialogBinding.tvPrinterDialogTitle.text = activity.getString(R.string.select_printer)
            dialogBinding.radioGroup.setOnCheckedChangeListener { radioGroup, it ->

                val selectedRadioButton = dialogView.findViewById<RadioButton>(it)

                selectedRadioButton?.let {

                    val selectedText = it.text.toString()
                    listener.onSelectPrinter(dialog,selectedText)

                    Handler().postDelayed({
                        dialog.dismiss()
                    },500)
                }
            }

            dialogBinding.closeIcon.setOnClickListener {
                dialog.dismiss()
            }

            dialog.show()

        }

        fun showPrintFormatDialog(activity: AppCompatActivity,listener: PrinterSelectListener){

            val dialog = Dialog(activity,R.style.DialogTheme)
            val dialogView = activity.layoutInflater.inflate(R.layout.dialog_setting_printer, null)
            val dialogBinding = DialogSettingPrinterBinding.bind(dialogView)
            dialog.setContentView(dialogView)
            dialog.setCancelable(true)


            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog.window?.setLayout(
                (activity.resources.displayMetrics.widthPixels - (20 * activity.resources.displayMetrics.density).toInt() * 2),
                WindowManager.LayoutParams.WRAP_CONTENT
            )

            dialogBinding.tvPrinterDialogTitle.text = activity.getString(R.string.print_format)
            dialogBinding.radioOption1.text = "Image"
            dialogBinding.radioOption2.text = "Text"
            dialogBinding.radioOption3.visibility = View.GONE

            dialogBinding.radioGroup.setOnCheckedChangeListener { radioGroup, it ->

                val selectedRadioButton = dialogView.findViewById<RadioButton>(it)

                selectedRadioButton?.let {

                    val selectedText = it.text.toString()
                    listener.onSelectPrinter(dialog,selectedText)

                    Handler().postDelayed({
                        dialog.dismiss()
                    },500)
                }
            }

            dialogBinding.closeIcon.setOnClickListener {
                dialog.dismiss()
            }

            dialog.show()

        }

        fun showExtraFilterDialog(activity:AppCompatActivity,
                                  previousSelectedStatus : String,
                                  previousSelectedZeroType : String,
                                  onOk : (selectedStatus : String,selectedZeroType : String) -> Unit,
                                  onCancel : () -> Unit){

            val dialog = Dialog(activity, R.style.DialogTheme)
            val dialogView = activity.layoutInflater.inflate(R.layout.dialog_extra_filter_collection_date_report, null)
            val dialogBinding = DialogExtraFilterCollectionDateReportBinding.bind(dialogView)
            dialog.setContentView(dialogView)
            dialog.setCancelable(true)

            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog.window?.setLayout(
                (activity.resources.displayMetrics.widthPixels - (20 * activity.resources.displayMetrics.density).toInt() * 2),
                WindowManager.LayoutParams.WRAP_CONTENT
            )

            val extraStatus = activity.resources.getStringArray(R.array.extra_filter_status)
            val adapterStatus: ArrayAdapter<String> =
                ArrayAdapter(activity, R.layout.custom_simple_spinner_item, extraStatus)
            dialogBinding.spinnerStatus.adapter = adapterStatus

            val extraZeroType = activity.resources.getStringArray(R.array.extra_filter_zero_types)
            val adapterZeroType: ArrayAdapter<String> =
                ArrayAdapter(activity, R.layout.custom_simple_spinner_item, extraZeroType)
            dialogBinding.spinnerZeroType.adapter = adapterZeroType

            Log.d("TAG", "Previous Selected Status Dialog : $previousSelectedStatus")
            Log.d("TAG", "Previous Selected ZeroType Dialog : $previousSelectedZeroType")

            previousSelectedStatus.let {
                val positionStatus = adapterStatus.getPosition(it)
                dialogBinding.spinnerStatus.setSelection(positionStatus)
            }

            previousSelectedZeroType.let {
                val positionZeroType = adapterZeroType.getPosition(it)
                dialogBinding.spinnerZeroType.setSelection(positionZeroType)
            }

            dialogBinding.tvOk.setOnClickListener {
                onOk(dialogBinding.spinnerStatus.selectedItem.toString(),dialogBinding.spinnerZeroType.selectedItem.toString())
                dialog.dismiss()
            }

            dialogBinding.tvCancel.setOnClickListener {
                onCancel()
                dialog.dismiss()
            }
            dialogBinding.closeIcon.setOnClickListener {
                dialog.dismiss()
            }

            dialog.show()
        }

        fun showFilterReportDialog(activity:AppCompatActivity,
                                  previousSelectedOrganisation : String,
                                  previousSelectedStatus : String,
                                  previousSelectedSortBy : String,
                                  onOk : (selectedOrg : String,selectedStatus : String,selectedSortBy : String) -> Unit,
                                  onCancel : () -> Unit){

            val dialog = Dialog(activity, R.style.DialogTheme)
            val dialogView = activity.layoutInflater.inflate(R.layout.dialog_filter_collection_date_report, null)
            val dialogBinding = DialogFilterCollectionDateReportBinding.bind(dialogView)
            dialog.setContentView(dialogView)
            dialog.setCancelable(true)

            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog.window?.setLayout(
                (activity.resources.displayMetrics.widthPixels - (20 * activity.resources.displayMetrics.density).toInt() * 2),
                WindowManager.LayoutParams.WRAP_CONTENT
            )

//            val extraStatus = activity.resources.getStringArray(R.array.status_filter)
//            val adapterStatus: ArrayAdapter<String> =
//                ArrayAdapter(activity, R.layout.custom_simple_spinner_item, extraStatus)
//            dialogBinding.spinnerStatus.adapter = adapterStatus
//
//            val sortBy = activity.resources.getStringArray(R.array.collection_report_filter_order_by)
//            val adapterSortBy: ArrayAdapter<String> =
//                ArrayAdapter(activity, R.layout.custom_simple_spinner_item, sortBy)
//            dialogBinding.spinnerSortBy.adapter = adapterSortBy

            Log.d("TAG", "Previous Selected Status Dialog : $previousSelectedStatus")
            Log.d("TAG", "Previous Selected ZeroType Dialog : $previousSelectedSortBy")

//            previousSelectedOrganisation.let {
//                val positionStatus = adapterStatus.getPosition(it)
//                dialogBinding.spinnerOrganisation.setSelection(positionStatus)
//            }


            val statusFilter = activity.resources.getStringArray(R.array.status_filter)
            val statusList = statusFilter.map { it -> SearchableSpinnerModel(it) }
            val statusAdapter = SpinnerAdapter(activity, statusList)
            dialogBinding.spinnerStatus.adapter = statusAdapter

            val sortBy = activity.resources.getStringArray(R.array.collection_report_filter_order_by)
            val sortByList = sortBy.map { it -> SearchableSpinnerModel(it) }
            val sortByAdapter = SpinnerAdapter(activity, sortByList)
            dialogBinding.spinnerSortBy.adapter = sortByAdapter

//            previousSelectedStatus.let {
//                val positionStatus = adapterStatus.getPosition(it)
//                dialogBinding.spinnerStatus.setSelection(positionStatus)
//            }
//
//            previousSelectedSortBy.let {
//                val positionSortBy = adapterSortBy.getPosition(it)
//                dialogBinding.spinnerSortBy.setSelection(positionSortBy)
//            }
//
//            val positionStatus = adapterStatus.getPosition(previousSelectedStatus)
//            dialogBinding.spinnerStatus.setSelection(positionStatus)
//
//            val positionSortBy = adapterSortBy.getPosition(previousSelectedSortBy)
//            dialogBinding.spinnerSortBy.setSelection(positionSortBy)

            dialogBinding.tvOk.setOnClickListener {
                onOk(dialogBinding.spinnerOrganisation.selectedItem.toString(),dialogBinding.spinnerStatus.selectedItem.toString(),
                    dialogBinding.spinnerSortBy.selectedItem.toString())
                dialog.dismiss()
            }

            dialogBinding.tvCancel.setOnClickListener {
                onCancel()
                dialog.dismiss()
            }
            dialogBinding.closeIcon.setOnClickListener {
                dialog.dismiss()
            }

            dialog.show()
        }

    }



}