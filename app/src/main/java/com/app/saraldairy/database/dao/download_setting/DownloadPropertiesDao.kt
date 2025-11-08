package com.app.saraldairy.database.dao.download_setting

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.download_settings.DownloadPropertiesSettingEntity

@Dao
interface DownloadPropertiesDao {

    @Insert
    suspend fun insertDownloadProperties(downloadPropertiesSettingEntity: DownloadPropertiesSettingEntity)

    @Query("select * from DownloadPropertiesSettingEntity")
    fun getAllPropertiesSetting() : List<DownloadPropertiesSettingEntity>

    @Query("delete from DownloadPropertiesSettingEntity")
    fun deleteAllPropertiesSettings()

    @Query("select * from DownloadPropertiesSettingEntity where propertyType = 'Receipt Printing'")
    fun getAllReceiptPrinting() : List<DownloadPropertiesSettingEntity>
}