package com.app.saraldairy.ui.activities.invoice

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityInvoiceBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.center_info.CenterInfoActivity
import com.app.saraldairy.ui.adapters.InvoiceListAdapter
import com.app.saraldairy.utils.AppConstants.Companion.TYPE_COLLECTION_SETTING_POPUP

class InvoiceActivity : BaseActivity() {

    private lateinit var binding : ActivityInvoiceBinding
    private lateinit var adapter : InvoiceListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.invoice)
        binding.layoutToolbar.ivBack.visibility = View.VISIBLE
        binding.layoutToolbar.ivPopup.visibility = View.VISIBLE
        binding.layoutToolbar.ivRefresh.visibility = View.VISIBLE
        binding.rvInvoice.layoutManager = LinearLayoutManager(this)
        adapter = InvoiceListAdapter(this)
        binding.rvInvoice.adapter = adapter

    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.layoutToolbar.ivPopup.setOnClickListener {

            val popupMenu = PopupMenu(this, binding.layoutToolbar.ivPopup)
            popupMenu.menuInflater.inflate(R.menu.menu_invoice, popupMenu.menu)
            popupMenu.show()
            popupMenu.setOnMenuItemClickListener {

                when(it.itemId){
                    R.id.menuPaymentRegister->{
                        startActivity(Intent(this,InvoiceWebViewActivity::class.java)
                            .putExtra("type","payment_register"))
                    }
                    R.id.menuInvoiceSetting ->{
                        startActivity(Intent(this, CenterInfoActivity::class.java)
                            .putExtra(TYPE_COLLECTION_SETTING_POPUP,"invoice_popup"))
                    }
                    R.id.menuBankPaymentPrint->{
//                        startActivity(Intent(this,InvoiceWebViewActivity::class.java)
//                            .putExtra("type","bank_payment_print"))
                    }
                    R.id.menuBankPaymentFile->{
//                        startActivity(Intent(this,BankPaymentFileActivity::class.java))
                    }

                }
                true
            }
        }
    }

}