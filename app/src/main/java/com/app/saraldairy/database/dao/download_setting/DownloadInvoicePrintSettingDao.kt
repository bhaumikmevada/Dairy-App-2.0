package com.app.saraldairy.database.dao.download_setting

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.download_settings.DownloadInvoicePrintSettingEntity

@Dao
interface DownloadInvoicePrintSettingDao {

    @Insert
    suspend fun insertDownloadInvoicePrintSetting(downloadInvoicePrintSettingEntity: DownloadInvoicePrintSettingEntity)

    @Query("select * from DownloadInvoicePrintSettingEntity")
    fun getAllDownloadInvoicePrintSettings() : List<DownloadInvoicePrintSettingEntity>

    @Query("delete from DownloadInvoicePrintSettingEntity")
    fun deleteAllDownloadInvoicePrintSetting()


}