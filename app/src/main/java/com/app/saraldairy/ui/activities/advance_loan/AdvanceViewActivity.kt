package com.app.saraldairy.ui.activities.advance_loan

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityAdvanceViewBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.center_info.CenterInfoActivity
import com.app.saraldairy.ui.activities.collections.CollectionAdjustmentActivity
import com.app.saraldairy.ui.activities.collections.DailyCollectionSheetActivity
import com.app.saraldairy.ui.activities.collections.FarmerImportActivity
import com.app.saraldairy.ui.activities.collections.ReceiptImagePreviewActivity
import com.app.saraldairy.ui.activities.collections.ReceiptPrinterActivity
import com.app.saraldairy.utils.AppConstants.Companion.TYPE_COLLECTION_SETTING_POPUP
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.ConfirmAlertDialogListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

class AdvanceViewActivity : BaseActivity() {

    private lateinit var binding : ActivityAdvanceViewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdvanceViewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.advance_register)
        binding.layoutToolbar.ivPrint.visibility = View.VISIBLE
    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }



    }

}