package com.app.saraldairy.ui.activities

import android.os.Bundle
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityWebViewBinding
import com.app.saraldairy.utils.AppConstants.Companion.PREF_ABOUT_US_URL
import com.app.saraldairy.utils.AppConstants.Companion.PREF_POLICY_URL
import com.app.saraldairy.utils.AppConstants.Companion.PREF_REFUND_URL
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SHIPPING_URL
import com.app.saraldairy.utils.AppConstants.Companion.PREF_TERMS_CONDITION_URL
import com.app.saraldairy.utils.PreferenceUtils

class WebViewActivity : BaseActivity() {

    private lateinit var binding: ActivityWebViewBinding
    var title = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWebViewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
    }

    private fun initView(){
        if(intent != null){
            title = intent.getStringExtra("title").toString()
            binding.layoutToolbar.tvToolbarTitle.text = title
        }

        when (title) {
            getString(R.string.privacy_policy) -> {
                binding.webView.loadUrl(PreferenceUtils.getString(PREF_POLICY_URL))
            }
            getString(R.string.terms_condition) -> {
                binding.webView.loadUrl(PreferenceUtils.getString(PREF_TERMS_CONDITION_URL))
            }
            getString(R.string.refund_policy) -> {
                binding.webView.loadUrl(PreferenceUtils.getString(PREF_REFUND_URL))
            }
            getString(R.string.shipping_policy) -> {
                binding.webView.loadUrl(PreferenceUtils.getString(PREF_SHIPPING_URL))
            }
            getString(R.string.about_us) -> {
                binding.webView.loadUrl(PreferenceUtils.getString(PREF_ABOUT_US_URL))
            }
        }

    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
    }
}