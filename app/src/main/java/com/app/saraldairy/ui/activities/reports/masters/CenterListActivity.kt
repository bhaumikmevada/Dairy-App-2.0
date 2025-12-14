package com.app.saraldairy.ui.activities.reports.masters

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityCenterListBinding
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.SpinnerAdapter

class CenterListActivity : BaseActivity() {

    private lateinit var binding : ActivityCenterListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCenterListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.center_list)

        val centerListStatus = resources.getStringArray(R.array.center_list_status_report)
        val centerStatus = centerListStatus.map { it-> SearchableSpinnerModel(it) }
        binding.spinnerCenterStatus.adapter = SpinnerAdapter(this,centerStatus)
        binding.spinnerCenterStatus.setTitle(getString(R.string.center_status))

    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

    }
}