package com.app.saraldairy.ui.activities.invoice

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityInvoice2Binding
import com.app.saraldairy.ui.activities.BaseActivity

class Invoice2Activity : BaseActivity() {

    private lateinit var binding: ActivityInvoice2Binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoice2Binding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){

    }

    private fun setListeners(){

    }
}