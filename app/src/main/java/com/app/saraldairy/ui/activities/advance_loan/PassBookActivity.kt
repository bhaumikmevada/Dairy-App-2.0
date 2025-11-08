package com.app.saraldairy.ui.activities.advance_loan

import android.os.Bundle
import android.os.Handler
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityPassBookBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.utils.CommonDialogs
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.ToastUtils

class PassBookActivity : BaseActivity() {

    private lateinit var binding : ActivityPassBookBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPassBookBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.passbook)
    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.etFrom.setOnClickListener {

            CommonDialogs.showDatePickerDialog(this,binding.etFrom.text.toString(),
                onDateSelected = {selectedDate ->
                    binding.etFrom.setText(selectedDate)
                })
        }

        binding.etTo.setOnClickListener {
            CommonDialogs.showDatePickerDialog(this,binding.etTo.text.toString(),
                onDateSelected = {selectedDate ->
                    binding.etTo.setText(selectedDate)
                })
        }

        binding.radioGroup.setOnCheckedChangeListener { radioGroup, it ->

            val selectedRadioButton = binding.radioGroup.findViewById<RadioButton>(it)

            selectedRadioButton?.let {

                val selectedText = it.text.toString()

                Toast.makeText(this, "Selected: $selectedText", Toast.LENGTH_SHORT).show()

                if(selectedText == getString(R.string.all_farmers)){
                    binding.llFarmerSearch.visibility = View.GONE
                }else{
                    binding.llFarmerSearch.visibility = View.VISIBLE
                }
            }
        }

    }
}