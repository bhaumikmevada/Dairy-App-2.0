package com.app.saraldairy.ui.activities.reports.collections

import android.app.AlertDialog
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.Cursor
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityShiftReportBinding
import com.app.saraldairy.models.GetAllSocietyListModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.activities.center_info.CenterSelectionActivity
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_ID
import com.app.saraldairy.utils.CommonDialogs
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import java.io.File
import java.io.FileOutputStream

class ShiftReportActivity : BaseActivity() {

    private lateinit var binding: ActivityShiftReportBinding
    private val REQUEST_CODE_SELECTED_CENTER = 1001
    private var centerList: ArrayList<GetAllSocietyListModel.GetAllSocietyData> = ArrayList()
    private var centerIds: String = ""
    private lateinit var downloadManager: DownloadManager
    private val TAG = "ShiftReportActivity"
    private var lastDownloadedFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShiftReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        setListeners()
        observerGetReportUrl()
    }

    private fun initView() {
        downloadManager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.shift_wise_report)
        val dateTime = CommonUtils.getCurrentDateTime("yyyy-MM-dd")
        binding.tvDate.text = dateTime
        binding.tvToDate.text = dateTime

        binding.webView.settings.javaScriptEnabled = true
        binding.webView.settings.domStorageEnabled = true
        binding.webView.settings.setSupportZoom(true)
        binding.webView.settings.builtInZoomControls = true
        binding.webView.settings.displayZoomControls = false
        binding.webView.isVerticalScrollBarEnabled = true
        binding.webView.isHorizontalScrollBarEnabled = true

        binding.webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                binding.progressBar.visibility = View.VISIBLE
                binding.webView.visibility = View.GONE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                binding.progressBar.postDelayed({
                    binding.progressBar.visibility = View.GONE
                    binding.webView.visibility = View.VISIBLE
                }, 500)
            }
        }

        binding.webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                super.onProgressChanged(view, newProgress)
                if (newProgress < 100) {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.webView.visibility = View.GONE
                    binding.btnView.visibility = View.GONE
                    binding.btnShare.visibility = View.GONE
                } else {
                    binding.progressBar.visibility = View.GONE
                    binding.webView.visibility = View.VISIBLE
                    binding.btnView.visibility = View.VISIBLE
                }
            }
        }

        binding.webView.setDownloadListener { url, _, contentDisposition, mimeType, _ ->
            val fileName = contentDisposition?.let { disp ->
                if (disp.contains("filename*=")) {
                    disp.substringAfterLast("filename*=").substringAfterLast("'").substringAfterLast("\"")
                } else {
                    disp.substringAfterLast("filename=").substringAfterLast("\"")
                }
            } ?: url.substringAfterLast("/").ifEmpty { "report.pdf" }

            if (url.startsWith("blob:")) {
                handleBlobDownload(url, mimeType ?: "application/pdf", fileName)
            } else {
                handleHttpDownload(url, mimeType ?: "application/pdf", fileName)
            }
        }
    }

    private fun observerGetReportUrl() {
        reportViewModel.getReportPdfList.observe(this) { response ->
            if (response.issuccessful) {
                try {

                    val pdfUrl = response.data.ReportURL?.trim()
                    if (pdfUrl.isNullOrBlank()) {
                        Toast.makeText(this, "Invalid PDF URL", Toast.LENGTH_SHORT).show()
                        return@observe
                    }
                    Log.d(TAG, "Starting PDF download from: $pdfUrl")

                }catch (ex : Exception){
                    Log.d(TAG, "observerGetReportUrl exception : ${ex.message.toString()}")
                }
//                downloadPdfToCustomFolder("https://tourism.gov.in/sites/default/files/2019-04/dummy-pdf_2.pdf")
                downloadPdfToCustomFolder(response.data.ReportURL)

            } else {
                Toast.makeText(this, "Failed to get report URL", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun downloadPdfToCustomFolder(pdfUrl: String) {
        try {
            val fileName = pdfUrl.substringAfterLast("/").ifEmpty { "report-${System.currentTimeMillis()}.pdf" }
            val subPath = "SaraDairy/ShiftReports/$fileName"

            val request = DownloadManager.Request(Uri.parse(pdfUrl)).apply {
                setMimeType("application/pdf")
                setTitle("Downloading Shift Report")
                setDescription("Sara Dairy")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, subPath)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(true)
            }

            val downloadId = downloadManager.enqueue(request)

            val receiver = object : BroadcastReceiver() {
                override fun onReceive(ctx: Context?, intent: Intent?) {
                    val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1) ?: -1L
                    if (id != downloadId) return

                    downloadManager.query(DownloadManager.Query().setFilterById(downloadId))?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                            val reason = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))

                            when (status) {
                                DownloadManager.STATUS_SUCCESSFUL -> {
                                    val uriIndex = cursor.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)
                                    val fileUri = Uri.parse(cursor.getString(uriIndex))
                                    lastDownloadedFile = File(fileUri.path ?: "")

                                    if (lastDownloadedFile?.exists() == true && lastDownloadedFile!!.length() > 0) {
                                        Toast.makeText(this@ShiftReportActivity, "Download completed", Toast.LENGTH_SHORT).show()
                                        binding.btnShare.visibility = View.VISIBLE
                                        AlertDialog.Builder(this@ShiftReportActivity)
                                            .setMessage("PDF downloaded successfully.\nOpen now?")
                                            .setPositiveButton("Yes") { _, _ -> openPdf() }
                                            .setNegativeButton("No", null)
                                            .show()
                                    } else {
                                        Toast.makeText(this@ShiftReportActivity, "Downloaded file is empty", Toast.LENGTH_LONG).show()
                                    }
                                }

                                DownloadManager.STATUS_FAILED -> {
                                    val errorMessage = when (reason) {
                                        DownloadManager.ERROR_FILE_ERROR          -> "Storage/file error"
                                        DownloadManager.ERROR_HTTP_DATA_ERROR     -> "Network/server error (possibly 404)"
                                        DownloadManager.ERROR_TOO_MANY_REDIRECTS  -> "Too many redirects"
                                        DownloadManager.ERROR_UNHANDLED_HTTP_CODE -> "Server returned error (e.g. 404 Not Found)"
                                        DownloadManager.ERROR_FILE_ALREADY_EXISTS -> "File already exists"
                                        else                                      -> "Download failed (code: $reason)"
                                    }

                                    Log.e(TAG, "Download failed - reason: $reason → $errorMessage")
                                    Toast.makeText(
                                        this@ShiftReportActivity,
                                        "Download failed: $errorMessage",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }

                                DownloadManager.STATUS_PAUSED -> {
                                    // Optional: show "Download paused" message
                                }
                            }
                        }
                    }

                    try {
                        unregisterReceiver(this)
                    } catch (ignored: Exception) {
                    }
                }
            }

            ContextCompat.registerReceiver(
                this,
                receiver,
                IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
                ContextCompat.RECEIVER_EXPORTED
            )

        } catch (e: Exception) {
            Log.e(TAG, "Failed to enqueue download", e)
            Toast.makeText(this, "Cannot start download: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun handleHttpDownload(url: String, mimeType: String, fileName: String) {
        try {
            val request = DownloadManager.Request(Uri.parse(url))
                .setMimeType(mimeType)
                .setTitle("Downloading $fileName")
                .setDescription("Sara Dairy Report")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            downloadManager.enqueue(request)
            Toast.makeText(this, "Download started", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e(TAG, "HTTP download failed", e)
            Toast.makeText(this, "Download failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleBlobDownload(blobUrl: String, mimeType: String, fileName: String) {
        val js = """
            fetch('$blobUrl')
                .then(r => r.blob())
                .then(blob => {
                    const reader = new FileReader();
                    reader.onloadend = () => reader.result;
                    reader.readAsDataURL(blob);
                })
                .catch(e => console.error(e));
        """.trimIndent()

        binding.webView.evaluateJavascript(js) { result ->
            if (result != null && !result.startsWith("null")) {
                try {
                    val base64 = result.substringAfterLast(",")
                    val bytes = Base64.decode(base64, Base64.DEFAULT)

                    val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    val file = File(dir, fileName)
                    FileOutputStream(file).use { it.write(bytes) }

                    lastDownloadedFile = file

                    Toast.makeText(this, "Blob saved: $fileName", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Log.e(TAG, "Blob save error", e)
                }
            }
        }
    }

    private fun openPdf() {
        val file = lastDownloadedFile ?: return Toast.makeText(this, "No file available", Toast.LENGTH_SHORT).show()
        if (!file.exists()) return Toast.makeText(this, "File not found", Toast.LENGTH_SHORT).show()

        val uri = getContentUriForFile(file) ?: return Toast.makeText(this, "Cannot open file", Toast.LENGTH_SHORT).show()

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        try {
            startActivity(Intent.createChooser(intent, "Open with"))
        } catch (e: Exception) {
            Toast.makeText(this, "No PDF viewer installed", Toast.LENGTH_LONG).show()
        }
    }

    private fun sharePdf() {
        val file = lastDownloadedFile ?: return Toast.makeText(this, "No file available", Toast.LENGTH_SHORT).show()
        if (!file.exists()) return Toast.makeText(this, "File not found", Toast.LENGTH_SHORT).show()

        val uri = getContentUriForFile(file) ?: return Toast.makeText(this, "Cannot share file", Toast.LENGTH_SHORT).show()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Shift Wise Report - Sara Dairy")
            putExtra(Intent.EXTRA_TEXT, "Please find attached report.")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        }

        try {
            startActivity(Intent.createChooser(intent, "Share via"))
        } catch (e: Exception) {
            Toast.makeText(this, "No sharing app found", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getContentUriForFile(file: File): Uri? {
        val projection = arrayOf(MediaStore.Files.FileColumns._ID)
        val selection = "${MediaStore.Files.FileColumns.DATA} = ?"
        val selectionArgs = arrayOf(file.absolutePath)

        contentResolver.query(
            MediaStore.Files.getContentUri("external"),
            projection,
            selection,
            selectionArgs,
            null
        )?.use { cursor: Cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID))
                return Uri.withAppendedPath(MediaStore.Files.getContentUri("external"), id.toString())
            }
        }
        return null
    }

    private fun setListeners() {
        binding.layoutToolbar.ivBack.setOnClickListener { finish() }

        binding.tvCenters.setOnClickListener {
            startActivityForResult(
                Intent(this, CenterSelectionActivity::class.java).apply {
                    putExtra("type", "shift_report")
                },
                REQUEST_CODE_SELECTED_CENTER
            )
        }

        binding.tvDate.setOnClickListener {
            CommonDialogs.showDatePickerDialog(this, binding.tvDate.text.toString()) { date ->
                binding.tvDate.text = date
            }
        }

        binding.tvToDate.setOnClickListener {
            CommonDialogs.showDatePickerDialog(this, binding.tvToDate.text.toString()) { date ->
                binding.tvToDate.text = date
            }
        }

        binding.btnSubmit.setOnClickListener {
            val url = buildString {
                append("http://www.saraldairy.in/ShiftReport?hideLayout=true")
                append("&FromDate=${binding.tvDate.text}")
                append("&ToDate=${binding.tvToDate.text}")
                append("&SDID=${PreferenceUtils.getString(PREF_SD_ID)}")
                append("&UserId=${PreferenceUtils.getString(PREF_USER_ID)}")
                append("&CompanyId=${PreferenceUtils.getString(PREF_COMPANY_ID)}")
            }
            Log.d(TAG, "Loading report URL: $url")
            binding.webView.loadUrl(url)
        }

        binding.btnView.setOnClickListener {
            val params = HashMap<String, String>().apply {
                put("ReportName", "ShiftReport")
                put("FileType", "PDF")
                put("UserId", PreferenceUtils.getString(PREF_USER_ID) ?: "100000216")
            }
            reportViewModel.getReportPdf(this, params)
        }

        binding.btnShare.setOnClickListener {
            sharePdf()
        }


    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_SELECTED_CENTER && resultCode == RESULT_OK) {
            data?.getStringExtra("selected_centers")?.let { json ->
                val type = object : TypeToken<ArrayList<GetAllSocietyListModel.GetAllSocietyData>>() {}.type
                centerList = Gson().fromJson(json, type)
                binding.tvCenters.text = centerList.joinToString(", ") { it.Society }
                centerIds = centerList.joinToString(", ") { it.SDId.toString() }
            }
        }
    }
}