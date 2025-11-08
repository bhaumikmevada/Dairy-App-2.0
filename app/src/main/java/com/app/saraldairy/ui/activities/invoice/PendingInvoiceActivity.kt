package com.app.saraldairy.ui.activities.invoice

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityPendingInvoiceBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.InvoiceListAdapter

class PendingInvoiceActivity : BaseActivity() {

    private lateinit var binding: ActivityPendingInvoiceBinding
    private lateinit var adapter : InvoiceListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPendingInvoiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.pending_invoice)
        binding.layoutToolbar.ivBack.visibility = View.VISIBLE
        binding.layoutToolbar.ivRefresh.visibility = View.VISIBLE
        binding.rvInvoice.layoutManager = LinearLayoutManager(this)
        adapter = InvoiceListAdapter(this)
        binding.rvInvoice.adapter = adapter

    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
    }
}