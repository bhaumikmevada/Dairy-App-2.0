package com.app.saraldairy.ui.activities.collections

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityCollectionFarmerBinding
import com.app.saraldairy.models.GetAllFarmerModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.collections.model.GetFarmerCollectionModel
import com.app.saraldairy.ui.activities.collections.model.GetFarmerListCollectionModel
import com.app.saraldairy.ui.adapters.CollectionListAdapter
import com.app.saraldairy.ui.adapters.FarmerCollectionListAdapter
import com.app.saraldairy.ui.adapters.FarmerListAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

class CollectionFarmerActivity : BaseActivity() {

    private lateinit var binding : ActivityCollectionFarmerBinding
    var farmerList : ArrayList<GetAllFarmerModel.Data.FarmersList> = arrayListOf()
    private lateinit var farmerCollectionAdapter : FarmerCollectionListAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionFarmerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

        if(intent != null){
            try{

                farmerList = intent.getSerializableExtra("farmer_list_collection") as ArrayList<GetAllFarmerModel.Data.FarmersList>
                Timber.d("TAG", "farmerList : ${farmerList.size}")

                if(farmerList.isNotEmpty()){
                    farmerCollectionAdapter = FarmerCollectionListAdapter(this,farmerList)
                    binding.rvFarmerList.adapter = farmerCollectionAdapter
                }else{
                    ToastUtils.errorToast(this,getString(R.string.no_data_found))
                }

            }catch (ex : Exception){
                Timber.d("Intent","Intent Exception : ${ex.message}")
                ToastUtils.errorToast(this,getString(R.string.no_data_found))

            }
        }

    }

    fun onFarmerSelected(farmer: GetAllFarmerModel.Data.FarmersList) {
        val intent = Intent()
        intent.putExtra("farmer_data", farmer)
        setResult(Activity.RESULT_OK, intent)
        finish()  // This will return the result to the previous activity
    }

    override fun onResume() {
        super.onResume()

    }


    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.select_farmers)
        binding.rvFarmerList.layoutManager = LinearLayoutManager(this)
        binding.rvFarmerList.setHasFixedSize(true)
        binding.rvFarmerList.setItemViewCacheSize(20)
        binding.rvFarmerList.isNestedScrollingEnabled = false

    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                farmerCollectionAdapter.filterList(s.toString())
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }
        })

    }
}