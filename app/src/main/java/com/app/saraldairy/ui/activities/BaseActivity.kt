package com.app.saraldairy.ui.activities

import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.app.saraldairy.R
import com.app.saraldairy.ui.libraries.searchableSpinner.SearchableSpinner
import com.app.saraldairy.utils.AppConstants.Companion.PREF_CATEL_TYPE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SHIFT_TYPE
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.viewModel.AuthViewModel
import com.app.saraldairy.viewModel.CollectionViewModel
import com.app.saraldairy.viewModel.FarmerViewModel
import com.app.saraldairy.viewModel.RateChartViewModel
import com.app.saraldairy.viewModel.ReportViewModel
import com.app.saraldairy.viewModel.RolesViewModel
import com.app.saraldairy.viewModel.SettingsViewModel
import com.app.saraldairy.viewModel.UserViewModel
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint
import java.util.Calendar

@AndroidEntryPoint
open class BaseActivity : AppCompatActivity(){

    lateinit var authViewModel: AuthViewModel
    lateinit var settingsViewModel: SettingsViewModel
    lateinit var farmerViewModel : FarmerViewModel
    lateinit var rateChartViewModel: RateChartViewModel
    lateinit var collectionViewModel: CollectionViewModel
    lateinit var reportViewModel: ReportViewModel
    lateinit var rolesViewModel: RolesViewModel
    lateinit var userViewModel: UserViewModel

    val calendar = Calendar.getInstance()
    var currentDate = "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH) + 1}-${calendar.get(
        Calendar.DAY_OF_MONTH)}"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        settingsViewModel = ViewModelProvider(this)[SettingsViewModel::class.java]
        farmerViewModel = ViewModelProvider(this)[FarmerViewModel::class.java]
        rateChartViewModel = ViewModelProvider(this)[RateChartViewModel::class.java]
        collectionViewModel = ViewModelProvider(this)[CollectionViewModel::class.java]
        reportViewModel = ViewModelProvider(this)[ReportViewModel::class.java]
        rolesViewModel = ViewModelProvider(this)[RolesViewModel::class.java]
        userViewModel = ViewModelProvider(this)[UserViewModel::class.java]

    }

    fun inputTextChangeValidation(editText: EditText,textInputLayout: TextInputLayout, errorMessage: String){
        editText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if(!s.isNullOrEmpty()){
                    textInputLayout.error = null
                }else{
                    textInputLayout.error = errorMessage
                }
            }
        })
    }



    fun inputFilterEditText(editText: EditText){

        val filter = InputFilter{source, start, end, dest, dstart, dend ->

            val input = (dest.subSequence(0, dstart).toString() + source.subSequence(start, end).toString())
            val regex = Regex("^\\d{0,2}(\\.\\d{0,1})?$")
            if(input.isEmpty() || regex.matches(input)){
                null
            }else{
                ""
            }
        }
        editText.filters = arrayOf(filter)
    }

    fun formatToTwoOneDigit(value:String) : String{
        if(value.isEmpty()) return ""

        var parts = value.split(".")
        val integerPart = parts[0]
        val decimalPart = if(parts.size > 1) parts[1] else ""

        val formattedIntegrer = if(integerPart.length > 2){
            integerPart.substring(0,2)
        }else{
            integerPart
        }
        val formattedDecimal = if(decimalPart.length > 1){
            decimalPart.substring(0,1)
        }else{
            decimalPart
        }
        return if(formattedDecimal.isNotEmpty()){
            "$formattedIntegrer.$formattedDecimal"
        }else{
            formattedIntegrer
        }
    }

    fun setMilkTypeSelected(view : View, textView: TextView, isSelected : Boolean){
        if(isSelected){
            view.setBackgroundResource(R.drawable.border_filled)
            textView.setTextColor(getColor(R.color.white))

            if(textView.text.toString() == getString(R.string.cow)){
                PreferenceUtils.saveString(PREF_CATEL_TYPE,"C")
            }else if(textView.text.toString() == getString(R.string.buffalo)){
                PreferenceUtils.saveString(PREF_CATEL_TYPE,"B")
            }

        }else{
           // PreferenceUtils.removeKey(PREF_CATEL_TYPE)
            view.setBackgroundResource(R.drawable.border_filter_unselect)
            textView.setTextColor(getColor(R.color.textColor))
        }
    }

    fun setEnableDisable(editText: EditText,isEditable: Boolean){
        editText.isFocusable = isEditable
        editText.isFocusableInTouchMode = isEditable
        editText.isEnabled = isEditable
    }

    fun setEditTextColor(editText: EditText,color : Int){
        editText.setHintTextColor(ContextCompat.getColor(this, color))
        editText.setTextColor(ContextCompat.getColor(this, color))
    }

    fun setEffectiveShiftSelected(view : View, textView: TextView, isSelected : Boolean){
        if(isSelected){
            view.setBackgroundResource(R.drawable.border_filled)
            textView.setTextColor(getColor(R.color.white))

            if(textView.text.toString() == getString(R.string.morning)){
                PreferenceUtils.saveString(PREF_SHIFT_TYPE,"M")
            }else if(textView.text.toString() == getString(R.string.evening)){
                PreferenceUtils.saveString(PREF_SHIFT_TYPE,"E")
            }

        }else{
          //  PreferenceUtils.removeKey(PREF_SHIFT_TYPE)
            view.setBackgroundResource(R.drawable.border_filter_unselect)
            textView.setTextColor(getColor(R.color.textColor))
        }
    }

    fun clearFocusSpinner(spinner: SearchableSpinner, editText: EditText){
//        spinner.setOnTouchListener { v, hasFocus ->
//            editText.clearFocus()
//            false
//        }

        spinner.setOnFocusChangeListener { view, b ->
            if (b) {
                spinner.performClick()
            }
        }
    }

}