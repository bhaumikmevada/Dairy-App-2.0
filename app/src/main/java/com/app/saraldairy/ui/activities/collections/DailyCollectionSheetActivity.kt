package com.app.saraldairy.ui.activities.collections

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityDailyCollectionSheetBinding
import com.app.saraldairy.ui.activities.BaseActivity

class DailyCollectionSheetActivity : BaseActivity() {
    private lateinit var binding: ActivityDailyCollectionSheetBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDailyCollectionSheetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.daily_collection_sheet)
        binding.layoutToolbar.ivPrint.visibility = View.VISIBLE
    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.layoutToolbar.ivPrint.setOnClickListener {

        }
    }
}