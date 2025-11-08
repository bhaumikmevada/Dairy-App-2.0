package com.app.saraldairy.ui.activities.advance_loan

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityUserWiseAdvanceListBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.AdvanceUserListAdapter

class UserWiseAdvanceListActivity : BaseActivity() {

    private lateinit var binding : ActivityUserWiseAdvanceListBinding
    private lateinit var adapter : AdvanceUserListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserWiseAdvanceListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = "Bhaumik Mevada"
        binding.layoutToolbar.ivAdd.visibility = View.VISIBLE
        binding.layoutToolbar.ivViewReport.visibility = View.VISIBLE
        binding.rvUserAdvance.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        adapter = AdvanceUserListAdapter(this)
        binding.rvUserAdvance.adapter = adapter

    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.tvPassBook.setOnClickListener {
            startActivity(Intent(this,PassBookActivity::class.java))
        }

        binding.layoutToolbar.ivAdd.setOnClickListener {
            startActivity(Intent(this@UserWiseAdvanceListActivity,AddAdvanceActivity::class.java))
        }

    }
}