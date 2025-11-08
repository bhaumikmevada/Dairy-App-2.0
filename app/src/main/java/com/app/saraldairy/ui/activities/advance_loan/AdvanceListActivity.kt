package com.app.saraldairy.ui.activities.advance_loan

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.transition.Visibility
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityAdvanceListBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.AdvanceListAdapter

class AdvanceListActivity : BaseActivity() {

    private lateinit var binding : ActivityAdvanceListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdvanceListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.advance)
        binding.layoutToolbar.ivAdd.visibility = View.VISIBLE
        binding.layoutToolbar.ivViewReport.visibility = View.VISIBLE

        binding.rvAdvanceList.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)
        binding.rvAdvanceList.adapter = AdvanceListAdapter(this)


    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.layoutToolbar.ivAdd.setOnClickListener {
            startActivity(Intent(this@AdvanceListActivity,AddAdvanceActivity::class.java))
        }

        binding.layoutToolbar.ivViewReport.setOnClickListener {
            startActivity(Intent(this,AdvanceViewActivity::class.java))
        }

    }

}