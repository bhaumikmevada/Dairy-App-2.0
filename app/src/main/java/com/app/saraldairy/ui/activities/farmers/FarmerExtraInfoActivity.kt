package com.app.saraldairy.ui.activities.farmers

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.RadioGroup
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityFarmerExtraInfoBinding
import com.app.saraldairy.ui.activities.BaseActivity

class FarmerExtraInfoActivity : BaseActivity() {

    private lateinit var binding : ActivityFarmerExtraInfoBinding
    private var isEdit : Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFarmerExtraInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        setEditable(binding.main,isEdit)
        setPopupMenu()
    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.extra_information)
        binding.layoutToolbar.ivEdit.visibility  = View.VISIBLE
        binding.layoutToolbar.ivPopup.visibility = View.VISIBLE
    }

    private fun setListeners(){

        binding.layoutToolbar.ivEdit.setOnClickListener {
            isEdit = !isEdit
            binding.layoutToolbar.ivEdit.visibility = View.GONE
            setEditable(binding.main, isEdit)
        }

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.rbDeductionOff.setOnClickListener {
            binding.tlAmount.visibility = View.GONE
        }
        binding.rbAuto.setOnClickListener {
            binding.tlAmount.visibility = View.GONE
        }
        binding.rbFixed.setOnClickListener {
            binding.tlAmount.visibility = View.VISIBLE
        }

        binding.etAmount.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && binding.etAmount.text.toString() == getString(R.string.amount_hint_0)) {
                binding.etAmount.setText("") // Clear placeholder
            } else if (!hasFocus && binding.etAmount.text.toString().isEmpty()) {
                binding.etAmount.setText(getString(R.string.amount_hint_0)) // Reset placeholder
            }
        }

        binding.btnSave.setOnClickListener {
//            startActivity(Intent(this@FarmerExtraInfoActivity,FarmerSelectActivity::class.java))
        }

    }

    private fun setPopupMenu() {
        binding.layoutToolbar.ivPopup.setOnClickListener {
            val popupMenu = PopupMenu(this, binding.layoutToolbar.ivPopup)
            val inflater = popupMenu.menuInflater
            inflater.inflate(R.menu.farmer_selector_menu, popupMenu.menu)
            popupMenu.show()

            popupMenu.setOnMenuItemClickListener {

                when(it.itemId){
                    R.id.menuApplyfarmer -> {
                        startActivity(Intent(this@FarmerExtraInfoActivity,FarmerSelectActivity::class.java))
                    }
                }
                true

            }

        }
    }

    private fun setEditable(parent: ViewGroup, isEditable: Boolean){

        for (i in 0 until parent.childCount){
            val child = parent.getChildAt(i)

            when(child){

               is RadioGroup -> {

                   for (j in 0 until child.childCount){
                       val radioButton = child.getChildAt(j)
                       if(radioButton is View){
                           radioButton.isEnabled = isEditable
                       }
                   }

               }

               is ViewGroup -> {
                   setEditable(child,isEditable)
               }

            }

        }


    }
}