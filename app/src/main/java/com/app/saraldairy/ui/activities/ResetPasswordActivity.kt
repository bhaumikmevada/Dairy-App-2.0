package com.app.saraldairy.ui.activities

import android.content.Intent
import android.os.Bundle
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityResetPasswordBinding
import com.app.saraldairy.utils.AlertDialogListener
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations

class ResetPasswordActivity : BaseActivity() {

    private lateinit var binding: ActivityResetPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        observeResetPasswordApi()

    }

    private fun initView() {

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.reset_password)

    }

    private fun setListeners() {

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
        binding.btnSubmit.setOnClickListener {

            if (Validations.validateNewPassword(
                    this,
                    binding.etNewPassword,
                    binding.tlNewPassword
                ) &&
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

    private fun resetPasswordApi() {
        val map = HashMap<String, String>()
        map["UserName"] = intent.getStringExtra("mobile").toString()
        map["password"] = binding.etNewPassword.text.toString()
        authViewModel.resetPassword(this,map)
    }

    private fun observeResetPasswordApi() {

        authViewModel.resetPasswordResult.observe(this) { response ->

            response.let {
                if (it.issuccessful) {
                    ToastUtils.successToast(this, it.message)
                    startActivity(Intent(this@ResetPasswordActivity, LoginActivity::class.java))
                    finish()
                    finishAffinity()
                } else {
                    ToastUtils.successToast(this,it.message)
                }
            }

        }
    }
}