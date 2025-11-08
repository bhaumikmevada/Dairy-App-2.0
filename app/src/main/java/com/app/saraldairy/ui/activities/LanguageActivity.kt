package com.app.saraldairy.ui.activities

import android.os.Bundle
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityLanguageBinding
import com.app.saraldairy.ui.adapters.LanguageAdapter

class LanguageActivity : BaseActivity() {

    private lateinit var binding : ActivityLanguageBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLanguageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.language)

        val languageList = resources.getStringArray(R.array.app_laungage)
        val adapter = LanguageAdapter(this, languageList.toCollection(ArrayList()))
        binding.rvLanguage.adapter = adapter
    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            onBackPressed()
        }
    }
}