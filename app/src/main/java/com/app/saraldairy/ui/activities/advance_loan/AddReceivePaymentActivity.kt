package com.app.saraldairy.ui.activities.advance_loan

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityAddReceivePaymentBinding
import com.app.saraldairy.ui.activities.BaseActivity

class AddReceivePaymentActivity : BaseActivity() {

    private lateinit var binding : ActivityAddReceivePaymentBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddReceivePaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){

    }

    private fun setListeners(){

    }
}