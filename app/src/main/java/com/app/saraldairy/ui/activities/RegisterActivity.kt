package com.app.saraldairy.ui.activities

import android.content.Intent
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.widget.Toast
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityRegisterBinding
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations

class RegisterActivity : BaseActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        observeVerifyUser()


    }


    private fun initView() {

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.register)

        val textAgree = SpannableStringBuilder(getString(R.string.agreed_terms))
        CommonUtils.spannableString(textAgree,
            textAgree.length - 39,
            textAgree.length - 19,
            R.color.primary,
            object : CommonUtils.stringSpanListener {
                override fun onClick() {
//                    Toast.makeText(this@RegisterActivity, "Clicked terms", Toast.LENGTH_SHORT)
//                        .show()

                    startActivity(Intent(this@RegisterActivity,WebViewActivity::class.java)
                        .putExtra("title",getString(R.string.terms_condition)))
                }
            })


        CommonUtils.spannableString(textAgree,
            textAgree.length - 14,
            textAgree.length,
            R.color.primary,
            object : CommonUtils.stringSpanListener {
                override fun onClick() {
                    startActivity(Intent(this@RegisterActivity,WebViewActivity::class.java)
                        .putExtra("title",getString(R.string.privacy_policy)))
                }
            })

//        binding.tvTermsPrivacy.setText(textAgree, TextView.BufferType.SPANNABLE)
//        binding.tvTermsPrivacy.movementMethod = LinkMovementMethod.getInstance()
    }

    private fun setListeners() {

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.btnNext.setOnClickListener {

            if (Validations.validateEmptyField(
                    binding.etSocietyName,
                    binding.tlSocietyName,
                    getString(R.string.validation_society_name)
                ) &&
                Validations.validateEmptyField(
                    binding.etSocietyCode,
                    binding.tlSocietyCode,
                    getString(R.string.validation_society_code)
                ) &&
                Validations.validateEmptyField(
                    binding.etFirstName,
                    binding.tlFirstName,
                    getString(R.string.validation_first_name)
                ) &&
                Validations.validateEmptyField(
                    binding.etLastName,
                    binding.tlLastName,
                    getString(R.string.validation_last_name)
                ) &&
                Validations.validateMobileNumber(this, binding.etMobileNo, binding.tlMobileNo) &&
                Validations.validatePassword(this, binding.etPassword, binding.tlPassword) &&
                Validations.validateConfirmPassword(
                    this,
                    binding.etConfirmPwd,
                    binding.etPassword.text.toString(),
                    binding.tlConfirmPwd
                )
            ) {

                if(CommonUtils.checkInternet(this)){

                    val map = HashMap<String,String>()
                    map["UserName"] = binding.etMobileNo.text.toString()
                    authViewModel.verifyUser(this,map)
                }

               /* PreferenceUtils.saveRegisterInfo(
                    binding.etSocietyName.text.toString(),
                    binding.etSocietyCode.text.toString(),
                    binding.etFirstName.text.toString(),
                    binding.etLastName.text.toString(),
                    binding.etMobileNo.text.toString(),
                    binding.etPassword.text.toString()
                )

                startActivity(Intent(this@RegisterActivity,DairyCenterDetailActivity::class.java))
               */

                /*if(binding.genderRadioGroup.checkedRadioButtonId == -1){
                    Toast.makeText(this, getString(R.string.validation_gender_select), Toast.LENGTH_SHORT).show()
                }else if(!binding.agreeCheckbox.isChecked){
                    Toast.makeText(this, getString(R.string.validation_agree_terms_condition), Toast.LENGTH_SHORT).show()
                }else{


                }*/

            }

        }
        binding.btnLogin.setOnClickListener {

            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun observeVerifyUser(){
        authViewModel.verifyUserListResult.observe(this){response->

            response.let {

                try {

                    if(it.issuccessful){

                         PreferenceUtils.saveRegisterInfo(
                            binding.etSocietyName.text.toString(),
                            binding.etSocietyCode.text.toString(),
                            binding.etFirstName.text.toString(),
                            binding.etLastName.text.toString(),
                            binding.etMobileNo.text.toString(),
                            binding.etPassword.text.toString()
                        )

                        startActivity(Intent(this@RegisterActivity,DairyCenterDetailActivity::class.java))
                        ToastUtils.successToast(this,it.message)

                    }else{
                        ToastUtils.errorToast(this,it.message)
                    }

                }catch (ex : Exception){
                    ex.printStackTrace()
                }

            }

        }
    }


}