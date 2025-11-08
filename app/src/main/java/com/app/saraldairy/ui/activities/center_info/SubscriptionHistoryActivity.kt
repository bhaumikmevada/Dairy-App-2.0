package com.app.saraldairy.ui.activities.center_info

import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivitySubscriptionHistoryBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.SubscriptionHistoryAdapter
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.ToastUtils

class SubscriptionHistoryActivity : BaseActivity() {

    private lateinit var binding: ActivitySubscriptionHistoryBinding
    private var sdID = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubscriptionHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){
            sdID = intent.getStringExtra("center_sd_id").toString()
        }

        initView()
        setListeners()
        observeSubscriptionList()

        if(CommonUtils.checkInternet(this)){
            subscriptionList()
        }else{
            ToastUtils.showNoInternetToast(this)
        }

    }

    private fun  observeSubscriptionList(){

        settingsViewModel.subscriptionListResult.observe(this){response->

            try {

                if (response.issuccessful){

                    binding.rvSubscriptionHistory.adapter = SubscriptionHistoryAdapter(
                        this,response.data
                    )

                }else{
                    ToastUtils.errorToast(this,response.message)
                }

            }catch (ex : Exception){
                ex.printStackTrace()
            }
        }
    }

    private fun subscriptionList(){
        val map = HashMap<String,String>()
        map["SDId"] = sdID
        settingsViewModel.subscriptionList(this,map)
    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.subscription_history)

        binding.rvSubscriptionHistory.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)


    }

    private fun setListeners() {
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
    }


}