package com.app.saraldairy.ui.activities


import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityDashboardBinding
import com.app.saraldairy.models.DashboardModel
import com.app.saraldairy.models.GetAllSocietyListModel
import com.app.saraldairy.models.LoginModel
import com.app.saraldairy.services.MyFirebaseMessagingService.Companion.TAG
import com.app.saraldairy.ui.activities.center_info.CollectionCenterListActivity
import com.app.saraldairy.ui.adapters.DashboardAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.PREF_CENTER_LIST_ARRAY
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SUBSCRIPTION_END_DATE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SUBSCRIPTION_MESSAGE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_RIGHTS_ARRAY
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.google.common.reflect.TypeToken
import com.google.firebase.messaging.FirebaseMessaging

import com.google.gson.Gson


class DashboardActivity : BaseActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private var listDashboard = mutableListOf<DashboardModel>()
//    private lateinit var listDashboard: ArrayList<LoginModel.Data.UserRight>
    private val REQUEST_CODE_SELECTED_CENTER = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        CommonUtils.changeStatusBarColor(this,R.color.statusBarColor)

        addDashboardList()
        initView()
        setListeners()

    }

    override fun onResume() {
        super.onResume()

        CommonUtils.checkSubscriptionExpired(this)

        retrieveFCMToken()

    }

    fun retrieveFCMToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "Token fetch failed", task.exception)
                return@addOnCompleteListener
            }
            val token = task.result
            Log.d(TAG, "FCM Token: $token")

        }
    }

    private fun addDashboardList(){
        listDashboard = ArrayList()
        val json = PreferenceUtils.getString(PREF_USER_RIGHTS_ARRAY)


        if(json.isNotEmpty()){
            Log.d("TAG", "addDashboardList json : $json")
            try {
                val type = object : TypeToken<List<LoginModel.Data.UserRight>>() {}.type
                val list: ArrayList<LoginModel.Data.UserRight> = Gson().fromJson(json, type)
                list.forEach { right ->
                    val title = right.ModuleRights
                    if (!title.isNullOrEmpty()) {
                        val icon = getDrawableForTitle(title)
                        listDashboard.add(DashboardModel(icon, title))
                    }
                }

                binding.rvDashboard.visibility = View.VISIBLE
                binding.tvNotAccess.visibility = View.GONE
                val layoutManager = StaggeredGridLayoutManager(3, StaggeredGridLayoutManager.VERTICAL)
                binding.rvDashboard.layoutManager = layoutManager
                binding.rvDashboard.adapter = DashboardAdapter(this, listDashboard)
                binding.rvDashboard.smoothScrollToPosition(listDashboard.size - 1)

            }catch (e : Exception){
                Log.d(TAG, "addDashboardList Exception : ${e.message}")
            }
        }else{
            binding.rvDashboard.visibility = View.GONE
            binding.tvNotAccess.visibility = View.VISIBLE
        }


//        listDashboard.add(DashboardModel(R.drawable.ic_collection, getString(R.string.collection)))
//        listDashboard.add(DashboardModel(R.drawable.ic_farmer, getString(R.string.farmer)))
//        listDashboard.add(DashboardModel(R.drawable.ic_food, getString(R.string.food)))
//        listDashboard.add(DashboardModel(R.drawable.ic_advance, getString(R.string.advance)))
//        listDashboard.add(DashboardModel(R.drawable.ic_invoice, getString(R.string.invoice)))
//        listDashboard.add(DashboardModel(R.drawable.ic_milk_sale, getString(R.string.milk_sale)))
//        listDashboard.add(DashboardModel(R.drawable.ic_daily_expense, getString(R.string.daily_expense)))
//        listDashboard.add(DashboardModel(R.drawable.ic_rate_chart, getString(R.string.rate_chart)))
//        listDashboard.add(DashboardModel(R.drawable.ic_report, getString(R.string.report)))
//        listDashboard.add(DashboardModel(0, ""))
//        listDashboard.add(DashboardModel(R.drawable.ic_notice_board, getString(R.string.notice_board)))
//        listDashboard.add(DashboardModel(0, ""))

    }

    fun getDrawableForTitle(title: String): Int {
        return when (title) {
            "Collection" -> R.drawable.ic_collection
            "Farmer" -> R.drawable.ic_farmer
            "Food" -> R.drawable.ic_food
            "Advance" -> R.drawable.ic_advance
            "Invoice" -> R.drawable.ic_invoice
            "Milk Sale" -> R.drawable.ic_milk_sale
            "Daily Expense" -> R.drawable.ic_daily_expense
            "Rate Chart" -> R.drawable.ic_rate_chart
            "Report" -> R.drawable.ic_report
            "Notice Board" -> R.drawable.ic_notice_board
            else -> R.drawable.place_holder_logo
        }
    }

    private fun initView(){

        val json = PreferenceUtils.getString(PREF_CENTER_LIST_ARRAY)

        if(json.isNotEmpty()) {

            try {
                binding.ivDropDown.visibility = View.VISIBLE
                Log.d("TAG", "centerList json : $json")
                val types = object : TypeToken<List<LoginModel.Data.AccessSociety>>() {}.type
                val list: ArrayList<LoginModel.Data.AccessSociety> = Gson().fromJson(json, types)

                list.map { e ->

                    if (e.SocietyId.toString() == PreferenceUtils.getString(PREF_SD_ID)) {
                        binding.tvDairyName.text = e.Society
                    }
                }
            }catch (e : Exception){
                binding.ivDropDown.visibility = View.GONE
                Log.d(TAG, "initView Exception : ${e.message}")
                binding.tvDairyName.text = PreferenceUtils.getString(PREF_COMPANY_NAME)

            }
        }else{
            binding.tvDairyName.text = PreferenceUtils.getString(PREF_COMPANY_NAME)
        }


//        binding.tvDairyName.text = PreferenceUtils.getString(PREF_COMPANY_NAME)
        binding.tvDairyAddress.text = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ADDRESS)
        binding.tvSubscriptionMsg.text = PreferenceUtils.getString(PREF_SUBSCRIPTION_MESSAGE)
//        val gridLayoutManager = GridLayoutManager(this, 3)
//        binding.rvDashboard.layoutManager = gridLayoutManager
        binding.rvDashboard.isNestedScrollingEnabled = true



        if(PreferenceUtils.getString(PREF_SUBSCRIPTION_MESSAGE).isNotEmpty()){
            binding.llSubscription.visibility = View.VISIBLE
        }else{
            binding.llSubscription.visibility = View.INVISIBLE
        }

    }

    private fun setListeners(){

        binding.llCenterDropDown.setOnClickListener {
            val intent = Intent(this, CollectionCenterListActivity::class.java)
            intent.putExtra("type","center_select")
            startActivityForResult(intent,REQUEST_CODE_SELECTED_CENTER)
        }

        binding.ivSettings.setOnClickListener {
            startActivity(Intent(this,SettingsActivity::class.java))
        }

    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if(requestCode == REQUEST_CODE_SELECTED_CENTER && resultCode == RESULT_OK){

            val centerName = data?.getStringExtra("center_name")
            val subscriptionExpired = data?.getStringExtra("subscription")

            binding.tvDairyAddress.text = PreferenceUtils.getString(AppConstants.PREF_COMPANY_ADDRESS)
            binding.tvSubscriptionMsg.text = subscriptionExpired
            val cleanedString = if (centerName!!.contains(Regex("\\[.*?\\]"))) {
                centerName?.replace(Regex("\\[.*?\\]\\s*"), "") // removes [text] and optional space after it
            } else {
                centerName
            }

            binding.tvDairyName.text = cleanedString

            Log.d("TAG", "onActivityResult centerName : $centerName")
            Log.d("TAG", "onActivityResult subscriptionExpired : $subscriptionExpired")

        }
    }

}