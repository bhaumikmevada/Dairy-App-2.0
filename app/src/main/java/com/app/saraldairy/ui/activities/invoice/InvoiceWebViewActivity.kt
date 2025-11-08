package com.app.saraldairy.ui.activities.invoice

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityInvoiceWebViewBinding
import com.app.saraldairy.ui.activities.BaseActivity
import timber.log.Timber

class InvoiceWebViewActivity : BaseActivity() {

    private lateinit var binding : ActivityInvoiceWebViewBinding
    private var type = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoiceWebViewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){
            type = intent.getStringExtra("type").toString()
            Timber.d("InvoiceWebViewActivity","Type : $type")
        }
        initView()
        setListeners()

    }

    private fun initView(){

        if(type == "payment_register"){
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.payment_register)
        }
        else if(type == "bank_payment_print"){
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.bank_payment_print)
        }

        binding.layoutToolbar.ivBack.visibility = View.VISIBLE
        binding.layoutToolbar.ivPrint.visibility = View.VISIBLE
    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
    }
}