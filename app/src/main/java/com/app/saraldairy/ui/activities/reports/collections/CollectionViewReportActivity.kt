package com.app.saraldairy.ui.activities.reports.collections

import android.content.Intent
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintManager
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityCollectionViewReportBinding
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.utils.CommonUtils
import org.apache.poi.sl.draw.geom.Context
import java.io.File

class CollectionViewReportActivity : BaseActivity() {

    private lateinit var binding : ActivityCollectionViewReportBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionViewReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()

    }

    private fun initView(){
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.collection_report)
        binding.layoutToolbar.ivPrint.visibility = View.VISIBLE
    }

    private fun setListeners(){

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.tvSavePdf.setOnClickListener {

        }

        binding.layoutToolbar.ivPrint.setOnClickListener {
            val pdfFile = File(getExternalFilesDir(null), "sample.pdf")
            if (pdfFile.exists()) {
                val uri = FileProvider.getUriForFile(this, "${packageName}.provider", pdfFile)
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                }
                startActivity(intent)
            } else {
                println("PDF file not found!")
            }
        }

        binding.tvWhatsApp.setOnClickListener {
            CommonUtils.shareToWhatsApp(this,"https://www.example.com/sample.pdf")
        }

    }
}