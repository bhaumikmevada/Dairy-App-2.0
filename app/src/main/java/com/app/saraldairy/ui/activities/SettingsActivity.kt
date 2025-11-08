package com.app.saraldairy.ui.activities

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.view.View
import android.view.WindowManager
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import com.app.saraldairy.DairyApp
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivitySettingsBinding
import com.app.saraldairy.databinding.DialogSettingPrinterBinding
import com.app.saraldairy.ui.activities.center_info.CollectionCenterListActivity
import com.app.saraldairy.utils.AppConstants.Companion.PREF_FIRST_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_LAST_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_NAME
import com.app.saraldairy.utils.CommonDialogs
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.ConfirmAlertDialogListener
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.PrinterSelectListener


class SettingsActivity : BaseActivity(){

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    @SuppressLint("SetTextI18n")
    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.setting)
        val userName = "${PreferenceUtils.getString(PREF_FIRST_NAME)} ${PreferenceUtils.getString(PREF_LAST_NAME)}"
        binding.tvName.text = userName
        binding.tvMobileNo.text = PreferenceUtils.getString(PREF_USER_NAME)

        try {
            val versionName = packageManager.getPackageInfo(packageName, 0).versionName
            binding.tvVersion.text = "Version: $versionName"
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.llProfile.setOnClickListener {
            startActivity(Intent(this, ProfileUpdateActivity::class.java))
        }
        binding.llChangePwd.setOnClickListener {
            startActivity(Intent(this, ChangePasswordActivity::class.java))
        }

        binding.llCenterInfo.setOnClickListener {
            startActivity(Intent(this,CollectionCenterListActivity::class.java))
        }

        binding.llLanguage.setOnClickListener {
            startActivity(Intent(this, LanguageActivity::class.java))
        }

        binding.llSmsApp.setOnClickListener {
            showSmsDialog()
        }
        binding.llPrinter.setOnClickListener {
            CommonDialogs.showPrinterDialog(this,object : PrinterSelectListener{
                override fun onSelectPrinter(dialog: Dialog, value: String) {
                    Toast.makeText(this@SettingsActivity, value, Toast.LENGTH_SHORT).show()
                }
            })
        }

        binding.llAbout.setOnClickListener {
            startActivity(Intent(this,WebViewActivity::class.java)
                .putExtra("title",getString(R.string.about_us)))
        }

        binding.llPrivacyPolicy.setOnClickListener {
            startActivity(Intent(this,WebViewActivity::class.java)
                .putExtra("title",getString(R.string.privacy_policy)))
        }

        binding.llTermsCondition.setOnClickListener {
            startActivity(Intent(this,WebViewActivity::class.java)
                .putExtra("title",getString(R.string.terms_condition)))
        }

        binding.llRefund.setOnClickListener {
            startActivity(Intent(this,WebViewActivity::class.java)
                .putExtra("title",getString(R.string.refund_policy)))
        }

        binding.llShippingPolicy.setOnClickListener {
            startActivity(Intent(this,WebViewActivity::class.java)
                .putExtra("title",getString(R.string.shipping_policy)))
        }

        binding.llLogout.setOnClickListener {
            CommonUtils.showCustomConfirmDialog(this, title = getString(R.string.logout), getString(R.string.logout_msg),
                cancelText = getString(R.string.yes),
                okText = getString(R.string.no), listener = object : ConfirmAlertDialogListener{
                    override fun onCancel() {
                        PreferenceUtils.clearAllPref()

                        startActivity(Intent(this@SettingsActivity,LoginActivity::class.java))
                        finish()
                        finishAffinity()

                    }

                    override fun onOk() {

                    }
                })
        }

    }

    private fun showSmsDialog(){

        val dialog = Dialog(this,R.style.DialogTheme)
        val dialogView = layoutInflater.inflate(R.layout.dialog_setting_printer, null)
        val dialogBinding = DialogSettingPrinterBinding.bind(dialogView)
        dialog.setContentView(dialogView)
        dialog.setCancelable(true)

        dialogBinding.radioOption3.visibility = View.GONE
        dialogBinding.radioOption1.text = getString(R.string.phone_msg_app)
        dialogBinding.radioOption2.text = getString(R.string.md_sms_app)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels - (20 * resources.displayMetrics.density).toInt() * 2),
            WindowManager.LayoutParams.WRAP_CONTENT
        )


        dialogBinding.tvPrinterDialogTitle.text = getString(R.string.select_sms_app)
        dialogBinding.radioGroup.setOnCheckedChangeListener { radioGroup, it ->

            val selectedRadioButton = dialogView.findViewById<RadioButton>(it)

            selectedRadioButton?.let {

                val selectedText = it.text.toString()

                Toast.makeText(this, "Selected: $selectedText", Toast.LENGTH_SHORT).show()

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




}