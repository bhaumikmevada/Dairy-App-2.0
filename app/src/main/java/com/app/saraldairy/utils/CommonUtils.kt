package com.app.saraldairy.utils

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.UnderlineSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatActivity.INPUT_METHOD_SERVICE
import com.app.saraldairy.R
import com.app.saraldairy.databinding.DialogAlertBinding
import com.app.saraldairy.databinding.LayoutLoadingBinding
import com.app.saraldairy.ui.activities.LoginActivity
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

interface tvUnderlineClickableListener{
    fun onClick()
}
interface AlertDialogListener {
    fun onOk()
}
interface ConfirmAlertDialogListener {
    fun onOk()
    fun onCancel()
}

object CommonUtils {

    interface stringSpanListener{
        fun onClick()
    }

    fun upperCaseString(value : String) : String{
        return value.toUpperCase(Locale.ROOT)
    }

    var _loadingDialog : Dialog? = null

    fun showLoadingDialog(context: Context,message: String = ""){
        var msg = message
        if(msg == ""){
            msg = context.getString(R.string.loading)
        }
        _loadingDialog = Dialog(context)
        _loadingDialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
        _loadingDialog!!.setCancelable(true)
        val binding = LayoutLoadingBinding.inflate(LayoutInflater.from(context))
        binding.tvLoadingText.text = msg
        _loadingDialog!!.setContentView(binding.root)
        _loadingDialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        _loadingDialog!!.show()
    }

    fun hideLoadingDialog(){
        if(_loadingDialog != null && _loadingDialog!!.isShowing){
            _loadingDialog!!.dismiss()
        }
    }

    fun checkSubscriptionExpired(activity: AppCompatActivity,){
       val sdf = SimpleDateFormat("yyyy-MM-dd",Locale.getDefault())
       val today = sdf.format(Date())

       if(today == PreferenceUtils.getString(AppConstants.PREF_SUBSCRIPTION_END_DATE)){
           showCustomConfirmDialog(activity, title = activity.getString(R.string.subscription_expired),
               "${activity.getString(R.string.subscription_expired_msg)} ${PreferenceUtils.getString(AppConstants.PREF_SUBSCRIPTION_END_DATE)}",
               cancelText = activity.getString(R.string.cancel),
               okText = activity.getString(R.string.pay_now), listener = object : ConfirmAlertDialogListener{
                   override fun onCancel() {
                       PreferenceUtils.clearAllPref()
                       activity.startActivity(Intent(activity,LoginActivity::class.java))
                       activity.finish()
                       activity.finishAffinity()
                   }

                   override fun onOk() {

                   }
               })
       }
    }

    fun mathRound(value: String) : String{
        return BigDecimal(value).setScale(1, RoundingMode.HALF_UP).toFloat().toString()
    }
    fun shareToWhatsApp(activity: AppCompatActivity,url: String) {
        
    }

    fun getCurrentDateTime(outputFormat : String) : String{

        val dateFormat = SimpleDateFormat(outputFormat, Locale.getDefault())
        val currentDateTime: String = dateFormat.format(Date())

        return currentDateTime
    }

    fun getFormattedDate(inputDate:String,inputFormat:String,outputFormat:String):String{
        return try {

            val inputFormatter = SimpleDateFormat(inputFormat, Locale.getDefault())
            val outputFormat = SimpleDateFormat(outputFormat,Locale.getDefault())
            val date = inputFormatter.parse(inputDate)
            date.let {
                outputFormat.format(it) ?: "Invalid Date"
            }
        }catch (e:Exception){
            Log.d("TAG", "getFormattedDate Ex : ${e.message}")
            "Invalid Formatted Date"
        }
    }

    fun openDialCall(context: Context,phoneNumber : String){
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phoneNumber")
        }
        context.startActivity(intent)
    }
    fun hideKeyboard(context:Context,view: View) {
        val imm = context.getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    fun removeLeadingZeros(value: String): String {
        return value.replaceFirst("^0+(\\d)".toRegex(), "$1") // Removes leading zero from "01.20" → "1.20"
    }
    fun bcdToDecimal(bcdData: ByteArray): String {
        return buildString {
            bcdData.forEach { byte ->
                val highNibble = (byte.toInt() shr 4) and 0x0F
                val lowNibble = byte.toInt() and 0x0F
                if (highNibble <= 9 && lowNibble <= 9) {
                    append(highNibble)
                    append(lowNibble)
                }
            }
        }
    }
    fun bcdToDecimal1(bcdData: ByteArray): String {
        // Try interpreting as ASCII first
        val asciiString = String(bcdData).filter { it.isDigit() }
        return if (asciiString.isNotEmpty() && bcdData.size > 12) { // Likely ASCII string
            Log.d("CommonUtils", "Interpreted as ASCII: $asciiString")
            asciiString
        } else { // Assume Packed BCD
            buildString {
                bcdData.forEach { byte ->
                    val highNibble = (byte.toInt() shr 4) and 0x0F
                    val lowNibble = byte.toInt() and 0x0F
                    if (highNibble <= 9 && lowNibble <= 9) {
                        append(highNibble)
                        append(lowNibble)
                    } else {
                        Log.w("CommonUtils", "Invalid BCD byte: $byte")
                    }
                }
            }.also { Log.d("CommonUtils", "Interpreted as BCD: $it") }
        }
    }

    fun processBCDData(bcdString: String): List<String> {
        val processedValues = mutableListOf<String>()
        val chunks = bcdString.chunked(4)

        for (chunk in chunks) {
            if (chunk == "0000") continue // Skip "0000" values

            // Pad chunk to at least 4 digits if shorter
            val paddedChunk = chunk.padEnd(4, '0')
            try {
                val formattedValue = "${paddedChunk.substring(0, 2)}.${paddedChunk.substring(2, 4)}"
                processedValues.add(formattedValue)
            } catch (e: StringIndexOutOfBoundsException) {
                Log.w("YourActivity", "Invalid chunk length: $chunk, skipping")
                processedValues.add("0.00") // Fallback value
            }
        }

        // Ensure at least 2 values (fat and SNF), pad with "0.00" if needed
        while (processedValues.size < 2) {
            processedValues.add("0.00")
        }
        return processedValues.take(2) // Return only fat and SNF
    }


    fun showApiAlertDialog(activity:AppCompatActivity,message: String,
                           isCloseIconVisible : Boolean = true,
                           isCancelable : Boolean,listener: AlertDialogListener){

        val dialog = Dialog(activity, R.style.DialogTheme)
        val dialogView = activity.layoutInflater.inflate(R.layout.dialog_alert, null)
        val dialogBinding = DialogAlertBinding.bind(dialogView)
        dialog.setContentView(dialogView)
        dialog.setCancelable(isCancelable)

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (activity.resources.displayMetrics.widthPixels - (20 * activity.resources.displayMetrics.density).toInt() * 2),
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        dialogBinding.tvMessage.text = message
        dialogBinding.tvCancel.visibility = View.GONE

        if(isCloseIconVisible){
            dialogBinding.closeIcon.visibility = View.VISIBLE
        }else{
            dialogBinding.closeIcon.visibility = View.GONE
        }
        dialogBinding.tvOk.setOnClickListener {
            listener.onOk()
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

    fun showCustomConfirmDialog(activity:AppCompatActivity,title: String = activity.getString(R.string.app_name),message: String,
                           listener: ConfirmAlertDialogListener,okText: String = activity.getString(R.string.ok),
                                cancelText: String = activity.getString(R.string.cancel)){

        val dialog = Dialog(activity, R.style.DialogTheme)
        val dialogView = activity.layoutInflater.inflate(R.layout.dialog_alert, null)
        val dialogBinding = DialogAlertBinding.bind(dialogView)
        dialog.setContentView(dialogView)
        dialog.setCancelable(true)

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (activity.resources.displayMetrics.widthPixels - (20 * activity.resources.displayMetrics.density).toInt() * 2),
            WindowManager.LayoutParams.WRAP_CONTENT
        )


        dialogBinding.tvTitle.text = title
        dialogBinding.tvMessage.text = message
        dialogBinding.tvOk.text = okText
        dialogBinding.tvCancel.text = cancelText

        dialogBinding.tvOk.setOnClickListener {
            listener.onOk()
            dialog.dismiss()
        }

        dialogBinding.tvCancel.setOnClickListener {
            listener.onCancel()
            dialog.dismiss()
        }
        dialogBinding.closeIcon.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }



    fun textViewUnderlineClickable(activity: AppCompatActivity,text : String,textView: TextView,listener: tvUnderlineClickableListener){
        val spannableString = SpannableString(text)
        val clickableSpan = object : ClickableSpan(){
            override fun onClick(widget: View) {
                listener.onClick()
            }
        }
        spannableString.setSpan(clickableSpan,0,spannableString.length,0)
        val colorSpan = ForegroundColorSpan(activity.getColor(R.color.textColor)) // Replace `R.color.your_color` with your desired color resource
        spannableString.setSpan(colorSpan, 0, spannableString.length, 0)

        textView.text = spannableString
        textView.movementMethod = LinkMovementMethod.getInstance()
        textView.highlightColor = Color.TRANSPARENT

    }

    fun showEditTextHint(editText: EditText, hint: String) {

        editText.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && editText.text.toString() == hint) {
                editText.setText("") // Clear placeholder
            } else if (!hasFocus && editText.text.toString().isEmpty()) {
                editText.setText(hint) // Reset placeholder
            }
        }

    }
    fun changeStatusBarColor(activity: AppCompatActivity,color:Int){
        val window = activity.window
        window.statusBarColor = activity.resources.getColor(color)
    }

    fun spannableString(text: SpannableStringBuilder,startIndex:Int,endIndex:Int,color:Int,stringSpanListener: stringSpanListener){

        text.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                stringSpanListener.onClick()
            }
        },
            startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        text.setSpan(UnderlineSpan(), startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        text.setSpan(ForegroundColorSpan(color), startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }

    fun hideStatusBar(activity: AppCompatActivity){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.window.setDecorFitsSystemWindows(false)
            val controller = activity.window.insetsController
            if(controller != null){
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }else{
            @Suppress("DEPRECATION")
            activity.window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    )
        }
    }

    fun checkInternet(context:Context) : Boolean{

        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        return connectivityManager.activeNetworkInfo != null && connectivityManager.activeNetworkInfo!!.isConnected
    }
}