package com.app.saraldairy.utils

import android.os.Environment
import androidx.appcompat.app.AppCompatActivity
import com.app.saraldairy.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.poi.sl.draw.geom.Context
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import kotlin.reflect.KVisibility
import kotlin.reflect.full.memberProperties

class DownloadExcel {

    companion object{

        val REPORTS_PATH = "SaralDairy/Reports"

        fun <T : Any> downloadExcelFile(
            activity : AppCompatActivity,
            dataList: List<T>,
            fileName : String,
            folderName : String = "SaralDairy",
        ){

            CoroutineScope(Dispatchers.IO).launch {

                try {

                    withContext(Dispatchers.Main){
                        CommonUtils.showLoadingDialog(activity,activity.getString(R.string.download))
                    }

                    if(dataList.isEmpty()){
                        withContext(Dispatchers.Main){
                            CommonUtils.hideLoadingDialog()
                            ToastUtils.errorToast(activity,activity.getString(R.string.no_data_found))
                        }
                        return@launch
                    }

                    val workBook : Workbook = XSSFWorkbook()
                    val sheet : Sheet = workBook.createSheet("Data Export")

                    val newItems = dataList.first()::class
                    val properties = newItems.memberProperties.filter { it.visibility == KVisibility.PUBLIC }

                    val headerRow = sheet.createRow(0)
                    properties.forEachIndexed { index, it ->
                        headerRow.createCell(index).setCellValue(it.name)
                    }

                    dataList.forEachIndexed { rowIndex, item ->
                        val row = sheet.createRow(rowIndex + 1)
                        properties.forEachIndexed { colIndex, prop ->
                            val value = prop.call(item).toString() ?: ""
                            row.createCell(colIndex).setCellValue(value)
                        }
                    }

                    // Define file path
                    val directory = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), folderName)
                    if (!directory.exists()) directory.mkdirs()

                    val excelFile = File(directory, fileName)
                    if (excelFile.exists()) excelFile.delete()

                    // Write file
                    FileOutputStream(excelFile).use { fos ->
                        workBook.write(fos)
                    }
                    workBook.close()

                    withContext(Dispatchers.Main) {
                        CommonUtils.hideLoadingDialog()
                        ToastUtils.successToast(activity, "File Saved: ${excelFile.absolutePath}")
                    }

                }catch (ex : Exception){
                    withContext(Dispatchers.Main){
                        CommonUtils.hideLoadingDialog()
                        ToastUtils.errorToast(activity,"Downloading Failed..")
                        Timber.d("TAG","Download Customer Register Exception -> ${ex.message}")
                    }
                }

            }
        }
    }
}