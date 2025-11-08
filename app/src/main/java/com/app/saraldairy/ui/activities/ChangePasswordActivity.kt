package com.app.saraldairy.ui.activities

import android.content.Intent
import android.os.Bundle
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityChangePasswordBinding
import com.app.saraldairy.utils.AlertDialogListener
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_NAME
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations

class ChangePasswordActivity : BaseActivity() {

    private lateinit var binding: ActivityChangePasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        observeResetPasswordApi()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.change_password)
    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
           finish()
        }

        binding.btnSubmit.setOnClickListener {

            if (Validations.validateNewPassword(
                    this,
                    binding.etOldPassword,
                    binding.tlOldPassword
                ) &&
                Validations.validateNewPassword(
                    this,
                    binding.etNewPassword,
                    binding.tlNewPassword
                )
                &&
                Validations.validateConfirmPassword(
                    this,
                    binding.etConfirmNewPwd,
                    binding.etNewPassword.text.toString(),
                    binding.tlConfirmNewPwd
                )
            ) {

                if(CommonUtils.checkInternet(this)){
                    resetPasswordApi()
                }else{
                    ToastUtils.showNoInternetToast(this)
                }

            }

        }

    }

    private fun observeResetPasswordApi() {
        authViewModel.resetPasswordResult.observe(this) { response ->

            response.let {
                if (it.issuccessful) {
                    ToastUtils.successToast(this@ChangePasswordActivity,it.message)
                    finish()
                } else {
                    ToastUtils.errorToast(this@ChangePasswordActivity,it.message)
                }
            }
        }
    }

    private fun resetPasswordApi() {
        val map = HashMap<String, String>()
        map["UserName"] = PreferenceUtils.getString(PREF_USER_NAME)
        map["password"] = binding.etNewPassword.text.toString()
        authViewModel.resetPassword(this,map)
    }

}