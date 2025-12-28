package com.app.saraldairy.ui.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import androidx.annotation.RequiresApi
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityOtpactivityBinding
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils

class OTPActivity : BaseActivity() {

    private lateinit var binding : ActivityOtpactivityBinding
    private var mobileNo = ""
    private var type = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpactivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){
            mobileNo = intent.getStringExtra("mobile").toString()
            type = intent.getStringExtra("type").toString()
            Log.d("TAG", "mobileNo : $mobileNo")
            Log.d("TAG", "type : $type")
        }
        initView()
        setListeners()
        observeVerifyOTPApi()
        observeResendOTPApiInit()

        if(CommonUtils.checkInternet(this)){
            val map = HashMap<String,String>()
            map["UserName"] = mobileNo
            map["DeviceToken"] = PreferenceUtils.getString(AppConstants.PREF_FIREBASE_TOKEN).toString()

            authViewModel.getForgotPassword(this,map)
        }else{
            ToastUtils.showNoInternetToast(this)
        }

    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.otp_title)

    }
    @SuppressLint("NewApi")
    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.tvResend.setOnClickListener {
            if(CommonUtils.checkInternet(this)){
                resendOTP(true)
                observeResendOTPApi()
                binding.otpView.clearText(false)
            }else{
                ToastUtils.showNoInternetToast(this)
            }
        }
        binding.btnVerify.setOnClickListener {

            if (!binding.otpView.validateOTP(expectedLength = 6)) {
                binding.otpView.setError(this@OTPActivity,getString(R.string.validation_invalid_otp))
            }else{

                if(CommonUtils.checkInternet(this)){
                    verifyOTP()
                }else {
                    ToastUtils.showNoInternetToast(this)
                }
            }

        }
    }

    private fun resendTimer() {
        val totalDuration = 10000L // 10 seconds
        val interval = 1000L // 1-second interval

        val endTime = System.currentTimeMillis() + totalDuration
        object : CountDownTimer(totalDuration,interval) {
            @SuppressLint("SetTextI18n")
            override fun onTick(milliUnitFinished: Long) {
                val currentTime = System.currentTimeMillis()
                val timeRemaining = (endTime - currentTime).coerceAtLeast(0)
                val secondsRemaining = timeRemaining / 1000

                binding.tvResend.isClickable = false
                binding.tvResend.setTextColor(getColor(R.color.textColor))
                binding.tvResend.text = "${getString(R.string.resend_in)} $secondsRemaining ${getString(R.string.resend_sec)}"

            }

            override fun onFinish() {
                binding.tvResend.isClickable = true
                binding.tvResend.setTextColor(getColor(R.color.primary))
                binding.tvResend.text = getString(R.string.resend_otp)
            }
        }.start()

    }

    private fun observeResendOTPApiInit(){
        authViewModel.forgotPasswordResult.observe(this){response ->

            response.let {
                if(it.issuccessful){
                    ToastUtils.successToast(this@OTPActivity,it.message)
                }else{
                    ToastUtils.errorToast(this@OTPActivity,it.message)
                }
            }
        }
    }

    private fun observeResendOTPApi(){
        authViewModel.forgotPasswordResult.observe(this){response ->

            response.let {
                if(it.issuccessful){
                    ToastUtils.successToast(this@OTPActivity,it.message)
                    resendTimer()
                }else{
                    ToastUtils.errorToast(this@OTPActivity,it.message)
                }
            }
        }
    }

    private fun observeVerifyOTPApi(){
        authViewModel.verifyOtpResult.observe(this){response ->

            response.let {
                if(it.issuccessful){
                    ToastUtils.successToast(this@OTPActivity,it.message)
                    if(type == "register"){

                        startActivity(Intent(this@OTPActivity, LoginActivity::class.java))
                        finish()
                        finishAffinity()

                    }
                    else if(type == "login"){
                        startActivity(Intent(this@OTPActivity, DashboardActivity::class.java))
                        finish()
                        finishAffinity()
                    }
                    else{
                        startActivity(Intent(this@OTPActivity, ResetPasswordActivity::class.java)
                            .putExtra("mobile",mobileNo))
                    }
                }else{
                    ToastUtils.errorToast(this@OTPActivity,it.message)
                }
            }
        }
    }

    private fun resendOTP(isResentTimer: Boolean) {
        resendTimer()
        val map = HashMap<String,String>()
        map["UserName"] = mobileNo
        map["DeviceToken"] = PreferenceUtils.getString(AppConstants.PREF_FIREBASE_TOKEN).toString()
        authViewModel.getForgotPassword(this,map)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun verifyOTP(){
        val map = HashMap<String,String>()
        map["UserName"] = mobileNo
        map["OTP"] = binding.otpView.getStringFromFields().toString()

        authViewModel.getVerifyOtp(this,map)

    }


}