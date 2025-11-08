package com.app.saraldairy.ui.activities.invoice

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityBankPaymentFileBinding
import com.app.saraldairy.ui.activities.BaseActivity

class BankPaymentFileActivity : BaseActivity() {
    private lateinit var binding: ActivityBankPaymentFileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBankPaymentFileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.bank_payment_file)
    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

}
