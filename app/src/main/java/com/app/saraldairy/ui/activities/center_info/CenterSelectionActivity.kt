package com.app.saraldairy.ui.activities.center_info

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityCenterSelectionBinding
import com.app.saraldairy.models.GetAllSocietyListModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.CollectionCenterAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonDialogs
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.google.gson.Gson

class CenterSelectionActivity : BaseActivity() {

    private lateinit var binding : ActivityCenterSelectionBinding
    private var listCenter : ArrayList<GetAllSocietyListModel.GetAllSocietyData> = arrayListOf()
    private lateinit var collectionCenterAdapter: CollectionCenterAdapter
    private var type = ""
    private var status = ""
    private var sortBy = ""
    private var organization = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCenterSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        if(intent != null){
            type = intent.getStringExtra("type").toString()
        }
        initView()
        setListeners()

    }

    override fun onResume() {
        super.onResume()

        if(CommonUtils.checkInternet(this)){
            getAllSocietyList()
            observeGetAllSocietyList()
        }else{
            ToastUtils.showNoInternetToast(this)
        }
    }

    private fun observeGetAllSocietyList(){
        settingsViewModel.getAllSocietyResult.observe(this){ response->

            if(response.issuccessful){
                listCenter.clear()
                listCenter.addAll(response.data)
                collectionCenterAdapter = CollectionCenterAdapter(this,listCenter,type,
                    isSelection = true){ count, selectedItem ->}
                binding.rvCenter.adapter = collectionCenterAdapter
            }
            else{
                ToastUtils.errorToast(this,response.message)
            }
        }
    }

    private fun getAllSocietyList(){
        settingsViewModel.getAllSocietyList(this)
    }


    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.collection_center_list)
        if(type == "collection_report"){
            binding.layoutToolbar.tvFilter.visibility = View.VISIBLE
        }

        binding.rvCenter.layoutManager = LinearLayoutManager(
            this, LinearLayoutManager.VERTICAL,false)

    }

    private fun setListeners(){

        binding.layoutToolbar.tvFilter.setOnClickListener {

            CommonDialogs.showFilterReportDialog(this,
                organization,
                status,
                sortBy,{selectedOrg,selectedStatus,selectedSortBy ->
                    organization = selectedOrg
                    status = selectedStatus
                    sortBy = selectedSortBy
                    Log.d("TAG", "setListeners status: $status")
                    Log.d("TAG", "setListeners Sort By : $sortBy")
                    Log.d("TAG", "setListeners Organization : $organization")
                },{

                })
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                collectionCenterAdapter.filterList(s.toString())
            }

            override fun onTextChanged(char: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if(char.toString().isNotEmpty()){
                    binding.etSearch.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.ic_search,0,R.drawable.ic_close,0
                    )
                }else{
                    binding.etSearch.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.ic_search,0,0,0
                    )
                }
            }
        })

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.tvSelect.setOnClickListener {
            collectionCenterAdapter.selectAll()
            PreferenceUtils.saveBoolean(AppConstants.PREF_SELECTED_FARMER_IS_ALL,true)

        }

        binding.tvClearAll.setOnClickListener {
            collectionCenterAdapter.clearAll()
        }

        binding.btnSubmit.setOnClickListener {
            if(collectionCenterAdapter.getSelectedItems().isEmpty()){
                ToastUtils.errorToast(this, getString(R.string.please_select_at_least_one_center))
            }else{
                val selectedCenters = Gson().toJson(collectionCenterAdapter.getSelectedItems())
                val isAllSelected = listCenter.size == collectionCenterAdapter.getSelectedItems().size
                val resultIntent = Intent()
                resultIntent.putExtra("selected_centers",selectedCenters)
                resultIntent.putExtra("is_all_selected",isAllSelected)
                setResult(RESULT_OK,resultIntent)
                finish()
            }
        }

    }
}