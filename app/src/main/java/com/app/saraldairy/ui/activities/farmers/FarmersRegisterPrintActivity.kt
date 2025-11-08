package com.app.saraldairy.ui.activities.farmers

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityFarmersRegisterPrintBinding
import com.app.saraldairy.ui.activities.BaseActivity

class FarmersRegisterPrintActivity : BaseActivity() {
    private lateinit var binding: ActivityFarmersRegisterPrintBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFarmersRegisterPrintBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView() {
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.farmer_register)
    }

    private fun setListeners() {
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
    }

}