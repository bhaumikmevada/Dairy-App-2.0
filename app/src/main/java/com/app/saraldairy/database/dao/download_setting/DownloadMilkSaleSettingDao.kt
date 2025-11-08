package com.app.saraldairy.database.dao.download_setting

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.download_settings.DownloadMilkSaleSettingEntity

@Dao
interface DownloadMilkSaleSettingDao {

    @Insert
    suspend fun insertDownloadMilkSaleSettings(downloadMilkSaleSettingEntity: DownloadMilkSaleSettingEntity)

    @Query("select * from DownloadMilkSaleSettingEntity")
    fun getAllDownloadMilkSaleSetting() : List<DownloadMilkSaleSettingEntity>

    @Query("delete from DownloadMilkSaleSettingEntity")
    fun deleteAllMilkSaleSetting()


}