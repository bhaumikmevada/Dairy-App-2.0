package com.app.saraldairy.ui.activities

import android.content.Intent
import android.os.Bundle
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityForgotPasswordBinding
import com.app.saraldairy.utils.AlertDialogListener
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations
import es.dmoral.toasty.Toasty

class ForgotPasswordActivity : BaseActivity() {

    private lateinit var binding : ActivityForgotPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        observerForgotPassword()

    }
    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.forgot_password_title)

    }
    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.btnNext.setOnClickListener {

            if(Validations.validateMobileNumber(this,binding.etMobileNo,binding.tlMobileNo)){
//                startActivity(Intent(this, OTPActivity::class.java))

                if (CommonUtils.checkInternet(this)){
                    forgotPassword()
                }else{
                    ToastUtils.showNoInternetToast(this)
                }
            }

        }
    }

    private fun forgotPassword(){

        val map = HashMap<String,String>()
        map["UserName"] = binding.etMobileNo.text.toString()
        map["DeviceToken"] = PreferenceUtils.getString(AppConstants.PREF_FIREBASE_TOKEN).toString()

        authViewModel.getForgotPassword(this,map)

    }

    private fun observerForgotPassword(){
        authViewModel.forgotPasswordResult.observe(this){response ->
            response.let {
                if(it.issuccessful){
                    ToastUtils.successToast(this@ForgotPasswordActivity,it.message)
                    startActivity(Intent(this@ForgotPasswordActivity, OTPActivity::class.java)
                        .putExtra("mobile",binding.etMobileNo.text.toString())
                        .putExtra("type","forgot"))
                }else{
                    ToastUtils.errorToast(this@ForgotPasswordActivity,it.message)
                }
            }
        }
    }
}