package com.app.saraldairy.database.dao.download_setting

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.download_settings.DownloadMachineSettingEntity

@Dao
interface DownloadMachineSettingDao {

    @Insert
    suspend fun insertDownloadMachineSetting(downloadMachineSettingEntity: DownloadMachineSettingEntity)

    @Query("select * from DownloadMachineSettingEntity")
    fun getAllDownloadMachineSetting() : List<DownloadMachineSettingEntity>

    @Query("delete from DownloadMachineSettingEntity")
    fun deleteAllDownloadMachineSetting()


}