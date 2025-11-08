package com.app.saraldairy.ui.activities.center_info

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.MotionEvent
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityCollectionCenterListBinding
import com.app.saraldairy.models.GetAllSocietyListModel
import com.app.saraldairy.models.LoginModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.CollectionCenterAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.PREF_CENTER_LIST_ARRAY
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_RIGHTS_ARRAY
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.google.common.reflect.TypeToken
import com.google.gson.Gson

class CollectionCenterListActivity : BaseActivity() {

    private lateinit var binding: ActivityCollectionCenterListBinding
    private var listCenter : ArrayList<GetAllSocietyListModel.GetAllSocietyData> = arrayListOf()
    private lateinit var collectionCenterAdapter : CollectionCenterAdapter
    private var type = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionCenterListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){
            type = intent.getStringExtra("type").toString()
        }
        initView()
        setListeners()
        searchListeners()


        if(type != "center_select"){
            if(CommonUtils.checkInternet(this)){
                getAllSocietyList()
                observeGetAllSocietyList()
            }else{
                ToastUtils.showNoInternetToast(this)
            }
        }
        else{
            listCenter.clear()
            val json = PreferenceUtils.getString(PREF_CENTER_LIST_ARRAY)

            if(json.isNotEmpty()){
                Log.d("TAG", "centerList json : $json")
                val types = object : TypeToken<List<LoginModel.Data.AccessSociety>>() {}.type
                val list: ArrayList<LoginModel.Data.AccessSociety> = Gson().fromJson(json, types)

                list.map { e->
                    listCenter.add(
                        GetAllSocietyListModel.GetAllSocietyData(
                            e.SocietyId,
                            e.Society,
                            0,
                            e.State,
                            0,e.SubDistrict,0,e.District,0,
                            e.Village,
                            e.SubscriptionMessage,0,false
                        ))
                }

                collectionCenterAdapter = CollectionCenterAdapter(this,listCenter,
                    type
                ){ count, selectedItem->}
                binding.rvCollectionCenter.adapter = collectionCenterAdapter
            }


        }
    }

    private fun initView(){

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.collection_center_list)
        binding.layoutToolbar.ivAdd.visibility = View.VISIBLE
        binding.tvCenterName.text = PreferenceUtils.getString(AppConstants.PREF_COMPANY_NAME)

        if(type == "center_select"){
            binding.llCenterName.visibility = View.GONE
            binding.layoutToolbar.ivAdd.visibility = View.GONE
        }

        binding.rvCollectionCenter.layoutManager = LinearLayoutManager(
            this,LinearLayoutManager.VERTICAL,false)

    }

    private fun observeGetAllSocietyList(){
        settingsViewModel.getAllSocietyResult.observe(this){ response->

            if(response.issuccessful){
                listCenter.clear()
                listCenter.addAll(response.data)
                collectionCenterAdapter = CollectionCenterAdapter(this,listCenter,type){count,selectedItem->}
                binding.rvCollectionCenter.adapter = collectionCenterAdapter
            }
            else{
                ToastUtils.errorToast(this,response.message)
            }
        }
    }

    private fun getAllSocietyList(){
        settingsViewModel.getAllSocietyList(this)
    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
        binding.layoutToolbar.ivAdd.setOnClickListener {
            startActivity(Intent(this,AddCenterActivity::class.java)
                .putExtra("type","add"))
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun searchListeners(){

        binding.tvViewDetails.setOnClickListener {
            startActivity(Intent(this,OrganizationInfoActivity::class.java))
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher{
            override fun beforeTextChanged(char: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(char: CharSequence?,start: Int, count: Int, after: Int) {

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

            override fun afterTextChanged(editable: Editable?) {
                collectionCenterAdapter.filterList(editable.toString())
            }
        })

        binding.etSearch.setOnTouchListener { view, motionEvent ->
            if(motionEvent.action == MotionEvent.ACTION_UP){
                val drawableRight = binding.etSearch.compoundDrawables[2]
                if(drawableRight != null && motionEvent.rawX >= (binding.etSearch.right - drawableRight.bounds.width())){
                    binding.etSearch.text.clear()
                    return@setOnTouchListener true
                }
            }
            false
        }
    }
}