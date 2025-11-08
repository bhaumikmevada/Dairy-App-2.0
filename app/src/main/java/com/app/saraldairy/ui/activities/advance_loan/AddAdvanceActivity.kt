package com.app.saraldairy.ui.activities.advance_loan

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityAddAdvanceBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.collections.ReceiptPrinterActivity

class AddAdvanceActivity : BaseActivity() {

    private lateinit var binding : ActivityAddAdvanceBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddAdvanceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListener()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.add_advance)
        binding.layoutToolbar.ivPopup.visibility = View.VISIBLE

    }

    private fun setListener(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.layoutToolbar.ivPopup.setOnClickListener { it ->
            val popupMenu = PopupMenu(this,it)
            val inflater = popupMenu.menuInflater
            inflater.inflate(R.menu.new_advance_menu, popupMenu.menu)
            popupMenu.show()

            popupMenu.setOnMenuItemClickListener {

                when(it.itemId){
                    R.id.menuReceiptPrint -> {
                        startActivity(Intent(this, ReceiptPrinterActivity::class.java))
                    }
                }
                true

            }
        }

    }

}